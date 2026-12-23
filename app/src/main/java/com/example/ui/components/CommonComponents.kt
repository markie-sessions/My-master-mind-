package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.example.model.CrewCutSheet
import com.example.model.Localization
import com.example.model.MaterialEstimator
import com.example.model.Phase1UiCopy
import com.example.model.PriceBook
import com.example.model.TapeMeasureParser
import com.example.model.ToolId
import com.example.ui.theme.MastermindColors
import com.example.util.PrintAndShare
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

val LocalSendToCrewQr = compositionLocalOf<((title: String, answerPlain: String, noteText: String?) -> Unit)?> { null }
val LocalSendCutSheetToCrewQr = compositionLocalOf<((CrewCutSheet) -> Unit)?> { null }
val LocalSyncTakeoffToProject = compositionLocalOf<((sourceTitle: String, lines: List<Pair<String, String>>, cutSheet: CrewCutSheet?) -> Unit)?> { null }
val LocalPriceBook = compositionLocalOf { PriceBook() }
val LocalPinnedTools = compositionLocalOf<Set<ToolId>> { emptySet() }
val LocalTogglePinTool = compositionLocalOf<((ToolId) -> Unit)?> { null }
val LocalLanguageCode = compositionLocalOf { "en" }

data class StyledAnswer(
    val styled: AnnotatedString,
    val plain: String
)

class AnswerBuilder {
    private val builder = AnnotatedString.Builder()
    private val plainSb = StringBuilder()

    fun text(str: String): AnswerBuilder {
        builder.append(str)
        plainSb.append(str)
        return this
    }

    fun bold(str: String): AnswerBuilder {
        builder.withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MastermindColors.Ink)) {
            append(str)
        }
        plainSb.append(str)
        return this
    }

    fun accent(str: String): AnswerBuilder {
        builder.withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MastermindColors.Accent, fontSize = 19.sp)) {
            append(str)
        }
        plainSb.append(str)
        return this
    }

    fun alt(str: String): AnswerBuilder {
        builder.withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MastermindColors.Accent2)) {
            append(str)
        }
        plainSb.append(str)
        return this
    }

    fun warn(str: String): AnswerBuilder {
        builder.withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MastermindColors.CoralError)) {
            append(str)
        }
        plainSb.append(str)
        return this
    }

    fun newline(): AnswerBuilder {
        builder.append("\n")
        plainSb.append("\n")
        return this
    }

    fun build(): StyledAnswer = StyledAnswer(builder.toAnnotatedString(), plainSb.toString().trim())
}

