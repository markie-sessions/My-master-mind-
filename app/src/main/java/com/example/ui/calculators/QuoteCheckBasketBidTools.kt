package com.example.ui.calculators

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.platform.testTag
import com.example.model.BasketItem
import com.example.model.CompanyProfile
import com.example.model.Localization
import com.example.model.PriceBook
import com.example.model.ProLimits
import com.example.model.SavedProject
import com.example.model.TapeMeasureParser
import com.example.model.ToolId
import com.example.model.ceilDiv
import com.example.model.formatInt
import com.example.model.formatNumber
import com.example.ui.components.AnswerDisplay
import com.example.ui.components.InputRow
import com.example.ui.components.LocalProAccess
import com.example.ui.components.SelectField
import com.example.ui.components.TapeMeasureField
import com.example.ui.components.ToolCard
import com.example.ui.components.styledAnswer
import com.example.ui.theme.MastermindColors
import com.example.util.PrintAndShare
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

/* ==================== 1. QUOTE CHECK — FOR HOMEOWNERS ==================== */

private data class QcJobSpec(
    val key: String,
    val label: String,
    val unit: String,
    val cat: Double,
    val ask: (String, String) -> String
)

private val QC_SPECS = listOf(
    QcJobSpec("concrete", "Concrete slab — cubic yards", "cubic yards", 1.15) { q, e ->
        "Can you walk me through how you got $q yards? I got $e with waste. Is there a thickened edge or extra footing I missed?"
    },
    QcJobSpec("drywall", "Drywall — sheets for a room", "sheets", 1.12) { _, e ->
        "Did you subtract the doors and windows? I got $e sheets with waste."
    },
    QcJobSpec("paint", "Paint — gallons for a room", "gallons", 1.15) { _, e ->
        "Is this 2 coats over primer? I got about $e gallons for the coats."
    },
    QcJobSpec("flooring", "Flooring — sq ft", "sq ft", 1.12) { _, e ->
        "Is the waste figured at the standard rate for the lay pattern? I got $e sq ft with waste."
    },
    QcJobSpec("fence", "Fence — posts", "posts", 1.10) { _, e ->
        "How did the post count come out? I got $e posts at the spacing on the quote."
    },
    QcJobSpec("roofing", "Roofing — squares of shingles", "squares", 1.15) { _, e ->
        "Does that square count include waste, starter and ridge cap? I got about $e squares for this roof."
    },
    QcJobSpec("siding", "Siding — squares", "squares", 1.15) { _, e ->
        "Did you deduct the doors and windows? I got about $e squares of siding."
    },
    QcJobSpec("insulation", "Insulation — sq ft of wall", "sq ft", 1.12) { _, e ->
        "What R-value is that figured at? I got $e sq ft of wall to cover."
    },
    QcJobSpec("deck", "Deck — decking boards", "boards", 1.12) { _, e ->
        "How did the board count come out? I got $e boards across that width with waste."
    }
)

