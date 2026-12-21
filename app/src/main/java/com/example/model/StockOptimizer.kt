package com.example.model

import kotlin.math.abs
import kotlin.math.roundToInt

enum class StockLengthPreset(val label: String, val lengthsFt: List<Int>) {
    AUTO_MIX("Auto Mix (8', 10', 12', 16')", listOf(8, 10, 12, 16)),
    ONLY_8("8 ft boards only", listOf(8)),
    ONLY_10("10 ft boards only", listOf(10)),
    ONLY_12("12 ft boards only", listOf(12)),
    ONLY_16("16 ft boards only", listOf(16))
}

data class ExpandedCutPiece(
    val label: String,
    val displayLen: String,
    val inches: Double,
    val angle: String
)

data class OptimizedBoard(
    val boardNumber: Int,
    val stockFt: Int,
    val stockInches: Double,
    val pieces: List<ExpandedCutPiece>,
    val scrapInches: Double
)

data class StockOptimizationResult(
    val boards: List<OptimizedBoard>,
    val countsByLengthFt: Map<Int, Int>,
    val skippedLabels: List<String>,
    val totalCutInches: Double,
    val totalStockInches: Double,
    val wastePercent: Double
) {
    fun shoppingSummary(): String =
        countsByLengthFt.entries
            .sortedBy { it.key }
            .joinToString(" + ") { (ft, count) -> "$count × $ft'" }
}

object StockOptimizer {
    fun parseCutLengthInches(raw: String): Double? {
        val s = raw.trim()
        if (s.isEmpty()) return null
        // Skip clearly non-dimensional descriptors
        val lower = s.lowercase()
        if ("check" in lower || "measure" in lower || "see " in lower || "total" in lower || "bay" in lower) {
            return null
        }
        // Check explicit feet ("12' 6\"", "12 ft", "12'")
        if ("'" in s) {
            val ft = TapeMeasureParser.parseMeasure(s, isFeetField = true) ?: return null
            return if (ft > 0) ft * 12.0 else null
        }
        if ("ft" in lower) {
            val numPart = lower.substringBefore("ft").trim()
            val ft = TapeMeasureParser.parseMeasure(numPart, isFeetField = false) ?: return null
            return if (ft > 0) ft * 12.0 else null
        }
        // Otherwise treat as inches (strip trailing "in" or quote marks)
        val cleanIn = lower.replace(Regex("\\b(?:inches|inch|in)\\b"), "").replace("\"", "").replace("\u2033", "").trim()
        val inches = TapeMeasureParser.parseMeasure(cleanIn, isFeetField = false) ?: return null
        return if (inches > 0) inches else null
    }

    fun formatInchesReadable(inches: Double): String {
        val roundedEighths = (inches * 8.0).roundToInt()
        val whole = roundedEighths / 8
        val rem = roundedEighths % 8
        val frac = when (rem) {
            0 -> ""
            4 -> " 1/2"
            2 -> " 1/4"
            6 -> " 3/4"
            1 -> " 1/8"
            3 -> " 3/8"
            5 -> " 5/8"
            7 -> " 7/8"
            else -> ""
        }
        return if (whole >= 12) {
            val ft = whole / 12
            val inRem = whole % 12
            if (inRem == 0 && frac.isEmpty()) "$ft'" else "$ft' $inRem$frac\""
        } else {
            "$whole$frac\""
        }
    }

    fun optimize(
        cuts: List<CutItem>,
        preset: StockLengthPreset = StockLengthPreset.AUTO_MIX,
        kerfInches: Double = 0.125
    ): StockOptimizationResult {
        val allowedFt = preset.lengthsFt.sorted()
        val maxAllowedIn = (allowedFt.maxOrNull() ?: 16) * 12.0

        val pieces = mutableListOf<ExpandedCutPiece>()
        val skipped = mutableListOf<String>()

        for (cut in cuts) {
            val lenIn = parseCutLengthInches(cut.length)
            if (lenIn == null || lenIn <= 0.0 || lenIn > maxAllowedIn) {
                skipped += "${cut.label} (${cut.length})"
                continue
            }
            val safeQty = cut.qty.coerceIn(1, 200)
            repeat(safeQty) {
                if (pieces.size < 300) {
                    pieces += ExpandedCutPiece(
                        label = cut.label,
                        displayLen = cut.length,
                        inches = lenIn,
                        angle = cut.angle
                    )
                }
            }
        }

        // Sort descending for First-Fit Decreasing
        val sortedPieces = pieces.sortedByDescending { it.inches }

        data class MutableBin(
            val stockFt: Int,
            val stockInches: Double,
            val pieces: MutableList<ExpandedCutPiece> = mutableListOf(),
            var remaining: Double = stockInches
        )

        val bins = mutableListOf<MutableBin>()

        for (piece in sortedPieces) {
            // Find existing bin with tightest fit (Best-Fit Decreasing)
            var bestIdx = -1
            var bestRemAfter = Double.MAX_VALUE
            for (i in bins.indices) {
                val b = bins[i]
                val needed = piece.inches + (if (b.pieces.isEmpty()) 0.0 else kerfInches)
                if (b.remaining + 1e-6 >= needed) {
                    val remAfter = b.remaining - needed
                    if (remAfter < bestRemAfter) {
                        bestRemAfter = remAfter
                        bestIdx = i
                    }
                }
            }

            if (bestIdx >= 0) {
                val b = bins[bestIdx]
                val needed = piece.inches + (if (b.pieces.isEmpty()) 0.0 else kerfInches)
                b.pieces += piece
                b.remaining = (b.remaining - needed).coerceAtLeast(0.0)
            } else {
                // Choose shortest stock length that fits this piece (with modest preference for tight fit)
                val chosenFt = allowedFt.firstOrNull { it * 12.0 + 1e-6 >= piece.inches } ?: allowedFt.last()
                val bin = MutableBin(
                    stockFt = chosenFt,
                    stockInches = chosenFt * 12.0
                )
                bin.pieces += piece
                bin.remaining = (bin.stockInches - piece.inches).coerceAtLeast(0.0)
                bins += bin
            }
        }

        // In Auto Mix mode, shrink any partially used board down to a shorter allowed stock length if it fits cleanly!
        val finalBoards = bins.mapIndexed { idx, b ->
            val usedIn = b.stockInches - b.remaining
            val shrunkFt = allowedFt.firstOrNull { it * 12.0 + 1e-6 >= usedIn } ?: b.stockFt
            val shrunkTotal = shrunkFt * 12.0
            val scrap = (shrunkTotal - usedIn).coerceAtLeast(0.0)
            OptimizedBoard(
                boardNumber = idx + 1,
                stockFt = shrunkFt,
                stockInches = shrunkTotal,
                pieces = b.pieces.toList(),
                scrapInches = if (abs(scrap) < 0.05) 0.0 else scrap
            )
        }

        val counts = finalBoards.groupingBy { it.stockFt }.eachCount()
        val totalCutIn = sortedPieces.sumOf { it.inches }
        val totalStockIn = finalBoards.sumOf { it.stockInches }
        val wastePct = if (totalStockIn > 0.0) {
            ((totalStockIn - totalCutIn) / totalStockIn * 100.0).coerceIn(0.0, 100.0)
        } else 0.0

        return StockOptimizationResult(
            boards = finalBoards,
            countsByLengthFt = counts,
            skippedLabels = skipped.distinct(),
            totalCutInches = totalCutIn,
            totalStockInches = totalStockIn,
            wastePercent = wastePct
        )
    }
}
