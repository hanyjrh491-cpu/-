package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CompanyCatalog
import com.example.data.model.Employee
import com.example.data.model.EmployeeStatus
import com.example.data.model.HrRecord
import com.example.data.model.HrRecordType
import com.example.data.model.ManagerPermission
import com.example.data.model.ManagerRequest
import com.example.data.model.RequestStatus
import com.example.data.repository.AiAssistantRepository
import com.example.data.repository.AiStreamEvent
import com.example.data.repository.ChatHistoryTurn
import com.example.data.repository.HrRepository
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "HrViewModel"
private const val STOP_TIMEOUT_MILLIS = 5000L

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Success(val text: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val fromUser: Boolean,
    val streaming: Boolean = false,
    val failed: Boolean = false
)

enum class DashboardTab(val labelAr: String) {
    REQUESTS("طلبات المسؤولين"),
    EMPLOYEES("الموظفون"),
    ATTENDANCE_LEAVES("الحضور والإجازات"),
    BRANCHES("الفروع والأقسام")
}

class HrViewModel(
    private val repository: HrRepository,
    private val aiRepository: AiAssistantRepository,
    val currentUserId: String,
    val currentUserEmail: String,
    val currentUserName: String,
    val isEmailVerified: Boolean
) : ViewModel() {

    val isHrAdmin: Boolean =
        isEmailVerified && currentUserEmail.equals(CompanyCatalog.HR_ADMIN_EMAIL, ignoreCase = true)

    private fun <T> Flow<T>.toUiStateFlow(
        errorPrefix: String,
        initial: UiState<T> = UiState.Loading
    ): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, errorPrefix, rootError)
                emit(UiState.Error(rootError.localizedMessage ?: errorPrefix))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = initial
            )

    val myManagerRequestState: StateFlow<UiState<ManagerRequest?>> =
        if (isHrAdmin) {
            MutableStateFlow<UiState<ManagerRequest?>>(UiState.Success(null)).asStateFlow()
        } else {
            repository.observeMyManagerRequest(currentUserId)
                .toUiStateFlow("تعذر تحميل حالة طلب الحساب")
        }

    val allManagerRequestsState: StateFlow<UiState<List<ManagerRequest>>> =
        if (isHrAdmin) {
            repository.observeAllManagerRequests(currentUserId)
                .map { list ->
                    list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .toUiStateFlow("تعذر تحميل طلبات مسؤولي الأقسام")
        } else {
            MutableStateFlow<UiState<List<ManagerRequest>>>(UiState.Success(emptyList())).asStateFlow()
        }

    val employeesState: StateFlow<UiState<List<Employee>>> =
        repository.observeEmployees(currentUserId, isHrAdmin)
            .map { list ->
                list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .toUiStateFlow("تعذر تحميل قائمة الموظفين")

    val hrRecordsState: StateFlow<UiState<List<HrRecord>>> =
        repository.observeHrRecords(currentUserId, isHrAdmin)
            .map { list ->
                list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .toUiStateFlow("تعذر تحميل سجلات الحضور والإجازات")

    private val _selectedTab = MutableStateFlow(
        if (isHrAdmin) DashboardTab.REQUESTS else DashboardTab.EMPLOYEES
    )
    val selectedTab: StateFlow<DashboardTab> = _selectedTab.asStateFlow()

    private val _previewManagerMode = MutableStateFlow(false)
    val previewManagerMode: StateFlow<Boolean> = _previewManagerMode.asStateFlow()

    private val _isMutating = MutableStateFlow(false)
    val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private var aiJob: Job? = null

    fun selectTab(tab: DashboardTab) {
        _selectedTab.value = tab
    }

    fun togglePreviewManagerMode() {
        if (!isHrAdmin) return
        val next = !_previewManagerMode.value
        _previewManagerMode.value = next
        if (next && _selectedTab.value == DashboardTab.REQUESTS) {
            _selectedTab.value = DashboardTab.EMPLOYEES
        } else if (!next) {
            _selectedTab.value = DashboardTab.REQUESTS
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun submitManagerRequest(
        fullName: String,
        branchName: String,
        departmentName: String,
        notes: String,
        existingStatus: RequestStatus?
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.submitOrResubmitManagerRequest(
                fullName = fullName,
                branchName = branchName,
                departmentName = departmentName,
                notes = notes,
                existingStatus = existingStatus
            )
            _isMutating.value = false
            _feedbackMessage.value = result.fold(
                onSuccess = { "تم إرسال الطلب إلى إدارة الموارد البشرية بنجاح" },
                onFailure = { it.localizedMessage ?: "تعذر إرسال الطلب" }
            )
        }
    }

    fun reviewManagerRequest(
        targetUid: String,
        newStatus: RequestStatus,
        permissions: List<String>,
        branchName: String,
        departmentName: String,
        rejectionReason: String
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.reviewManagerRequest(
                targetUid = targetUid,
                newStatus = newStatus,
                permissions = permissions,
                branchName = branchName,
                departmentName = departmentName,
                rejectionReason = rejectionReason
            )
            _isMutating.value = false
            _feedbackMessage.value = result.fold(
                onSuccess = {
                    if (newStatus == RequestStatus.APPROVED) {
                        "تم اعتماد مسؤول القسم وتحديث صلاحياته"
                    } else {
                        "تم تحديث حالة الطلب"
                    }
                },
                onFailure = { it.localizedMessage ?: "تعذر تحديث حالة الطلب" }
            )
        }
    }

    private fun approvedManagersForDepartment(departmentName: String): List<String> {
        val requests = (allManagerRequestsState.value as? UiState.Success)?.data ?: emptyList()
        return requests
            .filter { it.parsedStatus() == RequestStatus.APPROVED && it.departmentName == departmentName }
            .map { it.uid }
    }

    fun addEmployee(
        fullName: String,
        jobTitle: String,
        branchName: String,
        departmentName: String,
        phone: String,
        monthlySalary: Double,
        status: EmployeeStatus
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val managerUids = approvedManagersForDepartment(departmentName)
            val result = repository.addEmployee(
                fullName = fullName,
                jobTitle = jobTitle,
                branchName = branchName,
                departmentName = departmentName,
                phone = phone,
                monthlySalary = monthlySalary,
                status = status,
                departmentManagerUids = managerUids
            )
            _isMutating.value = false
            _feedbackMessage.value = result.fold(
                onSuccess = { "تمت إضافة الموظف وحفظه سحابياً" },
                onFailure = { it.localizedMessage ?: "تعذر إضافة الموظف" }
            )
        }
    }

    fun updateEmployee(
        employeeId: String,
        fullName: String,
        jobTitle: String,
        branchName: String,
        departmentName: String,
        phone: String,
        monthlySalary: Double,
        status: EmployeeStatus
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.updateEmployee(
                employeeId = employeeId,
                fullName = fullName,
                jobTitle = jobTitle,
                branchName = branchName,
                departmentName = departmentName,
                phone = phone,
                monthlySalary = monthlySalary,
                status = status
            )
            _isMutating.value = false
            _feedbackMessage.value = result.fold(
                onSuccess = { "تم تحديث بيانات الموظف" },
                onFailure = { it.localizedMessage ?: "تعذر تحديث بيانات الموظف" }
            )
        }
    }

    fun deleteEmployee(employeeId: String) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.deleteEmployee(employeeId)
            _isMutating.value = false
            _feedbackMessage.value = result.fold(
                onSuccess = { "تم حذف سجل الموظف" },
                onFailure = { it.localizedMessage ?: "تعذر حذف الموظف" }
            )
        }
    }

    fun addHrRecord(
        employee: Employee,
        recordType: HrRecordType,
        dateLabel: String,
        notes: String
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val initialStatus = if (isHrAdmin) RequestStatus.APPROVED else RequestStatus.PENDING
            val managerUids = approvedManagersForDepartment(employee.departmentName)
            val result = repository.addHrRecord(
                employeeId = employee.id,
                employeeName = employee.fullName,
                branchName = employee.branchName,
                departmentName = employee.departmentName,
                recordType = recordType,
                dateLabel = dateLabel,
                notes = notes,
                initialStatus = initialStatus,
                departmentManagerUids = managerUids
            )
            _isMutating.value = false
            _feedbackMessage.value = result.fold(
                onSuccess = { "تم تسجيل الحركة بنجاح" },
                onFailure = { it.localizedMessage ?: "تعذر تسجيل الحركة" }
            )
        }
    }

    fun updateHrRecordStatus(recordId: String, status: RequestStatus) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.updateHrRecordStatus(recordId, status)
            _isMutating.value = false
            _feedbackMessage.value = result.fold(
                onSuccess = { "تم تحديث حالة السجل إلى ${status.labelAr}" },
                onFailure = { it.localizedMessage ?: "تعذر تحديث حالة السجل" }
            )
        }
    }

    fun askAiAssistant(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return

        val employees = (employeesState.value as? UiState.Success)?.data ?: emptyList()
        val records = (hrRecordsState.value as? UiState.Success)?.data ?: emptyList()
        val requests = (allManagerRequestsState.value as? UiState.Success)?.data ?: emptyList()
        val myReq = (myManagerRequestState.value as? UiState.Success)?.data

        val pendingMgrs = requests.count { it.parsedStatus() == RequestStatus.PENDING }
        val pendingLeaves = records.count { it.parsedStatus() == RequestStatus.PENDING }
        val activeEmployees = employees.count { it.parsedStatus() == EmployeeStatus.ACTIVE }
        val onLeaveEmployees = employees.count { it.parsedStatus() == EmployeeStatus.ON_LEAVE }

        val canSeeSalaries = isHrAdmin || (myReq?.hasPermission(ManagerPermission.VIEW_SALARIES) == true)
        val salaryLine = if (canSeeSalaries) {
            val totalPayroll = employees.sumOf { it.monthlySalary }
            "إجمالي مسير الرواتب الشهري: ${totalPayroll.toLong()} ر.س."
        } else {
            "صلاحية الرواتب غير مفعّلة لهذا الحساب."
        }

        val branchPerformanceLines = CompanyCatalog.BRANCHES.joinToString("\n") { branch ->
            val branchEmps = employees.filter { it.branchName == branch }
            val branchActive = branchEmps.count { it.parsedStatus() == EmployeeStatus.ACTIVE }
            val branchRecords = records.filter { it.branchName == branch }
            val presentCount = branchRecords.count { it.parsedType() == HrRecordType.ATTENDANCE_PRESENT }
            val lateCount = branchRecords.count { it.parsedType() == HrRecordType.ATTENDANCE_LATE }
            val absentCount = branchRecords.count { it.parsedType() == HrRecordType.ATTENDANCE_ABSENT }
            val overtimeCount = branchRecords.count { it.parsedType() == HrRecordType.OVERTIME }
            val branchPayrollText = if (canSeeSalaries) {
                " | الرواتب: ${branchEmps.sumOf { it.monthlySalary }.toLong()} ر.س"
            } else {
                ""
            }
            "- $branch: ${branchEmps.size} موظف (نشط: $branchActive)، حضور: $presentCount، تأخير: $lateCount، غياب: $absentCount، عمل إضافي: $overtimeCount$branchPayrollText"
        }

        val roleDescription = if (isHrAdmin && !_previewManagerMode.value) {
            "الدور: المتحكم الأعلى (إدارة الموارد البشرية)"
        } else {
            "الدور: مدير قسم (${myReq?.departmentName ?: "قسم الإنتاج والمطبخ"} - ${myReq?.branchName ?: "الفرع الرئيسي"})"
        }

        val liveSummary = """
            الشركة: شركة مطاعم المذاق اليمني المحدودة
            $roleDescription
            إجمالي الفروع: ${CompanyCatalog.BRANCHES.size} | إجمالي الأقسام: ${CompanyCatalog.DEPARTMENTS.size}
            الموظفون في النطاق: ${employees.size} (على رأس العمل: $activeEmployees، في إجازة: $onLeaveEmployees)
            طلبات مسؤولي الأقسام المعلقة: $pendingMgrs
            سجلات الحضور والإجازات: ${records.size} (طلبات معلقة: $pendingLeaves)
            $salaryLine

            تفصيل مؤشرات أداء الفروع:
            $branchPerformanceLines
        """.trimIndent()

        // Capture prior completed turns for multi-turn Gemini Chat history
        val priorHistory = _chatMessages.value
            .filter { !it.streaming && !it.failed && it.text.isNotBlank() }
            .map { ChatHistoryTurn(text = it.text, isUser = it.fromUser) }

        val userMsg = ChatMessage(text = trimmed, fromUser = true)
        val assistantMsgId = UUID.randomUUID().toString()
        val assistantPlaceholder = ChatMessage(
            id = assistantMsgId,
            text = "",
            fromUser = false,
            streaming = true
        )
        _chatMessages.value = _chatMessages.value + userMsg + assistantPlaceholder

        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            aiRepository.streamChatResponse(priorHistory, trimmed, liveSummary).collect { event ->
                when (event) {
                    AiStreamEvent.Started -> {
                        _aiState.value = AiUiState.Loading
                    }
                    is AiStreamEvent.Streaming -> {
                        _aiState.value = AiUiState.Streaming(event.text)
                        _chatMessages.value = _chatMessages.value.map { msg ->
                            if (msg.id == assistantMsgId) {
                                msg.copy(text = event.text, streaming = true, failed = false)
                            } else msg
                        }
                    }
                    is AiStreamEvent.Completed -> {
                        _aiState.value = AiUiState.Success(event.text)
                        _chatMessages.value = _chatMessages.value.map { msg ->
                            if (msg.id == assistantMsgId) {
                                msg.copy(text = event.text, streaming = false, failed = false)
                            } else msg
                        }
                    }
                    is AiStreamEvent.Error -> {
                        _aiState.value = AiUiState.Error(event.message)
                        _chatMessages.value = _chatMessages.value.map { msg ->
                            if (msg.id == assistantMsgId) {
                                msg.copy(text = event.message, streaming = false, failed = true)
                            } else msg
                        }
                    }
                }
            }
        }
    }

    fun clearChat() {
        aiJob?.cancel()
        _aiState.value = AiUiState.Idle
        _chatMessages.value = emptyList()
    }

    fun resetAiState() {
        clearChat()
    }
}
