package com.example.util

import com.example.model.CutItem

object CrewCutSpeech {
    private val fracWordsEn = mapOf(
        "1/2" to "and a half",
        "1/4" to "and a quarter",
        "3/4" to "and three quarters",
        "1/8" to "and one eighth",
        "3/8" to "and three eighths",
        "5/8" to "and five eighths",
        "7/8" to "and seven eighths",
        "1/16" to "and one sixteenth",
        "3/16" to "and three sixteenths",
        "5/16" to "and five sixteenths",
        "7/16" to "and seven sixteenths",
        "9/16" to "and nine sixteenths",
        "11/16" to "and eleven sixteenths",
        "13/16" to "and thirteen sixteenths",
        "15/16" to "and fifteen sixteenths"
    )

    fun formatCutForSpeech(cut: CutItem, isSpanish: Boolean = false): String {
        val spokenLen = formatDimensionForSpeech(cut.length, isSpanish)
        val spokenAngle = cut.angle
            .replace("°", if (isSpanish) " grados" else " degrees")
            .replace("+", if (isSpanish) " y " else " and ")
        return if (isSpanish) {
            val qtyStr = if (cut.qty == 1) "una pieza" else "${cut.qty} piezas"
            "Siguiente corte: ${cut.label}. Corta $qtyStr de $spokenLen, a $spokenAngle." +
                if (cut.note.isNotBlank()) " Nota: ${cut.note}." else ""
        } else {
            val qtyStr = if (cut.qty == 1) "1 piece" else "${cut.qty} pieces"
            "Next cut: ${cut.label}. Cut $qtyStr at $spokenLen, $spokenAngle." +
                if (cut.note.isNotBlank()) " Note: ${cut.note}." else ""
        }
    }

    private fun formatDimensionForSpeech(raw: String, isSpanish: Boolean): String {
        var s = raw.trim()
        if (isSpanish) {
            s = s.replace("'", " pies ").replace("\"", " pulgadas")
            return s
        }
        // Convert tape-measure symbols for clean English TTS pronunciation
        s = s.replace("'", " feet ")
            .replace("\"", " inches")
            .replace("ft", " feet", ignoreCase = true)
            .replace("in", " inches", ignoreCase = true)
        for ((frac, words) in fracWordsEn) {
            if (frac in s) {
                s = s.replace(frac, " $words ")
            }
        }
        return s.replace(Regex("\\s+"), " ").trim()
    }
}
