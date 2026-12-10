package com.example.data

import android.util.Log
import com.example.model.CrewCutSheet
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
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

private const val TAG = "JobsiteAiAssistants"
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
    "deadline exceeded",
)

data class ParsedMaterialItem(
    val title: String,
    val detailLine: String
)

class JobsiteAiAssistants {

    private val basketSchema = Schema.obj(
        properties = mapOf(
            "items" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Clean short supply item title, e.g. '2x4x8 SPF Studs' or 'Drywall 5/8\" Type X'"),
                        "detailLine" to Schema.string(description = "Clean quantity & unit summary formatted so cost estimators can read it, e.g. '30 sheets — 5/8 Type X drywall' or '40 studs — 2x4x8 Kiln-Dried'")
                    )
                ),
                description = "Parsed individual material items for the lumber-yard shopping list"
            )
        )
    )

    private val translateSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Translated cut sheet title"),
            "instructions" to Schema.string(description = "Translated foreman instructions preserving all measurements & angles"),
            "cuts" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "cutId" to Schema.integer(description = "Exact original numeric cut id"),
                        "label" to Schema.string(description = "Translated piece label keeping part codes/numbers"),
                        "angle" to Schema.string(description = "Translated angle description keeping exact degree numbers like 90°, 45°, 22.5°"),
                        "note" to Schema.string(description = "Translated piece note")
                    )
                )
            )
        )
    )

    private fun isTransient(e: Exception): Boolean {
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
            Log.w(TAG, "Primary model timed out; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            Log.w(TAG, "Primary model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun jsonConfig(schema: Schema, level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = schema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryBasketModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = jsonConfig(basketSchema, ThinkingLevel.LOW),
            systemInstruction = content {
                text(
                    "You are an experienced lumber-yard & supply-house counter estimator. " +
                        "Convert spoken or shorthand contractor notes into clean individual shopping list items. " +
                        "Whenever possible, write quantities using standard units (bags, sheets, studs, boards, boxes, rolls, gallons, cu yd, tons, sticks, posts, panels, bundles, squares)."
                )
            }
        )
    }

    private val fallbackBasketModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = jsonConfig(basketSchema, ThinkingLevel.MINIMAL),
            systemInstruction = content {
                text(
                    "You are an experienced lumber-yard & supply-house counter estimator. " +
                        "Convert spoken or shorthand contractor notes into clean individual shopping list items. " +
                        "Whenever possible, write quantities using standard units (bags, sheets, studs, boards, boxes, rolls, gallons, cu yd, tons, sticks, posts, panels, bundles, squares)."
                )
            }
        )
    }

    private val primaryTranslateModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = jsonConfig(translateSchema, ThinkingLevel.LOW),
            systemInstruction = content {
                text(
                    "You are a bilingual construction superintendent fluent in American English and Mexican/Latin American jobsite Spanish. " +
                        "Translate cut sheets cleanly for the saw crew while keeping EVERY exact inch, fraction, feet measurement, quantity, and degree number 100% unchanged."
                )
            }
        )
    }

    private val fallbackTranslateModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = jsonConfig(translateSchema, ThinkingLevel.MINIMAL),
            systemInstruction = content {
                text(
                    "You are a bilingual construction superintendent fluent in American English and Mexican/Latin American jobsite Spanish. " +
                        "Translate cut sheets cleanly for the saw crew while keeping EVERY exact inch, fraction, feet measurement, quantity, and degree number 100% unchanged."
                )
            }
        )
    }

    suspend fun parseSpokenOrTypedMaterials(rawNote: String): List<ParsedMaterialItem> {
        val cleaned = rawNote.trim()
        if (cleaned.isEmpty()) return emptyList()

        val prompt = "Parse this contractor jobsite note into clean individual supply-house cart items:\n\"$cleaned\""
        val rawJson = runWithFallback(primaryBasketModel, fallbackBasketModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val d = chunk.text
                if (!d.isNullOrEmpty()) sb.append(d)
            }
            sb.toString()
        }
        if (rawJson.isBlank()) throw IllegalStateException("Empty AI response.")

        val root = JSONObject(rawJson)
        val arr = root.optJSONArray("items") ?: return emptyList()
        val out = mutableListOf<ParsedMaterialItem>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val title = obj.optString("title", "").trim()
            val detail = obj.optString("detailLine", "").trim()
            if (title.isNotEmpty()) {
                out.add(ParsedMaterialItem(title, detail.ifEmpty { title }))
            }
        }
        return out
    }

    suspend fun translateCrewCutSheet(sheet: CrewCutSheet, toSpanish: Boolean): CrewCutSheet {
        val targetLang = if (toSpanish) "Jobsite Spanish (Español de obra)" else "American English"
        val cutsJsonText = sheet.cuts.joinToString("\n") { c ->
            "- cutId=${c.id} | label=\"${c.label}\" | angle=\"${c.angle}\" | note=\"${c.note}\""
        }
        val prompt = buildString {
            appendLine("Translate this construction cut sheet into $targetLang.")
            appendLine("NEVER change any measurement lengths, quantities, or degree numbers.")
            appendLine("TITLE: ${sheet.title}")
            appendLine("INSTRUCTIONS: ${sheet.instructions}")
            appendLine("CUTS:")
            appendLine(cutsJsonText)
        }

        val rawJson = runWithFallback(primaryTranslateModel, fallbackTranslateModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val d = chunk.text
                if (!d.isNullOrEmpty()) sb.append(d)
            }
            sb.toString()
        }
        if (rawJson.isBlank()) throw IllegalStateException("Translation returned empty response.")

        val root = JSONObject(rawJson)
        val newTitle = root.optString("title", sheet.title).ifBlank { sheet.title }
        val newInst = root.optString("instructions", sheet.instructions).ifBlank { sheet.instructions }

        val translatedById = mutableMapOf<Long, Triple<String, String, String>>()
        val arr = root.optJSONArray("cuts")
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optLong("cutId", -1L)
                if (id != -1L) {
                    translatedById[id] = Triple(
                        obj.optString("label", ""),
                        obj.optString("angle", ""),
                        obj.optString("note", "")
                    )
                }
            }
        }

        val updatedCuts = sheet.cuts.map { c ->
            val tr = translatedById[c.id]
            if (tr != null) {
                c.copy(
                    label = tr.first.ifBlank { c.label },
                    angle = tr.second.ifBlank { c.angle },
                    note = tr.third.ifBlank { c.note }
                )
            } else c
        }

        return sheet.copy(
            title = newTitle,
            instructions = newInst,
            cuts = updatedCuts
        )
    }
}
