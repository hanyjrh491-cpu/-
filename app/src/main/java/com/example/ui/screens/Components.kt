package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BorderWarm
import com.example.ui.theme.CardDark
import com.example.ui.theme.DangerDark
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerText
import com.example.ui.theme.DangerTint
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InputSurface
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessText
import com.example.ui.theme.SuccessTint
import com.example.ui.theme.TextInk
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TopBarDark
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningText
import com.example.ui.theme.WarningTint

@Composable
fun CloudTopBar(
    isOnlineAuthenticated: Boolean,
    userEmail: String?,
    onCloudInfoClick: () -> Unit,
    onSignOutClick: (() -> Unit)? = null
) {
    Surface(
        color = TopBarDark,
        contentColor = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isOnlineAuthenticated) Color(0xFF22C55E) else WarningAmber)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isOnlineAuthenticated) {
                                stringResource(R.string.cloud_status_connected)
                            } else {
                                stringResource(R.string.cloud_status_disconnected)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!userEmail.isNullOrBlank()) {
                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onCloudInfoClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = ObsidianDark
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("cloud_settings_button")
                    ) {
                        Icon(
                            imageVector = if (isOnlineAuthenticated) Icons.Filled.CloudDone else Icons.Filled.CloudQueue,
                            contentDescription = "حالة السحابة",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "السحابة",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    if (onSignOutClick != null) {
                        OutlinedButton(
                            onClick = onSignOutClick,
                            border = BorderStroke(1.dp, DarkBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color(0xFF26211B),
                                contentColor = GoldLight
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(36.dp)
                                .testTag("logout_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "تسجيل الخروج",
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.sign_out_button),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(DarkBorder)
            )
        }
    }
}

@Composable
fun HeroBannerHeader(
    branchesCount: Int,
    departmentsCount: Int,
    employeesCount: Int,
    compact: Boolean = false
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianDark)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_yemeni),
            contentDescription = "خلفية المذاق اليمني",
            contentScale = ContentScale.Crop,
            alpha = 0.28f,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xCC1A1612),
                            Color(0xEB0E0C0A)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = if (compact) 16.dp else 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.brand_title),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        ),
                        color = GoldDeep
                    )
                    Text(
                        text = stringResource(R.string.brand_subtitle_en),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF57534E)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.company_legal_name),
                style = MaterialTheme.typography.titleSmall,
                color = GoldLight,
                textAlign = TextAlign.Center
            )

            Text(
                text = stringResource(R.string.hero_system_title),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 2.dp, bottom = if (compact) 10.dp else 6.dp)
            )

            if (!compact) {
                Text(
                    text = stringResource(R.string.hero_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFD6D3D1),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .widthIn(max = 540.dp)
                        .padding(bottom = 14.dp)
                )
            }

            Row(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(
                        width = 1.dp,
                        color = GoldPrimary.copy(alpha = 0.28f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                HeroStatItem(value = "$branchesCount فروع", label = "الفروع المرتبطة", modifier = Modifier.weight(1f))
                HeroStatItem(value = "$departmentsCount أقسام", label = "الأقسام والإدارات", modifier = Modifier.weight(1f))
                HeroStatItem(value = "$employeesCount موظف", label = "الكادر المسجل", modifier = Modifier.weight(1f))
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(3.dp)
                .background(GoldPrimary)
        )
    }
}

@Composable
private fun HeroStatItem(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = GoldLight,
            textAlign = TextAlign.Center
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFA8A29E),
            textAlign = TextAlign.Center
        )
    }
}

enum class TagTone { PENDING, APPROVED, REJECTED, NEUTRAL }

@Composable
fun StatusTag(text: String, tone: TagTone, modifier: Modifier = Modifier) {
    val (bg, fg) = when (tone) {
        TagTone.PENDING -> WarningTint to WarningText
        TagTone.APPROVED -> SuccessTint to SuccessText
        TagTone.REJECTED -> DangerTint to DangerText
        TagTone.NEUTRAL -> Color(0xFFF5F5F4) to TextInk
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownSelector(
    label: String,
    selectedValue: String,
    options: List<String>,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "dropdown_selector"
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selectedValue,
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = InputSurface,
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = BorderWarm
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
                    .testTag(testTag)
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, style = MaterialTheme.typography.bodyLarge) },
                        onClick = {
                            onSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderWarm),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = WarningTint,
                shape = CircleShape,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = GoldDeep,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextInk,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ErrorBanner(message: String, modifier: Modifier = Modifier) {
    Surface(
        color = DangerTint,
        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.ErrorOutline,
                contentDescription = "خطأ",
                tint = DangerText,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = DangerText
            )
        }
    }
}

@Composable
fun FloatingAiButton(
    isListening: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "ai_pulse")
    val pulseScale by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.07f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isListening) SuccessGreen else DangerRed,
        label = "fab_color"
    )

    Button(
        onClick = onClick,
        shape = RoundedCornerShape(99.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = bgColor,
            contentColor = Color.White
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        modifier = modifier
            .navigationBarsPadding()
            .scale(pulseScale)
            .shadow(10.dp, RoundedCornerShape(99.dp))
            .testTag("floating_ai_button")
    ) {
        Icon(
            imageVector = if (isListening) Icons.Filled.GraphicEq else Icons.Filled.Mic,
            contentDescription = stringResource(R.string.ai_fab_label),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = if (isListening) stringResource(R.string.ai_fab_listening) else stringResource(R.string.ai_fab_label),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun CloudStatusModal(
    isOnlineAuthenticated: Boolean,
    userEmail: String?,
    roleLabel: String,
    databaseId: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CloudDone,
                    contentDescription = "السحابة",
                    tint = if (isOnlineAuthenticated) SuccessGreen else WarningAmber
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "حالة الاتصال السحابي (Firebase)",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextInk
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isOnlineAuthenticated) {
                        "التطبيق متصل بقاعدة بيانات Cloud Firestore في الوقت الفعلي وتُحفظ جميع التعديلات تلقائياً."
                    } else {
                        "يرجى تسجيل الدخول بحساب Google لتفعيل المزامنة السحابية الفورية."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
                Surface(
                    color = InputSurface,
                    border = BorderStroke(1.dp, BorderWarm),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "الحساب: ${userEmail ?: "غير مسجل"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextInk
                        )
                        Text(
                            text = "الصلاحية: $roleLabel",
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldDeep
                        )
                        Text(
                            text = "معرّف القاعدة: $databaseId",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("حسناً", style = MaterialTheme.typography.labelLarge, color = GoldDeep)
            }
        }
    )
}
