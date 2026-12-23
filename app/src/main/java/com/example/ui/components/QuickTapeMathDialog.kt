package com.example.ui.components

import android.content.Intent
import android.graphics.Bitmap
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.InviteQrMode
import com.example.model.Phase1UiCopy
import com.example.model.TapeMeasureParser
import com.example.model.formatNumber
import com.example.ui.calculators.formatSixteenth
import com.example.ui.theme.MastermindColors
import com.example.util.PrintAndShare
import com.example.util.QrCodeUtils
import kotlin.math.abs

data class TapeEvalResult(
    val valueInches: Double?,
    val formattedTape: String,
    val formattedDecimalIn: String,
    val formattedFeet: String,
    val normalizedExpr: String,
    val error: String? = null
)

object TapeSpeechEngine {
    private val wordNumbers = mapOf(
        "zero" to "0", "one" to "1", "two" to "2", "three" to "3", "four" to "4",
        "five" to "5", "six" to "6", "seven" to "7", "eight" to "8", "nine" to "9",
        "ten" to "10", "eleven" to "11", "twelve" to "12", "thirteen" to "13",
        "fourteen" to "14", "fifteen" to "15", "sixteen" to "16", "seventeen" to "17",
        "eighteen" to "18", "nineteen" to "19", "twenty" to "20", "thirty" to "30",
        "forty" to "40", "fifty" to "50", "sixty" to "60", "seventy" to "70",
        "eighty" to "80", "ninety" to "90"
    )

    fun normalizeSpokenMath(raw: String): String {
        var s = raw.trim().lowercase()
        if (s.isEmpty()) return ""

        // Spoken fraction compounds before number replacement
        val fracReplacements = listOf(
            Regex("\\band a half\\b") to "1/2",
            Regex("\\ba half\\b") to "1/2",
            Regex("\\band a quarter\\b") to "1/4",
            Regex("\\ba quarter\\b") to "1/4",
            Regex("\\bthree quarters\\b") to "3/4",
            Regex("\\b(\\d+)\\s+(sixteenths|sixteenth)\\b") to "$1/16",
            Regex("\\b(\\d+)\\s+(eighths|eighth)\\b") to "$1/8",
            Regex("\\b(\\d+)\\s+(quarters|quarter|fourths|fourth)\\b") to "$1/4",
            Regex("\\b(\\d+)\\s+(halves|half)\\b") to "$1/2",
            Regex("\\bhalf\\b") to "1/2"
        )

        // Replace basic number words first
        wordNumbers.forEach { (word, digit) ->
            s = s.replace(Regex("\\b$word\\b"), digit)
        }
        // Combine tens + ones like "20 4" -> "24" (skip when ones starts a fraction like "20 3/8" or "20 3 eighths")
        s = s.replace(Regex("\\b([2-9]0)\\s+([1-9])\\b(?!\\s*(?:/|sixteenths?|eighths?|quarters?|fourths?|halves?|half\\b))")) { m ->
            val sum = m.groupValues[1].toInt() + m.groupValues[2].toInt()
            sum.toString()
        }

        // Handle spoken fractions like "3 eighths" after word->digit conversion
        fracReplacements.forEach { (pattern, rep) ->
            s = s.replace(pattern, rep)
        }

        // Strip filler "and" between inches and fractions ("7 and 3/8" -> "7 3/8")
        s = s.replace(Regex("\\band\\b"), " ")

        // Replace units & math operators
        s = s.replace(Regex("\\b(feet|foot|ft)\\b"), "' ")
        s = s.replace(Regex("\\b(inches|inch|in)\\b"), "\" ")
        s = s.replace(Regex("\\b(plus|add)\\b"), " + ")
        s = s.replace(Regex("\\b(minus|subtract|take away|less)\\b"), " - ")
        s = s.replace(Regex("\\b(times|multiplied by|multiply by|x)\\b"), " * ")
        s = s.replace(Regex("\\b(divided by|divide by|over)\\b"), " / ")
        s = s.replace("−", "-").replace("×", "*").replace("÷", "/")
        s = s.replace(Regex("\\s+"), " ").trim()
        s = s.replace("' \"", "'").replace(" '", "'").replace(" \"", "\"")
        return s
    }

