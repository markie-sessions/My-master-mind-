package com.example.model

/**
 * Process-wide language for non-composable builders (calculator answers, PDFs).
 * MastermindApp keeps this in sync with the in-app 11-language switcher.
 */
object UiLang {
    @Volatile
    var code: String = "en"
}
