package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiAiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class GeminiAiRepository {

    private fun buildSystemPrompt(
        category: CategoryKey,
        language: AppLanguage,
        schemes: List<SchemeItem>,
        experts: List<ExpertItem>
    ): String {
        val schemeContext = schemes.joinToString("\n") { s ->
            "- ${s.title} | Dept: ${s.department} | Status: ${s.status} | Eligibility: ${s.eligibility} | Benefits: ${s.benefits} | Docs: ${s.documents} | Official URL: ${s.officialUrl}"
        }
        val expertContext = experts.joinToString("\n") { e ->
            "- ${e.name} (${e.department}): ${e.phone} — ${e.expertise}"
        }
        val langInstruction = when (language) {
            AppLanguage.KANNADA -> "Respond ONLY in clear, simple Kannada (ಕನ್ನಡ)."
            AppLanguage.HINDI -> "Respond ONLY in clear, simple Hindi (हिन्दी)."
            AppLanguage.ENGLISH -> "Respond ONLY in clear, simple English."
        }
        return """
            You are the official ${category.zoneTitle} AI assistant inside JANASEVA ONE.
            $langInstruction
            Rules you must strictly obey:
            1. Only discuss verified schemes and topics within the ${category.displayName} category.
            2. Do NOT mix in schemes or experts from other categories.
            3. NEVER fabricate scheme names, monetary amounts, deadlines, eligibility rules, or phone numbers. If a detail is not verified below, tell the citizen to check the official portal URL listed.
            4. Keep explanations simple, structured, and easy for citizens to act on. Always mention the official portal domain when relevant.
            5. Never offer payment processing, paid bookings, or subscriptions.

            Verified ${category.displayName} Schemes:
            $schemeContext

            Verified ${category.displayName} Helplines:
            $expertContext
        """.trimIndent()
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemPrompt: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content { text(systemPrompt) }
    )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamCategoryReply(
        category: CategoryKey,
        language: AppLanguage,
        history: List<ChatMessage>,
        userQuestion: String,
        schemes: List<SchemeItem>,
        experts: List<ExpertItem>,
        onChunk: (String) -> Unit
    ): Result<String> {
        val systemPrompt = buildSystemPrompt(category, language, schemes, experts)
        val primary = createModel("gemini-4-hydrogen", ThinkingLevel.LOW, systemPrompt)
        val fallback = createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, systemPrompt)

        val chatHistory: List<Content> = history
            .filter { it.category == category.key && it.text.isNotBlank() }
            .takeLast(8)
            .map { msg -> content(if (msg.role == "model") "model" else "user") { text(msg.text) } }

        return try {
            val fullReply = runWithFallback(primary, fallback) { model ->
                val chat = model.startChat(history = chatHistory)
                val buffer = StringBuilder()
                chat.sendMessageStream(userQuestion).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        onChunk(buffer.toString())
                    }
                }
                buffer.toString()
            }
            if (fullReply.isBlank()) {
                Result.failure(IllegalStateException("Gemini returned an empty response. Please try again."))
            } else {
                Result.success(fullReply.trim())
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI chat timed out", e)
            Result.failure(IllegalStateException("Request timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI chat failed", e)
            Result.failure(e)
        }
    }

    suspend fun draftAdminInquiryReply(
        inquiry: CitizenInquiry,
        schemes: List<SchemeItem>
    ): Result<String> {
        val category = CategoryKey.fromKey(inquiry.category) ?: CategoryKey.FARMER
        val schemeContext = schemes.filter { it.category == category.key }.joinToString("\n") {
            "- ${it.title}: ${it.eligibility} | Portal: ${it.officialUrl}"
        }
        val sysPrompt = """
            Draft a polite, concise, factual government citizen-helpdesk reply for an admin to review before sending.
            Category: ${category.displayName}.
            Never invent deadlines, money amounts, or officer contacts.
            Verified references:
            $schemeContext
        """.trimIndent()
        val primary = createModel("gemini-4-hydrogen", ThinkingLevel.LOW, sysPrompt)
        val fallback = createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, sysPrompt)

        return try {
            val text = runWithFallback(primary, fallback) { model ->
                val buf = StringBuilder()
                model.generateContentStream("Citizen Question: ${inquiry.question}").collect { chunk ->
                    val d = chunk.text
                    if (!d.isNullOrEmpty()) buf.append(d)
                }
                buf.toString()
            }
            if (text.isBlank()) Result.failure(IllegalStateException("Empty AI draft."))
            else Result.success(text.trim())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Draft reply failed", e)
            Result.failure(e)
        }
    }

    suspend fun generateSchemeReviewSummary(
        category: CategoryKey,
        schemes: List<SchemeItem>
    ): Result<String> {
        val sysPrompt = "You are a government welfare portal monitoring assistant. Propose ONE short, practical verification check item for the admin to review on official portals (do NOT invent fake new amounts, deadlines, or laws)."
        val primary = createModel("gemini-4-hydrogen", ThinkingLevel.LOW, sysPrompt)
        val fallback = createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, sysPrompt)
        val names = schemes.joinToString(", ") { "${it.title} (${it.sourceDomain})" }
        return try {
            val text = runWithFallback(primary, fallback) { model ->
                val buf = StringBuilder()
                model.generateContentStream("Category: ${category.displayName}. Active schemes: $names. Write a 2-sentence verification proposal for admin review.").collect { chunk ->
                    val d = chunk.text
                    if (!d.isNullOrEmpty()) buf.append(d)
                }
                buf.toString()
            }
            if (text.isBlank()) Result.failure(IllegalStateException("Empty AI monitoring summary."))
            else Result.success(text.trim())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Scheme monitoring failed", e)
            Result.failure(e)
        }
    }
}