    private fun parseTapeOperandInches(token: String): Double? {
        val t = token.trim()
        if (t.isEmpty()) return null
        if ("'" in t) {
            return TapeMeasureParser.parseMeasure(t, isFeetField = true)?.times(12.0)
        }
        val cleaned = t.replace("\"", "").replace("\u2033", "").trim()
        return TapeMeasureParser.parseMeasure(cleaned, isFeetField = false)
    }

    fun evaluate(rawInput: String): TapeEvalResult {
        val norm = normalizeSpokenMath(rawInput)
        if (norm.isBlank()) {
            return TapeEvalResult(null, "0\"", "0 in", "0 ft", "", null)
        }

        // Split binary or chained + - * / expressions (preserving fraction slashes inside numbers like 3/8)
        val tokens = mutableListOf<String>()
        val ops = mutableListOf<Char>()
        val current = StringBuilder()

        fun isFractionSlash(idx: Int): Boolean {
            val prevDigit = idx > 0 && norm[idx - 1].isDigit()
            val nextDigit = idx + 1 < norm.length && norm[idx + 1].isDigit()
            return prevDigit && nextDigit
        }

        var i = 0
        while (i < norm.length) {
            val ch = norm[i]
            val isExplicitOp = ch == '+' || ch == '*' ||
                (ch == '-' && i > 0 && norm[i - 1] == ' ') ||
                (ch == '/' && !isFractionSlash(i))
            val isTightSubOrDiv = (ch == '-' && i > 0 && norm[i - 1] != ' ' && !norm[i - 1].isWhitespace() &&
                !norm[i - 1].isDigit()) // avoid breaking 7-1/4
            if (isExplicitOp || isTightSubOrDiv) {
                val part = current.toString().trim()
                if (part.isNotEmpty()) {
                    tokens.add(part)
                    ops.add(ch)
                    current.clear()
                }
            } else {
                current.append(ch)
            }
            i++
        }
        val last = current.toString().trim()
        if (last.isNotEmpty()) tokens.add(last)

        if (tokens.isEmpty()) {
            return TapeEvalResult(null, "—", "—", "—", norm, "Enter a tape measure like 14' 7 3/8\" − 5' 9 7/8\"")
        }

        // Parse all numeric operands first, then evaluate with standard precedence (* and / before + and -).
        val values = mutableListOf<Double>()
        val firstVal = parseTapeOperandInches(tokens[0])
            ?: return TapeEvalResult(null, "—", "—", "—", norm, "Check measurement format: \"${tokens[0]}\"")
        values.add(firstVal)

        val validOps = mutableListOf<Char>()
        for (opIdx in ops.indices) {
            val rightRaw = tokens.getOrNull(opIdx + 1) ?: break
            val op = ops[opIdx]
            val rightVal = if (op == '*' || op == '/') {
                if ("'" in rightRaw || "\"" in rightRaw) {
                    parseTapeOperandInches(rightRaw)
                } else {
                    TapeMeasureParser.parseMeasure(rightRaw, isFeetField = false)
                }
            } else {
                parseTapeOperandInches(rightRaw)
            } ?: return TapeEvalResult(null, "—", "—", "—", norm, "Check measurement format: \"$rightRaw\"")
            validOps.add(op)
            values.add(rightVal)
        }

        // Pass 1: multiplication and division left-to-right
        val reducedVals = mutableListOf<Double>()
        val reducedOps = mutableListOf<Char>()
        var currentVal = values[0]
        for (idx in validOps.indices) {
            val op = validOps[idx]
            val nextVal = values[idx + 1]
            if (op == '*' || op == '/') {
                currentVal = if (op == '*') {
                    currentVal * nextVal
                } else {
                    if (abs(nextVal) > 1e-9) currentVal / nextVal else {
                        return TapeEvalResult(null, "—", "—", "—", norm, "Cannot divide by zero")
                    }
                }
            } else {
                reducedVals.add(currentVal)
                reducedOps.add(op)
                currentVal = nextVal
            }
        }
        reducedVals.add(currentVal)

        // Pass 2: addition and subtraction left-to-right
        var acc = reducedVals[0]
        for (idx in reducedOps.indices) {
            acc = when (reducedOps[idx]) {
                '+' -> acc + reducedVals[idx + 1]
                '-' -> acc - reducedVals[idx + 1]
                else -> acc
            }
        }

        val sign = if (acc < 0) "-" else ""
        val absVal = abs(acc)
        return TapeEvalResult(
            valueInches = acc,
            formattedTape = "$sign${formatSixteenth(absVal)}",
            formattedDecimalIn = "${formatNumber(acc, 3)} in",
            formattedFeet = "${formatNumber(acc / 12.0, 3)} ft",
            normalizedExpr = norm,
            error = null
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickTapeMathDialog(
    onDismiss: () -> Unit,
    onSendToCrewQr: (title: String, answerPlain: String, noteText: String?) -> Unit
) {
    val context = LocalContext.current
    val langCode = LocalLanguageCode.current
    val speechAvailable = remember(context) { SpeechRecognizer.isRecognitionAvailable(context) }
    var exprTxt by rememberSaveable { mutableStateOf("14' 7 3/8\" - 5' 9 7/8\"") }
    var voiceNotice by remember(langCode, speechAvailable) {
        mutableStateOf<String?>(
            if (speechAvailable) Phase1UiCopy.text("VOICE_BEST_EFFORT_NOTE", langCode)
            else Phase1UiCopy.text("VOICE_UNAVAILABLE_NOTE", langCode)
        )
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spoken = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            ?.trim()
        if (!spoken.isNullOrBlank()) {
            exprTxt = TapeSpeechEngine.normalizeSpokenMath(spoken)
            voiceNotice = "${Phase1UiCopy.text("VOICE_HEARD", langCode)} \"$spoken\""
        }
    }

    val eval = remember(exprTxt) { TapeSpeechEngine.evaluate(exprTxt) }
    val localizedError = remember(eval.error, langCode) {
        val raw = eval.error ?: return@remember null
        when {
            raw == "Cannot divide by zero" -> Phase1UiCopy.text("TAPE_DIV_ZERO_ERR", langCode)
            raw.startsWith("Check measurement format:") ->
                raw.replace("Check measurement format:", Phase1UiCopy.text("TAPE_FMT_ERR", langCode))
            raw.startsWith("Enter a tape measure like") -> Phase1UiCopy.text("TAPE_ENTER_HINT", langCode)
            else -> raw
        }
    }

    fun appendToken(tok: String) {
        exprTxt = if (exprTxt.isBlank()) tok else exprTxt + tok
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .widthIn(max = 560.dp)
                .testTag("quick_tape_math_dialog"),
            shape = RoundedCornerShape(18.dp),
            color = MastermindColors.Card,
            border = BorderStroke(1.5.dp, MastermindColors.Accent)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            Phase1UiCopy.text("TAPE_TITLE", langCode),
                            color = MastermindColors.Accent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                        Text(
                            Phase1UiCopy.text("TAPE_SUB", langCode),
                            color = MastermindColors.Muted,
                            fontSize = 12.sp
                        )
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("quick_tape_close_btn"),
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, MastermindColors.Line)
                    ) {
                        Text(
                            Phase1UiCopy.text("CLOSE_BTN", langCode),
                            color = MastermindColors.Ink,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Readout Display Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MastermindColors.InputBg,
                    border = BorderStroke(1.2.dp, if (localizedError == null) MastermindColors.Accent2 else MastermindColors.CoralError)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        if (localizedError != null) {
                            Text(
                                localizedError,
                                color = MastermindColors.CoralError,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        } else {
                            Text(
                                text = eval.formattedTape,
                                color = MastermindColors.Accent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 30.sp,
                                modifier = Modifier.testTag("quick_tape_result_txt")
                            )
                            Text(
                                text = "${eval.formattedDecimalIn}  ·  ${eval.formattedFeet}",
                                color = MastermindColors.Accent2,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = exprTxt,
                    onValueChange = { exprTxt = it },
                    label = { Text(Phase1UiCopy.text("TAPE_EXPR_LBL", langCode)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MastermindColors.InputBg,
                        unfocusedContainerColor = MastermindColors.InputBg,
                        focusedBorderColor = MastermindColors.Accent,
                        unfocusedBorderColor = MastermindColors.Line,
                        focusedTextColor = MastermindColors.Ink,
                        unfocusedTextColor = MastermindColors.Ink
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_tape_expr_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Speak + Clear + Backspace row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (!speechAvailable) {
                                voiceNotice = Phase1UiCopy.text("VOICE_UNAVAILABLE_NOTE", langCode)
                                return@Button
                            }
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                                putExtra(RecognizerIntent.EXTRA_PROMPT, Phase1UiCopy.text("VOICE_PROMPT_EX", langCode))
                            }
                            runCatching { speechLauncher.launch(intent) }
                                .onFailure {
                                    voiceNotice = Phase1UiCopy.text("VOICE_FAILED_NOTE", langCode)
                                }
                        },
                        shape = RoundedCornerShape(9.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MastermindColors.Accent2,
                            contentColor = MastermindColors.Accent2DarkInk
                        ),
                        modifier = Modifier
                            .weight(1.4f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("quick_tape_voice_btn")
                    ) {
                        Text(
                            Phase1UiCopy.text("SPEAK_TAPE_BTN", langCode),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            if (exprTxt.isNotEmpty()) exprTxt = exprTxt.dropLast(1)
                        },
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, MastermindColors.Line),
                        modifier = Modifier.weight(0.6f).defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("⌫", color = MastermindColors.Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            exprTxt = ""
                            voiceNotice = if (speechAvailable) Phase1UiCopy.text("VOICE_BEST_EFFORT_NOTE", langCode) else null
                        },
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, MastermindColors.CoralError.copy(alpha = 0.6f)),
                        modifier = Modifier.weight(0.7f).defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(
                            Phase1UiCopy.text("CLEAR_BTN", langCode),
                            color = MastermindColors.CoralError,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (!voiceNotice.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(voiceNotice!!, color = MastermindColors.Muted, fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Gloves-on quick fraction keys
                Text(
                    Phase1UiCopy.text("FRACTIONS_HDR", langCode),
                    color = MastermindColors.Muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("1/16", "1/8", "1/4", "3/8", "1/2", "5/8", "3/4", "7/8").forEach { frac ->
                        OutlinedButton(
                            onClick = { appendToken(" $frac") },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MastermindColors.Accent.copy(alpha = 0.6f)),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(frac, color = MastermindColors.Accent, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Gloves-on Feet/Inches & Operators
                Text(
                    Phase1UiCopy.text("OPERATORS_HDR", langCode),
                    color = MastermindColors.Muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("' " to "'", "\" " to "\"", " + " to "+", " - " to "−", " * " to "×", " / " to "÷").forEach { (tok, lbl) ->
                        Button(
                            onClick = { appendToken(tok) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MastermindColors.InputBg,
                                contentColor = MastermindColors.Ink
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(lbl, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = {
                            if (eval.error == null) {
                                val titleCopy = Phase1UiCopy.text("TAPE_TITLE", langCode)
                                PrintAndShare.copyToClipboard(
                                    context,
                                    titleCopy,
                                    "${eval.normalizedExpr} = ${eval.formattedTape} (${eval.formattedDecimalIn})",
                                    "${Phase1UiCopy.text("COPIED_WORD", langCode)} ${eval.formattedTape}"
                                )
                            }
                        },
                        enabled = eval.error == null && eval.valueInches != null,
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, MastermindColors.Line),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(
                            Phase1UiCopy.text("COPY_RESULT_BTN", langCode),
                            color = MastermindColors.Ink,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = {
                            if (eval.error == null && eval.valueInches != null) {
                                onDismiss()
                                onSendToCrewQr(
                                    Phase1UiCopy.text("TAPE_CUT_CHECK", langCode),
                                    "${eval.formattedTape}\n${eval.normalizedExpr} (${eval.formattedDecimalIn})",
                                    Phase1UiCopy.text("TAPE_QR_NOTE", langCode)
                                )
                            }
                        },
                        enabled = eval.error == null && eval.valueInches != null,
                        shape = RoundedCornerShape(9.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MastermindColors.Accent,
                            contentColor = MastermindColors.AccentDarkInk
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("quick_tape_send_qr_btn")
                    ) {
                        Text(Phase1UiCopy.text("SEND_QR_BTN", langCode), fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
fun InviteAppQrDialog(
    mode: InviteQrMode = InviteQrMode.GENERAL,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val langCode = LocalLanguageCode.current
    val shareLink = remember(context) {
        "https://play.google.com/store/apps/details?id=${context.packageName}"
    }
    val qrBmp: Bitmap? = remember(shareLink) { QrCodeUtils.generateQrBitmap(shareLink, 520) }

    val titleTxt = when (mode) {
        InviteQrMode.CREW -> Phase1UiCopy.text("CREW_QR_INVITE_TITLE", langCode)
        InviteQrMode.CLASS -> Phase1UiCopy.text("CLASS_QR_INVITE_TITLE", langCode)
        InviteQrMode.GENERAL -> Phase1UiCopy.text("SHARE_APP_QR_TITLE", langCode)
    }
    val subTxt = when (mode) {
        InviteQrMode.CREW -> Phase1UiCopy.text("CREW_QR_INVITE_SUB", langCode)
        InviteQrMode.CLASS -> Phase1UiCopy.text("CLASS_QR_INVITE_SUB", langCode)
        InviteQrMode.GENERAL -> Phase1UiCopy.text("SHARE_APP_QR_SUB", langCode)
    }
    val sharePrefix = when (mode) {
        InviteQrMode.CREW -> Phase1UiCopy.text("CREW_QR_INVITE_SHARE_MSG", langCode)
        InviteQrMode.CLASS -> Phase1UiCopy.text("CLASS_QR_INVITE_SHARE_MSG", langCode)
        InviteQrMode.GENERAL -> Phase1UiCopy.text("SHARE_APP_QR_SUB", langCode)
    }
    val dialogTag = when (mode) {
        InviteQrMode.CREW -> "crew_invite_qr_dialog"
        InviteQrMode.CLASS -> "class_invite_qr_dialog"
        InviteQrMode.GENERAL -> "invite_app_qr_dialog"
    }
    val accentBorder = when (mode) {
        InviteQrMode.CREW -> MastermindColors.Accent
        InviteQrMode.CLASS -> MastermindColors.BlueprintBlue
        InviteQrMode.GENERAL -> MastermindColors.Accent2
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
                .widthIn(max = 460.dp)
                .testTag(dialogTag),
            shape = RoundedCornerShape(18.dp),
            color = MastermindColors.Card,
            border = BorderStroke(1.5.dp, accentBorder)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = titleTxt,
                    color = accentBorder,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subTxt,
                    color = MastermindColors.Muted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))

                if (qrBmp != null) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(210.dp)
                    ) {
                        Image(
                            bitmap = qrBmp.asImageBitmap(),
                            contentDescription = titleTxt,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        val msg = buildString {
                            appendLine(sharePrefix)
                            appendLine(shareLink)
                        }
                        PrintAndShare.shareText(context, titleTxt, msg)
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MastermindColors.Accent,
                        contentColor = MastermindColors.AccentDarkInk
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("invite_share_text_btn")
                ) {
                    Text(Phase1UiCopy.text("SHARE_APP_TEXT_BTN", langCode), fontWeight = FontWeight.ExtraBold)
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MastermindColors.Line),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("invite_qr_close_btn")
                ) {
                    Text(Phase1UiCopy.text("DONE_BTN", langCode), color = MastermindColors.Ink, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
