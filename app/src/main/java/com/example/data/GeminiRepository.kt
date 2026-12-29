package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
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
import org.json.JSONObject

private const val TAG = "MacNetGemini"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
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

class GeminiRepository {

    private fun buildChatModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstructionText: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content {
            text(systemInstructionText)
        }
    )

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "topic" to Schema.string(description = "Normalized computer science or programming topic title"),
            "questions" to Schema.array(
                description = "Exactly 4 accurate multiple-choice questions",
                items = Schema.obj(
                    properties = mapOf(
                        "question" to Schema.string(description = "Clear technical question"),
                        "options" to Schema.array(
                            description = "Exactly 4 distinct concise answer options",
                            items = Schema.string()
                        ),
                        "correctIndex" to Schema.integer(description = "0-based index of the single correct option (0..3)"),
                        "explanation" to Schema.string(description = "Concise explanation of why the correct answer is right")
                    )
                )
            )
        )
    )

    private fun quizConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = quizSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryQuizModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = quizConfig(ThinkingLevel.LOW),
            systemInstruction = content {
                text("You are a computer science professor creating crisp, technically accurate multiple-choice quizzes.")
            }
        )
    }

    private val fallbackQuizModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = quizConfig(ThinkingLevel.MINIMAL),
            systemInstruction = content {
                text("You are a computer science professor creating crisp, technically accurate multiple-choice quizzes.")
            }
        )
    }

    private val primaryCodeModel by lazy {
        buildChatModel(
            modelName = PRIMARY_MODEL,
            level = ThinkingLevel.LOW,
            systemInstructionText = ResearchMode.CODE_LAB.systemPrompt
        )
    }

    private val fallbackCodeModel by lazy {
        buildChatModel(
            modelName = FALLBACK_MODEL,
            level = ThinkingLevel.MINIMAL,
            systemInstructionText = ResearchMode.CODE_LAB.systemPrompt
        )
    }

    private fun modelsForMode(mode: ResearchMode): Pair<GenerativeModel, GenerativeModel> {
        return Pair(
            buildChatModel(PRIMARY_MODEL, ThinkingLevel.LOW, mode.systemPrompt),
            buildChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, mode.systemPrompt)
        )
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
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamChatReply(
        mode: ResearchMode,
        historyMessages: List<ResearchMessageEntity>,
        userPrompt: String,
        onPartial: (String) -> Unit
    ): String {
        val (primary, fallback) = modelsForMode(mode)
        val sdkHistory: List<Content> = historyMessages.map { msg ->
            content(role = msg.role) {
                text(msg.content)
            }
        }
        return runWithFallback(primary, fallback) { model ->
            val chat = model.startChat(history = sdkHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(userPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartial(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun streamCodeAnalysis(
        task: CodeTask,
        targetLanguage: String,
        inputCodeOrPrompt: String,
        onPartial: (String) -> Unit
    ): String {
        val prompt = buildString {
            appendLine(task.instruction)
            appendLine("Target / Primary Language: $targetLanguage")
            appendLine()
            appendLine(inputCodeOrPrompt.trim())
        }
        return runWithFallback(primaryCodeModel, fallbackCodeModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartial(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun generateQuiz(topic: String): QuizSession {
        val prompt = """
            Create an engaging 4-question multiple-choice quiz on the computer science or programming topic: "$topic".
            Ensure each question has exactly 4 distinct options and a single correctIndex between 0 and 3.
        """.trimIndent()

        val jsonString = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Model returned empty quiz data.")
        }

        val json = JSONObject(jsonString)
        val normalizedTopic = json.optString("topic", topic).ifBlank { topic }
        val questionsArray = json.getJSONArray("questions")
        val questions = (0 until questionsArray.length()).map { i ->
            val item = questionsArray.getJSONObject(i)
            val optionsArray = item.getJSONArray("options")
            val options = (0 until optionsArray.length()).map { j ->
                optionsArray.getString(j)
            }
            val correctIndex = item.getInt("correctIndex").coerceIn(0, (options.size - 1).coerceAtLeast(0))
            QuizQuestion(
                question = item.getString("question"),
                options = options,
                correctIndex = correctIndex,
                explanation = item.optString("explanation", "Review this concept in the Tutor tab for more details.")
            )
        }

        return QuizSession(
            topic = normalizedTopic,
            questions = questions
        )
    }
}
