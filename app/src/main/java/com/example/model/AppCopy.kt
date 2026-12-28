package com.example.model

import java.util.concurrent.ConcurrentHashMap

/**
 * Offline English-source lookup for calculator screens, Job Hub, Plans, Academy,
 * shared chrome, and PDF copy. Translations live in classpath JSON so the
 * language switcher never needs a network call.
 */
object AppCopy {
    val LANGS = listOf("en", "es", "fr", "de", "pt", "vi", "zh", "tl", "pl", "it", "ja")

    private val maps = ConcurrentHashMap<String, Map<String, String>>()
    private val phraseIndex = ConcurrentHashMap<String, List<String>>()

    fun t(english: String, langCode: String): String {
        if (english.isEmpty() || langCode == "en" || langCode.isBlank()) return english
        val table = tableFor(langCode)
        table[english]?.let { return it }
        return replacePhrases(english, langCode, table)
    }

    fun hasExact(english: String, langCode: String): Boolean {
        if (langCode == "en") return true
        return tableFor(langCode).containsKey(english)
    }

    fun keys(langCode: String = "es"): Set<String> = tableFor(langCode).keys

    fun missingKeys(langCode: String): List<String> {
        if (langCode == "en") return emptyList()
        val en = tableFor("en")
        val other = tableFor(langCode)
        return en.keys.filter { it !in other }.sorted()
    }

    fun englishLeaks(langCode: String): List<String> {
        if (langCode == "en") return emptyList()
        val table = tableFor(langCode)
        return table.entries
            .filter { (en, tr) ->
                tr == en && looksTranslatable(en)
            }
            .map { it.key }
            .sorted()
    }

    private fun looksTranslatable(en: String): Boolean {
        if (en.length < 4) return false
        if (!en.any { it.isLetter() }) return false
        // Keep unit tokens, product codes, and numeric specs identical.
        val unitish = Regex(
            """^[\d./×xX\s"'″′\-]+(ft|in|yd|mm|cm|m|lb|lbs|oz|psf|DFU|BTU|VA|o\.c\.|OC)?$""",
            RegexOption.IGNORE_CASE
        )
        if (unitish.matches(en.trim())) return false
        if (en.matches(Regex("""^[A-Z0-9_]+$"""))) return false
        if (en.matches(Regex("""^R-\d+$"""))) return false
        return en.any { it.isLowerCase() } || en.contains(' ')
    }

    private fun tableFor(langCode: String): Map<String, String> {
        val code = if (langCode in LANGS) langCode else "en"
        return maps.getOrPut(code) { loadTable(code) }
    }

    private fun loadTable(langCode: String): Map<String, String> {
        val stream = AppCopy::class.java.classLoader
            ?.getResourceAsStream("i18n/$langCode.json")
        val raw = when {
            stream != null -> stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            else -> {
                val candidates = listOf(
                    java.io.File("app/src/main/resources/i18n/$langCode.json"),
                    java.io.File("src/main/resources/i18n/$langCode.json")
                )
                val file = candidates.firstOrNull { it.isFile } ?: return emptyMap()
                file.readText(Charsets.UTF_8)
            }
        }
        return parseFlatJsonObject(raw)
    }

    private fun replacePhrases(english: String, langCode: String, table: Map<String, String>): String {
        val phrases = phraseIndex.getOrPut(langCode) {
            table.keys
                .filter { phrase ->
                    phrase.length >= 4 && (phrase.contains(' ') || phrase.any { !it.isLetterOrDigit() && it != ' ' } || phrase.length >= 8)
                }
                .sortedByDescending { it.length }
        }
        var out = english
        for (phrase in phrases) {
            if (phrase in out) {
                val translated = table[phrase] ?: continue
                if (translated != phrase) {
                    out = out.replace(phrase, translated)
                }
            }
        }
        return out
    }

    /**
     * Minimal JSON object parser for `{ "en source": "translation", ... }`.
     * Avoids adding a JSON dependency to unit tests.
     */
    internal fun parseFlatJsonObject(raw: String): Map<String, String> {
        val out = linkedMapOf<String, String>()
        var i = 0
        val n = raw.length
        fun skipWs() {
            while (i < n && raw[i].isWhitespace()) i++
        }
        fun parseString(): String {
            skipWs()
            require(i < n && raw[i] == '"') { "Expected string at $i" }
            i++
            val sb = StringBuilder()
            while (i < n) {
                val c = raw[i++]
                when (c) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (i >= n) break
                        when (val e = raw[i++]) {
                            '"', '\\', '/' -> sb.append(e)
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                val hex = raw.substring(i, (i + 4).coerceAtMost(n))
                                i += 4
                                sb.append(hex.toInt(16).toChar())
                            }
                            else -> sb.append(e)
                        }
                    }
                    else -> sb.append(c)
                }
            }
            error("Unterminated JSON string")
        }
        skipWs()
        if (i < n && raw[i] == '{') i++
        while (i < n) {
            skipWs()
            if (i < n && raw[i] == '}') break
            if (i < n && raw[i] == ',') {
                i++
                continue
            }
            val key = parseString()
            skipWs()
            if (i < n && raw[i] == ':') i++
            val value = parseString()
            out[key] = value
        }
        return out
    }
}
