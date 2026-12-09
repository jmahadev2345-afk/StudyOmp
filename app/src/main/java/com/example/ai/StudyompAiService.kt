package com.example.ai

import android.util.Log
import com.example.data.DifficultyLevel
import com.example.data.PracticeMode
import com.example.data.PracticeQuestion
import com.example.data.QuestionType
import com.example.data.StudyLanguage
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

private const val TAG = "StudyompAiService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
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

data class AiEvaluationResult(
    val isCorrect: Boolean,
    val scorePercent: Int,
    val feedback: String,
    val idealSolution: String
)

class StudyompAiService {

    private val systemPrompt = content {
        text(
            "You are STUDYOMP AI, an expert bilingual (English & Hindi) educator for Class 6 to Class 12 students " +
                "(NCERT, CBSE, Bihar Board, and State Boards). Provide clear, accurate, step-by-step academic explanations, " +
                "show formulas neatly, and never invent official board circulars. Encourage mastery with clarity."
        )
    }

    private fun createTextModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryTextModel by lazy {
        createTextModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackTextModel by lazy {
        createTextModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private val practiceSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "prompt" to Schema.string(description = "Question prompt in English (or Hindi for Hindi/Sanskrit)"),
                        "hindiPrompt" to Schema.string(description = "Hindi translation or key cue"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "4 choices for MCQ/Assertion-Reason/Grammar/Formula, 2 for True/False, or empty for subjective/fill-blanks"
                        ),
                        "correctAnswer" to Schema.string(description = "Exact correct option or model answer"),
                        "explanation" to Schema.string(description = "Concise conceptual explanation"),
                        "solutionSteps" to Schema.array(
                            items = Schema.string(),
                            description = "Step-by-step solution lines"
                        )
                    )
                )
            )
        )
    )

    private fun practiceConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = practiceSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryPracticeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            systemInstruction = systemPrompt,
            generationConfig = practiceConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackPracticeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            systemInstruction = systemPrompt,
            generationConfig = practiceConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val evaluationSchema = Schema.obj(
        properties = mapOf(
            "correct" to Schema.boolean(description = "True if student answer demonstrates correct understanding"),
            "scorePercent" to Schema.integer(description = "Score from 0 to 100"),
            "feedback" to Schema.string(description = "Constructive feedback pointing out strengths and gaps"),
            "idealSolution" to Schema.string(description = "Clear model solution")
        )
    )

    private fun evaluationConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = evaluationSchema
        maxOutputTokens = 2048
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryEvalModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            systemInstruction = systemPrompt,
            generationConfig = evaluationConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackEvalModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            systemInstruction = systemPrompt,
            generationConfig = evaluationConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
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
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamTutorResponse(
        prompt: String,
        history: List<Content> = emptyList(),
        onChunk: (String) -> Unit
    ): String {
        return runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val buffer = StringBuilder()
            val flow = if (history.isEmpty()) {
                model.generateContentStream(prompt)
            } else {
                model.startChat(history = history).sendMessageStream(prompt)
            }
            flow.collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun generatePracticeQuestions(
        classLevel: Int,
        board: String,
        subjectName: String,
        chapterTitle: String,
        questionType: QuestionType,
        practiceMode: PracticeMode,
        difficulty: DifficultyLevel,
        count: Int,
        language: StudyLanguage
    ): List<PracticeQuestion> {
        val safeCount = count.coerceIn(1, 10)
        val prompt = """
            Generate $safeCount original practice questions for:
            - Class: $classLevel ($board curriculum level)
            - Subject: $subjectName
            - Chapter/Focus: $chapterTitle
            - Mode: ${practiceMode.label}
            - Question Type: ${questionType.label}
            - Difficulty: ${difficulty.label}
            - Language Preference: ${language.label}

            Rules:
            - If Question Type is MCQ, Assertion & Reason, Formula-Based, Numerical, Grammar Practice, or Diagram-Based, provide 4 clear options and ensure correctAnswer matches one option verbatim.
            - If Question Type is True or False, provide options ["True", "False"].
            - If Question Type is Short Answer, Long Answer, Fill in the Blanks, or Translation, leave options empty [].
            - Always include hindiPrompt, explanation, and 2-4 concise solutionSteps.
        """.trimIndent()

        val jsonStr = runWithFallback(primaryPracticeModel, fallbackPracticeModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        val root = JSONObject(jsonStr)
        val arr = root.getJSONArray("questions")
        return (0 until arr.length()).map { idx ->
            val item = arr.getJSONObject(idx)
            val optsArr = item.optJSONArray("options")
            val opts = if (optsArr != null) {
                (0 until optsArr.length()).map { optsArr.getString(it) }
            } else emptyList()
            val stepsArr = item.optJSONArray("solutionSteps")
            val steps = if (stepsArr != null) {
                (0 until stepsArr.length()).map { stepsArr.getString(it) }
            } else emptyList()
            PracticeQuestion(
                id = "ai_${System.currentTimeMillis()}_$idx",
                subjectName = subjectName,
                chapterTitle = chapterTitle,
                topicTitle = practiceMode.label,
                questionType = questionType,
                difficulty = difficulty,
                prompt = item.getString("prompt"),
                hindiPrompt = item.optString("hindiPrompt", ""),
                options = opts,
                correctAnswer = item.getString("correctAnswer"),
                explanation = item.getString("explanation"),
                solutionSteps = steps,
                sourceLabel = "STUDYOMP AI Practice Generator ($board Class $classLevel)"
            )
        }
    }

    suspend fun evaluateOpenAnswer(
        question: PracticeQuestion,
        studentAnswer: String
    ): AiEvaluationResult {
        val prompt = """
            Evaluate the student's response fairly for Class-level academic practice.
            Question: ${question.prompt}
            Expected Model Answer: ${question.correctAnswer}
            Student Answer: $studentAnswer
        """.trimIndent()

        val jsonStr = runWithFallback(primaryEvalModel, fallbackEvalModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        val obj = JSONObject(jsonStr)
        return AiEvaluationResult(
            isCorrect = obj.optBoolean("correct", false),
            scorePercent = obj.optInt("scorePercent", 0).coerceIn(0, 100),
            feedback = obj.optString("feedback", ""),
            idealSolution = obj.optString("idealSolution", question.correctAnswer)
        )
    }
}
