package com.example.util

import com.example.model.CutItem
import java.util.Locale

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

    fun ttsLocale(langCode: String): Locale = when (langCode) {
        "es" -> Locale.forLanguageTag("es-US")
        "fr" -> Locale.FRENCH
        "de" -> Locale.GERMAN
        "pt" -> Locale.forLanguageTag("pt-BR")
        "vi" -> Locale.forLanguageTag("vi-VN")
        "zh" -> Locale.SIMPLIFIED_CHINESE
        "tl" -> Locale.forLanguageTag("fil-PH")
        "pl" -> Locale.forLanguageTag("pl-PL")
        "it" -> Locale.ITALIAN
        "ja" -> Locale.JAPANESE
        else -> Locale.US
    }

    fun formatCutForSpeech(cut: CutItem, isSpanish: Boolean = false): String =
        formatCutForSpeech(cut, if (isSpanish) "es" else "en")

    fun formatCutForSpeech(cut: CutItem, langCode: String = "en"): String {
        val spokenLen = formatDimensionForSpeech(cut.length, langCode)
        val degWord = when (langCode) {
            "es" -> " grados"
            "fr" -> " degrés"
            "de" -> " Grad"
            "pt" -> " graus"
            "vi" -> " độ"
            "zh" -> "度"
            "tl" -> " degrees"
            "pl" -> " stopni"
            "it" -> " gradi"
            "ja" -> "度"
            else -> " degrees"
        }
        val andWord = when (langCode) {
            "es" -> " y "
            "fr" -> " et "
            "de" -> " und "
            "pt" -> " e "
            "vi" -> " và "
            "zh" -> " 和 "
            "tl" -> " at "
            "pl" -> " i "
            "it" -> " e "
            "ja" -> " と "
            else -> " and "
        }
        val spokenAngle = cut.angle
            .replace("°", degWord)
            .replace("+", andWord)

        val note = cut.note.trim()
        return when (langCode) {
            "es" -> {
                val qtyStr = if (cut.qty == 1) "una pieza" else "${cut.qty} piezas"
                "Siguiente corte: ${cut.label}. Corta $qtyStr de $spokenLen, a $spokenAngle." +
                    if (note.isNotBlank()) " Nota: $note." else ""
            }
            "fr" -> {
                val qtyStr = if (cut.qty == 1) "1 pièce" else "${cut.qty} pièces"
                "Coupe suivante : ${cut.label}. Coupez $qtyStr à $spokenLen, $spokenAngle." +
                    if (note.isNotBlank()) " Note : $note." else ""
            }
            "de" -> {
                val qtyStr = if (cut.qty == 1) "1 Stück" else "${cut.qty} Stück"
                "Nächster Schnitt: ${cut.label}. $qtyStr auf $spokenLen, $spokenAngle schneiden." +
                    if (note.isNotBlank()) " Hinweis: $note." else ""
            }
            "pt" -> {
                val qtyStr = if (cut.qty == 1) "1 peça" else "${cut.qty} peças"
                "Próximo corte: ${cut.label}. Corte $qtyStr com $spokenLen, $spokenAngle." +
                    if (note.isNotBlank()) " Nota: $note." else ""
            }
            "vi" -> {
                "Đường cắt tiếp theo: ${cut.label}. Cắt ${cut.qty} thanh dài $spokenLen, góc $spokenAngle." +
                    if (note.isNotBlank()) " Ghi chú: $note." else ""
            }
            "zh" -> {
                "下一刀：${cut.label}。切${cut.qty}根，长度$spokenLen，角度$spokenAngle。" +
                    if (note.isNotBlank()) "备注：$note。" else ""
            }
            "tl" -> {
                val qtyStr = if (cut.qty == 1) "1 piraso" else "${cut.qty} piraso"
                "Susunod na putol: ${cut.label}. Pumutol ng $qtyStr na $spokenLen, $spokenAngle." +
                    if (note.isNotBlank()) " Tala: $note." else ""
            }
            "pl" -> {
                val qtyStr = if (cut.qty == 1) "1 sztuka" else "${cut.qty} sztuk"
                "Następne cięcie: ${cut.label}. Przytnij $qtyStr na $spokenLen, kąt $spokenAngle." +
                    if (note.isNotBlank()) " Uwaga: $note." else ""
            }
            "it" -> {
                val qtyStr = if (cut.qty == 1) "1 pezzo" else "${cut.qty} pezzi"
                "Prossimo taglio: ${cut.label}. Taglia $qtyStr da $spokenLen, $spokenAngle." +
                    if (note.isNotBlank()) " Nota: $note." else ""
            }
            "ja" -> {
                "次のカット：${cut.label}。${cut.qty}本、長さ$spokenLen、角度$spokenAngle。" +
                    if (note.isNotBlank()) "メモ：$note。" else ""
            }
            else -> {
                val qtyStr = if (cut.qty == 1) "1 piece" else "${cut.qty} pieces"
                "Next cut: ${cut.label}. Cut $qtyStr at $spokenLen, $spokenAngle." +
                    if (note.isNotBlank()) " Note: $note." else ""
            }
        }
    }

    fun formatAllCutsComplete(langCode: String = "en"): String = when (langCode) {
        "es" -> "Todos los cortes completados. Listo para instalar."
        "fr" -> "Toutes les coupes sont terminées. Prêt pour la pose."
        "de" -> "Alle Zuschnitte erledigt. Bereit zur Montage."
        "pt" -> "Todos os cortes concluídos. Pronto para instalar."
        "vi" -> "Đã hoàn thành tất cả các nhát cắt. Sẵn sàng lắp đặt."
        "zh" -> "所有切割已完成，可以开始安装。"
        "tl" -> "Tapos na lahat ng putol. Handa na para ikabit."
        "pl" -> "Wszystkie cięcia gotowe. Można montować."
        "it" -> "Tutti i tagli completati. Pronto per il montaggio."
        "ja" -> "すべてのカットが完了しました。取り付け可能です。"
        else -> "All cuts complete. Ready to install."
    }

    private fun formatDimensionForSpeech(raw: String, langCode: String): String {
        var s = raw.trim()
        return when (langCode) {
            "es" -> s.replace("'", " pies ").replace("\"", " pulgadas")
            "fr" -> s.replace("'", " pieds ").replace("\"", " pouces")
            "de" -> s.replace("'", " Fuß ").replace("\"", " Zoll")
            "pt" -> s.replace("'", " pés ").replace("\"", " polegadas")
            "vi" -> s.replace("'", " feet ").replace("\"", " inch")
            "zh" -> s.replace("'", "英尺").replace("\"", "英寸")
            "tl" -> s.replace("'", " talampakan ").replace("\"", " pulgada")
            "pl" -> s.replace("'", " stóp ").replace("\"", " cali")
            "it" -> s.replace("'", " piedi ").replace("\"", " pollici")
            "ja" -> s.replace("'", "フィート").replace("\"", "インチ")
            else -> {
                s = s.replace("'", " feet ")
                    .replace("\"", " inches")
                    .replace(Regex("\\bft\\.?\\b", RegexOption.IGNORE_CASE), " feet")
                    .replace(Regex("\\bin\\.?\\b", RegexOption.IGNORE_CASE), " inches")
                for ((frac, words) in fracWordsEn) {
                    s = s.replace(Regex("(?<!\\d)${Regex.escape(frac)}(?!\\d)"), " $words ")
                }
                s
            }
        }.replace(Regex("\\s+"), " ").trim()
    }

    data class ParsedVoiceCut(
        val label: String,
        val length: String,
        val qty: Int,
        val angle: String
    )

    /**
     * Multi-language spoken cut parser supporting English, Spanish, French, German,
     * Portuguese, Vietnamese, Chinese, Tagalog, Polish, Italian, and Japanese.
     * Supports imperial (ft/in/fractions) and metric (mm/cm/m).
     */
    fun parseVoiceCutPhrase(spokenRaw: String): ParsedVoiceCut {
        var working = spokenRaw.trim()

        // 1. Extract quantity across 11 languages
        var qty = 1
        val qtyRegex = Regex(
            """(?i)\b(?:qty|quantity|count|cantidad|cant|quantité|qte|menge|anzahl|quantidade|qtd|số lượng|sl|dami|ilość|ilosc|quantità|x)\s*(\d+)\b|(\d+)\s*(?:pieces|pcs|studs|boards|cuts|piezas|pzas|pièces|pieces|stück|stk|peças|pecas|thanh|cái|cây|根|块|件|片|piraso|sztuk|szt|pezzi|pz|本|枚|個|x)\b"""
        )
        val qtyMatch = qtyRegex.find(working)
        if (qtyMatch != null) {
            val qVal = (qtyMatch.groupValues[1].ifBlank { qtyMatch.groupValues[2] }).toIntOrNull()
            if (qVal != null && qVal in 1..999) {
                qty = qVal
                working = working.removeRange(qtyMatch.range).trim()
            }
        }

        // 2. Detect angle hints across languages
        val lower = working.lowercase(Locale.ROOT)
        val angle = when {
            ("45" in lower && (lower.contains("bevel") || lower.contains("bisel") || lower.contains("biseau") || lower.contains("fase") || lower.contains("smusso") || lower.contains("ukos"))) -> "45° Bevel"
            "45" in lower -> "45° Miter"
            "22.5" in lower || "22 1/2" in lower -> "22.5° Miter"
            "30" in lower -> "30°"
            "60" in lower -> "60°"
            lower.contains("miter") || lower.contains("inglete") || lower.contains("onglet") || lower.contains("gehrung") || lower.contains("esquadria") || lower.contains("斜角") || lower.contains("taglio") || lower.contains("止め") -> "45° Miter"
            lower.contains("bevel") || lower.contains("bisel") || lower.contains("biseau") || lower.contains("chanfro") || lower.contains("斜切") -> "45° Bevel"
            lower.contains("plumb") || lower.contains("plomo") || lower.contains("aplomb") || lower.contains("lot") || lower.contains("prumo") -> "Plumb / Seat"
            else -> "Square 90°"
        }

        // 3. Normalize spoken fractions & units across imperial + metric
        var dimText = working
            .replace(Regex("(?i)\\band a half\\b|\\by media\\b|\\by medio\\b|\\bet demi\\b|\\be meio\\b"), " 1/2")
            .replace(Regex("(?i)\\band a quarter\\b|\\by cuarto\\b"), " 1/4")
            .replace(Regex("(?i)\\band three quarters\\b|\\by tres cuartos\\b"), " 3/4")
            .replace(Regex("(?i)\\s*\\b(?:millimeters?|milímetros?|millimètres?|mm)\\b|毫米|ミリ"), " mm")
            .replace(Regex("(?i)\\s*\\b(?:centimeters?|centímetros?|centimètres?|cm)\\b|厘米|センチ"), " cm")
            .replace(Regex("(?i)\\s*\\b(?:meters?|metros?|mètres?|meter|m)\\b|米|メートル"), " m")
            .replace(Regex("(?i)\\s*\\b(?:feet|foot|ft|pies|pie|pieds|pied|fuß|fuss|pés|pe|talampakan|stóp|stop|piedi)\\b|英尺|フィート"), "' ")
            .replace(Regex("(?i)\\s*\\b(?:inches|inch|in|pulgadas|pulgada|pulg|pouces|pouce|zoll|polegadas|polegada|cali|pollici|pollice)\\b|英寸|インチ"), "\"")
            .replace(Regex("\\s+"), " ")
            .trim()

        // 4. Match metric first, then feet+inch or inch+fraction
        val metricRegex = Regex("""\d+(?:[.,]\d+)?\s*(?:mm|cm|m)\b""", RegexOption.IGNORE_CASE)
        val imperialRegex = Regex("""\d+(?:\.\d+)?'\s*(?:\d+(?:\s+\d+/\d+)?)?"?|\d+(?:\s+\d+/\d+|\.\d+)?"|\d+\s+\d+/\d+""")
        val metricMatch = metricRegex.find(dimText)
        val impMatch = if (metricMatch == null) imperialRegex.find(dimText) else null
        val chosenMatch = metricMatch ?: impMatch

        val extractedLength = when {
            metricMatch != null -> metricMatch.value.replace(",", ".").replace(Regex("\\s+"), " ").trim()
            impMatch != null -> {
                val rawDim = impMatch.value.trim()
                if (rawDim.endsWith("'") || rawDim.endsWith("\"")) rawDim else "$rawDim\""
            }
            else -> ""
        }

        var labelClean = if (chosenMatch != null) {
            dimText.removeRange(chosenMatch.range)
        } else {
            working
        }
            .replace(Regex("(?i)\\b(?:at|@|degrees?|grados|degrés|grad|graus|độ|stopni|gradi|miter|inglete|onglet|gehrung|bevel|bisel|square|escuadra|for|para|pour|für|cut|cortar|couper|long|de|à|a|na|da|数量|长度)\\b"), " ")
            .replace(Regex("\\s+"), " ")
            .trim(' ', '-', ',', '.', '"', '\'', '：', ':')

        if (labelClean.isBlank()) {
            labelClean = "Voice Cut"
        } else {
            labelClean = labelClean.replaceFirstChar { it.uppercase() }
        }

        return ParsedVoiceCut(
            label = labelClean,
            length = extractedLength,
            qty = qty,
            angle = angle
        )
    }
}