@Composable
fun QuoteCheckHomeownerTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean
) {
    val context = LocalContext.current
    var typeIdx by rememberSaveable { mutableIntStateOf(0) }
    var lTxt by rememberSaveable { mutableStateOf("20") }
    var wTxt by rememberSaveable { mutableStateOf("12") }
    var hTxt by rememberSaveable { mutableStateOf("8") }
    var tTxt by rememberSaveable { mutableStateOf("4") }
    var pitchTxt by rememberSaveable { mutableStateOf("6") }
    var doorsTxt by rememberSaveable { mutableStateOf("1") }
    var windowsTxt by rememberSaveable { mutableStateOf("2") }
    var coatsTxt by rememberSaveable { mutableStateOf("2") }
    var boxTxt by rememberSaveable { mutableStateOf("20") }
    var layIdx by rememberSaveable { mutableIntStateOf(0) }
    var spaceIdx by rememberSaveable { mutableIntStateOf(0) }
    var qtyTxt by rememberSaveable { mutableStateOf("5") }

    val layOpts = listOf("Straight lay (10% waste)", "Diagonal (15% waste)")
    val spaceOpts = listOf("8 ft (panels)", "6 ft (pickets)")

    val spec = QC_SPECS[typeIdx]
    val t = spec.key
    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val h = TapeMeasureParser.parseOrZero(hTxt, true)
    val thick = TapeMeasureParser.parseOrZero(tTxt, false)
    val pitch = TapeMeasureParser.parseOrZero(pitchTxt, false)
    val doors = TapeMeasureParser.parseOrZero(doorsTxt, false)
    val windows = TapeMeasureParser.parseOrZero(windowsTxt, false)
    val coats = max(1.0, TapeMeasureParser.parseOrZero(coatsTxt, false))
    val boxCov = max(1.0, TapeMeasureParser.parseOrZero(boxTxt, false))
    val isDiag = layIdx == 1
    val fenceSpace = if (spaceIdx == 0) 8.0 else 6.0
    val qty = TapeMeasureParser.parseOrZero(qtyTxt, false)

    var exact = 0.0
    var expected = 0.0
    var extra = ""
    var cat = spec.cat

    when (t) {
        "concrete" -> {
            exact = l * w * (thick / 12.0) / 27.0
            expected = exact * 1.10
        }
        "drywall" -> {
            val net = max(0.0, 2.0 * (l + w) * h - doors * 21.0 - windows * 15.0)
            exact = ceil(net / 32.0)
            expected = ceil(net * 1.10 / 32.0)
        }
        "paint" -> {
            val net = max(0.0, 2.0 * (l + w) * h - doors * 21.0 - windows * 15.0)
            exact = net / 350.0 * coats
            expected = exact
        }
        "flooring" -> {
            exact = l * w
            expected = exact * (if (isDiag) 1.15 else 1.10)
            val boxes = ceilDiv(expected, boxCov)
            extra = " That's $boxes boxes at ${boxCov.roundToInt()} sq ft a box."
            cat = if (isDiag) 1.15 else 1.12
        }
        "fence" -> {
            exact = (ceilDiv(l, fenceSpace) + 1).toDouble()
            expected = exact
            extra = " Post concrete at 2 bags a post would be ${(expected * 2).roundToInt()} bags."
        }
        "roofing" -> {
            val sf = sqrt(1.0 + (pitch / 12.0).pow(2))
            exact = l * w * sf / 100.0
            expected = exact * 1.10
        }
        "siding" -> {
            val net = max(0.0, 2.0 * (l + w) * h - doors * 21.0 - windows * 15.0)
            exact = net / 100.0
            expected = exact * 1.10
        }
        "insulation" -> {
            val net = max(0.0, 2.0 * (l + w) * h - doors * 21.0 - windows * 15.0)
            exact = net
            expected = exact
        }
        "deck" -> {
            exact = ceil((w * 12.0) / 5.625)
            expected = ceil(exact * 1.05)
            extra = " Boards laid across the $wTxt ft width, each $lTxt ft long."
        }
    }

    val low = expected * 0.95
    val high = expected * cat
    val fmt: (Double) -> String = { n ->
        if (t in listOf("drywall", "fence", "deck")) formatInt(n.roundToInt())
        else {
            val r = (n * 100.0).roundToInt() / 100.0
            if (r % 1.0 == 0.0) formatInt(r.toInt()) else formatNumber(r, 2)
        }
    }

    val hasValid = qty > 0.0 && exact > 0.0
    val (status, statusColor, msg) = when {
        !hasValid -> Triple("", MastermindColors.Muted, "")
        qty < high && qty >= low * 0.9 -> Triple("IN RANGE", MastermindColors.Accent2, "In range. This matches the math with normal waste.")
        qty < low * 0.9 -> Triple("UNDER THE MATH", MastermindColors.Accent, "Under the bare math. Worth one question — something may be left out (a coat, underlayment, waste), or the scope is smaller than you think.")
        qty <= high * 1.15 -> Triple("A LITTLE HIGH", MastermindColors.Accent, "A little high. Worth one question. Could be extra footing, tough access, or rounding.")
        else -> Triple("WELL ABOVE RANGE", MastermindColors.CoralError, "Well above range. Ask for a breakdown before you sign. Could still be legit if the site is tough.")
    }
    val askQuestion = if (hasValid && status != "IN RANGE") spec.ask(fmt(qty), fmt(expected)) else ""
    val verdictPlain = if (hasValid) {
        "$status — $msg\nExact: ${fmt(exact)} ${spec.unit} · Expected with waste: ${fmt(low)}–${fmt(high)} · Contractor: ${fmt(qty)}.$extra"
    } else ""

    ToolCard(
        tool = ToolId.QUOTE_CHECK,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = null,
        noteText = "Quantity check only. Does not judge labor rates, job conditions, access, or material grade.",
        onAddToBasket = null
    ) {
        SelectField("Job type", QC_SPECS.map { it.label }, typeIdx, { typeIdx = it }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(10.dp))

        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            if (t != "fence") {
                Box(Modifier.weight(1f)) { TapeMeasureField("Width (ft)", wTxt, { wTxt = it }, isFeetField = true) }
            }
            if (t in listOf("drywall", "paint", "siding", "insulation")) {
                Box(Modifier.weight(1f)) { TapeMeasureField("Wall height (ft)", hTxt, { hTxt = it }, isFeetField = true) }
            }
            if (t == "concrete") {
                Box(Modifier.weight(1f)) { TapeMeasureField("Slab thickness (in)", tTxt, { tTxt = it }) }
            }
            if (t == "roofing") {
                Box(Modifier.weight(1f)) { TapeMeasureField("Roof pitch (x/12)", pitchTxt, { pitchTxt = it }) }
            }
        }

        if (t in listOf("drywall", "paint", "siding", "insulation", "flooring", "fence")) {
            InputRow {
                if (t in listOf("drywall", "paint", "siding", "insulation")) {
                    Box(Modifier.weight(1f)) { TapeMeasureField("Doors in room", doorsTxt, { doorsTxt = it }) }
                    Box(Modifier.weight(1f)) { TapeMeasureField("Windows in room", windowsTxt, { windowsTxt = it }) }
                }
                if (t == "paint") {
                    Box(Modifier.weight(1f)) { TapeMeasureField("Coats of paint", coatsTxt, { coatsTxt = it }) }
                }
                if (t == "flooring") {
                    Box(Modifier.weight(1f)) { TapeMeasureField("Box coverage (sq ft)", boxTxt, { boxTxt = it }) }
                    Box(Modifier.weight(1.3f)) { SelectField("Lay pattern", layOpts, layIdx, { layIdx = it }) }
                }
                if (t == "fence") {
                    Box(Modifier.weight(1.3f)) { SelectField("Post spacing", spaceOpts, spaceIdx, { spaceIdx = it }) }
                }
            }
        }

        TapeMeasureField(
            label = "Contractor's quantity (${spec.unit})",
            value = qtyTxt,
            onValueChange = { qtyTxt = it },
            modifier = Modifier.fillMaxWidth()
        )

        if (!hasValid) {
            Text(
                "Enter the measurements and the contractor quantity.",
                color = MastermindColors.Muted,
                modifier = Modifier.padding(top = 12.dp)
            )
        } else {
            Spacer(modifier = Modifier.height(14.dp))
            val maxBar = max(qty, high) * 1.05
            QcBarRow("Exact math", fmt(exact), (exact / maxBar).toFloat(), MastermindColors.Muted)
            QcBarRow("Expected w/ waste", fmt(high), (high / maxBar).toFloat(), MastermindColors.Accent)
            QcBarRow("Contractor's", fmt(qty), (qty / maxBar).toFloat(), statusColor)

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = statusColor, fontWeight = FontWeight.Bold, fontSize = 18.sp)) { append(status) }
                    append(" — $msg\nExact: ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("${fmt(exact)} ${spec.unit}") }
                    append(" · Expected with waste: ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("${fmt(low)}–${fmt(high)}") }
                    append(" · Contractor: ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(fmt(qty)) }
                    append(".$extra")
                },
                color = MastermindColors.Ink,
                fontSize = 15.5.sp,
                lineHeight = 22.sp
            )

            if (askQuestion.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MastermindColors.InputBg)
                        .border(1.dp, MastermindColors.Line, RoundedCornerShape(10.dp))
                        .padding(14.dp)
                ) {
                    Text("THE QUESTION TO ASK:", fontSize = 12.sp, color = MastermindColors.Muted, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("“$askQuestion”", fontSize = 15.5.sp, color = MastermindColors.Ink)
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { PrintAndShare.copyToClipboard(context, "Question to Ask", askQuestion, "Copied question") },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MastermindColors.Accent, contentColor = MastermindColors.AccentDarkInk),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(Localization.btn("📋 Copy the question", isSpanish), fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    val shareBody = buildString {
                        append("QUOTE CHECK — My Mastermind\n")
                        append("Job: ${spec.label}\n")
                        append(verdictPlain)
                        if (askQuestion.isNotEmpty()) append("\nThe question to ask: “$askQuestion”")
                        append("\n\nChecked free with My Mastermind — see the job, check the math.")
                    }
                    PrintAndShare.shareText(context, "Quote Check — My Mastermind", shareBody)
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MastermindColors.Accent2, contentColor = MastermindColors.Accent2DarkInk),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(Localization.btn("📤 Share this verdict", isSpanish), fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun QcBarRow(label: String, valueText: String, fraction: Float, barColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(label, modifier = Modifier.width(114.dp), fontSize = 12.5.sp, color = MastermindColors.Muted)
        Box(
            modifier = Modifier
                .weight(1f)
                .height(20.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(MastermindColors.InputBg)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0.02f, 1f))
                    .height(20.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(barColor)
            )
        }
        Text(valueText, modifier = Modifier.width(72.dp), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MastermindColors.Ink)
    }
}

