package com.example.data

import android.util.Log
import com.example.core.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val AI_TAG = "AlorAiRepository"

sealed interface AiStreamChunk {
    data class Partial(val text: String) : AiStreamChunk
    data class Completed(val text: String) : AiStreamChunk
    data class Error(val message: String) : AiStreamChunk
}

class AlorAiRepository {

    // Lazily initialized Firebase AI Logic model (requires App Check wired in MainActivity)
    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    """
                    You are ALOR AI, the official bilingual English Learning Assistant for ALOR DISHARI ENGLISH TUITION
                    (Mentor: Bhajahari Gorai, M.A., B.Ed.; Centre: Jamtora, Kamalpur; Tagline: "Start with a Dream, Finish with a Future.").
                    You help West Bengal Board (WBBSE / WBCHSE) and Class V–XII students excel in English grammar,
                    prose, poetry, unseen comprehension, writing skills (letters, reports, paragraphs, notices),
                    and exam strategy.
                    - Respond clearly, encouragingly, and accurately.
                    - When the student prefers Bengali or asks in Bengali, explain grammar concepts bilingually in English + Bengali.
                    - Provide step-by-step rules and clear examples.
                    - Never invent fake course prices or guarantee instant mentor phone replies.
                    """.trimIndent()
                )
            }
        )
    }

    fun askTutorStream(
        studentClass: String,
        language: AppLanguage,
        prompt: String
    ): Flow<AiStreamChunk> = flow {
        val langDirective = if (language == AppLanguage.BN) {
            "Explain primarily in clear Bengali with English grammar examples."
        } else {
            "Explain in clear, student-friendly English (add brief Bengali hints where helpful)."
        }
        val contextualPrompt = "Student Level: $studentClass\nPreference: $langDirective\nQuestion: $prompt"
        val accumulated = StringBuilder()

        try {
            withTimeout(60_000L) {
                model.generateContentStream(contextualPrompt).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(AiStreamChunk.Partial(accumulated.toString()))
                    }
                }
            }
            if (accumulated.isNotBlank()) {
                emit(AiStreamChunk.Completed(accumulated.toString()))
            } else {
                emit(AiStreamChunk.Error("ALOR AI returned an empty response. Please try again."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "ALOR AI generation timed out", e)
            emit(AiStreamChunk.Error("ALOR AI timed out after 60 seconds. Please check your connection and try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "ALOR AI generation failed", e)
            emit(AiStreamChunk.Error(e.localizedMessage ?: "ALOR AI could not complete your request."))
        }
    }
}
