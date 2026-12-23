package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.example.model.CrewCutSheet
import com.example.model.Localization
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
import kotlin.math.max
import kotlin.math.roundToInt

private const val TAG = "JobsiteAiAssistants"
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_AI_IMAGE_DIM = 1280

data class AiCallResult<T>(
    val data: T,
    val modelUsed: String,
    val usedFallback: Boolean
)

data class ParsedMaterialItem(
    val title: String,
    val detailLine: String
)

data class ParsedReceipt(
    val vendor: String,
    val category: String,
    val amount: Double,
    val dateLabel: String,
    val note: String
)

sealed interface ReceiptScanUiState {
    data object Idle : ReceiptScanUiState
    data object Scanning : ReceiptScanUiState
    data class Success(val receipt: ParsedReceipt, val loggedExpenseId: Long?) : ReceiptScanUiState
    data class Error(val message: String) : ReceiptScanUiState
}

data class FieldInspectionAiResult(
    val overallStatus: String,
    val passedItems: List<String>,
    val flags: List<String>,
    val summary: String
)

sealed interface FieldInspectUiState {
    data object Idle : FieldInspectUiState
    data object Inspecting : FieldInspectUiState
    data class Success(val result: FieldInspectionAiResult) : FieldInspectUiState
    data class Error(val message: String) : FieldInspectUiState
}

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

    private val receiptSchema = Schema.obj(
        properties = mapOf(
            "vendor" to Schema.string(description = "Store or supplier name, e.g. 'Home Depot', 'Lowe's', '84 Lumber', 'White Cap'"),
            "category" to Schema.enumeration(
                values = listOf("Materials", "Subcontractor", "Tool Rental", "Permit / Dump", "Fuel / Misc"),
                description = "Best expense category for construction bookkeeping"
            ),
            "amount" to Schema.double(description = "Total final receipt dollar amount paid, e.g. 248.91"),
            "dateLabel" to Schema.string(description = "Short receipt date like 'Dec 15' or 'Today'"),
            "note" to Schema.string(description = "Short summary of key items purchased")
        )
    )

    private val inspectSchema = Schema.obj(
        properties = mapOf(
            "overallStatus" to Schema.enumeration(
                values = listOf("PASS_LOOKS_GOOD", "CAUTION_CHECK_ITEMS", "RED_FLAG_FIX_FIRST"),
                description = "Pre-inspection readiness verdict based on visible construction work"
            ),
            "passedItems" to Schema.array(
                items = Schema.string(),
                description = "Up to 5 things that look properly built or aligned in the photo"
            ),
            "flags" to Schema.array(
                items = Schema.string(),
                description = "Up to 5 common IRC/NEC/IPC/jobsite issues, missing hardware, nail plates, GFCI/straps, slope, or code items to double-check before inspection"
            ),
            "summary" to Schema.string(description = "Concise 1-2 sentence foreman takeaway")
        )
    )

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): AiCallResult<T> {
        var primaryError: Exception? = null
        try {
            val out = withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
            return AiCallResult(out, PRIMARY_MODEL_NAME, usedFallback = false)
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            primaryError = e
            Log.w(TAG, "Primary model ($PRIMARY_MODEL_NAME) timed out; failing over to $FALLBACK_MODEL_NAME", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            primaryError = e
            Log.w(TAG, "Primary model ($PRIMARY_MODEL_NAME) failed; failing over to $FALLBACK_MODEL_NAME", e)
        }
        return try {
            val out = withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
            AiCallResult(out, FALLBACK_MODEL_NAME, usedFallback = true)
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                throw IllegalStateException(
                    "AI request timed out on both $PRIMARY_MODEL_NAME and $FALLBACK_MODEL_NAME. Check your internet connection and try again.",
                    e
                )
            }
            throw e
        } catch (e: Exception) {
            val reason = e.localizedMessage?.takeIf { it.isNotBlank() }
                ?: primaryError?.localizedMessage?.takeIf { it.isNotBlank() }
                ?: "network or service error"
            throw IllegalStateException(
                "AI unavailable — requires an active internet connection (both $PRIMARY_MODEL_NAME and $FALLBACK_MODEL_NAME failed: $reason).",
                e
            )
        }
    }

    private fun jsonConfig(schema: Schema, level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = schema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun downscaleForUpload(source: Bitmap): Bitmap {
        val w = source.width
        val h = source.height
        val longest = max(w, h)
        if (longest <= MAX_AI_IMAGE_DIM) return source
        val ratio = MAX_AI_IMAGE_DIM.toFloat() / longest.toFloat()
        val newW = max(1, (w * ratio).roundToInt())
        val newH = max(1, (h * ratio).roundToInt())
        return Bitmap.createScaledBitmap(source, newW, newH, true)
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
                    "You are a multilingual construction superintendent fluent in jobsite carpentry, concrete, MEP, and finish trades across English, Spanish, French, German, Portuguese, Vietnamese, Chinese, Tagalog, Polish, Italian, and Japanese. " +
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
                    "You are a multilingual construction superintendent fluent in jobsite carpentry, concrete, MEP, and finish trades across English, Spanish, French, German, Portuguese, Vietnamese, Chinese, Tagalog, Polish, Italian, and Japanese. " +
                        "Translate cut sheets cleanly for the saw crew while keeping EVERY exact inch, fraction, feet measurement, quantity, and degree number 100% unchanged."
                )
            }
        )
    }

    private val primaryReceiptModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = jsonConfig(receiptSchema, ThinkingLevel.LOW),
            systemInstruction = content {
                text(
                    "You are a construction bookkeeper reading supply-house, hardware, tool rental, and fuel receipts. " +
                        "Extract the store/vendor name, best construction expense category, final total dollar amount paid (after tax), short date, and a brief note of main items. " +
                        "If blurry or partial, read the largest clearly printed TOTAL."
                )
            }
        )
    }

    private val fallbackReceiptModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = jsonConfig(receiptSchema, ThinkingLevel.MINIMAL),
            systemInstruction = content {
                text(
                    "You are a construction bookkeeper reading supply-house, hardware, tool rental, and fuel receipts. " +
                        "Extract the store/vendor name, best construction expense category, final total dollar amount paid (after tax), short date, and a brief note of main items. " +
                        "If blurry or partial, read the largest clearly printed TOTAL."
                )
            }
        )
    }

    private val primaryInspectModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = jsonConfig(inspectSchema, ThinkingLevel.LOW),
            systemInstruction = content {
                text(
                    "You are a veteran municipal building & trade pre-inspector helping contractors spot IRC/NEC/IPC framing, rebar, plumbing, electrical, deck ledger, stair, and finish red flags BEFORE calling the city inspector. " +
                        "Be practical, specific, and honest about what is visible versus what cannot be verified from a single photo. Do not claim final official approval—give actionable pre-inspection checklist items."
                )
            }
        )
    }

    private val fallbackInspectModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = jsonConfig(inspectSchema, ThinkingLevel.MINIMAL),
            systemInstruction = content {
                text(
                    "You are a veteran municipal building & trade pre-inspector helping contractors spot IRC/NEC/IPC framing, rebar, plumbing, electrical, deck ledger, stair, and finish red flags BEFORE calling the city inspector. " +
                        "Be practical, specific, and honest about what is visible versus what cannot be verified from a single photo. Do not claim final official approval—give actionable pre-inspection checklist items."
                )
            }
        )
    }

    suspend fun parseSpokenOrTypedMaterials(rawNote: String): AiCallResult<List<ParsedMaterialItem>> {
        val cleaned = rawNote.trim()
        if (cleaned.isEmpty()) return AiCallResult(emptyList(), PRIMARY_MODEL_NAME, false)

        val prompt = "Parse this contractor jobsite note into clean individual supply-house cart items:\n\"$cleaned\""
        val call = runWithFallback(primaryBasketModel, fallbackBasketModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val d = chunk.text
                if (!d.isNullOrEmpty()) sb.append(d)
            }
            sb.toString()
        }
        val rawJson = call.data
        if (rawJson.isBlank()) throw IllegalStateException("Empty AI response.")

        val root = JSONObject(rawJson)
        val arr = root.optJSONArray("items") ?: return AiCallResult(emptyList(), call.modelUsed, call.usedFallback)
        val out = mutableListOf<ParsedMaterialItem>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val title = obj.optString("title", "").trim()
            val detail = obj.optString("detailLine", "").trim()
            if (title.isNotEmpty()) {
                out.add(ParsedMaterialItem(title, detail.ifEmpty { title }))
            }
        }
        return AiCallResult(out, call.modelUsed, call.usedFallback)
    }

    suspend fun analyzeReceiptPhoto(rawBitmap: Bitmap): AiCallResult<ParsedReceipt> {
        val scaled = downscaleForUpload(rawBitmap)
        val userPrompt = content {
            image(scaled)
            text(
                "Extract vendor name, expense category, final paid total amount, dateLabel, and a brief note of purchased items from this jobsite receipt."
            )
        }
        val call = runWithFallback(primaryReceiptModel, fallbackReceiptModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(userPrompt).collect { chunk ->
                val d = chunk.text
                if (!d.isNullOrEmpty()) sb.append(d)
            }
            sb.toString()
        }
        val rawJson = call.data
        if (rawJson.isBlank()) throw IllegalStateException("Receipt scanner returned an empty response.")
        val root = JSONObject(rawJson)
        val vendor = root.optString("vendor", "Supply House").trim().ifEmpty { "Supply House" }
        val category = root.optString("category", "Materials").trim().ifEmpty { "Materials" }
        val amount = root.optDouble("amount", 0.0).let { if (it.isNaN() || it < 0.0) 0.0 else it }
        val dateLabel = root.optString("dateLabel", "").trim()
        val note = root.optString("note", "").trim()
        return AiCallResult(
            data = ParsedReceipt(
                vendor = vendor,
                category = category,
                amount = amount,
                dateLabel = dateLabel,
                note = note
            ),
            modelUsed = call.modelUsed,
            usedFallback = call.usedFallback
        )
    }

    suspend fun inspectFieldPhoto(
        rawBitmap: Bitmap,
        phaseTag: String,
        langCode: String
    ): AiCallResult<FieldInspectionAiResult> {
        val scaled = downscaleForUpload(rawBitmap)
        val langOpt = Localization.SUPPORTED_LANGUAGES.firstOrNull { it.code == langCode }
        val langLabel = langOpt?.let { "${it.name} (${it.nativeName})" } ?: "English"
        val userPrompt = content {
            image(scaled)
            text(
                "Respond in $langLabel. Phase tag: \"$phaseTag\".\n" +
                    "Perform a practical contractor pre-inspection review of what is visible in this jobsite photo.\n" +
                    "Check common code/craftsmanship items relevant to $phaseTag (e.g., rebar chairs & lap, anchor bolts, sill sealer, king/jack studs, joist hangers & all nail holes filled, nail plates over shallow wire/pipe, proper plumbing vent/slope, GFCI/tamper protection, flashing, stair rise uniformity, guard spacing).\n" +
                    "Return strict JSON with overallStatus, passedItems, flags, and summary."
            )
        }
        val call = runWithFallback(primaryInspectModel, fallbackInspectModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(userPrompt).collect { chunk ->
                val d = chunk.text
                if (!d.isNullOrEmpty()) sb.append(d)
            }
            sb.toString()
        }
        val rawJson = call.data
        if (rawJson.isBlank()) throw IllegalStateException("Pre-inspection AI returned an empty response.")
        val root = JSONObject(rawJson)
        val status = root.optString("overallStatus", "CAUTION_CHECK_ITEMS").trim()
        val passed = mutableListOf<String>()
        val passedArr = root.optJSONArray("passedItems")
        if (passedArr != null) {
            for (i in 0 until passedArr.length()) {
                val s = passedArr.optString(i, "").trim()
                if (s.isNotEmpty()) passed.add(s)
            }
        }
        val flags = mutableListOf<String>()
        val flagsArr = root.optJSONArray("flags")
        if (flagsArr != null) {
            for (i in 0 until flagsArr.length()) {
                val s = flagsArr.optString(i, "").trim()
                if (s.isNotEmpty()) flags.add(s)
            }
        }
        val summary = root.optString("summary", "").trim()
            .ifEmpty { "Visual pre-check complete. Review flagged items before calling inspector." }
        return AiCallResult(
            data = FieldInspectionAiResult(
                overallStatus = status,
                passedItems = passed,
                flags = flags,
                summary = summary
            ),
            modelUsed = call.modelUsed,
            usedFallback = call.usedFallback
        )
    }

    suspend fun translateCrewCutSheet(sheet: CrewCutSheet, toSpanish: Boolean): AiCallResult<CrewCutSheet> =
        translateCrewCutSheet(sheet, if (toSpanish) "es" else "en")

    suspend fun translateCrewCutSheet(sheet: CrewCutSheet, targetLangCode: String): AiCallResult<CrewCutSheet> {
        val langOpt = Localization.SUPPORTED_LANGUAGES.firstOrNull { it.code == targetLangCode }
        val targetLang = when (targetLangCode) {
            "es" -> "Jobsite Spanish (Español de obra)"
            "en" -> "American English"
            else -> langOpt?.let { "${it.name} (${it.nativeName}) construction trade terminology" } ?: "American English"
        }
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

        val call = runWithFallback(primaryTranslateModel, fallbackTranslateModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val d = chunk.text
                if (!d.isNullOrEmpty()) sb.append(d)
            }
            sb.toString()
        }
        val rawJson = call.data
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

        return AiCallResult(
            data = sheet.copy(
                title = newTitle,
                instructions = newInst,
                cuts = updatedCuts
            ),
            modelUsed = call.modelUsed,
            usedFallback = call.usedFallback
        )
    }
}