/* ==================== 2. PROJECT BASKET ==================== */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProjectBasketTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    savedProjects: List<SavedProject>,
    activeProjectId: Long,
    onSelectProject: (Long) -> Unit,
    onCreateNewProject: () -> Unit,
    onDeleteProject: (Long) -> Unit,
    jobName: String,
    onJobNameChange: (String) -> Unit,
    basketItems: List<BasketItem>,
    onRemoveItem: (Long) -> Unit,
    onUpdateCost: (Long, String) -> Unit,
    onClearBasket: () -> Unit,
    onBuildCustomerQuote: () -> Unit,
    onToggleItemChecked: (Long) -> Unit = {},
    onResetCartChecks: () -> Unit = {},
    onOpenSnapCheckoff: () -> Unit = {},
    voiceBasketBusy: Boolean = false,
    voiceBasketStatus: String? = null,
    onQuickAddFromNote: (String) -> Unit = {},
    onClearVoiceStatus: () -> Unit = {}
) {
    val context = LocalContext.current
    val pro = LocalProAccess.current
    var showQuickAdd by rememberSaveable { mutableStateOf(false) }
    var quickNoteTxt by rememberSaveable { mutableStateOf("") }
    var speechUnavailableMsg by rememberSaveable { mutableStateOf<String?>(null) }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrBlank()) {
                quickNoteTxt = if (quickNoteTxt.isBlank()) spoken else "${quickNoteTxt.trim()}, $spoken"
                speechUnavailableMsg = null
                onQuickAddFromNote(spoken)
            }
        }
    }

    val totalSum = basketItems.sumOf { it.costText.toDoubleOrNull() ?: 0.0 }
    val hasAnyCost = basketItems.any { (it.costText.toDoubleOrNull() ?: 0.0) > 0.0 }

    ToolCard(
        tool = ToolId.PROJECT_BASKET,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = null,
        noteText = "Saved locally on this device — switch between multiple saved jobs without wiping your lists.",
        onAddToBasket = null
    ) {
        Text(
            "Saved Jobs (${savedProjects.size}):",
            color = MastermindColors.Muted,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            savedProjects.forEach { proj ->
                val active = proj.id == activeProjectId
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) MastermindColors.Accent else MastermindColors.InputBg,
                    border = BorderStroke(1.dp, if (active) MastermindColors.Accent else MastermindColors.Line),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable { onSelectProject(proj.id) }
                        .testTag("project_chip_${proj.id}")
                ) {
                    Text(
                        text = "${proj.name.ifBlank { "Untitled" }} (${proj.items.size})",
                        color = if (active) MastermindColors.AccentDarkInk else MastermindColors.Ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                    )
                }
            }
            val atFreeJobCap = !pro.isProUnlocked && savedProjects.size >= ProLimits.FREE_MAX_SAVED_JOBS
            OutlinedButton(
                onClick = {
                    if (atFreeJobCap) pro.onRequirePro() else onCreateNewProject()
                },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (atFreeJobCap) MastermindColors.Accent else MastermindColors.Accent2),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("new_project_btn")
            ) {
                Text(
                    text = if (atFreeJobCap) "+ New Job · PRO" else Localization.btn("+ New Job", isSpanish),
                    color = if (atFreeJobCap) MastermindColors.Accent else MastermindColors.Accent2,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Box(modifier = Modifier.weight(1f)) {
                TapeMeasureField(
                    label = "Active job name",
                    value = jobName,
                    onValueChange = onJobNameChange,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (savedProjects.size > 1) {
                OutlinedButton(
                    onClick = { onDeleteProject(activeProjectId) },
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, MastermindColors.CoralError),
                    modifier = Modifier.defaultMinSize(minHeight = 52.dp)
                ) {
                    Text("Delete Job", color = MastermindColors.CoralError, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        // Voice / Quick-Add Material Note Parser
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = MastermindColors.InputBg,
            border = BorderStroke(1.dp, if (showQuickAdd) MastermindColors.Accent2 else MastermindColors.Line)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🎙️ Voice / Quick-Add Materials",
                        color = MastermindColors.Accent2,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    )
                    OutlinedButton(
                        onClick = { showQuickAdd = !showQuickAdd },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MastermindColors.Accent2),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("basket_toggle_voice_add_btn")
                    ) {
                        Text(
                            text = if (showQuickAdd) "Hide" else "Speak or Type List",
                            color = MastermindColors.Accent2,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }
                }

                AnimatedVisibility(visible = showQuickAdd) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Text(
                            text = "Say or type what you need (e.g. \"20 2x4x8 studs, 6 bags 80lb concrete, 2 boxes 3 inch deck screws\"):",
                            color = MastermindColors.Muted,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = quickNoteTxt,
                            onValueChange = { quickNoteTxt = it },
                            minLines = 2,
                            maxLines = 4,
                            placeholder = { Text("30 sheets 5/8 drywall, 4 buckets mud...", color = MastermindColors.Muted) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MastermindColors.Card,
                                unfocusedContainerColor = MastermindColors.Card,
                                focusedBorderColor = MastermindColors.Accent2,
                                unfocusedBorderColor = MastermindColors.Line,
                                focusedTextColor = MastermindColors.Ink,
                                unfocusedTextColor = MastermindColors.Ink
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("basket_voice_note_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onClearVoiceStatus()
                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak materials & quantities for your cart")
                                    }
                                    runCatching { speechLauncher.launch(intent) }
                                        .onFailure {
                                            speechUnavailableMsg = "Voice keyboard unavailable here — type your list above and tap Parse."
                                        }
                                },
                                enabled = !voiceBasketBusy,
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(1.dp, MastermindColors.Accent),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("basket_speak_mic_btn")
                            ) {
                                Text("🎙️ Speak List", color = MastermindColors.Accent, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    speechUnavailableMsg = null
                                    onQuickAddFromNote(quickNoteTxt)
                                },
                                enabled = !voiceBasketBusy && quickNoteTxt.isNotBlank(),
                                shape = RoundedCornerShape(9.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MastermindColors.Accent2,
                                    contentColor = MastermindColors.Accent2DarkInk
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("basket_parse_add_btn")
                            ) {
                                if (voiceBasketBusy) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = MastermindColors.Accent2DarkInk,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text(
                                    if (voiceBasketBusy) "Adding…" else "✨ Parse & Add to Cart",
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        if (!speechUnavailableMsg.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(speechUnavailableMsg!!, color = MastermindColors.Accent, fontSize = 12.sp)
                        }
                        if (!voiceBasketStatus.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = voiceBasketStatus,
                                color = if (voiceBasketStatus.startsWith("✓")) MastermindColors.Accent2 else MastermindColors.CoralError,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        if (basketItems.isEmpty()) {
            Text(
                "Basket is empty. Run a tool, tap “Add to Basket,” and it lands here.",
                color = MastermindColors.Muted,
                fontSize = 15.sp
            )
        } else {
            val loadedCount = basketItems.count { it.checked }
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "🛒 Lumber Yard Cart: $loadedCount / ${basketItems.size} loaded",
                    color = if (loadedCount == basketItems.size) MastermindColors.Accent2 else MastermindColors.Accent,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
                Button(
                    onClick = onOpenSnapCheckoff,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MastermindColors.Accent,
                        contentColor = MastermindColors.AccentDarkInk
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("basket_snap_checkoff_btn")
                ) {
                    Text("📸 Snap to Checkoff", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                }
                if (loadedCount > 0) {
                    OutlinedButton(
                        onClick = onResetCartChecks,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MastermindColors.Line),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("↺ Reset Cart", color = MastermindColors.Muted, fontSize = 12.5.sp)
                    }
                }
            }
            basketItems.forEach { item ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clickable { onToggleItemChecked(item.id) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (item.checked) MastermindColors.InputBg.copy(alpha = 0.65f) else MastermindColors.InputBg,
                    border = BorderStroke(1.dp, if (item.checked) MastermindColors.Accent2.copy(alpha = 0.6f) else MastermindColors.Line)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = item.checked,
                                onCheckedChange = { onToggleItemChecked(item.id) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = MastermindColors.Accent2,
                                    uncheckedColor = MastermindColors.Muted,
                                    checkmarkColor = MastermindColors.Accent2DarkInk
                                )
                            )
                            Text(
                                text = item.title,
                                fontWeight = FontWeight.Bold,
                                color = if (item.checked) MastermindColors.Muted else MastermindColors.Ink,
                                textDecoration = if (item.checked) androidx.compose.ui.text.style.TextDecoration.LineThrough else androidx.compose.ui.text.style.TextDecoration.None,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = { onRemoveItem(item.id) },
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, MastermindColors.Line),
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("✕ remove", fontSize = 12.5.sp, color = MastermindColors.Muted)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.text,
                            fontSize = 14.sp,
                            color = if (item.checked) MastermindColors.Muted else MastermindColors.Ink,
                            lineHeight = 20.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Est. cost $", fontSize = 14.sp, color = MastermindColors.Muted)
                            OutlinedTextField(
                                value = item.costText,
                                onValueChange = { onUpdateCost(item.id, it) },
                                singleLine = true,
                                placeholder = { Text("—", color = MastermindColors.Muted) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MastermindColors.Card,
                                    unfocusedContainerColor = MastermindColors.Card,
                                    focusedBorderColor = MastermindColors.Accent,
                                    unfocusedBorderColor = MastermindColors.Line,
                                    focusedTextColor = MastermindColors.Ink,
                                    unfocusedTextColor = MastermindColors.Ink
                                ),
                                modifier = Modifier.width(120.dp)
                            )
                        }
                    }
                }
            }
        }

        if (hasAnyCost) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = buildAnnotatedString {
                    append("Estimated materials total: ")
                    withStyle(SpanStyle(color = MastermindColors.Accent, fontWeight = FontWeight.Bold, fontSize = 18.sp)) {
                        append("$${formatInt(totalSum.roundToInt())}")
                    }
                    withStyle(SpanStyle(color = MastermindColors.Muted, fontSize = 13.sp)) {
                        append(" (from your price book — edit any line)")
                    }
                },
                color = MastermindColors.Ink
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    val safeName = jobName.ifBlank { "My project" }
                    val txt = "MY MASTERMIND — $safeName\n==============================\n\n" +
                        basketItems.joinToString("\n\n") { "## ${it.title}\n${it.text}" }
                    PrintAndShare.copyToClipboard(context, safeName, txt, "Copied whole list")
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MastermindColors.Accent, contentColor = MastermindColors.AccentDarkInk),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(Localization.btn("📋 Copy the whole list", isSpanish), fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = {
                    val safeName = jobName.ifBlank { "My project" }
                    val escName = PrintAndShare.escapeHtml(safeName)
                    val itemsHtml = basketItems.joinToString("") {
                        "<div class='item'><h3>${PrintAndShare.escapeHtml(it.title)}</h3><div class='item-body'>${PrintAndShare.escapeHtml(it.text).replace("\n", "<br/>")}</div></div>"
                    }
                    val letterhead = PrintAndShare.letterheadHtml(pro.companyProfile, pro.isProUnlocked)
                    val html = "$letterhead<h2>$escName — Materials List</h2>$itemsHtml<div class='foot'>My Mastermind · a Mark Richard Sessions project</div>"
                    PrintAndShare.printHtml(context, safeName, html)
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MastermindColors.Accent2, contentColor = MastermindColors.Accent2DarkInk),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(Localization.btn("🖨️ Print the whole list", isSpanish), fontWeight = FontWeight.ExtraBold)
            }

            OutlinedButton(
                onClick = onClearBasket,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MastermindColors.Line),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(Localization.btn("Clear basket", isSpanish), color = MastermindColors.Ink, fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = onBuildCustomerQuote,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MastermindColors.Card,
                    contentColor = MastermindColors.Accent
                ),
                border = BorderStroke(1.dp, MastermindColors.Accent),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("basket_build_quote_btn")
            ) {
                Text(Localization.btn("💼 Build Customer Quote PDF", isSpanish), fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

/* ==================== 3. YOUR PRICE BOOK ==================== */

@Composable
fun PriceBookTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    priceBook: PriceBook,
    onPriceBookChange: (PriceBook) -> Unit
) {
    fun fmtP(v: Double) = if (v % 1.0 == 0.0) v.toInt().toString() else v.toString()

    var yd by rememberSaveable(priceBook.yd) { mutableStateOf(fmtP(priceBook.yd)) }
    var bag by rememberSaveable(priceBook.bag) { mutableStateOf(fmtP(priceBook.bag)) }
    var bundle by rememberSaveable(priceBook.bundle) { mutableStateOf(fmtP(priceBook.bundle)) }
    var sheet by rememberSaveable(priceBook.sheet) { mutableStateOf(fmtP(priceBook.sheet)) }
    var sheetDry by rememberSaveable(priceBook.sheetDry) { mutableStateOf(fmtP(priceBook.sheetDry)) }
    var stud by rememberSaveable(priceBook.stud) { mutableStateOf(fmtP(priceBook.stud)) }
    var board by rememberSaveable(priceBook.board) { mutableStateOf(fmtP(priceBook.board)) }
    var block by rememberSaveable(priceBook.block) { mutableStateOf(fmtP(priceBook.block)) }
    var rollWrap by rememberSaveable(priceBook.rollWrap) { mutableStateOf(fmtP(priceBook.rollWrap)) }
    var rollBatt by rememberSaveable(priceBook.rollBatt) { mutableStateOf(fmtP(priceBook.rollBatt)) }
    var roll by rememberSaveable(priceBook.roll) { mutableStateOf(fmtP(priceBook.roll)) }
    var square by rememberSaveable(priceBook.square) { mutableStateOf(fmtP(priceBook.square)) }
    var gallon by rememberSaveable(priceBook.gallon) { mutableStateOf(fmtP(priceBook.gallon)) }
    var panel by rememberSaveable(priceBook.panel) { mutableStateOf(fmtP(priceBook.panel)) }
    var post by rememberSaveable(priceBook.post) { mutableStateOf(fmtP(priceBook.post)) }
    var box by rememberSaveable(priceBook.box) { mutableStateOf(fmtP(priceBook.box)) }
    var ton by rememberSaveable(priceBook.ton) { mutableStateOf(fmtP(priceBook.ton)) }
    var stick by rememberSaveable(priceBook.stick) { mutableStateOf(fmtP(priceBook.stick)) }

    fun pushUpdate(
        nYd: String = yd, nBag: String = bag, nBundle: String = bundle, nSheet: String = sheet,
        nSheetDry: String = sheetDry, nStud: String = stud, nBoard: String = board, nBlock: String = block,
        nWrap: String = rollWrap, nBatt: String = rollBatt, nRoll: String = roll, nSq: String = square,
        nGal: String = gallon, nPanel: String = panel, nPost: String = post, nBox: String = box,
        nTon: String = ton, nStick: String = stick
    ) {
        onPriceBookChange(
            PriceBook(
                yd = nYd.toDoubleOrNull() ?: priceBook.yd,
                bag = nBag.toDoubleOrNull() ?: priceBook.bag,
                bundle = nBundle.toDoubleOrNull() ?: priceBook.bundle,
                sheet = nSheet.toDoubleOrNull() ?: priceBook.sheet,
                sheetDry = nSheetDry.toDoubleOrNull() ?: priceBook.sheetDry,
                stud = nStud.toDoubleOrNull() ?: priceBook.stud,
                board = nBoard.toDoubleOrNull() ?: priceBook.board,
                block = nBlock.toDoubleOrNull() ?: priceBook.block,
                rollWrap = nWrap.toDoubleOrNull() ?: priceBook.rollWrap,
                rollBatt = nBatt.toDoubleOrNull() ?: priceBook.rollBatt,
                roll = nRoll.toDoubleOrNull() ?: priceBook.roll,
                square = nSq.toDoubleOrNull() ?: priceBook.square,
                gallon = nGal.toDoubleOrNull() ?: priceBook.gallon,
                panel = nPanel.toDoubleOrNull() ?: priceBook.panel,
                post = nPost.toDoubleOrNull() ?: priceBook.post,
                box = nBox.toDoubleOrNull() ?: priceBook.box,
                ton = nTon.toDoubleOrNull() ?: priceBook.ton,
                stick = nStick.toDoubleOrNull() ?: priceBook.stick
            )
        )
    }

    ToolCard(
        tool = ToolId.PRICE_BOOK,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = null,
        noteText = "Defaults are 2026 national ballparks — your yard's prices are the truth, so set them.",
        onAddToBasket = null
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Concrete ($/cu yd)", yd, { yd = it; pushUpdate(nYd = it) }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Concrete bag 80 lb ($)", bag, { bag = it; pushUpdate(nBag = it) }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Shingle bundle ($)", bundle, { bundle = it; pushUpdate(nBundle = it) }) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Sheathing 4×8 ($)", sheet, { sheet = it; pushUpdate(nSheet = it) }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Drywall sheet ($)", sheetDry, { sheetDry = it; pushUpdate(nSheetDry = it) }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Stud / board ($)", stud, { stud = it; pushUpdate(nStud = it) }) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Long board / joist ($)", board, { board = it; pushUpdate(nBoard = it) }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Block each ($)", block, { block = it; pushUpdate(nBlock = it) }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Roll — wrap ($)", rollWrap, { rollWrap = it; pushUpdate(nWrap = it) }) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Roll — batt insul ($)", rollBatt, { rollBatt = it; pushUpdate(nBatt = it) }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Roll — underlay ($)", roll, { roll = it; pushUpdate(nRoll = it) }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Siding ($/square)", square, { square = it; pushUpdate(nSq = it) }) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Paint ($/gallon)", gallon, { gallon = it; pushUpdate(nGal = it) }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Fence panel ($)", panel, { panel = it; pushUpdate(nPanel = it) }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Post ($)", post, { post = it; pushUpdate(nPost = it) }) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Flooring box ($)", box, { box = it; pushUpdate(nBox = it) }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Gravel ($/ton)", ton, { ton = it; pushUpdate(nTon = it) }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Rebar stick 20 ft ($)", stick, { stick = it; pushUpdate(nStick = it) }) }
        }
    }
}

