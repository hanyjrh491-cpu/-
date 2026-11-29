package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.CompanyCatalog
import com.example.data.model.Employee
import com.example.data.model.ManagerPermission
import com.example.data.model.ManagerRequest
import com.example.data.model.RequestStatus
import com.example.ui.theme.BorderWarm
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldLight
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.ParchmentBg
import com.example.ui.theme.TextInk
import com.example.ui.theme.TextMuted
import com.example.ui.theme.WarningTint
import com.example.ui.viewmodel.DashboardTab
import com.example.ui.viewmodel.HrViewModel
import com.example.ui.viewmodel.UiState

@Composable
fun HrDashboardScreen(
    viewModel: HrViewModel,
    onSignOutClick: () -> Unit
) {
    val context = LocalContext.current
    val myRequestState by viewModel.myManagerRequestState.collectAsStateWithLifecycle()
    val allRequestsState by viewModel.allManagerRequestsState.collectAsStateWithLifecycle()
    val employeesState by viewModel.employeesState.collectAsStateWithLifecycle()
    val hrRecordsState by viewModel.hrRecordsState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val previewManagerMode by viewModel.previewManagerMode.collectAsStateWithLifecycle()
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearFeedback()
    }

    // If user is NOT HR Admin, gate by ManagerRequest approval state
    if (!viewModel.isHrAdmin) {
        when (val reqState = myRequestState) {
            UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().background(ParchmentBg),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = GoldDeep)
                }
                return
            }

            is UiState.Error -> {
                Column(modifier = Modifier.fillMaxSize().background(ParchmentBg)) {
                    CloudTopBar(
                        isOnlineAuthenticated = true,
                        userEmail = viewModel.currentUserEmail,
                        onCloudInfoClick = {},
                        onSignOutClick = onSignOutClick
                    )
                    Box(modifier = Modifier.padding(16.dp)) {
                        ErrorBanner(message = reqState.message)
                    }
                }
                return
            }

            is UiState.Success -> {
                val myReq = reqState.data
                if (myReq == null || myReq.parsedStatus() != RequestStatus.APPROVED) {
                    ManagerOnboardingScreen(
                        userEmail = viewModel.currentUserEmail,
                        defaultDisplayName = viewModel.currentUserName,
                        existingRequest = myReq,
                        isSubmitting = isMutating,
                        feedbackMessage = feedbackMessage,
                        onSubmitRequest = { name, branch, dept, notes, st ->
                            viewModel.submitManagerRequest(name, branch, dept, notes, st)
                        },
                        onSignOutClick = onSignOutClick
                    )
                    return
                }
            }
        }
    }

    val effectiveAdminMode = viewModel.isHrAdmin && !previewManagerMode
    val myReq = (myRequestState as? UiState.Success)?.data

    val canViewEmployees = effectiveAdminMode ||
        (myReq?.hasPermission(ManagerPermission.VIEW_EMPLOYEES) == true) ||
        (myReq?.hasPermission(ManagerPermission.MANAGE_EMPLOYEES) == true)
    val canManageEmployees = effectiveAdminMode ||
        (myReq?.hasPermission(ManagerPermission.MANAGE_EMPLOYEES) == true)
    val canCreateAttendance = effectiveAdminMode ||
        (myReq?.hasPermission(ManagerPermission.MANAGE_ATTENDANCE) == true) ||
        (myReq?.hasPermission(ManagerPermission.APPROVE_LEAVES) == true)
    val canApproveLeaves = effectiveAdminMode ||
        (myReq?.hasPermission(ManagerPermission.APPROVE_LEAVES) == true)
    val canViewSalaries = effectiveAdminMode ||
        (myReq?.hasPermission(ManagerPermission.VIEW_SALARIES) == true)
    val canUseAi = effectiveAdminMode ||
        (myReq?.hasPermission(ManagerPermission.USE_AI_ASSISTANT) == true)

    val visibleTabs = buildList {
        if (effectiveAdminMode) add(DashboardTab.REQUESTS)
        if (canViewEmployees) add(DashboardTab.EMPLOYEES)
        if (canCreateAttendance || canApproveLeaves) add(DashboardTab.ATTENDANCE_LEAVES)
        add(DashboardTab.BRANCHES)
    }

    val activeTab = if (visibleTabs.contains(selectedTab)) selectedTab else visibleTabs.first()

    val allRequests = (allRequestsState as? UiState.Success)?.data ?: emptyList()
    val pendingCount = allRequests.count { it.parsedStatus() == RequestStatus.PENDING }
    val employees = (employeesState as? UiState.Success)?.data ?: emptyList()
    val hrRecords = (hrRecordsState as? UiState.Success)?.data ?: emptyList()

    var showCloudDialog by remember { mutableStateOf(false) }
    var showAiSheet by remember { mutableStateOf(false) }
    var isAiListening by remember { mutableStateOf(false) }
    var approveTargetRequest by remember { mutableStateOf<ManagerRequest?>(null) }
    var rejectTargetRequest by remember { mutableStateOf<ManagerRequest?>(null) }
    var showEmployeeDialog by remember { mutableStateOf(false) }
    var editingEmployee by remember { mutableStateOf<Employee?>(null) }
    var deletingEmployee by remember { mutableStateOf<Employee?>(null) }
    var showAddRecordDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ParchmentBg,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            if (canUseAi) {
                FloatingAiButton(
                    isListening = isAiListening,
                    onClick = { showAiSheet = true }
                )
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            val isWideScreen = maxWidth >= 720.dp

            Column(modifier = Modifier.fillMaxSize()) {
                CloudTopBar(
                    isOnlineAuthenticated = true,
                    userEmail = viewModel.currentUserEmail,
                    onCloudInfoClick = { showCloudDialog = true },
                    onSignOutClick = onSignOutClick
                )

                Row(modifier = Modifier.fillMaxSize()) {
                    if (isWideScreen) {
                        NavigationRail(
                            containerColor = Color.White,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(modifier = Modifier.height(12.dp))
                            visibleTabs.forEach { tab ->
                                NavigationRailItem(
                                    selected = activeTab == tab,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab),
                                            contentDescription = tab.labelAr
                                        )
                                    },
                                    label = {
                                        Text(tab.labelAr, style = MaterialTheme.typography.labelSmall)
                                    }
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                    ) {
                        HeroBannerHeader(
                            branchesCount = CompanyCatalog.BRANCHES.size,
                            departmentsCount = CompanyCatalog.DEPARTMENTS.size,
                            employeesCount = employees.size,
                            compact = true
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp)
                                .navigationBarsPadding(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Column(
                                modifier = Modifier.widthIn(max = 920.dp).fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Role & Preview Banner
                                if (viewModel.isHrAdmin) {
                                    Surface(
                                        color = Color.White,
                                        border = BorderStroke(1.dp, BorderWarm),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (previewManagerMode) {
                                                        "وضع معاينة مدير القسم"
                                                    } else {
                                                        "المتحكم الأعلى (إدارة الموارد البشرية)"
                                                    },
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = GoldDeep
                                                )
                                                Text(
                                                    text = if (previewManagerMode) {
                                                        "تستعرض الآن لوحة مدير القسم"
                                                    } else {
                                                        "صلاحيات كاملة للاعتماد وإدارة الفروع والموظفين"
                                                    },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextMuted
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = { viewModel.togglePreviewManagerMode() },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .height(44.dp)
                                                    .testTag("toggle_preview_mode_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.SwapHoriz,
                                                    contentDescription = "تبديل وضع المعاينة",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = if (previewManagerMode) "عودة للإدارة" else "معاينة مدير",
                                                    style = MaterialTheme.typography.labelMedium
                                                )
                                            }
                                        }
                                    }
                                } else if (myReq != null) {
                                    Surface(
                                        color = WarningTint.copy(alpha = 0.55f),
                                        border = BorderStroke(1.dp, BorderWarm),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = "مرحباً ${myReq.fullName}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = TextInk
                                                )
                                                Text(
                                                    text = "${myReq.branchName} • ${myReq.departmentName}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = GoldDeep
                                                )
                                            }
                                            StatusTag(text = "حساب معتمد", tone = TagTone.APPROVED)
                                        }
                                    }
                                }

                                // Horizontal scrollable tab pills for Compact screens
                                if (!isWideScreen) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        visibleTabs.forEach { tab ->
                                            val isSelected = activeTab == tab
                                            Button(
                                                onClick = { viewModel.selectTab(tab) },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (isSelected) ObsidianDark else Color.White,
                                                    contentColor = if (isSelected) GoldLight else TextInk
                                                ),
                                                border = if (isSelected) null else BorderStroke(1.dp, BorderWarm),
                                                shape = RoundedCornerShape(12.dp),
                                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("tab_${tab.name.lowercase()}")
                                            ) {
                                                Icon(
                                                    imageVector = tabIcon(tab),
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(tab.labelAr, style = MaterialTheme.typography.labelLarge)
                                                if (tab == DashboardTab.REQUESTS && pendingCount > 0) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Surface(
                                                        color = DangerRed,
                                                        shape = CircleShape
                                                    ) {
                                                        Text(
                                                            text = pendingCount.toString(),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = Color.White,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Active Tab Content
                                when (activeTab) {
                                    DashboardTab.REQUESTS -> {
                                        when (val st = allRequestsState) {
                                            UiState.Loading -> LoadingCard()
                                            is UiState.Error -> ErrorBanner(message = st.message)
                                            is UiState.Success -> ManagerRequestsTabContent(
                                                requests = st.data,
                                                onApproveWithPermissions = { approveTargetRequest = it },
                                                onRejectRequest = { rejectTargetRequest = it }
                                            )
                                        }
                                    }

                                    DashboardTab.EMPLOYEES -> {
                                        when (val st = employeesState) {
                                            UiState.Loading -> LoadingCard()
                                            is UiState.Error -> ErrorBanner(message = st.message)
                                            is UiState.Success -> EmployeesTabContent(
                                                employees = st.data,
                                                canManageEmployees = canManageEmployees,
                                                canViewSalaries = canViewSalaries,
                                                onAddClick = {
                                                    editingEmployee = null
                                                    showEmployeeDialog = true
                                                },
                                                onEditClick = { emp ->
                                                    editingEmployee = emp
                                                    showEmployeeDialog = true
                                                },
                                                onDeleteClick = { emp -> deletingEmployee = emp }
                                            )
                                        }
                                    }

                                    DashboardTab.ATTENDANCE_LEAVES -> {
                                        when (val st = hrRecordsState) {
                                            UiState.Loading -> LoadingCard()
                                            is UiState.Error -> ErrorBanner(message = st.message)
                                            is UiState.Success -> AttendanceLeavesTabContent(
                                                records = st.data,
                                                canCreateRecord = canCreateAttendance,
                                                canApproveLeaves = canApproveLeaves,
                                                hasEmployees = employees.isNotEmpty(),
                                                onAddRecordClick = { showAddRecordDialog = true },
                                                onUpdateRecordStatus = { id, newStatus ->
                                                    viewModel.updateHrRecordStatus(id, newStatus)
                                                }
                                            )
                                        }
                                    }

                                    DashboardTab.BRANCHES -> {
                                        BranchesDepartmentsTabContent(
                                            employees = employees,
                                            managerRequests = allRequests,
                                            canViewSalaries = canViewSalaries
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(76.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCloudDialog) {
        CloudStatusModal(
            isOnlineAuthenticated = true,
            userEmail = viewModel.currentUserEmail,
            roleLabel = if (viewModel.isHrAdmin) {
                "المتحكم الأعلى (إدارة الموارد البشرية)"
            } else {
                "مدير قسم (${myReq?.departmentName ?: ""})"
            },
            databaseId = context.getString(R.string.firestore_database_id),
            onDismiss = { showCloudDialog = false }
        )
    }

    approveTargetRequest?.let { req ->
        PermissionAssignmentDialog(
            request = req,
            onDismiss = { approveTargetRequest = null },
            onConfirm = { perms, branch, dept ->
                viewModel.reviewManagerRequest(
                    targetUid = req.uid,
                    newStatus = RequestStatus.APPROVED,
                    permissions = perms,
                    branchName = branch,
                    departmentName = dept,
                    rejectionReason = ""
                )
                approveTargetRequest = null
            }
        )
    }

    rejectTargetRequest?.let { req ->
        RejectReasonDialog(
            request = req,
            onDismiss = { rejectTargetRequest = null },
            onConfirm = { reason ->
                viewModel.reviewManagerRequest(
                    targetUid = req.uid,
                    newStatus = RequestStatus.REJECTED,
                    permissions = emptyList(),
                    branchName = req.branchName,
                    departmentName = req.departmentName,
                    rejectionReason = reason
                )
                rejectTargetRequest = null
            }
        )
    }

    if (showEmployeeDialog) {
        EmployeeFormDialog(
            existingEmployee = editingEmployee,
            lockedDepartment = if (viewModel.isHrAdmin) null else myReq?.departmentName,
            lockedBranch = null,
            onDismiss = { showEmployeeDialog = false },
            onSave = { name, job, branch, dept, phone, salary, status ->
                val target = editingEmployee
                if (target == null) {
                    viewModel.addEmployee(name, job, branch, dept, phone, salary, status)
                } else {
                    viewModel.updateEmployee(target.id, name, job, branch, dept, phone, salary, status)
                }
                showEmployeeDialog = false
            }
        )
    }

    deletingEmployee?.let { emp ->
        AlertDialog(
            onDismissRequest = { deletingEmployee = null },
            containerColor = Color.White,
            title = { Text("تأكيد حذف الموظف", style = MaterialTheme.typography.titleMedium) },
            text = { Text("هل تريد حذف سجل الموظف (${emp.fullName}) نهائياً؟") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteEmployee(emp.id)
                        deletingEmployee = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingEmployee = null }) { Text("إلغاء") }
            }
        )
    }

    if (showAddRecordDialog && employees.isNotEmpty()) {
        AddHrRecordDialog(
            employees = employees,
            onDismiss = { showAddRecordDialog = false },
            onSave = { emp, type, date, notes ->
                viewModel.addHrRecord(emp, type, date, notes)
                showAddRecordDialog = false
            }
        )
    }

    if (showAiSheet) {
        AiAssistantBottomSheet(
            aiState = aiState,
            messages = chatMessages,
            isListening = isAiListening,
            onListeningChange = { isAiListening = it },
            onAskQuery = { viewModel.askAiAssistant(it) },
            onClearChat = { viewModel.clearChat() },
            onDismiss = {
                isAiListening = false
                showAiSheet = false
            }
        )
    }
}

@Composable
private fun LoadingCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = GoldDeep)
    }
}

private fun tabIcon(tab: DashboardTab) = when (tab) {
    DashboardTab.REQUESTS -> Icons.Filled.HowToReg
    DashboardTab.EMPLOYEES -> Icons.Filled.Groups
    DashboardTab.ATTENDANCE_LEAVES -> Icons.Filled.EventNote
    DashboardTab.BRANCHES -> Icons.Filled.Business
}
