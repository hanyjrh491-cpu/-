package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.CompanyCatalog
import com.example.data.model.Employee
import com.example.data.model.EmployeeStatus
import com.example.data.model.HrRecord
import com.example.data.model.HrRecordType
import com.example.data.model.ManagerPermission
import com.example.data.model.ManagerRequest
import com.example.data.model.RequestStatus
import com.example.ui.theme.BorderWarm
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerText
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InputSurface
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextInk
import com.example.ui.theme.TextMuted
import com.example.ui.theme.WarningTint
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ManagerRequestsTabContent(
    requests: List<ManagerRequest>,
    onApproveWithPermissions: (ManagerRequest) -> Unit,
    onRejectRequest: (ManagerRequest) -> Unit
) {
    if (requests.isEmpty()) {
        EmptyStateCard(
            icon = Icons.Filled.HowToReg,
            title = "لا توجد طلبات تسجيل مسؤولين حالياً",
            subtitle = "عندما يسجل مسؤول قسم جديد حسابه عبر البوابة السحابية سيظهر طلبه هنا لاعتماده وتحديد صلاحياته."
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        requests.forEach { req ->
            val st = req.parsedStatus()
            val tone = when (st) {
                RequestStatus.PENDING -> TagTone.PENDING
                RequestStatus.APPROVED -> TagTone.APPROVED
                RequestStatus.REJECTED -> TagTone.REJECTED
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderWarm),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = req.fullName,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextInk
                            )
                            Text(
                                text = req.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        StatusTag(text = st.labelAr, tone = tone)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        color = InputSurface,
                        border = BorderStroke(1.dp, BorderWarm),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "الفرع: ${req.branchName}  •  القسم: ${req.departmentName}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = TextInk
                            )
                            if (req.notes.isNotBlank()) {
                                Text(
                                    text = "ملاحظات: ${req.notes}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            if (req.permissions.isNotEmpty()) {
                                val labels = req.permissions.mapNotNull {
                                    ManagerPermission.fromKey(it)?.labelAr
                                }.joinToString(" • ")
                                Text(
                                    text = "الصلاحيات: $labels",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldDeep
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onApproveWithPermissions(req) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (st == RequestStatus.APPROVED) ObsidianDark else SuccessGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("approve_manager_${req.uid}")
                        ) {
                            Icon(
                                imageVector = if (st == RequestStatus.APPROVED) Icons.Filled.Security else Icons.Filled.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (st == RequestStatus.APPROVED) "تعديل الصلاحيات" else "اعتماد وتحديد الصلاحيات",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }

                        if (st != RequestStatus.REJECTED) {
                            OutlinedButton(
                                onClick = { onRejectRequest(req) },
                                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.4f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerText),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("reject_manager_${req.uid}")
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "رفض", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (st == RequestStatus.APPROVED) "إيقاف" else "رفض")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmployeesTabContent(
    employees: List<Employee>,
    canManageEmployees: Boolean,
    canViewSalaries: Boolean,
    onAddClick: () -> Unit,
    onEditClick: (Employee) -> Unit,
    onDeleteClick: (Employee) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedBranchFilter by remember { mutableStateOf("الكل") }

    val filtered = remember(employees, searchQuery, selectedBranchFilter) {
        employees.filter { emp ->
            val matchesBranch = selectedBranchFilter == "الكل" || emp.branchName == selectedBranchFilter
            val matchesSearch = searchQuery.isBlank() ||
                emp.fullName.contains(searchQuery, ignoreCase = true) ||
                emp.jobTitle.contains(searchQuery, ignoreCase = true) ||
                emp.departmentName.contains(searchQuery, ignoreCase = true)
            matchesBranch && matchesSearch
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "سجل الكادر والموظفين (${filtered.size})",
                style = MaterialTheme.typography.titleMedium,
                color = TextInk
            )
            if (canManageEmployees) {
                Button(
                    onClick = onAddClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ObsidianDark,
                        contentColor = GoldLight
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("add_employee_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("إضافة موظف", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("ابحث بالاسم أو المسمى الوظيفي أو القسم...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "بحث") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = GoldPrimary,
                unfocusedBorderColor = BorderWarm
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("الكل").plus(CompanyCatalog.BRANCHES).forEach { branch ->
                FilterChip(
                    selected = selectedBranchFilter == branch,
                    onClick = { selectedBranchFilter = branch },
                    label = { Text(branch, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ObsidianDark,
                        selectedLabelColor = GoldLight,
                        containerColor = Color.White
                    )
                )
            }
        }

        if (filtered.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Filled.Groups,
                title = "لا يوجد موظفون مطابقون",
                subtitle = if (canManageEmployees) {
                    "اضغط على زر (إضافة موظف) لتسجيل موظف جديد في السحابة."
                } else {
                    "لم يتم تسجيل موظفين في نطاق صلاحياتك بعد."
                }
            )
        } else {
            filtered.forEach { emp ->
                val st = emp.parsedStatus()
                val tone = when (st) {
                    EmployeeStatus.ACTIVE -> TagTone.APPROVED
                    EmployeeStatus.ON_LEAVE -> TagTone.PENDING
                    EmployeeStatus.INACTIVE -> TagTone.REJECTED
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderWarm),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    color = WarningTint,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Badge,
                                            contentDescription = null,
                                            tint = GoldDeep
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = emp.fullName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TextInk
                                    )
                                    Text(
                                        text = emp.jobTitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GoldDeep
                                    )
                                }
                            }
                            StatusTag(text = st.labelAr, tone = tone)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "${emp.branchName} • ${emp.departmentName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                if (emp.phone.isNotBlank()) {
                                    Text(
                                        text = "جوال: ${emp.phone}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                                if (canViewSalaries) {
                                    Text(
                                        text = "الراتب الشهري: ${emp.monthlySalary.toLong()} ر.س",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextInk
                                    )
                                }
                            }

                            if (canManageEmployees) {
                                Row {
                                    IconButton(onClick = { onEditClick(emp) }) {
                                        Icon(
                                            imageVector = Icons.Filled.Edit,
                                            contentDescription = "تعديل الموظف",
                                            tint = ObsidianDark
                                        )
                                    }
                                    IconButton(onClick = { onDeleteClick(emp) }) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "حذف الموظف",
                                            tint = DangerRed
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AttendanceLeavesTabContent(
    records: List<HrRecord>,
    canCreateRecord: Boolean,
    canApproveLeaves: Boolean,
    hasEmployees: Boolean,
    onAddRecordClick: () -> Unit,
    onUpdateRecordStatus: (String, RequestStatus) -> Unit
) {
    var statusFilter by remember { mutableStateOf<RequestStatus?>(null) }

    val filtered = remember(records, statusFilter) {
        if (statusFilter == null) records else records.filter { it.parsedStatus() == statusFilter }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "الحضور والإجازات (${filtered.size})",
                style = MaterialTheme.typography.titleMedium,
                color = TextInk
            )
            if (canCreateRecord) {
                Button(
                    onClick = onAddRecordClick,
                    enabled = hasEmployees,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ObsidianDark,
                        contentColor = GoldLight
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("add_hr_record_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تسجيل حركة", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = statusFilter == null,
                onClick = { statusFilter = null },
                label = { Text("الكل") }
            )
            RequestStatus.entries.forEach { st ->
                FilterChip(
                    selected = statusFilter == st,
                    onClick = { statusFilter = st },
                    label = { Text(st.labelAr) }
                )
            }
        }

        if (filtered.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Filled.EventNote,
                title = "لا توجد سجلات حضور أو إجازات",
                subtitle = if (!hasEmployees) {
                    "أضف موظفاً أولاً لتتمكن من تسجيل الحضور وطلبات الإجازة."
                } else {
                    "سجّل حركة حضور أو طلب إجازة أو عمل إضافي ليتم حفظه ومراجعته."
                }
            )
        } else {
            filtered.forEach { rec ->
                val st = rec.parsedStatus()
                val tone = when (st) {
                    RequestStatus.PENDING -> TagTone.PENDING
                    RequestStatus.APPROVED -> TagTone.APPROVED
                    RequestStatus.REJECTED -> TagTone.REJECTED
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderWarm),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${rec.employeeName} — ${rec.parsedType().labelAr}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextInk
                                )
                                Text(
                                    text = "${rec.branchName} • ${rec.departmentName} • ${rec.dateLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            StatusTag(text = st.labelAr, tone = tone)
                        }

                        if (rec.notes.isNotBlank()) {
                            Text(
                                text = rec.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextInk,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }

                        if (canApproveLeaves && st == RequestStatus.PENDING) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onUpdateRecordStatus(rec.id, RequestStatus.APPROVED) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).height(44.dp)
                                ) {
                                    Text("اعتماد", style = MaterialTheme.typography.labelMedium)
                                }
                                OutlinedButton(
                                    onClick = { onUpdateRecordStatus(rec.id, RequestStatus.REJECTED) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerText),
                                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).height(44.dp)
                                ) {
                                    Text("رفض", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BranchesDepartmentsTabContent(
    employees: List<Employee>,
    managerRequests: List<ManagerRequest>,
    canViewSalaries: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "هيكل الفروع والأقسام",
            style = MaterialTheme.typography.titleMedium,
            color = TextInk
        )

        if (canViewSalaries) {
            val totalPayroll = employees.sumOf { it.monthlySalary }
            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianDark),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "إجمالي مسير الرواتب الشهري",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD6D3D1)
                        )
                        Text(
                            text = "${totalPayroll.toLong()} ر.س",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = GoldLight
                        )
                    }
                    StatusTag(text = "${employees.size} موظف", tone = TagTone.NEUTRAL)
                }
            }
        }

        Text(
            text = "الفروع المرتبطة (${CompanyCatalog.BRANCHES.size})",
            style = MaterialTheme.typography.titleSmall,
            color = GoldDeep
        )

        CompanyCatalog.BRANCHES.forEach { branch ->
            val branchStaff = employees.count { it.branchName == branch }
            val branchPayroll = employees.filter { it.branchName == branch }.sumOf { it.monthlySalary }
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderWarm),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Business, contentDescription = null, tint = GoldDeep)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(branch, style = MaterialTheme.typography.titleSmall, color = TextInk)
                            if (canViewSalaries) {
                                Text(
                                    text = "رواتب الفرع: ${branchPayroll.toLong()} ر.س",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                    StatusTag(text = "$branchStaff موظف", tone = TagTone.NEUTRAL)
                }
            }
        }

        Text(
            text = "الأقسام والإدارات (${CompanyCatalog.DEPARTMENTS.size})",
            style = MaterialTheme.typography.titleSmall,
            color = GoldDeep,
            modifier = Modifier.padding(top = 6.dp)
        )

        CompanyCatalog.DEPARTMENTS.forEach { dept ->
            val deptStaff = employees.count { it.departmentName == dept }
            val activeManagers = managerRequests.filter {
                it.departmentName == dept && it.parsedStatus() == RequestStatus.APPROVED
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderWarm),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(dept, style = MaterialTheme.typography.titleSmall, color = TextInk)
                        StatusTag(text = "$deptStaff موظف", tone = TagTone.NEUTRAL)
                    }
                    if (activeManagers.isNotEmpty()) {
                        Text(
                            text = "المسؤولون: ${activeManagers.joinToString("، ") { it.fullName }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldDeep,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PermissionAssignmentDialog(
    request: ManagerRequest,
    onDismiss: () -> Unit,
    onConfirm: (permissions: List<String>, branch: String, dept: String) -> Unit
) {
    val selectedPerms = remember(request) {
        mutableStateListOf<String>().apply {
            if (request.permissions.isNotEmpty()) {
                addAll(request.permissions)
            } else {
                add(ManagerPermission.VIEW_EMPLOYEES.key)
                add(ManagerPermission.MANAGE_ATTENDANCE.key)
                add(ManagerPermission.USE_AI_ASSISTANT.key)
            }
        }
    }
    var branch by remember(request) { mutableStateOf(request.branchName) }
    var dept by remember(request) { mutableStateOf(request.departmentName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                text = "اعتماد وتحديد صلاحيات ${request.fullName}",
                style = MaterialTheme.typography.titleMedium,
                color = TextInk
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DropdownSelector(
                    label = "الفرع المعتمد",
                    selectedValue = branch,
                    options = CompanyCatalog.BRANCHES,
                    onSelected = { branch = it }
                )
                DropdownSelector(
                    label = "القسم المعتمد",
                    selectedValue = dept,
                    options = CompanyCatalog.DEPARTMENTS,
                    onSelected = { dept = it }
                )
                Text(
                    text = "الصلاحيات الممنوحة:",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextInk
                )
                ManagerPermission.entries.forEach { perm ->
                    val checked = selectedPerms.contains(perm.key)
                    Surface(
                        color = if (checked) WarningTint.copy(alpha = 0.5f) else InputSurface,
                        border = BorderStroke(1.dp, if (checked) GoldPrimary else BorderWarm),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (checked) selectedPerms.remove(perm.key) else selectedPerms.add(perm.key)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    if (it) selectedPerms.add(perm.key) else selectedPerms.remove(perm.key)
                                },
                                colors = CheckboxDefaults.colors(checkedColor = GoldDarkCompat)
                            )
                            Column {
                                Text(perm.labelAr, style = MaterialTheme.typography.labelMedium, color = TextInk)
                                Text(perm.descAr, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedPerms.toList(), branch, dept) },
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
            ) {
                Text("اعتماد وحفظ الصلاحيات")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

private val GoldDarkCompat = Color(0xFFB47B1E)

@Composable
fun RejectReasonDialog(
    request: ManagerRequest,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var reason by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text("رفض / إيقاف طلب ${request.fullName}", style = MaterialTheme.typography.titleMedium) },
        text = {
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it.take(300) },
                label = { Text("سبب الرفض أو الإيقاف") },
                placeholder = { Text("مثال: يرجى اختيار الفرع الصحيح") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(reason.ifBlank { "لم يتم الاعتماد من الإدارة" }) },
                colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
            ) {
                Text("تأكيد")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun EmployeeFormDialog(
    existingEmployee: Employee?,
    lockedDepartment: String?,
    lockedBranch: String?,
    onDismiss: () -> Unit,
    onSave: (
        fullName: String,
        jobTitle: String,
        branchName: String,
        departmentName: String,
        phone: String,
        monthlySalary: Double,
        status: EmployeeStatus
    ) -> Unit
) {
    var fullName by remember(existingEmployee) { mutableStateOf(existingEmployee?.fullName ?: "") }
    var jobTitle by remember(existingEmployee) { mutableStateOf(existingEmployee?.jobTitle ?: "") }
    var branch by remember(existingEmployee) {
        mutableStateOf(existingEmployee?.branchName ?: lockedBranch ?: CompanyCatalog.BRANCHES.first())
    }
    var dept by remember(existingEmployee) {
        mutableStateOf(existingEmployee?.departmentName ?: lockedDepartment ?: CompanyCatalog.DEPARTMENTS.first())
    }
    var phone by remember(existingEmployee) { mutableStateOf(existingEmployee?.phone ?: "") }
    var salaryStr by remember(existingEmployee) {
        mutableStateOf(existingEmployee?.monthlySalary?.toLong()?.toString() ?: "3500")
    }
    var status by remember(existingEmployee) {
        mutableStateOf(existingEmployee?.parsedStatus() ?: EmployeeStatus.ACTIVE)
    }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                text = if (existingEmployee == null) "إضافة موظف جديد" else "تعديل بيانات الموظف",
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (error != null) ErrorBanner(message = error!!)
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it; error = null },
                    label = { Text("الاسم الكامل") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("emp_name_input")
                )
                OutlinedTextField(
                    value = jobTitle,
                    onValueChange = { jobTitle = it; error = null },
                    label = { Text("المسمى الوظيفي") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("emp_job_input")
                )
                if (lockedBranch == null) {
                    DropdownSelector(
                        label = "الفرع",
                        selectedValue = branch,
                        options = CompanyCatalog.BRANCHES,
                        onSelected = { branch = it }
                    )
                }
                if (lockedDepartment == null) {
                    DropdownSelector(
                        label = "القسم",
                        selectedValue = dept,
                        options = CompanyCatalog.DEPARTMENTS,
                        onSelected = { dept = it }
                    )
                }
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.take(20) },
                    label = { Text("رقم الجوال (اختياري)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = salaryStr,
                    onValueChange = { salaryStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("الراتب الشهري (ر.س)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                DropdownSelector(
                    label = "الحالة الوظيفية",
                    selectedValue = status.labelAr,
                    options = EmployeeStatus.entries.map { it.labelAr },
                    onSelected = { selectedLabel ->
                        status = EmployeeStatus.entries.first { it.labelAr == selectedLabel }
                    }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val salary = salaryStr.toDoubleOrNull()
                    when {
                        fullName.trim().length < 2 -> error = "يرجى إدخال اسم الموظف."
                        jobTitle.trim().length < 2 -> error = "يرجى إدخال المسمى الوظيفي."
                        salary == null || salary < 0.0 -> error = "يرجى إدخال راتب صالح."
                        else -> onSave(fullName.trim(), jobTitle.trim(), branch, dept, phone.trim(), salary, status)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianDark, contentColor = GoldLight),
                modifier = Modifier.testTag("save_employee_button")
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun AddHrRecordDialog(
    employees: List<Employee>,
    onDismiss: () -> Unit,
    onSave: (Employee, HrRecordType, String, String) -> Unit
) {
    var selectedEmployee by remember(employees) { mutableStateOf(employees.first()) }
    var recordType by remember { mutableStateOf(HrRecordType.ATTENDANCE_PRESENT) }
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    var dateLabel by remember { mutableStateOf(today) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text("تسجيل حركة حضور / إجازة", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DropdownSelector(
                    label = "الموظف",
                    selectedValue = "${selectedEmployee.fullName} (${selectedEmployee.departmentName})",
                    options = employees.map { "${it.fullName} (${it.departmentName})" },
                    onSelected = { label ->
                        selectedEmployee = employees.first { "${it.fullName} (${it.departmentName})" == label }
                    }
                )
                DropdownSelector(
                    label = "نوع الحركة",
                    selectedValue = recordType.labelAr,
                    options = HrRecordType.entries.map { it.labelAr },
                    onSelected = { label ->
                        recordType = HrRecordType.entries.first { it.labelAr == label }
                    }
                )
                OutlinedTextField(
                    value = dateLabel,
                    onValueChange = { dateLabel = it.take(30) },
                    label = { Text("التاريخ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(300) },
                    label = { Text("ملاحظات (اختياري)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedEmployee, recordType, dateLabel, notes) },
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianDark, contentColor = GoldLight)
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