fun styledAnswer(block: AnswerBuilder.() -> Unit): StyledAnswer = AnswerBuilder().apply(block).build()

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ToolCard(
    tool: ToolId,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    isSpanish: Boolean,
    answerPlain: String? = null,
    noteText: String? = null,
    onAddToBasket: ((String, String) -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val context = LocalContext.current
    val sendToCrewQr = LocalSendToCrewQr.current
    val pinnedTools = LocalPinnedTools.current
    val togglePinTool = LocalTogglePinTool.current
    val langCode = LocalLanguageCode.current
    val isPinned = tool in pinnedTools
    val title = Localization.toolTitle(tool, langCode)
    val sub = Localization.toolSub(tool, langCode)

    var copiedFlag by remember { mutableStateOf(false) }
    var addedFlag by remember { mutableStateOf(false) }
    var showInlineCheck by remember { mutableStateOf(false) }

    LaunchedEffect(copiedFlag) {
        if (copiedFlag) {
            delay(1600)
            copiedFlag = false
        }
    }
    LaunchedEffect(addedFlag) {
        if (addedFlag) {
            delay(1600)
            addedFlag = false
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp)
            .testTag("tool_card_${tool.name.lowercase()}"),
        shape = RoundedCornerShape(14.dp),
        color = MastermindColors.Card,
        border = BorderStroke(1.dp, if (isExpanded) MastermindColors.Accent.copy(alpha = 0.55f) else MastermindColors.Line)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clickable(onClick = onToggleExpand)
                    .testTag("tool_header_${tool.name.lowercase()}"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MastermindColors.Ink
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = sub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MastermindColors.Muted
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (togglePinTool != null) {
                        IconButton(
                            onClick = { togglePinTool(tool) },
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("pin_tool_${tool.name.lowercase()}")
                        ) {
                            Icon(
                                imageVector = if (isPinned) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = Phase1UiCopy.pinToolDesc(title, isPinned, langCode),
                                tint = if (isPinned) MastermindColors.Accent else MastermindColors.Muted
                            )
                        }
                    }
                    Text(
                        text = if (isExpanded) "▾" else "▸",
                        color = MastermindColors.Accent,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    content()

                    if (!answerPlain.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val txt = "$title — My Mastermind\n$answerPlain"
                                    PrintAndShare.copyToClipboard(context, title, txt, "Copied — ready to text")
                                    copiedFlag = true
                                },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("copy_${tool.name.lowercase()}"),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, MastermindColors.Line),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = MastermindColors.InputBg,
                                    contentColor = MastermindColors.Ink
                                )
                            ) {
                                Text(
                                    text = if (copiedFlag) "✅ Copied — ready to text" else Localization.btn("📋 Copy list to text", langCode),
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            if (tool.supportsBasketAndCheck && onAddToBasket != null) {
                                OutlinedButton(
                                    onClick = {
                                        onAddToBasket(tool.titleEn, answerPlain)
                                        addedFlag = true
                                    },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("basket_${tool.name.lowercase()}"),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, MastermindColors.Line),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = MastermindColors.InputBg,
                                        contentColor = MastermindColors.Ink
                                    )
                                ) {
                                    Text(
                                        text = if (addedFlag) "✅ In the basket" else Localization.btn("🧺 Add to Basket", langCode),
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                OutlinedButton(
                                    onClick = { showInlineCheck = !showInlineCheck },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("pqc_btn_${tool.name.lowercase()}"),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, MastermindColors.Accent),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Color.Transparent,
                                        contentColor = MastermindColors.Accent
                                    )
                                ) {
                                    Text(
                                        text = Localization.btn("🧾 Check a contractor’s number", langCode),
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (tool != ToolId.CREW_QR && sendToCrewQr != null) {
                                OutlinedButton(
                                    onClick = { sendToCrewQr(tool.titleEn, answerPlain, noteText) },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("crew_qr_send_${tool.name.lowercase()}"),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, MastermindColors.Accent2),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = MastermindColors.InputBg,
                                        contentColor = MastermindColors.Accent2
                                    )
                                ) {
                                    Text(
                                        text = Localization.btn("📲 Send to Crew QR", langCode),
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = showInlineCheck && tool.supportsBasketAndCheck) {
                            InlineQuoteCheckPanel(answerPlain = answerPlain)
                        }
                    }

                    if (!noteText.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = noteText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MastermindColors.Muted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineQuoteCheckPanel(answerPlain: String) {
    val pairs = remember(answerPlain) { MaterialEstimator.extractPairs(answerPlain) }
    var selectedIdx by remember(pairs) { mutableStateOf(0) }
    var quotedText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MastermindColors.InputBg)
            .border(1.dp, MastermindColors.Line, RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        if (pairs.isEmpty()) {
            Text("Run the tool first to compare quantities.", color = MastermindColors.Muted, fontSize = 14.sp)
        } else {
            val chosen = pairs.getOrElse(selectedIdx) { pairs.first() }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    SelectField(
                        label = "Quoted for",
                        options = pairs.map { "${formatCleanNum(it.qty)} ${it.unit} (our math)" },
                        selectedIndex = selectedIdx.coerceIn(0, pairs.lastIndex),
                        onSelect = { selectedIdx = it }
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    TapeMeasureField(
                        label = "Contractor's quantity",
                        value = quotedText,
                        onValueChange = { quotedText = it },
                        placeholder = "what he quoted",
                        isFeetField = false
                    )
                }
            }
            val qVal = TapeMeasureParser.parseOrZero(quotedText, false)
            val verdict = MaterialEstimator.judgeInlineQuote(chosen.qty, chosen.unit, qVal)
            if (verdict != null) {
                val (status, isOk, top) = verdict
                val color = when (status) {
                    "IN RANGE" -> MastermindColors.Accent2
                    "WELL ABOVE RANGE" -> MastermindColors.CoralError
                    else -> MastermindColors.Accent
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = color, fontWeight = FontWeight.Bold)) { append(status) }
                        append(" — he quoted ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("${formatCleanNum(qVal)} ${chosen.unit}") }
                        append("; our math says ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("${formatCleanNum(chosen.qty)} ${chosen.unit}") }
                        append(" with waste figured in (fair top ≈ ${formatCleanNum(top)}).")
                    },
                    color = MastermindColors.Ink,
                    fontSize = 14.5.sp
                )
            }
        }
    }
}

private fun formatCleanNum(v: Double): String {
    val r = (v * 100.0).roundToInt() / 100.0
    return if (r % 1.0 == 0.0) r.toInt().toString() else r.toString()
}

@Composable
fun AnswerDisplay(answer: StyledAnswer, modifier: Modifier = Modifier) {
    Text(
        text = answer.styled,
        style = MaterialTheme.typography.bodyLarge,
        color = MastermindColors.Ink,
        modifier = modifier.padding(top = 10.dp)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InputRow(content: @Composable () -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        content()
    }
}

@Composable
fun TapeMeasureField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isFeetField: Boolean = false,
    placeholder: String = "",
    testTagName: String = ""
) {
    Column(modifier = modifier.widthIn(min = 110.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MastermindColors.Muted,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = { raw ->
                onValueChange(raw)
            },
            singleLine = true,
            placeholder = if (placeholder.isNotEmpty()) {
                { Text(placeholder, color = MastermindColors.Muted.copy(alpha = 0.6f), fontSize = 14.sp) }
            } else null,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    val parsed = TapeMeasureParser.parseMeasure(value, isFeetField)
                    if (parsed != null && ("/" in value || "'" in value)) {
                        val clean = ((parsed * 10000.0).roundToInt() / 10000.0)
                        onValueChange(if (clean % 1.0 == 0.0) clean.toInt().toString() else clean.toString())
                    }
                }
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MastermindColors.InputBg,
                unfocusedContainerColor = MastermindColors.InputBg,
                focusedBorderColor = MastermindColors.Accent,
                unfocusedBorderColor = MastermindColors.Line,
                focusedTextColor = MastermindColors.Ink,
                unfocusedTextColor = MastermindColors.Ink,
                cursorColor = MastermindColors.Accent
            ),
            shape = RoundedCornerShape(9.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .onFocusChanged { focusState ->
                    if (!focusState.isFocused && ("/" in value || "'" in value)) {
                        val parsed = TapeMeasureParser.parseMeasure(value, isFeetField)
                        if (parsed != null) {
                            val clean = ((parsed * 10000.0).roundToInt() / 10000.0)
                            onValueChange(if (clean % 1.0 == 0.0) clean.toInt().toString() else clean.toString())
                        }
                    }
                }
                .let { if (testTagName.isNotEmpty()) it.testTag(testTagName) else it }
        )
    }
}

@Composable
fun SelectField(
    label: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    testTagName: String = ""
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier.widthIn(min = 130.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MastermindColors.Muted,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(MastermindColors.InputBg)
                    .border(1.dp, if (expanded) MastermindColors.Accent else MastermindColors.Line, RoundedCornerShape(9.dp))
                    .clickable { expanded = true }
                    .padding(horizontal = 12.dp, vertical = 14.dp)
                    .let { if (testTagName.isNotEmpty()) it.testTag(testTagName) else it },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = options.getOrElse(selectedIndex) { "" },
                    color = MastermindColors.Ink,
                    fontSize = 15.sp,
                    modifier = Modifier.weight(1f)
                )
                Text("▾", color = MastermindColors.Accent, fontSize = 16.sp)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(MastermindColors.Card)
            ) {
                options.forEachIndexed { idx, opt ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = opt,
                                color = if (idx == selectedIndex) MastermindColors.Accent else MastermindColors.Ink,
                                fontWeight = if (idx == selectedIndex) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            onSelect(idx)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BlueprintCanvasBox(
    aspectRatio: Float = 760f / 320f,
    modifier: Modifier = Modifier,
    onDraw: DrawScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatio)
            .clip(RoundedCornerShape(10.dp))
            .background(MastermindColors.InputBg)
            .border(1.dp, MastermindColors.Line, RoundedCornerShape(10.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize(), onDraw = onDraw)
    }
}

fun makeTextPaint(
    colorInt: Int = android.graphics.Color.parseColor("#F2F0EB"),
    textSizePx: Float = 26f,
    bold: Boolean = true,
    align: Paint.Align = Paint.Align.CENTER
): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = colorInt
    textSize = textSizePx
    typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
    textAlign = align
}
