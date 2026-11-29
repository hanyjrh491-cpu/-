package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CompanyCatalog
import com.example.data.model.ManagerRequest
import com.example.data.model.RequestStatus
import com.example.ui.theme.BorderWarm
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerText
import com.example.ui.theme.DangerTint
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InputSurface
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.ParchmentBg
import com.example.ui.theme.TextInk
import com.example.ui.theme.TextMuted
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningTint

@Composable
fun ManagerOnboardingScreen(
    userEmail: String,
    defaultDisplayName: String,
    existingRequest: ManagerRequest?,
    isSubmitting: Boolean,
    feedbackMessage: String?,
    onSubmitRequest: (fullName: String, branch: String, dept: String, notes: String, existingStatus: RequestStatus?) -> Unit,
    onSignOutClick: () -> Unit
) {
    val context = LocalContext.current
    var showCloudDialog by remember { mutableStateOf(false) }

    val status = existingRequest?.parsedStatus()
    var isEditing by remember(existingRequest?.status) {
        mutableStateOf(existingRequest == null || status == RequestStatus.REJECTED)
    }

    var fullName by remember(existingRequest) {
        mutableStateOf(existingRequest?.fullName?.ifBlank { defaultDisplayName } ?: defaultDisplayName)
    }
    var branchName by remember(existingRequest) {
        mutableStateOf(existingRequest?.branchName?.ifBlank { CompanyCatalog.BRANCHES.first() } ?: CompanyCatalog.BRANCHES.first())
    }
    var departmentName by remember(existingRequest) {
        mutableStateOf(existingRequest?.departmentName?.ifBlank { CompanyCatalog.DEPARTMENTS.first() } ?: CompanyCatalog.DEPARTMENTS.first())
    }
    var notes by remember(existingRequest) {
        mutableStateOf(existingRequest?.notes ?: "")
    }
    var localError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ParchmentBg)
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        CloudTopBar(
            isOnlineAuthenticated = true,
            userEmail = userEmail,
            onCloudInfoClick = { showCloudDialog = true },
            onSignOutClick = onSignOutClick
        )

        HeroBannerHeader(
            branchesCount = CompanyCatalog.BRANCHES.size,
            departmentsCount = CompanyCatalog.DEPARTMENTS.size,
            employeesCount = 0,
            compact = true
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderWarm),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    if (existingRequest != null && status == RequestStatus.PENDING && !isEditing) {
                        PendingStatusSection(
                            request = existingRequest,
                            onEditClick = { isEditing = true }
                        )
                    } else {
                        if (existingRequest != null && status == RequestStatus.REJECTED) {
                            Surface(
                                color = DangerTint,
                                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ReportProblem,
                                        contentDescription = "طلب مرفوض",
                                        tint = DangerText,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "تم رفض الطلب السابق من إدارة الموارد البشرية",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = DangerText
                                        )
                                        if (existingRequest.rejectionReason.isNotBlank()) {
                                            Text(
                                                text = "السبب: ${existingRequest.rejectionReason}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = DangerText
                                            )
                                        }
                                        Text(
                                            text = "يمكنك تعديل البيانات وإعادة إرسال الطلب للمراجعة.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted
                                        )
                                    }
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = WarningTint,
                                shape = CircleShape,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.PersonAdd,
                                        contentDescription = "تسجيل مسؤول قسم",
                                        tint = GoldDeep,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (existingRequest == null) "تسجيل مسؤول قسم جديد" else "تحديث طلب اعتماد القسم",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextInk
                                )
                                Text(
                                    text = "يرتفع الطلب لحظياً إلى إدارة الموارد البشرية للاعتماد",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        if (localError != null) {
                            ErrorBanner(
                                message = localError!!,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                        } else if (feedbackMessage != null) {
                            Surface(
                                color = WarningTint,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                            ) {
                                Text(
                                    text = feedbackMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GoldDeep,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Text(
                            text = "الاسم الكامل للمسؤول",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextInk,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it; localError = null },
                            placeholder = { Text("مثال: أ. خالد الريمي") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = InputSurface,
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = BorderWarm
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_full_name_input")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        DropdownSelector(
                            label = "الفرع",
                            selectedValue = branchName,
                            options = CompanyCatalog.BRANCHES,
                            onSelected = { branchName = it },
                            testTag = "reg_branch_dropdown"
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        DropdownSelector(
                            label = "القسم / الإدارة",
                            selectedValue = departmentName,
                            options = CompanyCatalog.DEPARTMENTS,
                            onSelected = { departmentName = it },
                            testTag = "reg_department_dropdown"
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "ملاحظات إضافية (اختياري)",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextInk,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it.take(300) },
                            placeholder = { Text("مثال: مشرف الفترة المسائية لقسم الإنتاج") },
                            minLines = 2,
                            maxLines = 4,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = InputSurface,
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = BorderWarm
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_notes_input")
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = {
                                val trimmed = fullName.trim()
                                if (trimmed.length < 2) {
                                    localError = "يرجى كتابة الاسم الكامل (حرفان على الأقل)."
                                } else {
                                    localError = null
                                    onSubmitRequest(
                                        trimmed,
                                        branchName,
                                        departmentName,
                                        notes.trim(),
                                        status
                                    )
                                    isEditing = false
                                }
                            },
                            enabled = !isSubmitting,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .background(
                                    brush = Brush.linearGradient(listOf(GoldPrimary, GoldDark)),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .testTag("submit_manager_request_button")
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("جارٍ الإرسال...", style = MaterialTheme.typography.labelLarge)
                            } else {
                                Text(
                                    text = if (existingRequest == null) "إرسال طلب الاعتماد إلى الموارد البشرية" else "حفظ وإعادة إرسال الطلب",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        if (existingRequest != null && status == RequestStatus.PENDING) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { isEditing = false },
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("إلغاء التعديل")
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
            userEmail = userEmail,
            roleLabel = if (existingRequest == null) "تسجيل مسؤول قسم جديد" else "طلب قيد المراجعة",
            databaseId = context.getString(R.string.firestore_database_id),
            onDismiss = { showCloudDialog = false }
        )
    }
}

@Composable
private fun PendingStatusSection(
    request: ManagerRequest,
    onEditClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            color = WarningTint,
            shape = CircleShape,
            modifier = Modifier.size(64.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.HourglassTop,
                    contentDescription = "قيد المراجعة",
                    tint = WarningAmber,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        StatusTag(text = "طلبك قيد المراجعة السحابية", tone = TagTone.PENDING)

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "مرحباً ${request.fullName}",
            style = MaterialTheme.typography.titleLarge,
            color = TextInk,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "تم رفع طلبك بنجاح إلى إدارة الموارد البشرية. ستفتح لوحة التحكم الخاصة بقسمك تلقائياً فور اعتماد الطلب وتحديد صلاحياتك.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            color = InputSurface,
            border = BorderStroke(1.dp, BorderWarm),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                InfoPairRow(label = "البريد الإلكتروني:", value = request.email)
                InfoPairRow(label = "الفرع المطلوب:", value = request.branchName)
                InfoPairRow(label = "القسم المطلوب:", value = request.departmentName)
                if (request.notes.isNotBlank()) {
                    InfoPairRow(label = "الملاحظات:", value = request.notes)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onEditClick,
            border = BorderStroke(1.dp, BorderWarm),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = ObsidianDark),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("edit_pending_request_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = "تعديل الطلب",
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("تعديل بيانات الطلب", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun InfoPairRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = TextMuted)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = TextInk
        )
    }
}
