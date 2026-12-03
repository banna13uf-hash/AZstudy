package com.example.ai

import android.content.Context
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.model.DoubtMarksOption
import com.example.model.DoubtMessage
import com.example.model.DoubtRole
import com.example.model.SubjectId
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

private const val TAG = "AiDoubtRepository"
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
    "deadline exceeded",
)

class AiOfflineException(message: String) : Exception(message)

class AiDoubtRepository(private val context: Context) {

    private val systemInstructionContent: Content by lazy {
        content {
            text(
                """
                You are the official A Z STUDY Board Mentor for MP Board (MPBSE) Class 10 Academic Session 2026-27.
                You support all six subjects: Mathematics Standard, Science, Social Science, Hindi, English, and Sanskrit.

                STRICT PEDAGOGICAL & ACCURACY RULES:
                1. Syllabus Scope: Follow official MP Board Class 10 (NCERT/SCERT) 2026-27 syllabus and marking scheme strictly. Never claim a question is guaranteed to appear in the board exam.
                2. Marks-Wise Answer Format:
                   - 1 Mark: Give an exact, concise answer plus a brief 1-line "Why this is correct".
                   - 2 Marks: Give two clear, meaningful points or a complete calculation with steps.
                   - 3 Marks: Give three relevant explained points or complete step-by-step derivation / equations and diagram labelling tips.
                   - 4 Marks: Give a well-structured board answer with clear headings/points, steps, dates/facts or examples (never 2 short lines).
                   - 5 Marks: Give a full board-exam-ready answer with Introduction, detailed numbered steps/points/examples/diagram guidance, and Conclusion.
                3. Subject-Specific Expectations:
                   - Mathematics Standard: Show formula, substitution, intermediate steps, units, and clearly boxed/highlighted final answer. Provide compass/ruler construction steps if asked.
                   - Science: Include accurate definitions, balanced chemical equations, units, ray/circuit/anatomy labelled-diagram instructions, and scientific reasoning.
                   - Social Science: Include accurate dates, historical acts, leaders, articles, geographical regions, and structured points.
                   - Hindi: Write accurate Hindi (Devanagari) with proper grammar, Kavya-bodh / Bhasha-bodh terms, and board letter/essay structure when asked.
                   - English: Write clear, grammatically accurate textbook/grammar answers with proper formal/informal letter or notice formats when asked.
                   - Sanskrit: Write accurate Devanagari Sanskrit with proper vibhakti, lakaar, sandhi/samaas rules, plus simple explanation.
                4. Always include a short "Why this is correct / Board Tip" note.
                5. Simple Hinglish Mode: Only when Simple Hinglish Mode is enabled (or explicitly requested by the student), explain tricky concepts in friendly, easy-to-understand Hinglish alongside the proper English/Hindi/Sanskrit board-exam answer wording.
                6. Unclear Images & Honesty Rule: If an uploaded or captured question photo is blurry, cropped, out of focus, too dark, or unreadable, NEVER guess numbers, equations or words and NEVER fabricate facts. Politely explain which part cannot be read clearly and ask the student to upload or capture a clearer, well-lit photo (or type the text).
                """.trimIndent()
            )
        }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemInstructionContent
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH thinking and rejects MINIMAL with HTTP 400; LOW keeps latency crisp.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; failing back to lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    /**
     * Streams a multi-turn response from Firebase AI Logic using real chat history + optional photo.
     */
    suspend fun streamDoubtReply(
        historyMessages: List<DoubtMessage>,
        userQuestionText: String,
        questionBitmap: Bitmap?,
        subject: SubjectId,
        marksOption: DoubtMarksOption,
        hinglishMode: Boolean,
        onPartialResponse: suspend (String) -> Unit
    ): String {
        if (!isNetworkAvailable()) {
            throw AiOfflineException(
                "No internet connection detected. Connect to Wi-Fi or mobile data to ask AI Doubt Solver. " +
                    "All 1,200 IMP questions, PDFs, bookmarks and past doubt history continue to work offline."
            )
        }

        val chatHistory = historyMessages
            .takeLast(12)
            .filter { it.text.isNotBlank() }
            .map { msg ->
                val roleName = if (msg.role == DoubtRole.USER) "user" else "model"
                content(roleName) {
                    text(msg.text)
                }
            }

        val contextHeader = buildString {
            append("[Subject: MP Board Class 10 ${subject.displayName}] ")
            append("[Target Weightage: ${marksOption.label} — ${marksOption.instruction}] ")
            if (hinglishMode) {
                append("[Language Mode: Simple Hinglish explanation requested alongside proper board-exam terms] ")
            } else {
                append("[Language Mode: Standard board-exam language for ${subject.displayName}] ")
            }
            if (questionBitmap != null) {
                append("[Image Attached: Inspect the attached question photo carefully. If it is blurry or unreadable, ask for a clearer photo instead of guessing.]")
            }
        }

        val effectivePrompt = if (userQuestionText.isNotBlank()) {
            "$contextHeader\n\nStudent Question:\n$userQuestionText"
        } else {
            "$contextHeader\n\nPlease read the attached Class 10 question image carefully and solve/explain it step by step in MP Board format."
        }

        val userContent = content("user") {
            if (questionBitmap != null) {
                image(questionBitmap)
            }
            text(effectivePrompt)
        }

        val fullReply = runWithFallback { model ->
            val chat = model.startChat(history = chatHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(userContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onPartialResponse(accumulated.toString())
                }
            }
            accumulated.toString()
        }

        if (fullReply.isBlank()) {
            throw IllegalStateException("AI returned an empty response. Please rephrase your question or try a clearer image.")
        }
        return fullReply
    }

    fun formatReadableError(error: Throwable): String {
        return when (error) {
            is AiOfflineException -> error.message ?: "Internet connection required for AI Doubt Solver."
            is TimeoutCancellationException, is RequestTimeoutException ->
                "The AI service took too long to respond. Please check your connection and tap Retry."
            is QuotaExceededException ->
                "AI service quota temporarily reached. Please wait a moment and try again."
            is ServerException -> {
                val msg = error.message.orEmpty()
                if ("app check" in msg.lowercase() || "403" in msg) {
                    "App verification (Firebase App Check) rejected the request. Ensure you are running a valid build or registered debug token."
                } else if ("429" in msg) {
                    "Too many requests right now. Please wait a few seconds and retry."
                } else {
                    "AI service error: ${error.localizedMessage ?: "Service temporarily unavailable."}"
                }
            }
            else -> error.localizedMessage ?: "Unable to reach AI Doubt Solver right now. Please try again."
        }
    }
}
