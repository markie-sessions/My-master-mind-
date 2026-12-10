package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.example.model.BasketItem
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.max
import kotlin.math.roundToInt

private const val TAG = "MaterialPhotoAiMatcher"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_IMAGE_DIMENSION = 1280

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

enum class PhotoScanMode {
    SINGLE_ITEM,
    FULL_SPREAD
}

data class MatchedBasketHit(
    val basketItemId: Long,
    val title: String,
    val confidence: String,
    val reason: String,
    val selectedForCheckoff: Boolean = true
)

data class PhotoCheckoffAnalysis(
    val mode: PhotoScanMode,
    val matches: List<MatchedBasketHit>,
    val unlistedSpotted: List<String>,
    val summary: String
)

sealed interface SnapScanUiState {
    data object Idle : SnapScanUiState
    data class Analyzing(val mode: PhotoScanMode) : SnapScanUiState
    data class Success(val analysis: PhotoCheckoffAnalysis) : SnapScanUiState
    data class Error(val message: String) : SnapScanUiState
}

class MaterialPhotoAiMatcher {

    private val cartMatchSchema = Schema.obj(
        properties = mapOf(
            "matches" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "itemId" to Schema.integer(description = "Exact numeric id from the provided shopping list"),
                        "confidence" to Schema.enumeration(
                            values = listOf("High", "Medium"),
                            description = "Visual match confidence"
                        ),
                        "reason" to Schema.string(description = "Short 3 to 8 word explanation of what was spotted")
                    )
                ),
                description = "Shopping list items visually identified in the photo"
            ),
            "unlistedSpotted" to Schema.array(
                items = Schema.string(),
                description = "Up to 5 construction items visible in the photo that are not on the list"
            ),
            "summary" to Schema.string(description = "Short 1-sentence summary of what was seen")
        )
    )

    private val systemPrompt = content {
        text(
            "You are a veteran construction supply-house material spotter helping a contractor load a lumber-yard cart or truck. " +
                "Given a photo of building materials and a numbered checklist of UNCHECKED project materials, match ONLY items clearly supported by what is visible in the photo. " +
                "Never guess or mark off items that are not visually present. Return strict JSON matching the schema."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = cartMatchSchema
        maxOutputTokens = 4096
        thinkingConfig = com.google.firebase.ai.type.thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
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
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private fun downscaleForUpload(source: Bitmap): Bitmap {
        val w = source.width
        val h = source.height
        val longest = max(w, h)
        if (longest <= MAX_IMAGE_DIMENSION) return source
        val ratio = MAX_IMAGE_DIMENSION.toFloat() / longest.toFloat()
        val newW = max(1, (w * ratio).roundToInt())
        val newH = max(1, (h * ratio).roundToInt())
        return Bitmap.createScaledBitmap(source, newW, newH, true)
    }

    suspend fun analyzePhotoAgainstCart(
        rawBitmap: Bitmap,
        mode: PhotoScanMode,
        uncheckedItems: List<BasketItem>
    ): PhotoCheckoffAnalysis {
        if (uncheckedItems.isEmpty()) {
            return PhotoCheckoffAnalysis(
                mode = mode,
                matches = emptyList(),
                unlistedSpotted = emptyList(),
                summary = "All items in your Lumber-Yard Cart are already checked off."
            )
        }

        val scaledBitmap = downscaleForUpload(rawBitmap)
        val itemCatalogText = uncheckedItems.joinToString("\n") { item ->
            val snippet = item.text.replace("\n", " | ").take(180)
            "- itemId=${item.id} | title=\"${item.title}\" | details=\"$snippet\""
        }

        val modeDirective = when (mode) {
            PhotoScanMode.SINGLE_ITEM ->
                "MODE: SINGLE ITEM SNAP. Focus on the primary building material, label, bundle, box, or product held/shown in the foreground and match it to the best corresponding itemId(s) below."
            PhotoScanMode.FULL_SPREAD ->
                "MODE: FULL SPREAD / CART BATCH SCAN. The user laid out multiple materials on a cart, pallet, floor, or truck bed. Carefully inspect the entire image from corner to corner and return EVERY itemId from the list below that is visually present in the spread so they can all be marked off at once."
        }

        val userPrompt = content {
            image(scaledBitmap)
            text(
                "$modeDirective\n\nUNCHECKED SHOPPING LIST:\n$itemCatalogText\n\n" +
                    "Rules:\n" +
                    "1. Only use itemId integers that appear in UNCHECKED SHOPPING LIST above.\n" +
                    "2. Each matched itemId should appear at most once in matches.\n" +
                    "3. If nothing in the photo clearly matches any item on the list, return an empty matches array and explain what you see in summary."
            )
        }

        val rawJson = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(userPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("Vision scanner returned an empty response.")
        }

        val root = JSONObject(rawJson)
        val itemById = uncheckedItems.associateBy { it.id }
        val seenIds = mutableSetOf<Long>()
        val hits = mutableListOf<MatchedBasketHit>()

        val matchesArr = root.optJSONArray("matches")
        if (matchesArr != null) {
            for (i in 0 until matchesArr.length()) {
                val obj = matchesArr.optJSONObject(i) ?: continue
                val id = obj.optLong("itemId", -1L)
                val target = itemById[id] ?: continue
                if (!seenIds.add(id)) continue
                val confidence = obj.optString("confidence", "Medium").let {
                    if (it.equals("High", ignoreCase = true)) "High" else "Medium"
                }
                val reason = obj.optString("reason", "Matched in photo").ifBlank { "Matched in photo" }
                hits.add(
                    MatchedBasketHit(
                        basketItemId = id,
                        title = target.title,
                        confidence = confidence,
                        reason = reason,
                        selectedForCheckoff = true
                    )
                )
            }
        }

        val unlisted = mutableListOf<String>()
        val unlistedArr = root.optJSONArray("unlistedSpotted")
        if (unlistedArr != null) {
            for (i in 0 until unlistedArr.length()) {
                val label = unlistedArr.optString(i, "").trim()
                if (label.isNotEmpty()) unlisted.add(label)
            }
        }

        val summary = root.optString("summary", "").ifBlank {
            if (hits.isEmpty()) "No unchecked cart items spotted in this photo."
            else "Spotted ${hits.size} matching item${if (hits.size == 1) "" else "s"} from your list."
        }

        return PhotoCheckoffAnalysis(
            mode = mode,
            matches = hits,
            unlistedSpotted = unlisted,
            summary = summary
        )
    }
}
