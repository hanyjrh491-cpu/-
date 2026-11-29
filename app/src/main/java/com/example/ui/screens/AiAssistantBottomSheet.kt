package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ui.theme.BorderWarm
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerText
import com.example.ui.theme.DangerTint
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InputSurface
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.ParchmentBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextInk
import com.example.ui.theme.TextMuted
import com.example.ui.theme.WarningTint
import com.example.ui.viewmodel.AiUiState
import com.example.ui.viewmodel.ChatMessage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantBottomSheet(
    aiState: AiUiState,
    messages: List<ChatMessage>,
    isListening: Boolean,
    onListeningChange: (Boolean) -> Unit,
    onAskQuery: (String) -> Unit,
    onClearChat: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val listState = rememberLazyListState()
    var promptText by remember { mutableStateOf("") }
    var voiceStatusHint by remember { mutableStateOf<String?>(null) }

    val speechRecognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                voiceStatusHint = "تحدث الآن باللغة العربية..."
                onListeningChange(true)
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                onListeningChange(false)
            }

            override fun onError(error: Int) {
                onListeningChange(false)
                voiceStatusHint = "تعذر التقاط الصوت في هذا الجهاز، يمكنك كتابة سؤالك أدناه."
            }

            override fun onResults(results: Bundle?) {
                onListeningChange(false)
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val spoken = matches?.firstOrNull()?.trim().orEmpty()
                if (spoken.isNotEmpty()) {
                    promptText = ""
                    voiceStatusHint = null
                    onAskQuery(spoken)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull().orEmpty()
                if (partial.isNotEmpty()) promptText = partial
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose {
            onListeningChange(false)
            speechRecognizer?.destroy()
        }
    }

    fun startVoiceCapture() {
        if (speechRecognizer == null) {
            voiceStatusHint = "خدمة التعرف الصوتي غير متوفرة على هذا المحاكي، اكتب سؤالك أدناه."
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        try {
            speechRecognizer.startListening(intent)
        } catch (_: Exception) {
            onListeningChange(false)
            voiceStatusHint = "تعذر تشغيل الميكروفون، يرجى كتابة السؤال مباشرة."
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceCapture()
        } else {
            voiceStatusHint = "تم رفض إذن الميكروفون. يمكنك استخدام الإدخال النصي دائماً."
        }
    }

    val quickPrompts = listOf(
        "حلّل أداء الفروع الحالية ونسبة الالتزام",
        "ما هي سياسة الإجازات السنوية والمرضية؟",
        "ما ضوابط التأخير والغياب والعمل الإضافي؟",
        "لخّص وضع الكادر والطلبات المعلقة الآن"
    )

    val isGenerating = aiState is AiUiState.Loading || aiState is AiUiState.Streaming

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = ObsidianDark,
                        shape = CircleShape,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "المساعد الذكي",
                                tint = GoldLight,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "مستشار الموارد البشرية وأداء الفروع",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextInk
                        )
                        Text(
                            text = "محادثة تفاعلية مدعومة بـ Gemini وبيانات الفروع الحية",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (messages.isNotEmpty()) {
                        IconButton(
                            onClick = onClearChat,
                            modifier = Modifier.testTag("clear_ai_chat_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteSweep,
                                contentDescription = "محادثة جديدة",
                                tint = GoldDeep
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = TextMuted)
                    }
                }
            }

            HorizontalDivider(color = BorderWarm)

            // Quick Topic Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickPrompts.forEach { chipPrompt ->
                    SuggestionChip(
                        onClick = {
                            if (!isGenerating) {
                                onAskQuery(chipPrompt)
                            }
                        },
                        label = { Text(chipPrompt, style = MaterialTheme.typography.labelMedium) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = InputSurface,
                            labelColor = TextInk
                        ),
                        border = BorderStroke(1.dp, BorderWarm)
                    )
                }
            }

            // Conversational Chat Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(ParchmentBg.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            ) {
                if (messages.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "مرحباً بك في المحادثة الذكية للإدارة",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextInk
                        )
                        Text(
                            text = "يمكنك طرح أسئلة متتابعة حول لوائح الموارد البشرية أو تحليل أداء الفروع والكادر بناءً على البيانات الحية.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                        ChatCapabilityCard(
                            icon = Icons.Filled.Policy,
                            title = "سياسات ولوائح الموارد البشرية",
                            subtitle = "اسأل عن الإجازات، ضوابط التأخير، المناوبات، العمل الإضافي، وصلاحيات مسؤولي الأقسام."
                        )
                        ChatCapabilityCard(
                            icon = Icons.Filled.Analytics,
                            title = "تحليل أداء الفروع والكادر",
                            subtitle = "احصل على قراءة فورية لأعداد الموظفين، نسب الحضور والغياب، والطلبات المعلقة في كل فرع."
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_chat_messages_list")
                    ) {
                        items(items = messages, key = { it.id }) { msg ->
                            ChatBubble(message = msg)
                        }
                    }
                }
            }

            if (voiceStatusHint != null) {
                Text(
                    text = voiceStatusHint!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldDeep,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Input Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = {
                        if (isListening) {
                            speechRecognizer?.stopListening()
                            onListeningChange(false)
                        } else {
                            val hasAudioPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasAudioPerm) {
                                startVoiceCapture()
                            } else {
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("voice_mic_button")
                ) {
                    Surface(
                        color = if (isListening) SuccessGreen else DangerRed,
                        shape = CircleShape,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isListening) Icons.Filled.GraphicEq else Icons.Filled.Mic,
                                contentDescription = "التحدث بالصوت",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = promptText,
                    onValueChange = { promptText = it },
                    placeholder = { Text("اسأل عن سياسات الموارد البشرية أو أداء الفروع...") },
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = InputSurface,
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = BorderWarm
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_prompt_input")
                )

                Button(
                    onClick = {
                        val textToSend = promptText.trim()
                        if (textToSend.isNotEmpty() && !isGenerating) {
                            promptText = ""
                            onAskQuery(textToSend)
                        }
                    },
                    enabled = promptText.isNotBlank() && !isGenerating,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ObsidianDark,
                        contentColor = GoldLight
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("ai_send_button")
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            color = GoldLight,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "إرسال",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatCapabilityCard(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Surface(
        color = Color.White,
        border = BorderStroke(1.dp, BorderWarm),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                color = WarningTint,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = GoldDeep,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextInk
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromUser) Arrangement.Start else Arrangement.End
    ) {
        val containerColor = when {
            message.failed -> DangerTint
            message.fromUser -> ObsidianDark
            else -> Color.White
        }
        val borderStroke = when {
            message.failed -> BorderStroke(1.dp, DangerRed.copy(alpha = 0.4f))
            message.fromUser -> null
            else -> BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))
        }
        val textColor = when {
            message.failed -> DangerText
            message.fromUser -> Color.White
            else -> TextInk
        }

        Surface(
            color = containerColor,
            border = borderStroke,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (message.fromUser) 4.dp else 16.dp,
                bottomEnd = if (message.fromUser) 16.dp else 4.dp
            ),
            shadowElevation = if (message.fromUser) 2.dp else 1.dp,
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                if (!message.fromUser) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (message.failed) Icons.Filled.ErrorOutline else Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = if (message.failed) DangerText else GoldDeep,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (message.failed) "تنبيه" else "مستشار Gemini الذكي",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (message.failed) DangerText else GoldDeep
                        )
                    }
                }

                if (message.text.isBlank() && message.streaming) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            color = GoldPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "جارٍ صياغة الإجابة...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                } else {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = textColor
                    )
                }
            }
        }
    }
}