/* ==================== 4. MID-JOB: WHAT AM I SHORT? ==================== */

@Composable
fun MidJobShortTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean
) {
    var needTxt by rememberSaveable { mutableStateOf("45") }
    var haveTxt by rememberSaveable { mutableStateOf("30") }
    var unitTxt by rememberSaveable { mutableStateOf("bags") }

    val need = TapeMeasureParser.parseOrZero(needTxt, false)
    val have = TapeMeasureParser.parseOrZero(haveTxt, false)
    val unit = unitTxt.trim().ifEmpty { "units" }
    val left = need - have

    val ans = styledAnswer {
        when {
            left > 0 -> text("You're short ").alt("${formatNumber(left, 1).trimEnd('0').trimEnd('.')} $unit")
                .text(". That's the second trip — get exactly that, not another full load.")
            left < 0 -> text("You're covered — with ").alt("${formatNumber(abs(left), 1).trimEnd('0').trimEnd('.')} $unit")
                .text(" to spare. Keep the receipt; most yards take unopened returns.")
            else -> text("You're ").alt("exactly covered").text(". Nothing to buy.")
        }
    }

    ToolCard(
        tool = ToolId.MID_JOB_SHORT,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        onAddToBasket = null
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Job needs (total qty)", needTxt, { needTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Already bought / on hand", haveTxt, { haveTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Unit (bags, sheets…)", unitTxt, { unitTxt = it }) }
        }
        AnswerDisplay(ans)
    }
}

