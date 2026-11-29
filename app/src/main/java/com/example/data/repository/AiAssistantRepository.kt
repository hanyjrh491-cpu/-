package com.example.data.repository

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "AiAssistantRepo"

data class ChatHistoryTurn(
    val text: String,
    val isUser: Boolean
)

class AiAssistantRepository {

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    """
                    أنت المستشار الذكي للموارد البشرية وأداء الفروع في شركة مطاعم المذاق اليمني المحدودة.
                    تحدث باللغة العربية الواضحة والمهنية وبأسلوب منظم ومختصر مع نقاط واضحة عند الحاجة.

                    مجالات خبرتك:
                    1. سياسات وإجراءات الموارد البشرية: ساعات العمل والمناوبات في قطاع المطاعم والضيافة، ضوابط الحضور والانصراف والتأخير، الإجازات السنوية والمرضية والطارئة، سياسات العمل الإضافي والسلف، وضوابط اعتماد مسؤولي الأقسام وصلاحياتهم. عند عدم وجود نص داخلي محدد لسياسة خاصة بالشركة، قدّم الإطار المهني المتعارف عليه في أنظمة العمل والمطاعم وأوضح أنه يخضع لاعتماد إدارة الموارد البشرية.
                    2. تحليل أداء الفروع والأقسام: استند بدقة إلى البيانات الحية المرفقة في السياق (أعداد الموظفين، الحضور، الغياب، التأخير، الإجازات، والرواتب إن كانت متاحة لصلاحية المستخدم). لا تخترع أي أرقام غير موجودة في البيانات المرفقة.
                    3. الحفاظ على استمرارية المحادثة: تذكّر سياق الأسئلة السابقة في الجلسة وأجب على أسئلة المتابعة مباشرة.
                    """.trimIndent()
                )
            }
        )
    }

    fun streamChatResponse(
        history: List<ChatHistoryTurn>,
        userQuery: String,
        liveHrSummary: String
    ): Flow<AiStreamEvent> = flow {
        emit(AiStreamEvent.Started)

        val sdkHistory: List<Content> = history.map { turn ->
            content(role = if (turn.isUser) "user" else "model") {
                text(turn.text)
            }
        }

        val promptWithContext = """
            [ملخص البيانات الحية للنظام الآن]
            $liveHrSummary

            [رسالة المدير]
            $userQuery
        """.trimIndent()

        val accumulated = StringBuilder()
        try {
            val chat = model.startChat(history = sdkHistory)
            withTimeout(60_000L) {
                chat.sendMessageStream(promptWithContext).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(AiStreamEvent.Streaming(accumulated.toString()))
                    }
                }
            }
            if (accumulated.isNotBlank()) {
                emit(AiStreamEvent.Completed(accumulated.toString()))
            } else {
                emit(AiStreamEvent.Error("لم يُرجع المساعد الذكي أي استجابة. يرجى المحاولة مرة أخرى."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI chat generation timed out", e)
            emit(AiStreamEvent.Error("انتهت مهلة الاتصال بالمساعد الذكي (60 ثانية). يرجى المحاولة مجدداً."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI chat generation failed", e)
            emit(AiStreamEvent.Error(e.localizedMessage ?: "تعذر الاتصال بخدمة الذكاء الاصطناعي."))
        }
    }
}

sealed interface AiStreamEvent {
    data object Started : AiStreamEvent
    data class Streaming(val text: String) : AiStreamEvent
    data class Completed(val text: String) : AiStreamEvent
    data class Error(val message: String) : AiStreamEvent
}
