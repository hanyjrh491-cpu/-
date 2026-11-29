package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.Employee
import com.example.data.model.EmployeeStatus
import com.example.data.model.HrRecord
import com.example.data.model.HrRecordType
import com.example.data.model.ManagerRequest
import com.example.data.model.RequestStatus
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class HrRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("يجب تسجيل الدخول بحساب Google أولاً.")
    }

    private fun requireUserEmail(): String {
        return auth.currentUser?.email?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("البريد الإلكتروني غير متوفر في الحساب.")
    }

    private fun <T> Flow<T>.wrapFirestoreErrors(
        uid: String,
        op: OperationType,
        path: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }

    fun observeMyManagerRequest(uid: String): Flow<ManagerRequest?> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "manager_requests/$uid"
        emitAll(
            db.collection("manager_requests").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            ManagerRequest::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .wrapFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    fun observeAllManagerRequests(uid: String): Flow<List<ManagerRequest>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "manager_requests"
        emitAll(
            db.collection("manager_requests")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ManagerRequest::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .wrapFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeEmployees(uid: String, isAdmin: Boolean): Flow<List<Employee>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "employees"
        val query = if (isAdmin) {
            db.collection("employees")
        } else {
            db.collection("employees").whereArrayContains("authorizedUids", uid)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Employee::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .wrapFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeHrRecords(uid: String, isAdmin: Boolean): Flow<List<HrRecord>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "hr_records"
        val query = if (isAdmin) {
            db.collection("hr_records")
        } else {
            db.collection("hr_records").whereArrayContains("authorizedUids", uid)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        HrRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .wrapFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun submitOrResubmitManagerRequest(
        fullName: String,
        branchName: String,
        departmentName: String,
        notes: String,
        existingStatus: RequestStatus?
    ): Result<Unit> {
        var docPath = "manager_requests"
        return try {
            val uid = requireUserId()
            val email = requireUserEmail()
            val cleanName = fullName.trim()
            val cleanBranch = branchName.trim()
            val cleanDept = departmentName.trim()
            val cleanNotes = notes.trim().take(300)

            require(cleanName.length in 2..80) { "الاسم الكامل يجب أن يكون بين ٢ و ٨٠ حرفاً." }
            require(cleanBranch.length in 2..60) { "يرجى اختيار الفرع." }
            require(cleanDept.length in 2..60) { "يرجى اختيار القسم." }

            val docRef = db.collection("manager_requests").document(uid)
            docPath = docRef.path

            if (existingStatus == null) {
                val payload = mapOf(
                    "uid" to uid,
                    "fullName" to cleanName,
                    "email" to email,
                    "branchName" to cleanBranch,
                    "departmentName" to cleanDept,
                    "notes" to cleanNotes.ifEmpty { null },
                    "status" to RequestStatus.PENDING.name,
                    "permissions" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "fullName" to cleanName,
                    "branchName" to cleanBranch,
                    "departmentName" to cleanDept,
                    "notes" to cleanNotes,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (existingStatus == RequestStatus.REJECTED) {
                    updates["status"] = RequestStatus.PENDING.name
                    updates["permissions"] = emptyList<String>()
                }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun reviewManagerRequest(
        targetUid: String,
        newStatus: RequestStatus,
        permissions: List<String>,
        branchName: String,
        departmentName: String,
        rejectionReason: String
    ): Result<Unit> {
        var docPath = "manager_requests/$targetUid"
        return try {
            val adminUid = requireUserId()
            require(targetUid.isNotBlank()) { "معرّف الطلب غير صالح." }
            val cleanBranch = branchName.trim()
            val cleanDept = departmentName.trim()
            val cleanReason = rejectionReason.trim().take(300)
            val safePermissions = if (newStatus == RequestStatus.APPROVED) {
                permissions.distinct().take(10)
            } else {
                emptyList()
            }

            val docRef = db.collection("manager_requests").document(targetUid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to newStatus.name,
                    "permissions" to safePermissions,
                    "branchName" to cleanBranch,
                    "departmentName" to cleanDept,
                    "rejectionReason" to cleanReason,
                    "reviewedBy" to adminUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Sync authorizedUids on matching department employees & HR records
            syncDepartmentAccessForManager(targetUid, cleanDept, newStatus == RequestStatus.APPROVED)

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun syncDepartmentAccessForManager(
        managerUid: String,
        departmentName: String,
        grantAccess: Boolean
    ) {
        val empDocs = db.collection("employees")
            .whereEqualTo("departmentName", departmentName)
            .get()
            .await()
        val recDocs = db.collection("hr_records")
            .whereEqualTo("departmentName", departmentName)
            .get()
            .await()

        val allRefs = empDocs.documents.map { it.reference } + recDocs.documents.map { it.reference }
        val op = if (grantAccess) {
            FieldValue.arrayUnion(managerUid)
        } else {
            FieldValue.arrayRemove(managerUid)
        }
        allRefs.chunked(400).forEach { chunk ->
            val batch = db.batch()
            chunk.forEach { ref ->
                batch.update(
                    ref,
                    mapOf(
                        "authorizedUids" to op,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
        }
    }

    suspend fun addEmployee(
        fullName: String,
        jobTitle: String,
        branchName: String,
        departmentName: String,
        phone: String,
        monthlySalary: Double,
        status: EmployeeStatus,
        departmentManagerUids: List<String>
    ): Result<Unit> {
        var docPath = "employees"
        return try {
            val uid = requireUserId()
            val cleanName = fullName.trim()
            val cleanJob = jobTitle.trim()
            val cleanBranch = branchName.trim()
            val cleanDept = departmentName.trim()
            val cleanPhone = phone.trim().take(25)

            require(cleanName.length in 2..80) { "اسم الموظف يجب أن يكون بين ٢ و ٨٠ حرفاً." }
            require(cleanJob.length in 2..60) { "المسمى الوظيفي يجب أن يكون بين ٢ و ٦٠ حرفاً." }
            require(cleanBranch.length in 2..60) { "يرجى تحديد الفرع." }
            require(cleanDept.length in 2..60) { "يرجى تحديد القسم." }
            require(monthlySalary in 0.0..1_000_000.0) { "قيمة الراتب غير صالحة." }

            val authorized = (listOf(uid) + departmentManagerUids).distinct().take(20)
            val docRef = db.collection("employees").document()
            docPath = docRef.path

            val payload = mapOf(
                "fullName" to cleanName,
                "jobTitle" to cleanJob,
                "branchName" to cleanBranch,
                "departmentName" to cleanDept,
                "phone" to cleanPhone.ifEmpty { null },
                "monthlySalary" to monthlySalary,
                "status" to status.name,
                "ownerUid" to uid,
                "authorizedUids" to authorized,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateEmployee(
        employeeId: String,
        fullName: String,
        jobTitle: String,
        branchName: String,
        departmentName: String,
        phone: String,
        monthlySalary: Double,
        status: EmployeeStatus
    ): Result<Unit> {
        var docPath = "employees/$employeeId"
        return try {
            requireUserId()
            require(employeeId.isNotBlank()) { "معرّف الموظف غير صالح." }
            val cleanName = fullName.trim()
            val cleanJob = jobTitle.trim()
            val cleanBranch = branchName.trim()
            val cleanDept = departmentName.trim()
            val cleanPhone = phone.trim().take(25)

            require(cleanName.length in 2..80) { "اسم الموظف يجب أن يكون بين ٢ و ٨٠ حرفاً." }
            require(cleanJob.length in 2..60) { "المسمى الوظيفي يجب أن يكون بين ٢ و ٦٠ حرفاً." }
            require(monthlySalary in 0.0..1_000_000.0) { "قيمة الراتب غير صالحة." }

            val docRef = db.collection("employees").document(employeeId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "fullName" to cleanName,
                    "jobTitle" to cleanJob,
                    "branchName" to cleanBranch,
                    "departmentName" to cleanDept,
                    "phone" to cleanPhone,
                    "monthlySalary" to monthlySalary,
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteEmployee(employeeId: String): Result<Unit> {
        val docPath = "employees/$employeeId"
        return try {
            requireUserId()
            require(employeeId.isNotBlank()) { "معرّف الموظف غير صالح." }
            db.collection("employees").document(employeeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addHrRecord(
        employeeId: String,
        employeeName: String,
        branchName: String,
        departmentName: String,
        recordType: HrRecordType,
        dateLabel: String,
        notes: String,
        initialStatus: RequestStatus,
        departmentManagerUids: List<String>
    ): Result<Unit> {
        var docPath = "hr_records"
        return try {
            val uid = requireUserId()
            val cleanEmpName = employeeName.trim()
            val cleanDate = dateLabel.trim()
            val cleanNotes = notes.trim().take(300)

            require(employeeId.isNotBlank()) { "يرجى اختيار الموظف." }
            require(cleanEmpName.length in 2..80) { "اسم الموظف غير صالح." }
            require(cleanDate.length in 4..30) { "صيغة التاريخ غير صالحة." }

            val authorized = (listOf(uid) + departmentManagerUids).distinct().take(20)
            val docRef = db.collection("hr_records").document()
            docPath = docRef.path

            val payload = mapOf(
                "employeeId" to employeeId,
                "employeeName" to cleanEmpName,
                "branchName" to branchName.trim(),
                "departmentName" to departmentName.trim(),
                "recordType" to recordType.name,
                "notes" to cleanNotes.ifEmpty { null },
                "dateLabel" to cleanDate,
                "status" to initialStatus.name,
                "ownerUid" to uid,
                "authorizedUids" to authorized,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateHrRecordStatus(
        recordId: String,
        newStatus: RequestStatus,
        notes: String? = null
    ): Result<Unit> {
        val docPath = "hr_records/$recordId"
        return try {
            requireUserId()
            require(recordId.isNotBlank()) { "معرّف السجل غير صالح." }
            val updates = mutableMapOf<String, Any>(
                "status" to newStatus.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (notes != null) {
                updates["notes"] = notes.trim().take(300)
            }
            db.collection("hr_records").document(recordId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