/* ==================== 5. LABOR & BID CALCULATOR ==================== */

@Composable
fun LaborBidTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    jobName: String,
    basketItems: List<BasketItem>,
    basketTotalDollars: Double,
    companyProfile: CompanyProfile = CompanyProfile(),
    onCompanyProfileChange: (CompanyProfile) -> Unit = {}
) {
    val context = LocalContext.current
    val pro = LocalProAccess.current
    val jobs = listOf(
        Triple("Roofing — tear-off + install (per square)", 2.3, "square"),
        Triple("Roofing — install only (per square)", 1.5, "square"),
        Triple("Drywall — hang & finish (per 4×8 sheet)", 1.1, "sheet"),
        Triple("Wall framing (per lin ft of wall)", 0.35, "lin ft"),
        Triple("Concrete flatwork (per sq ft)", 0.05, "sq ft"),
        Triple("Deck build (per sq ft)", 0.3, "sq ft"),
        Triple("Vinyl siding (per square)", 1.2, "square"),
        Triple("Fence build (per lin ft)", 0.25, "lin ft"),
        Triple("LVP / laminate flooring (per sq ft)", 0.06, "sq ft"),
        Triple("Tile setting (per sq ft)", 0.18, "sq ft"),
        Triple("Painting — 2 coats (per sq ft of wall)", 0.025, "sq ft")
    )

    var jobIdx by rememberSaveable { mutableIntStateOf(0) }
    var qtyTxt by rememberSaveable { mutableStateOf("20") }
    var crewTxt by rememberSaveable { mutableStateOf("3") }
    var wageTxt by rememberSaveable { mutableStateOf("25") }
    var burdenTxt by rememberSaveable { mutableStateOf("40") }
    var markupTxt by rememberSaveable { mutableStateOf("20") }
    var matTxt by rememberSaveable { mutableStateOf("4000") }
    var basketMsg by rememberSaveable { mutableStateOf<String?>(null) }

    var showQuoteBuilder by rememberSaveable { mutableStateOf(false) }
    var isChangeOrder by rememberSaveable { mutableStateOf(false) }
    var customerName by rememberSaveable { mutableStateOf("") }
    var quoteTitle by rememberSaveable(jobName) { mutableStateOf(jobName.ifBlank { "Construction Proposal" }) }
    var scopeTerms by rememberSaveable { mutableStateOf("Includes materials, labor, and standard cleanup. Proposal valid for 30 days. 50% deposit due upon material order.") }
    var changeOrderReason by rememberSaveable { mutableStateOf("") }
    var hideMarkup by rememberSaveable { mutableStateOf(true) }
    var includeBasketItems by rememberSaveable { mutableStateOf(true) }

    val (jobLabel, rate, unit) = jobs[jobIdx]
    val q = TapeMeasureParser.parseOrZero(qtyTxt, false)
    val crew = max(1.0, TapeMeasureParser.parseOrZero(crewTxt, false))
    val wage = TapeMeasureParser.parseOrZero(wageTxt, false)
    val burden = TapeMeasureParser.parseOrZero(burdenTxt, false) / 100.0
    val markup = TapeMeasureParser.parseOrZero(markupTxt, false) / 100.0
    val mat = TapeMeasureParser.parseOrZero(matTxt, false)

    val mh = q * rate
    val loaded = wage * (1.0 + burden)
    val labor = mh * loaded
    val days = mh / (crew * 8.0)
    val sub = mat + labor
    val bid = sub * (1.0 + markup)

    val ans = styledAnswer {
        text("Bid price: ").accent("$${formatInt(bid.roundToInt())}")
        newline().text("Labor: ").bold("${formatNumber(mh, 1)} man-hours").text(" ≈ ${formatNumber(days, 1)} days for a crew of ${crew.toInt()} · loaded rate $${formatNumber(loaded, 2)}/hr (wage + ${burdenTxt}% burden)")
        newline().text("Labor cost: ").bold("$${formatInt(labor.roundToInt())}").text(" · Materials: ").bold("$${formatInt(mat.roundToInt())}")
            .text(" · Subtotal $${formatInt(sub.roundToInt())} + ${markupTxt}% overhead & profit")
        newline().text("That's ").bold("$${formatNumber(bid / max(q, 0.01), 2)} per $unit").text(" all-in — compare it against what the last guy charged and what the market bears.")
    }

    ToolCard(
        tool = ToolId.LABOR_BID,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        noteText = "Production rates are planning figures from trade practice. Burden (workers' comp, payroll taxes, insurance) typically adds 35–55%.",
        onAddToBasket = null
    ) {
        SelectField("Job type", jobs.map { it.first }, jobIdx, { jobIdx = it }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(10.dp))
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Quantity", qtyTxt, { qtyTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Crew size", crewTxt, { crewTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Base wage ($/hr)", wageTxt, { wageTxt = it }) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Burden (%)", burdenTxt, { burdenTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Overhead + profit (%)", markupTxt, { markupTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Materials cost ($)", matTxt, { matTxt = it }) }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    if (basketTotalDollars > 0) {
                        val rounded = basketTotalDollars.roundToInt()
                        matTxt = rounded.toString()
                        basketMsg = "✓ Basket total loaded: $${formatInt(rounded)}"
                    } else {
                        basketMsg = "Basket is empty — add some jobs first"
                    }
                },
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, MastermindColors.Line),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = MastermindColors.InputBg, contentColor = MastermindColors.Ink),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Text(basketMsg ?: "🧺 Use Basket ($${formatInt(basketTotalDollars.roundToInt())})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Button(
                onClick = {
                    if (showQuoteBuilder && !isChangeOrder) showQuoteBuilder = false
                    else { isChangeOrder = false; showQuoteBuilder = true }
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MastermindColors.Accent2,
                    contentColor = MastermindColors.Accent2DarkInk
                ),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("toggle_customer_quote_btn")
            ) {
                Text("📄 Customer Quote PDF", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = {
                if (showQuoteBuilder && isChangeOrder) showQuoteBuilder = false
                else { isChangeOrder = true; showQuoteBuilder = true }
            },
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, MastermindColors.Accent),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("toggle_change_order_btn")
        ) {
            Text("🧾 Mid-Job Change Order Slip (PDF)", color = MastermindColors.Accent, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
        }

        AnimatedVisibility(visible = showQuoteBuilder) {
            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MastermindColors.Card,
                unfocusedContainerColor = MastermindColors.Card,
                focusedBorderColor = MastermindColors.Accent,
                unfocusedBorderColor = MastermindColors.Line,
                focusedTextColor = MastermindColors.Ink,
                unfocusedTextColor = MastermindColors.Ink,
                focusedLabelColor = MastermindColors.Muted,
                unfocusedLabelColor = MastermindColors.Muted
            )
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                shape = RoundedCornerShape(12.dp),
                color = MastermindColors.InputBg,
                border = BorderStroke(1.dp, if (isChangeOrder) MastermindColors.Accent else MastermindColors.Accent2)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        if (isChangeOrder) "🧾 MID-JOB CHANGE ORDER AUTHORIZATION" else "📄 CLIENT-READY PROPOSAL / QUOTE PDF",
                        color = if (isChangeOrder) MastermindColors.Accent else MastermindColors.Accent2,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = MastermindColors.Card,
                        border = BorderStroke(1.dp, if (pro.isProUnlocked) MastermindColors.Accent2.copy(alpha = 0.7f) else MastermindColors.Accent.copy(alpha = 0.6f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            if (pro.isProUnlocked) {
                                Text(
                                    "🏢 COMPANY LETTERHEAD (STAMPED ON ALL PDFS)",
                                    color = MastermindColors.Accent2,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = companyProfile.businessName,
                                    onValueChange = { onCompanyProfileChange(companyProfile.copy(businessName = it)) },
                                    label = { Text("Business / Contractor Name") },
                                    singleLine = true,
                                    colors = fieldColors,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = companyProfile.phone,
                                        onValueChange = { onCompanyProfileChange(companyProfile.copy(phone = it)) },
                                        label = { Text("Phone") },
                                        singleLine = true,
                                        colors = fieldColors,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = companyProfile.licenseNumber,
                                        onValueChange = { onCompanyProfileChange(companyProfile.copy(licenseNumber = it)) },
                                        label = { Text("License #") },
                                        singleLine = true,
                                        colors = fieldColors,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(0.9f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = companyProfile.emailOrWeb,
                                        onValueChange = { onCompanyProfileChange(companyProfile.copy(emailOrWeb = it)) },
                                        label = { Text("Email or Website") },
                                        singleLine = true,
                                        colors = fieldColors,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = companyProfile.tagline,
                                        onValueChange = { onCompanyProfileChange(companyProfile.copy(tagline = it)) },
                                        label = { Text("Tagline (optional)") },
                                        singleLine = true,
                                        colors = fieldColors,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "🏢 Company Letterhead on All PDFs [PRO]",
                                            color = MastermindColors.Accent,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.5.sp
                                        )
                                        Text(
                                            "Stamp your business name, phone, website & license # on every quote, change order & blueprint.",
                                            color = MastermindColors.Muted,
                                            fontSize = 11.5.sp,
                                            lineHeight = 15.sp
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { pro.onRequirePro() },
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("letterhead_unlock_pro_btn"),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, MastermindColors.Accent)
                                    ) {
                                        Text("⭐ Pro", color = MastermindColors.Accent, fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text("Customer Name (optional)") },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = quoteTitle,
                        onValueChange = { quoteTitle = it },
                        label = { Text("Project Title") },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (isChangeOrder) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = changeOrderReason,
                            onValueChange = { changeOrderReason = it },
                            label = { Text("Extra Work / Unforeseen Condition Description") },
                            placeholder = { Text("e.g. Replace rotted subfloor discovered after tear-out", color = MastermindColors.Muted) },
                            minLines = 2,
                            maxLines = 4,
                            colors = fieldColors,
                            shape = RoundedCornerShape(9.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = scopeTerms,
                        onValueChange = { scopeTerms = it },
                        label = { Text("Scope & Payment Terms") },
                        minLines = 2,
                        maxLines = 4,
                        colors = fieldColors,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { hideMarkup = !hideMarkup },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = hideMarkup,
                            onCheckedChange = { hideMarkup = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = MastermindColors.Accent2,
                                checkmarkColor = MastermindColors.Accent2DarkInk
                            )
                        )
                        Text(
                            "Hide internal markup % & wage burden on customer PDF",
                            color = MastermindColors.Ink,
                            fontSize = 13.sp
                        )
                    }
                    if (basketItems.isNotEmpty() && !isChangeOrder) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { includeBasketItems = !includeBasketItems },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = includeBasketItems,
                                onCheckedChange = { includeBasketItems = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = MastermindColors.Accent2,
                                    checkmarkColor = MastermindColors.Accent2DarkInk
                                )
                            )
                            Text(
                                "Include Project Basket scope lines (${basketItems.size})",
                                color = MastermindColors.Ink,
                                fontSize = 13.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (!pro.isProUnlocked) {
                                pro.onRequirePro()
                                return@Button
                            }
                            val today = SimpleDateFormat("MMMM d, yyyy", Locale.US).format(Date())
                            val safeTitle = PrintAndShare.escapeHtml(quoteTitle.ifBlank { "Construction Proposal" })
                            val custBlock = if (customerName.isNotBlank()) "<p><b>Prepared For:</b> ${PrintAndShare.escapeHtml(customerName)}</p>" else ""
                            val quotedMat = (mat * (1.0 + markup)).roundToInt()
                            val quotedLabor = (bid.roundToInt() - quotedMat).coerceAtLeast(0)
                            val totalLabel = if (isChangeOrder) "ADDITIONAL CHANGE ORDER TOTAL" else "TOTAL QUOTED PRICE"

                            val pricingRows = if (hideMarkup) {
                                """
                                <tr><td>Materials &amp; Job Supplies</td><td class='val'>$${formatInt(quotedMat)}</td></tr>
                                <tr><td>Labor, Installation &amp; Project Management (${formatNumber(days, 1)} est. days)</td><td class='val'>$${formatInt(quotedLabor)}</td></tr>
                                <tr style='background:#f4f4f4;font-size:16px;'><td><b>$totalLabel</b></td><td class='val'><b>$${formatInt(bid.roundToInt())}</b></td></tr>
                                """.trimIndent()
                            } else {
                                """
                                <tr><td>Materials Cost</td><td class='val'>$${formatInt(mat.roundToInt())}</td></tr>
                                <tr><td>Labor (${formatNumber(mh, 1)} hrs · ${crew.toInt()} crew)</td><td class='val'>$${formatInt(labor.roundToInt())}</td></tr>
                                <tr><td>Overhead &amp; Profit (${PrintAndShare.escapeHtml(markupTxt)}%)</td><td class='val'>$${formatInt((bid - sub).roundToInt())}</td></tr>
                                <tr style='background:#f4f4f4;font-size:16px;'><td><b>$totalLabel</b></td><td class='val'><b>$${formatInt(bid.roundToInt())}</b></td></tr>
                                """.trimIndent()
                            }

                            val scopeItemsHtml = when {
                                isChangeOrder -> {
                                    val reasonHtml = PrintAndShare.escapeHtml(
                                        changeOrderReason.ifBlank { "$jobLabel — $qtyTxt $unit additional scope" }
                                    ).replace("\n", "<br/>")
                                    "<h3>Authorized Change / Added Scope</h3><p style='font-size:14px;line-height:1.5;'>$reasonHtml</p>"
                                }
                                includeBasketItems && basketItems.isNotEmpty() -> {
                                    "<h3>Included Scope &amp; Material Schedule</h3>" +
                                        basketItems.joinToString("") { item ->
                                            "<div class='item'><b>${PrintAndShare.escapeHtml(item.title)}</b><div class='item-body'>${PrintAndShare.escapeHtml(item.text).replace("\n", "<br/>")}</div></div>"
                                        }
                                }
                                else -> "<h3>Primary Scope</h3><p>${PrintAndShare.escapeHtml("$jobLabel — $qtyTxt $unit")}</p>"
                            }

                            val headingText = if (isChangeOrder) "CHANGE ORDER AUTHORIZATION" else "PROJECT ESTIMATE &amp; PROPOSAL"
                            val escTerms = PrintAndShare.escapeHtml(scopeTerms).replace("\n", "<br/>")
                            val letterhead = PrintAndShare.letterheadHtml(companyProfile, pro.isProUnlocked)
                            val html = """
                                $letterhead
                                <div style='border-bottom:2px solid #191B1F;padding-bottom:10px;margin-bottom:14px;'>
                                  <h2 style='margin:0;'>$headingText</h2>
                                  <div class='meta' style='margin:4px 0 0 0;'>${safeTitle} · Date: $today</div>
                                </div>
                                $custBlock
                                $scopeItemsHtml
                                <h3>Estimate Summary</h3>
                                <table>$pricingRows</table>
                                <h3>Terms &amp; Notes</h3>
                                <p style='font-size:13px;line-height:1.5;'>$escTerms</p>
                                <div style='margin-top:28px;display:flex;justify-content:space-between;gap:24px;'>
                                  <div style='flex:1;border-top:1px solid #333;padding-top:6px;font-size:12px;'>Customer Acceptance &amp; Date</div>
                                  <div style='flex:1;border-top:1px solid #333;padding-top:6px;font-size:12px;'>Contractor Signature &amp; Date</div>
                                </div>
                                <div class='foot'>Prepared with My Mastermind · Mark Richard Sessions</div>
                            """.trimIndent()
                            PrintAndShare.printHtml(context, if (isChangeOrder) "Change_Order_$safeTitle" else safeTitle, html)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("print_customer_quote_pdf_btn"),
                        shape = RoundedCornerShape(9.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MastermindColors.Accent,
                            contentColor = MastermindColors.AccentDarkInk
                        )
                    ) {
                        Text(
                            text = when {
                                !pro.isProUnlocked && isChangeOrder -> "🖨️ Save Signed Change Order PDF · PRO"
                                !pro.isProUnlocked -> "🖨️ Save Customer Quote PDF · PRO"
                                isChangeOrder -> "🖨️ Print / Save Signed Change Order PDF"
                                else -> "🖨️ Print / Save Customer Quote PDF"
                            },
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp
                        )
                    }
                }
            }
        }

        AnswerDisplay(ans)
    }
}

