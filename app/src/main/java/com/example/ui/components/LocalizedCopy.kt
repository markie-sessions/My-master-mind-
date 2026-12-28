package com.example.ui.components

import com.example.model.AppCopy
import com.example.model.UiLang

fun tr(english: String): String = AppCopy.t(english, UiLang.code)

fun tr(english: String, langCode: String): String = AppCopy.t(english, langCode)