/* ==================== 6. SHORT-LOAD & PACK HELPER ==================== */

@Composable
fun ShortLoadPackTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean
) {
    val matOpts = listOf(
        "Ready-mix concrete (cu yd)",
        "Sod (sq ft)",
        "Rebar (total lin ft, 20 ft sticks)",
        "Gravel / stone (tons)",
        "Bagged concrete (80 lb bags)",
        "Shingles (squares)"
    )
    var matIdx by rememberSaveable { mutableIntStateOf(0) }
    var qtyTxt by rememberSaveable { mutableStateOf("7") }

    val q = TapeMeasureParser.parseOrZero(qtyTxt, false)

    val ans = styledAnswer {
        when (matIdx) {
            0 -> {
                val full = floor(q / 9.0).toInt()
                val rem = q - full * 9.0
                val trucks = max(1, ceilDiv(q, 9.0))
                accent("$trucks truck${if (trucks > 1) "s" else ""} at 9 cu yd")
                newline().text(
                    if (full == 0) "One load of ${formatNumber(rem, 1)} cu yd."
                    else "$full full load${if (full != 1) "s" else ""}${if (rem > 0) " + a final load of ${formatNumber(rem, 1)} cu yd" else ""}."
                )
                newline().apply {
                    if (rem > 0 && rem < 4.5) {
                        warn("⚠️ Short-load warning: ").text("that last load is under ~4.5 cu yd — most plants add a ").bold("$150–$250 short-load fee")
                            .text(". Options: bump the pour to fill the truck, batch this job with another, or price the fee into the bid on purpose.")
                    } else {
                        text("No short-load trap — every truck is at or over the usual ~4.5 cu yd fee line.")
                    }
                }
            }
            1 -> {
                val pallets = ceilDiv(q, 450.0)
                accent("$pallets pallet${if (pallets > 1) "s" else ""} of sod")
                newline().text("Figured at ~450 sq ft per pallet (most yards run 450–500). Order by the pallet — sod is perishable: it goes down the day it lands.")
            }
            2 -> {
                val plain = ceilDiv(q, 20.0)
                val lapped = ceilDiv(q, 18.0)
                accent("$lapped sticks of 20 ft (with laps)")
                newline().text("Straight cutting with no splices: $plain sticks. Continuous runs eat ~2 ft a stick in lap splices (24 in lap on #4 bar).")
            }
            3 -> {
                val loads = ceilDiv(q, 14.0)
                accent("$loads dump load${if (loads > 1) "s" else ""}")
                newline().text("Figured at ~14 tons per dump truck load. A half-load often costs nearly the delivery of a full one — fill the truck if close.")
            }
            4 -> {
                val pallets = ceilDiv(q, 42.0)
                accent("$pallets pallet${if (pallets > 1) "s" else ""} of 80 lb bags")
                newline().text("42 bags to a pallet. Pallet pricing beats per-bag, and over ~40 bags also price ready-mix — the crossover is closer than most people think.")
            }
            else -> {
                val bundles = ceilDiv(q * 3.0, 1.0)
                accent("$bundles bundles")
                newline().text("3 bundles per square. At 40+ bundles ask about pallet pricing and rooftop boom-truck delivery.")
            }
        }
    }

    ToolCard(
        tool = ToolId.SHORT_LOAD_PACK,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        noteText = "Fees and pack sizes are typical US figures — yards vary. The point is knowing the question to ask before the truck is loaded.",
        onAddToBasket = null
    ) {
        InputRow {
            Box(Modifier.weight(1.4f)) { SelectField("Material", matOpts, matIdx, { matIdx = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Quantity you need", qtyTxt, { qtyTxt = it }) }
        }
        AnswerDisplay(ans)
    }
}

/* ==================== 7. PERMIT, FROST & 811 CHECKLIST ==================== */

@Composable
fun PermitFrost811Tool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean
) {
    val projOpts = listOf("Deck", "Fence", "Shed / barn footings", "Excavation / trenching", "Re-roof")
    val projKeys = listOf("deck", "fence", "footing", "dig", "roof")
    val zoneOpts = listOf(
        "Far north (MN, ND, northern New England)",
        "North (MI, WI, NY, New England)",
        "Mid (OH, PA, IL, CO)",
        "South (TN, NC, OK)",
        "Deep south / Gulf (TX, FL, AZ)"
    )
    val zoneFrost = listOf(48, 42, 30, 18, 6)

    var projIdx by rememberSaveable { mutableIntStateOf(0) }
    var zoneIdx by rememberSaveable { mutableIntStateOf(1) }

    val p = projKeys[projIdx]
    val frost = zoneFrost[zoneIdx]

    val lines = buildList {
        if (p in listOf("deck", "fence", "footing")) {
            add("🧊 Footings/post holes to $frost in deep in your zone — the frost line. Shallower than that, freeze-thaw heave will lift the job.")
        }
        if (p == "dig") {
            add("🧊 Frost line in your zone: $frost in — water lines bury below it; footings too.")
        }
        if (p == "deck") {
            add("📋 Permit: a deck over 30 in above grade — or attached to the house at any height — needs a permit in most towns.")
            add("🛡️ Guardrail: over 30 in up means a 36 in rail with balusters a 4 in ball can't pass.")
        }
        if (p == "fence") {
            add("📋 Permit: fences over 6 ft need one in many towns; some cap front-yard fences at 4 ft. Check before the posts are in.")
            add("📐 Property line: build on YOUR side of it — a survey beats a neighbor dispute, and most towns want the finished face out.")
        }
        if (p == "footing") {
            add("📋 Permit: sheds over ~120–200 sq ft and anything with a foundation usually need one; ag buildings are exempt in some counties, not all.")
        }
        if (p == "roof") {
            add("📋 Permit: a straight tear-off and re-roof in the same material often needs none; new decking, structural changes, or a second layer usually trigger one.")
        }
        if (p in listOf("deck", "fence", "footing", "dig")) {
            add("📞 Call 811 at least 2–3 business days before you dig — free, and locates are only good for a limited window. Hand-dig within 18–24 in of any mark.")
        }
        if (p == "dig") {
            add("📋 Permit: trenches 5 ft or deeper need shoring/benching by OSHA rules, permit or not — soil does not care about your schedule.")
        }
        add("🏛️ Final word is always your local building department — this list gets you asking the right questions before money is spent.")
    }

    val ans = styledAnswer {
        lines.forEachIndexed { idx, line ->
            if (idx > 0) newline()
            text(line)
        }
    }

    ToolCard(
        tool = ToolId.PERMIT_FROST_811,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        noteText = "Planning checklist, not legal advice — frost depths and permit triggers are set by YOUR local code.",
        onAddToBasket = null
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { SelectField("Project", projOpts, projIdx, { projIdx = it }) }
            Box(Modifier.weight(1.3f)) { SelectField("Climate / frost zone", zoneOpts, zoneIdx, { zoneIdx = it }) }
        }
        AnswerDisplay(ans)
    }
}
