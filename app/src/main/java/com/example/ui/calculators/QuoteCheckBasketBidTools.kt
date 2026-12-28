package com.example.ui.calculators

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Build
import android.speech.RecognizerIntent
import android.widget.Toast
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.example.model.BasketItem
import com.example.model.ChangeOrderRecord
import com.example.model.CompanyProfile
import com.example.model.FieldUiCopy
import com.example.model.ProgressInvoice
import com.example.util.JobsiteNotificationScheduler
import com.example.model.CrewCutSheet
import com.example.model.Localization
import com.example.model.Phase1UiCopy
import com.example.model.PriceBook
import com.example.model.ProLimits
import com.example.model.SavedProject
import com.example.model.TapeMeasureParser
import com.example.model.ToolId
import com.example.model.ceilDiv
import com.example.model.formatInt
import com.example.model.formatNumber
import com.example.ui.components.AnswerDisplay
import com.example.ui.components.ClientSignatureDialog
import com.example.ui.components.InputRow
import com.example.ui.components.LocalLanguageCode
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
import com.example.ui.components.tr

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
        qty <= high && qty >= low * 0.9 -> Triple("IN RANGE", MastermindColors.Accent2, "In range. This matches the math with normal waste.")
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
                tr("Enter the measurements and the contractor quantity."),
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
                    Text(tr("THE QUESTION TO ASK:"), fontSize = 12.sp, color = MastermindColors.Muted, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("“$askQuestion”", fontSize = 15.5.sp, color = MastermindColors.Ink)
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { PrintAndShare.copyToClipboard(context, "Question to Ask", askQuestion, "Copied question") },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MastermindColors.Accent, contentColor = MastermindColors.AccentDarkInk),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(Localization.btn("📋 Copy the question", LocalLanguageCode.current), fontWeight = FontWeight.Bold)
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
                Text(Localization.btn("📤 Share this verdict", LocalLanguageCode.current), fontWeight = FontWeight.ExtraBold)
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
    onClearVoiceStatus: () -> Unit = {},
    onCycleDeliveryStatus: (Long) -> Unit = {},
    onSetDeliveryStatus: ((id: Long, status: String) -> Unit)? = null,
    onUpdateDeliveryDetails: (id: Long, vendor: String, etaLabel: String, note: String) -> Unit = { _, _, _, _ -> },
    onJumpToShortages: () -> Unit = {},
    activeProject: SavedProject = SavedProject(1L, "My project"),
    activeCutSheet: CrewCutSheet? = null,
    onUpdateClientInfo: (clientName: String, clientPhone: String, jobAddress: String, gateNote: String) -> Unit = { _, _, _, _ -> }
) {
    val context = LocalContext.current
    val pro = LocalProAccess.current
    val langCode = LocalLanguageCode.current
    var showQuickAdd by rememberSaveable { mutableStateOf(false) }
    var showClientCard by rememberSaveable { mutableStateOf(false) }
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
                    text = if (atFreeJobCap) "+ New Job · PRO" else Localization.btn("+ New Job", langCode),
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
                    Text(tr("Delete Job"), color = MastermindColors.CoralError, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        // 👤 Client & Jobsite Address Card (1-Tap Call / Text / Maps)
        val hasClientDetails = activeProject.clientName.isNotBlank() ||
            activeProject.clientPhone.isNotBlank() ||
            activeProject.jobAddress.isNotBlank()
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("basket_client_info_card"),
            shape = RoundedCornerShape(10.dp),
            color = MastermindColors.InputBg,
            border = BorderStroke(1.dp, if (showClientCard || hasClientDetails) MastermindColors.Accent.copy(alpha = 0.65f) else MastermindColors.Line)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = tr("👤 Client & Site Address"),
                            color = MastermindColors.Accent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp
                        )
                        if (!showClientCard && hasClientDetails) {
                            Text(
                                text = listOfNotNull(
                                    activeProject.clientName.takeIf { it.isNotBlank() },
                                    activeProject.jobAddress.takeIf { it.isNotBlank() }
                                ).joinToString(" · "),
                                color = MastermindColors.Ink,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { showClientCard = !showClientCard },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MastermindColors.Accent),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("basket_toggle_client_card_btn")
                    ) {
                        Text(
                            text = if (showClientCard) "Hide" else if (hasClientDetails) "Edit Client" else "+ Client Info",
                            color = MastermindColors.Accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }
                }

                if (hasClientDetails) {
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (activeProject.clientPhone.isNotBlank()) {
                            OutlinedButton(
                                onClick = { PrintAndShare.dialPhone(context, activeProject.clientPhone) },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, MastermindColors.Accent2),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("client_call_btn")
                            ) {
                                Text(tr("📞 Call"), color = MastermindColors.Accent2, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    val msg = "Hi ${activeProject.clientName.ifBlank { "there" }}, quick update on ${jobName.ifBlank { "your project" }}:"
                                    PrintAndShare.sendSms(context, activeProject.clientPhone, msg, "Text Client")
                                },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, MastermindColors.Accent),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("client_sms_btn")
                            ) {
                                Text(tr("💬 Text"), color = MastermindColors.Accent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            }
                        }
                        if (activeProject.jobAddress.isNotBlank()) {
                            OutlinedButton(
                                onClick = { PrintAndShare.openMapsAddress(context, activeProject.jobAddress) },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, MastermindColors.BlueprintBlue),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("client_maps_btn")
                            ) {
                                Text(tr("📍 Maps"), color = MastermindColors.BlueprintBlue, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = showClientCard) {
                    val clientFieldColors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MastermindColors.Card,
                        unfocusedContainerColor = MastermindColors.Card,
                        focusedBorderColor = MastermindColors.Accent,
                        unfocusedBorderColor = MastermindColors.Line,
                        focusedTextColor = MastermindColors.Ink,
                        unfocusedTextColor = MastermindColors.Ink,
                        focusedLabelColor = MastermindColors.Muted,
                        unfocusedLabelColor = MastermindColors.Muted
                    )
                    Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = activeProject.clientName,
                                onValueChange = {
                                    onUpdateClientInfo(it, activeProject.clientPhone, activeProject.jobAddress, activeProject.gateNote)
                                },
                                label = { Text(tr("Client Name")) },
                                singleLine = true,
                                colors = clientFieldColors,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).testTag("client_name_input")
                            )
                            OutlinedTextField(
                                value = activeProject.clientPhone,
                                onValueChange = {
                                    onUpdateClientInfo(activeProject.clientName, it, activeProject.jobAddress, activeProject.gateNote)
                                },
                                label = { Text(tr("Phone")) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = clientFieldColors,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).testTag("client_phone_input")
                            )
                        }
                        OutlinedTextField(
                            value = activeProject.jobAddress,
                            onValueChange = {
                                onUpdateClientInfo(activeProject.clientName, activeProject.clientPhone, it, activeProject.gateNote)
                            },
                            label = { Text(tr("Jobsite Street Address (for Maps, Delivery & Invoices)")) },
                            singleLine = true,
                            colors = clientFieldColors,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().testTag("client_address_input")
                        )
                        OutlinedTextField(
                            value = activeProject.gateNote,
                            onValueChange = {
                                onUpdateClientInfo(activeProject.clientName, activeProject.clientPhone, activeProject.jobAddress, it)
                            },
                            label = { Text(tr("Gate / Lockbox / Drop Instructions (optional)")) },
                            placeholder = { Text(tr("e.g. Gate 4821 · Drop pallets left of driveway"), color = MastermindColors.Muted) },
                            singleLine = true,
                            colors = clientFieldColors,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().testTag("client_gate_input")
                        )
                    }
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
                        text = tr("🎙️ Voice / Quick-Add Materials"),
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
                            text = tr("Say or type what you need (e.g. \"20 2x4x8 studs, 6 bags 80lb concrete, 2 boxes 3 inch deck screws\"):"),
                            color = MastermindColors.Muted,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = quickNoteTxt,
                            onValueChange = { quickNoteTxt = it },
                            minLines = 2,
                            maxLines = 4,
                            placeholder = { Text(tr("30 sheets 5/8 drywall, 4 buckets mud..."), color = MastermindColors.Muted) },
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
                                Text(tr("🎙️ Speak List"), color = MastermindColors.Accent, fontWeight = FontWeight.Bold)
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
                Phase1UiCopy.text("BASKET_EMPTY_HINT", langCode),
                color = MastermindColors.Muted,
                fontSize = 15.sp
            )
        } else {
            val neededLabel = Phase1UiCopy.text("STATUS_NEEDED", langCode)
            val orderedLabel = Phase1UiCopy.text("STATUS_ORDERED", langCode)
            val deliveredLabel = Phase1UiCopy.text("STATUS_DELIVERED", langCode)
            val deliveredCount = basketItems.count { it.effectiveDeliveryStatus() == "delivered" }
            val orderedCount = basketItems.count { it.effectiveDeliveryStatus() == "ordered" }
            val neededCount = (basketItems.size - deliveredCount - orderedCount).coerceAtLeast(0)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .testTag("basket_summary_bar"),
                shape = RoundedCornerShape(10.dp),
                color = MastermindColors.Card,
                border = BorderStroke(1.dp, MastermindColors.Line)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📦 $neededCount $neededLabel · 🚚 $orderedCount $orderedLabel · ✅ $deliveredCount $deliveredLabel",
                        color = MastermindColors.Ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = onJumpToShortages,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MastermindColors.Accent),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("basket_shortage_jump_btn")
                    ) {
                        Text(
                            Phase1UiCopy.text("BASKET_SHORTAGE_BTN", langCode),
                            color = MastermindColors.Accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${Phase1UiCopy.text("BASKET_CART_HDR", langCode)} $deliveredCount / ${basketItems.size} $deliveredLabel",
                    color = if (deliveredCount == basketItems.size) MastermindColors.Accent2 else MastermindColors.Accent,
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
                    Text(Phase1UiCopy.text("BASKET_SNAP_BTN", langCode), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                }
                if (deliveredCount > 0 || orderedCount > 0) {
                    OutlinedButton(
                        onClick = onResetCartChecks,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MastermindColors.Line),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(Phase1UiCopy.text("BASKET_RESET_BTN", langCode), color = MastermindColors.Muted, fontSize = 12.5.sp)
                    }
                }
            }
            basketItems.forEach { item ->
                val itemStatus = item.effectiveDeliveryStatus()
                val isDelivered = itemStatus == "delivered"
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clickable { onToggleItemChecked(item.id) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDelivered) MastermindColors.InputBg.copy(alpha = 0.65f) else MastermindColors.InputBg,
                    border = BorderStroke(1.dp, if (isDelivered) MastermindColors.Accent2.copy(alpha = 0.6f) else MastermindColors.Line)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isDelivered,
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
                                color = if (isDelivered) MastermindColors.Muted else MastermindColors.Ink,
                                textDecoration = if (isDelivered) androidx.compose.ui.text.style.TextDecoration.LineThrough else androidx.compose.ui.text.style.TextDecoration.None,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = { onRemoveItem(item.id) },
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, MastermindColors.Line),
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text(Phase1UiCopy.text("BASKET_REMOVE_BTN", langCode), fontSize = 12.5.sp, color = MastermindColors.Muted)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.text,
                            fontSize = 14.sp,
                            color = if (isDelivered) MastermindColors.Muted else MastermindColors.Ink,
                            lineHeight = 20.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(Phase1UiCopy.text("BASKET_EST_COST_LBL", langCode), fontSize = 14.sp, color = MastermindColors.Muted)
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
                                    modifier = Modifier.width(105.dp)
                                )
                            }
                            listOf(
                                Triple("needed", "📦 $neededLabel", MastermindColors.Muted),
                                Triple("ordered", "🚚 $orderedLabel", MastermindColors.Accent),
                                Triple("delivered", "✅ $deliveredLabel", MastermindColors.Accent2)
                            ).forEach { (statusKey, chipText, chipColor) ->
                                val selectedChip = itemStatus == statusKey
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selectedChip) chipColor.copy(alpha = 0.22f) else MastermindColors.Card,
                                    border = BorderStroke(
                                        if (selectedChip) 1.5.dp else 1.dp,
                                        if (selectedChip) chipColor else MastermindColors.Line
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clickable {
                                            if (onSetDeliveryStatus != null) {
                                                onSetDeliveryStatus(item.id, statusKey)
                                            } else {
                                                onCycleDeliveryStatus(item.id)
                                            }
                                        }
                                        .testTag("basket_status_chip_${item.id}_$statusKey")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = chipText,
                                            color = if (selectedChip) chipColor else MastermindColors.Muted,
                                            fontWeight = if (selectedChip) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                            var showDelivEdit by rememberSaveable(item.id) { mutableStateOf(false) }
                            OutlinedButton(
                                onClick = { showDelivEdit = !showDelivEdit },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (item.vendor.isNotBlank() || item.etaLabel.isNotBlank()) MastermindColors.BlueprintBlue else MastermindColors.Line),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("basket_delivery_edit_${item.id}")
                            ) {
                                Text(
                                    if (item.vendor.isNotBlank() || item.etaLabel.isNotBlank()) "📋 Delivery Info" else "+ Vendor / ETA",
                                    color = if (item.vendor.isNotBlank() || item.etaLabel.isNotBlank()) MastermindColors.BlueprintBlue else MastermindColors.Muted,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            if (!showDelivEdit && (item.vendor.isNotBlank() || item.etaLabel.isNotBlank() || item.deliveryNote.isNotBlank())) {
                                Text(
                                    text = listOfNotNull(
                                        item.vendor.takeIf { it.isNotBlank() }?.let { "Supplier: $it" },
                                        item.etaLabel.takeIf { it.isNotBlank() }?.let { "ETA: $it" },
                                        item.deliveryNote.takeIf { it.isNotBlank() }
                                    ).joinToString(" · "),
                                    color = MastermindColors.BlueprintBlue,
                                    fontSize = 12.sp,
                                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
                                )
                            }
                            if (showDelivEdit) {
                                val delivColors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MastermindColors.Card,
                                    unfocusedContainerColor = MastermindColors.Card,
                                    focusedBorderColor = MastermindColors.BlueprintBlue,
                                    unfocusedBorderColor = MastermindColors.Line,
                                    focusedTextColor = MastermindColors.Ink,
                                    unfocusedTextColor = MastermindColors.Ink
                                )
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                        OutlinedTextField(
                                            value = item.vendor,
                                            onValueChange = { v -> onUpdateDeliveryDetails(item.id, v, item.etaLabel, item.deliveryNote) },
                                            label = { Text(tr("Vendor / Supplier")) },
                                            singleLine = true,
                                            colors = delivColors,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = item.etaLabel,
                                            onValueChange = { e -> onUpdateDeliveryDetails(item.id, item.vendor, e, item.deliveryNote) },
                                            label = { Text(tr("ETA Date / Time")) },
                                            placeholder = { Text(tr("e.g. Fri 8 AM"), color = MastermindColors.Muted) },
                                            singleLine = true,
                                            colors = delivColors,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    OutlinedTextField(
                                        value = item.deliveryNote,
                                        onValueChange = { n -> onUpdateDeliveryDetails(item.id, item.vendor, item.etaLabel, n) },
                                        label = { Text(tr("Delivery Notes (PO #, drop spot, forklift)")) },
                                        singleLine = true,
                                        colors = delivColors,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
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
            if (basketItems.isNotEmpty()) {
                Button(
                    onClick = {
                        val safeName = jobName.ifBlank { "My project" }
                        val neededItems = basketItems.filter { !it.checked && it.deliveryStatus == "needed" }
                        val orderItems = neededItems.ifEmpty { basketItems }
                        val orderMsg = buildString {
                            appendLine("LUMBER YARD / MATERIAL ORDER — $safeName")
                            if (activeProject.jobAddress.isNotBlank()) appendLine("Delivery Address: ${activeProject.jobAddress}")
                            if (activeProject.gateNote.isNotBlank()) appendLine("Drop Note: ${activeProject.gateNote}")
                            if (activeProject.clientPhone.isNotBlank() || activeProject.clientName.isNotBlank()) {
                                appendLine("Site Contact: ${activeProject.clientName} ${activeProject.clientPhone}".trim())
                            }
                            appendLine("--- ITEMS NEEDED (${orderItems.size}) ---")
                            orderItems.forEach { item ->
                                val meta = listOfNotNull(
                                    item.vendor.takeIf { it.isNotBlank() }?.let { "Vendor: $it" },
                                    item.etaLabel.takeIf { it.isNotBlank() }?.let { "ETA: $it" },
                                    item.deliveryNote.takeIf { it.isNotBlank() }
                                ).joinToString(" | ")
                                appendLine("• ${item.title}: ${item.text.replace("\n", " | ")}${if (meta.isNotBlank()) " [$meta]" else ""}")
                            }
                            appendLine("Please confirm availability & delivery window. Thank you!")
                        }.trim()
                        PrintAndShare.shareText(context, "Supplier Order — $safeName", orderMsg)
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MastermindColors.BlueprintBlue, contentColor = Color.White),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("basket_text_supplier_order_btn")
                ) {
                    Text(tr("📲 Text Order to Supplier"), fontWeight = FontWeight.ExtraBold)
                }

                OutlinedButton(
                    onClick = {
                        val safeName = jobName.ifBlank { "My project" }
                        val loadedCount = basketItems.count { it.checked || it.deliveryStatus == "delivered" }
                        val orderedCount = basketItems.count { !it.checked && it.deliveryStatus == "ordered" }
                        val neededCount = (basketItems.size - loadedCount - orderedCount).coerceAtLeast(0)
                        val briefMsg = buildString {
                            appendLine("☀️ MORNING CREW BRIEF — $safeName")
                            if (activeProject.jobAddress.isNotBlank()) appendLine("📍 Site: ${activeProject.jobAddress}")
                            if (activeProject.gateNote.isNotBlank()) appendLine("🔑 Access / Drop: ${activeProject.gateNote}")
                            if (activeProject.clientName.isNotBlank()) appendLine("👤 Client: ${activeProject.clientName}")
                            appendLine("📦 Materials: $loadedCount on site · $orderedCount ordered · $neededCount still needed")
                            if (activeCutSheet != null) {
                                val doneCuts = activeCutSheet.cuts.count { it.done }
                                val openCuts = activeCutSheet.cuts.filterNot { it.done }
                                appendLine("🪚 Active Cut Sheet: ${activeCutSheet.title} ($doneCuts/${activeCutSheet.cuts.size} done)")
                                openCuts.take(6).forEach { c ->
                                    appendLine("   - ${c.qty}× ${c.label}: ${c.length}${if (c.angle.isNotBlank()) " (${c.angle})" else ""}")
                                }
                            }
                            appendLine("Stay safe, check 3-4-5 square, and call if short on site.")
                        }.trim()
                        PrintAndShare.shareText(context, "Morning Crew Brief — $safeName", briefMsg)
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MastermindColors.Accent2),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("basket_morning_crew_brief_btn")
                ) {
                    Text(tr("☀️ Morning Crew Brief"), color = MastermindColors.Accent2, fontWeight = FontWeight.ExtraBold)
                }
            }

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
                Text(Localization.btn("📋 Copy the whole list", langCode), fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = {
                    val safeName = jobName.ifBlank { "My project" }
                    val escName = PrintAndShare.escapeHtml(safeName)
                    val clientMeta = if (activeProject.clientName.isNotBlank() || activeProject.jobAddress.isNotBlank()) {
                        "<div class='meta'><b>Client:</b> ${PrintAndShare.escapeHtml(activeProject.clientName)} &nbsp;·&nbsp; <b>Site:</b> ${PrintAndShare.escapeHtml(activeProject.jobAddress)}</div>"
                    } else ""
                    val itemsHtml = basketItems.joinToString("") {
                        "<div class='item'><h3>${PrintAndShare.escapeHtml(it.title)}</h3><div class='item-body'>${PrintAndShare.escapeHtml(it.text).replace("\n", "<br/>")}</div></div>"
                    }
                    val letterhead = PrintAndShare.letterheadHtml(pro.companyProfile, pro.isProUnlocked)
                    val html = "$letterhead<h2>$escName — Materials List</h2>$clientMeta$itemsHtml<div class='foot'>My Mastermind · a Mark Richard Sessions project</div>"
                    PrintAndShare.printHtml(context, safeName, html)
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MastermindColors.Accent2, contentColor = MastermindColors.Accent2DarkInk),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(Localization.btn("🖨️ Print the whole list", langCode), fontWeight = FontWeight.ExtraBold)
            }

            OutlinedButton(
                onClick = onClearBasket,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MastermindColors.Line),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(Localization.btn("Clear basket", langCode), color = MastermindColors.Ink, fontWeight = FontWeight.SemiBold)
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
                Text(Localization.btn("💼 Build Customer Quote PDF", langCode), fontWeight = FontWeight.ExtraBold)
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
    var linFt by rememberSaveable(priceBook.linFt) { mutableStateOf(fmtP(priceBook.linFt)) }
    var door by rememberSaveable(priceBook.door) { mutableStateOf(fmtP(priceBook.door)) }
    var window by rememberSaveable(priceBook.window) { mutableStateOf(fmtP(priceBook.window)) }
    var pallet by rememberSaveable(priceBook.pallet) { mutableStateOf(fmtP(priceBook.pallet)) }
    var sqFtFinish by rememberSaveable(priceBook.sqFtFinish) { mutableStateOf(fmtP(priceBook.sqFtFinish)) }
    var cabinetLf by rememberSaveable(priceBook.cabinetLf) { mutableStateOf(fmtP(priceBook.cabinetLf)) }
    var circuit by rememberSaveable(priceBook.circuit) { mutableStateOf(fmtP(priceBook.circuit)) }

    fun pushUpdate(
        nYd: String = yd, nBag: String = bag, nBundle: String = bundle, nSheet: String = sheet,
        nSheetDry: String = sheetDry, nStud: String = stud, nBoard: String = board, nBlock: String = block,
        nWrap: String = rollWrap, nBatt: String = rollBatt, nRoll: String = roll, nSq: String = square,
        nGal: String = gallon, nPanel: String = panel, nPost: String = post, nBox: String = box,
        nTon: String = ton, nStick: String = stick, nLinFt: String = linFt, nDoor: String = door,
        nWindow: String = window, nPallet: String = pallet, nSqFtFinish: String = sqFtFinish,
        nCabLf: String = cabinetLf, nCircuit: String = circuit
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
                stick = nStick.toDoubleOrNull() ?: priceBook.stick,
                linFt = nLinFt.toDoubleOrNull() ?: priceBook.linFt,
                door = nDoor.toDoubleOrNull() ?: priceBook.door,
                window = nWindow.toDoubleOrNull() ?: priceBook.window,
                pallet = nPallet.toDoubleOrNull() ?: priceBook.pallet,
                sqFtFinish = nSqFtFinish.toDoubleOrNull() ?: priceBook.sqFtFinish,
                cabinetLf = nCabLf.toDoubleOrNull() ?: priceBook.cabinetLf,
                circuit = nCircuit.toDoubleOrNull() ?: priceBook.circuit
            )
        )
    }

    ToolCard(
        tool = ToolId.PRICE_BOOK,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = null,
        noteText = "Defaults are 2026 national ballparks — your yard's prices are the truth. All 25 units feed Project Basket & 7-Phase Build-a-House budgets automatically.",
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
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Trim/Gutter ($/lin ft)", linFt, { linFt = it; pushUpdate(nLinFt = it) }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Door pre-hung ($)", door, { door = it; pushUpdate(nDoor = it) }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Window unit ($)", window, { window = it; pushUpdate(nWindow = it) }) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Sod / Paver pallet ($)", pallet, { pallet = it; pushUpdate(nPallet = it) }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Finish floor ($/sq ft)", sqFtFinish, { sqFtFinish = it; pushUpdate(nSqFtFinish = it) }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Cabinets ($/lin ft)", cabinetLf, { cabinetLf = it; pushUpdate(nCabLf = it) }) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Electrical circuit ($)", circuit, { circuit = it; pushUpdate(nCircuit = it) }) }
            Box(Modifier.weight(1f)) {}
            Box(Modifier.weight(1f)) {}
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
        canonicalAnswerPlain = ans.canonicalPlain,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LaborBidTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    jobName: String,
    basketItems: List<BasketItem>,
    basketTotalDollars: Double,
    companyProfile: CompanyProfile = CompanyProfile(),
    onCompanyProfileChange: (CompanyProfile) -> Unit = {},
    activeProject: SavedProject = SavedProject(1L, "My project"),
    onAddInvoice: (title: String, milestoneType: String, amount: Double, dueDateLabel: String, notes: String) -> Unit = { _, _, _, _, _ -> },
    onCycleInvoiceStatus: (Long) -> Unit = {},
    onDeleteInvoice: (Long) -> Unit = {},
    onSaveClientSignature: (String) -> Unit = {},
    onAddChangeOrder: (title: String, description: String, amount: Double, clientInitials: String, status: String, initialsTimestampLabel: String) -> Unit = { _, _, _, _, _, _ -> },
    onCycleChangeOrderStatus: (Long) -> Unit = {},
    onStampChangeOrderInitials: (Long, String) -> Unit = { _, _ -> },
    onDeleteChangeOrder: (Long) -> Unit = {},
    onUpdateBaseBid: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val pro = LocalProAccess.current
    val bidLang = LocalLanguageCode.current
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
    var showInvoiceBuilder by rememberSaveable { mutableStateOf(false) }
    var showSignatureDialog by rememberSaveable { mutableStateOf(false) }
    var isChangeOrder by rememberSaveable { mutableStateOf(false) }
    var customerName by rememberSaveable(activeProject.id, activeProject.clientName) {
        mutableStateOf(activeProject.clientName)
    }
    var quoteTitle by rememberSaveable(jobName) { mutableStateOf(jobName.ifBlank { "Construction Proposal" }) }
    var scopeTerms by rememberSaveable { mutableStateOf("Includes materials, labor, and standard cleanup. Proposal valid for 30 days. 50% deposit due upon material order.") }
    var changeOrderReason by rememberSaveable { mutableStateOf("") }
    var clientInitials by rememberSaveable { mutableStateOf("") }
    var clientInitialsTimestamp by rememberSaveable { mutableStateOf("") }
    var coBaseBidTxt by rememberSaveable(activeProject.id, activeProject.quotedBidAmount) {
        mutableStateOf(activeProject.quotedBidAmount)
    }
    var hideMarkup by rememberSaveable { mutableStateOf(true) }
    var includeBasketItems by rememberSaveable { mutableStateOf(true) }

    var invTitleTxt by rememberSaveable { mutableStateOf("30% Material Deposit Draw") }
    var invAmountTxt by rememberSaveable { mutableStateOf("") }
    var invDueTxt by rememberSaveable { mutableStateOf("Due on receipt") }
    var invNoteTxt by rememberSaveable { mutableStateOf("") }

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
        canonicalAnswerPlain = ans.canonicalPlain,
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
                Text(tr("📄 Customer Quote PDF"), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = {
                    if (showQuoteBuilder && isChangeOrder) showQuoteBuilder = false
                    else { isChangeOrder = true; showQuoteBuilder = true }
                },
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, MastermindColors.Accent),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("toggle_change_order_btn")
            ) {
                Text(Phase1UiCopy.text("CO_SLIP_BTN", bidLang), color = MastermindColors.Accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            OutlinedButton(
                onClick = { showInvoiceBuilder = !showInvoiceBuilder },
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, MastermindColors.BlueprintBlue),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("toggle_progress_invoices_btn")
            ) {
                Text(
                    "💳 Progress Invoices (${activeProject.invoices.size})",
                    color = MastermindColors.BlueprintBlue,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
            }
            OutlinedButton(
                onClick = { showSignatureDialog = true },
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    1.dp,
                    if (activeProject.clientSignatureBase64.isNotBlank()) MastermindColors.Accent2 else MastermindColors.Line
                ),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("open_client_signature_btn")
            ) {
                val bidLang = LocalLanguageCode.current
                Text(
                    text = if (activeProject.clientSignatureBase64.isNotBlank()) {
                        Localization.ui("CLIENT_SIG_SIGNED", bidLang)
                    } else {
                        Localization.ui("CLIENT_SIG_BTN", bidLang)
                    },
                    color = if (activeProject.clientSignatureBase64.isNotBlank()) MastermindColors.Accent2 else MastermindColors.Ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
            OutlinedButton(
                onClick = {
                    val delivered = activeProject.items.count { it.checked || it.deliveryStatus == "delivered" }
                    val totalMats = activeProject.items.size
                    val totalBilled = activeProject.invoices.sumOf { it.amount }
                    val totalPaid = activeProject.invoices.sumOf { it.paidAmount }
                    val openBal = max(0.0, totalBilled - totalPaid)
                    val msg = buildString {
                        appendLine("Hi ${activeProject.clientName.ifBlank { "there" }}, quick progress update on ${jobName.ifBlank { "your project" }}:")
                        if (totalMats > 0) appendLine("• Materials: $delivered/$totalMats items on site")
                        if (activeProject.photoLog.isNotEmpty()) appendLine("• Site Photos Logged: ${activeProject.photoLog.size}")
                        if (activeProject.invoices.isNotEmpty()) {
                            appendLine("• Billing: $${formatNumber(totalPaid, 0)} paid · $${formatNumber(openBal, 0)} open balance")
                        }
                        append("Let us know if you have any questions!")
                    }
                    PrintAndShare.sendSms(context, activeProject.clientPhone, msg, "Send Client Update")
                },
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, MastermindColors.Accent2),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("client_progress_sms_btn")
            ) {
                Text(Localization.ui("CLIENT_SMS_BTN", LocalLanguageCode.current), color = MastermindColors.Accent2, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            OutlinedButton(
                onClick = {
                    if (!pro.isProUnlocked) {
                        pro.onRequirePro()
                        return@OutlinedButton
                    }
                    val today = SimpleDateFormat("MMMM d, yyyy", Locale.US).format(Date())
                    val lh = PrintAndShare.letterheadHtml(companyProfile, pro.isProUnlocked)
                    val escJob = PrintAndShare.escapeHtml(jobName.ifBlank { "Construction Project" })
                    val escClient = PrintAndShare.escapeHtml(activeProject.clientName.ifBlank { "Property Owner" })
                    val escAddr = PrintAndShare.escapeHtml(activeProject.jobAddress.ifBlank { "Property Site" })
                    val escCo = PrintAndShare.escapeHtml(companyProfile.businessName.ifBlank { "Contractor" })
                    val totalBilled = activeProject.invoices.sumOf { it.amount }
                    val totalPaid = activeProject.invoices.sumOf { it.paidAmount }
                    val openBal = max(0.0, totalBilled - totalPaid)
                    val isFinalPaid = activeProject.invoices.isNotEmpty() && openBal <= 0.01
                    val waiverTitle = if (isFinalPaid) {
                        "UNCONDITIONAL LIEN WAIVER &amp; RELEASE UPON FINAL PAYMENT"
                    } else {
                        "CONDITIONAL LIEN WAIVER UPON RECEIPT OF FINAL PAYMENT ($${formatNumber(openBal, 2)})"
                    }
                    val sigHtml = if (activeProject.clientSignatureBase64.isNotBlank()) {
                        "<img src='data:image/png;base64,${activeProject.clientSignatureBase64}' style='max-height:70px;max-width:240px;display:block;margin-bottom:4px;' />"
                    } else ""
                    val html = """
                        $lh
                        <h2>PROJECT CLOSEOUT, 1-YEAR WARRANTY &amp; LIEN WAIVER</h2>
                        <div class="meta">Job: $escJob · Site: $escAddr · Owner: $escClient · Date: $today</div>
                        <h3>1. Certificate of Completion &amp; Workmanship Warranty</h3>
                        <p style="font-size:13.5px;line-height:1.5;">
                          $escCo warrants all installation and workmanship performed on <b>$escJob</b> at $escAddr to be free from defects in material installation and workmanship for <b>one (1) year</b> from $today. Manufacturer product warranties apply separately.
                        </p>
                        <p style="font-size:12.5px;color:#555;">Pre-Cover Proof Photos Logged: ${activeProject.photoLog.size} · OSHA Safety Sign-Offs: ${activeProject.safetySignOffs.size}</p>
                        <h3>2. $waiverTitle</h3>
                        <p style="font-size:13px;line-height:1.5;">
                          Upon receipt of payment totaling <b>$${formatNumber(totalBilled.coerceAtLeast(bid), 2)}</b> (Paid to date: $${formatNumber(totalPaid, 2)}, Remaining: $${formatNumber(openBal, 2)}), the undersigned Contractor waives and releases any mechanic's lien or claim against $escAddr for labor, services, or materials furnished through $today.
                        </p>
                        <div style='margin-top:24px;display:flex;justify-content:space-between;gap:24px;'>
                          <div style='flex:1;'>$sigHtml<div style='border-top:1px solid #333;padding-top:6px;font-size:12px;'>Property Owner / Client Acceptance ($today)</div></div>
                          <div style='flex:1;padding-top:${if (sigHtml.isNotEmpty()) "74px" else "0px"};'><div style='border-top:1px solid #333;padding-top:6px;font-size:12px;'>Authorized Contractor Signature ($escCo)</div></div>
                        </div>
                        <div class="foot">Prepared with My Mastermind · Job Closeout &amp; Warranty Packet</div>
                    """.trimIndent()
                    PrintAndShare.printHtml(context, "Closeout_Warranty_$escJob", html)
                },
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, MastermindColors.Accent),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("closeout_warranty_pdf_btn")
            ) {
                Text(
                    if (pro.isProUnlocked) Localization.ui("CLOSEOUT_WARRANTY_PDF", LocalLanguageCode.current) else "🏁 Closeout PDF · PRO",
                    color = MastermindColors.Accent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }

        if (showSignatureDialog) {
            ClientSignatureDialog(
                existingBase64 = activeProject.clientSignatureBase64,
                onSaveBase64 = { b64 -> onSaveClientSignature(b64) },
                onClearSignature = { onSaveClientSignature("") },
                onDismiss = { showSignatureDialog = false }
            )
        }

        AnimatedVisibility(visible = showInvoiceBuilder) {
            val baseInvoiceBid = activeProject.quotedBidAmount.toDoubleOrNull()?.takeIf { it > 0.0 } ?: bid
            val totalBilled = activeProject.invoices.sumOf { it.amount }
            val totalCollected = activeProject.invoices.sumOf { it.paidAmount }
            val invFieldColors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MastermindColors.Card,
                unfocusedContainerColor = MastermindColors.Card,
                focusedBorderColor = MastermindColors.BlueprintBlue,
                unfocusedBorderColor = MastermindColors.Line,
                focusedTextColor = MastermindColors.Ink,
                unfocusedTextColor = MastermindColors.Ink,
                focusedLabelColor = MastermindColors.Muted,
                unfocusedLabelColor = MastermindColors.Muted
            )
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                shape = RoundedCornerShape(12.dp),
                color = MastermindColors.InputBg,
                border = BorderStroke(1.2.dp, MastermindColors.BlueprintBlue)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        tr("💳 1-TAP PROGRESS INVOICES & DRAW REQUESTS"),
                        color = MastermindColors.BlueprintBlue,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp
                    )
                    if (activeProject.clientName.isNotBlank() || activeProject.jobAddress.isNotBlank()) {
                        Text(
                            "Client: ${activeProject.clientName.ifBlank { "—" }} · Site: ${activeProject.jobAddress.ifBlank { "—" }}",
                            color = MastermindColors.Muted,
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        "Draw Presets (based on $${formatInt(baseInvoiceBid.roundToInt())} bid):",
                        color = MastermindColors.Muted,
                        fontSize = 12.sp
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "30% Deposit" to 0.30,
                            "40% Rough-In" to 0.40,
                            "30% Final" to 0.30,
                            "100% Full" to 1.00
                        ).forEach { (presetLabel, pct) ->
                            val amtVal = (baseInvoiceBid * pct).roundToInt().toDouble()
                            OutlinedButton(
                                onClick = {
                                    invTitleTxt = "$presetLabel Draw"
                                    invAmountTxt = amtVal.roundToInt().toString()
                                },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, MastermindColors.BlueprintBlue.copy(alpha = 0.7f)),
                                modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                            ) {
                                Text("$presetLabel ($${formatInt(amtVal.roundToInt())})", color = MastermindColors.Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = invTitleTxt,
                            onValueChange = { invTitleTxt = it },
                            label = { Text(tr("Draw / Invoice Title")) },
                            singleLine = true,
                            colors = invFieldColors,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1.3f).testTag("invoice_title_input")
                        )
                        OutlinedTextField(
                            value = invAmountTxt.ifBlank { (baseInvoiceBid * 0.30).roundToInt().toString() },
                            onValueChange = { invAmountTxt = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text(tr("Amount ($)")) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = invFieldColors,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(0.8f).testTag("invoice_amount_input")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = invDueTxt,
                            onValueChange = { invDueTxt = it },
                            label = { Text(tr("Terms / Due")) },
                            singleLine = true,
                            colors = invFieldColors,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val resolvedAmt = (invAmountTxt.toDoubleOrNull() ?: (baseInvoiceBid * 0.30)).coerceAtLeast(1.0)
                                onAddInvoice(invTitleTxt, "Progress Draw", resolvedAmt, invDueTxt, invNoteTxt)
                                invAmountTxt = ""
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MastermindColors.Accent2,
                                contentColor = MastermindColors.Accent2DarkInk
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 52.dp)
                                .testTag("create_progress_invoice_btn")
                        ) {
                            Text(tr("+ Save Draw"), fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    if (activeProject.invoices.isNotEmpty()) {
                        val langCode = LocalLanguageCode.current
                        var pendingReminderInv by remember { mutableStateOf<ProgressInvoice?>(null) }
                        var pendingDelayHrs by remember { mutableIntStateOf(48) }
                        var alertRefreshTick by remember { mutableIntStateOf(0) }
                        val notifPermLauncher = rememberLauncherForActivityResult(
                            ActivityResultContracts.RequestPermission()
                        ) { granted ->
                            val target = pendingReminderInv
                            pendingReminderInv = null
                            if (granted && target != null) {
                                val openBal = max(0.0, target.amount - target.paidAmount)
                                JobsiteNotificationScheduler.scheduleInvoiceReminder(
                                    context = context,
                                    invoiceId = target.id,
                                    invoiceTitle = target.title,
                                    jobName = jobName,
                                    balanceDue = openBal,
                                    delayHours = pendingDelayHrs,
                                    langCode = langCode
                                )
                                alertRefreshTick++
                                Toast.makeText(
                                    context,
                                    "${FieldUiCopy.text("REMIND_SET_TOAST", langCode)} (${FieldUiCopy.delayChipLabel(pendingDelayHrs)})",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else if (!granted && target != null) {
                                Toast.makeText(context, FieldUiCopy.text("NOTIF_DISABLED_TOAST", langCode), Toast.LENGTH_SHORT).show()
                            }
                        }

                        HorizontalDivider(color = MastermindColors.Line)
                        Text(
                            "Billed: $${formatNumber(totalBilled, 0)} · Collected: $${formatNumber(totalCollected, 0)} · Balance Due: $${formatNumber(max(0.0, totalBilled - totalCollected), 0)}",
                            color = MastermindColors.Accent2,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp
                        )
                        activeProject.invoices.forEach { inv ->
                            val (statusLbl, statusClr) = when (inv.status) {
                                "paid" -> "✅ PAID" to MastermindColors.Accent2
                                "partial" -> "🌓 PARTIAL" to MastermindColors.Accent
                                else -> "⏳ UNPAID" to MastermindColors.CoralError
                            }
                            val reqCode = JobsiteNotificationScheduler.invoiceRequestCode(inv.id)
                            val alertActive = remember(inv.id, alertRefreshTick) {
                                JobsiteNotificationScheduler.isScheduled(context, reqCode)
                            }
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = MastermindColors.Card,
                                border = BorderStroke(1.dp, statusClr.copy(alpha = 0.65f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(inv.title, color = MastermindColors.Ink, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                            Text(
                                                "${inv.createdLabel} · ${inv.dueDateLabel} · $${formatNumber(inv.amount, 2)}",
                                                color = MastermindColors.Muted,
                                                fontSize = 12.sp
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                if (inv.status == "partial") {
                                                    JobsiteNotificationScheduler.cancelAlert(context, reqCode)
                                                    alertRefreshTick++
                                                }
                                                onCycleInvoiceStatus(inv.id)
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, statusClr),
                                            modifier = Modifier
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("cycle_invoice_status_${inv.id}")
                                        ) {
                                            Text(statusLbl, color = statusClr, fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp)
                                        }
                                    }
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                val bal = max(0.0, inv.amount - inv.paidAmount)
                                                val smsMsg = buildString {
                                                    appendLine("INVOICE / DRAW REQUEST — ${jobName.ifBlank { "Project" }}")
                                                    if (activeProject.clientName.isNotBlank()) appendLine("Client: ${activeProject.clientName}")
                                                    if (activeProject.jobAddress.isNotBlank()) appendLine("Site: ${activeProject.jobAddress}")
                                                    appendLine("Milestone: ${inv.title}")
                                                    appendLine("Invoice Amount: $${formatNumber(inv.amount, 2)}")
                                                    if (inv.paidAmount > 0.0) appendLine("Paid: $${formatNumber(inv.paidAmount, 2)} · Balance Due: $${formatNumber(bal, 2)}")
                                                    appendLine("Terms: ${inv.dueDateLabel}")
                                                    if (companyProfile.businessName.isNotBlank()) appendLine("Make payable to: ${companyProfile.businessName}")
                                                }.trim()
                                                PrintAndShare.sendSms(context, activeProject.clientPhone, smsMsg, "Send Draw Invoice")
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, MastermindColors.Accent2),
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                        ) {
                                            Text(FieldUiCopy.text("TEXT_DRAW_BTN", langCode), color = MastermindColors.Accent2, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val lh = PrintAndShare.letterheadHtml(companyProfile, pro.isProUnlocked)
                                                val bal = max(0.0, inv.amount - inv.paidAmount)
                                                val escJob = PrintAndShare.escapeHtml(jobName.ifBlank { "Construction Project" })
                                                val escClient = PrintAndShare.escapeHtml(activeProject.clientName.ifBlank { "Valued Client" })
                                                val escAddr = PrintAndShare.escapeHtml(activeProject.jobAddress)
                                                val escInv = PrintAndShare.escapeHtml(inv.title)
                                                val invSigHtml = if (activeProject.clientSignatureBase64.isNotBlank()) {
                                                    "<div style='margin-top:20px;'><img src='data:image/png;base64,${activeProject.clientSignatureBase64}' style='max-height:64px;max-width:220px;display:block;margin-bottom:4px;' /><div style='border-top:1px solid #333;width:240px;padding-top:4px;font-size:11px;'>Client Acceptance</div></div>"
                                                } else ""
                                                val html = """
                                                    $lh
                                                    <h2>PROGRESS INVOICE — $escInv</h2>
                                                    <div class="meta">Job: $escJob · Issued: ${PrintAndShare.escapeHtml(inv.createdLabel)} · Status: ${inv.status.uppercase()}</div>
                                                    <p><b>Bill To:</b> $escClient${if (escAddr.isNotBlank()) "<br/><b>Jobsite:</b> $escAddr" else ""}</p>
                                                    <table>
                                                      <tr><td>Milestone / Draw Scope</td><td class="val">$escInv</td></tr>
                                                      <tr><td>Terms</td><td class="val">${PrintAndShare.escapeHtml(inv.dueDateLabel)}</td></tr>
                                                      <tr><td>Invoice Amount</td><td class="val">$${formatNumber(inv.amount, 2)}</td></tr>
                                                      <tr><td>Payments Received</td><td class="val">$${formatNumber(inv.paidAmount, 2)}</td></tr>
                                                      <tr style="background:#f4f4f4;font-size:16px;"><td><b>BALANCE DUE</b></td><td class="val"><b>$${formatNumber(bal, 2)}</b></td></tr>
                                                    </table>
                                                    $invSigHtml
                                                    <div class="foot">Prepared with My Mastermind · Thank you for your business!</div>
                                                """.trimIndent()
                                                PrintAndShare.printHtml(context, "Invoice_${inv.id}", html)
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, MastermindColors.Accent),
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                        ) {
                                            Text(FieldUiCopy.text("PRINT_PDF_BTN", langCode), color = MastermindColors.Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                        if (inv.status != "paid") {
                                            var delayMenuOpen by remember { mutableStateOf(false) }
                                            Box {
                                                OutlinedButton(
                                                    onClick = {
                                                        if (alertActive) {
                                                            JobsiteNotificationScheduler.cancelAlert(context, reqCode)
                                                            alertRefreshTick++
                                                            Toast.makeText(context, FieldUiCopy.text("REMIND_CANCEL_TOAST", langCode), Toast.LENGTH_SHORT).show()
                                                        } else {
                                                            delayMenuOpen = true
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(8.dp),
                                                    border = BorderStroke(1.dp, if (alertActive) MastermindColors.Accent2 else MastermindColors.BlueprintBlue),
                                                    modifier = Modifier
                                                        .defaultMinSize(minHeight = 48.dp)
                                                        .testTag("invoice_remind_btn_${inv.id}")
                                                ) {
                                                    Text(
                                                        if (alertActive) FieldUiCopy.text("ALERT_ON_BTN", langCode) else "${FieldUiCopy.text("REMIND_BTN", langCode)} ▾",
                                                        color = if (alertActive) MastermindColors.Accent2 else MastermindColors.BlueprintBlue,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp
                                                    )
                                                }
                                                DropdownMenu(
                                                    expanded = delayMenuOpen,
                                                    onDismissRequest = { delayMenuOpen = false }
                                                ) {
                                                    listOf(24, 48, 168).forEach { hrs ->
                                                        DropdownMenuItem(
                                                            text = {
                                                                Text(
                                                                    "${FieldUiCopy.text("REMIND_BTN", langCode)} · ${FieldUiCopy.delayChipLabel(hrs)}",
                                                                    fontWeight = FontWeight.Bold
                                                                )
                                                            },
                                                            onClick = {
                                                                delayMenuOpen = false
                                                                pendingDelayHrs = hrs
                                                                if (JobsiteNotificationScheduler.hasNotificationPermission(context)) {
                                                                    val openBal = max(0.0, inv.amount - inv.paidAmount)
                                                                    JobsiteNotificationScheduler.scheduleInvoiceReminder(
                                                                        context = context,
                                                                        invoiceId = inv.id,
                                                                        invoiceTitle = inv.title,
                                                                        jobName = jobName,
                                                                        balanceDue = openBal,
                                                                        delayHours = hrs,
                                                                        langCode = langCode
                                                                    )
                                                                    alertRefreshTick++
                                                                    Toast.makeText(
                                                                        context,
                                                                        "${FieldUiCopy.text("REMIND_SET_TOAST", langCode)} (${FieldUiCopy.delayChipLabel(hrs)})",
                                                                        Toast.LENGTH_SHORT
                                                                    ).show()
                                                                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                                    pendingReminderInv = inv
                                                                    notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                                }
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                JobsiteNotificationScheduler.cancelAlert(context, reqCode)
                                                onDeleteInvoice(inv.id)
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, MastermindColors.Line),
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                        ) {
                                            Text("✕", color = MastermindColors.CoralError, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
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
                        if (isChangeOrder) Phase1UiCopy.text("CO_HDR", bidLang) else "📄 CLIENT-READY PROPOSAL / QUOTE PDF",
                        color = if (isChangeOrder) MastermindColors.Accent else MastermindColors.Accent2,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                    if (isChangeOrder) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = MastermindColors.Accent.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, MastermindColors.Accent.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("change_order_field_record_badge")
                        ) {
                            Text(
                                text = "📋 ${Phase1UiCopy.text("CO_FIELD_RECORD_BADGE", bidLang)}",
                                color = MastermindColors.Accent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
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
                                    tr("🏢 COMPANY LETTERHEAD (STAMPED ON ALL PDFS)"),
                                    color = MastermindColors.Accent2,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = companyProfile.businessName,
                                    onValueChange = { onCompanyProfileChange(companyProfile.copy(businessName = it)) },
                                    label = { Text(tr("Business / Contractor Name")) },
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
                                        label = { Text(tr("Phone")) },
                                        singleLine = true,
                                        colors = fieldColors,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = companyProfile.licenseNumber,
                                        onValueChange = { onCompanyProfileChange(companyProfile.copy(licenseNumber = it)) },
                                        label = { Text(tr("License #")) },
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
                                        label = { Text(tr("Email or Website")) },
                                        singleLine = true,
                                        colors = fieldColors,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = companyProfile.tagline,
                                        onValueChange = { onCompanyProfileChange(companyProfile.copy(tagline = it)) },
                                        label = { Text(tr("Tagline (optional)")) },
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
                                            tr("🏢 Company Letterhead on All PDFs [PRO]"),
                                            color = MastermindColors.Accent,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.5.sp
                                        )
                                        Text(
                                            tr("Stamp your business name, phone, website & license # on every quote, change order & blueprint."),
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
                                        Text(tr("⭐ Pro"), color = MastermindColors.Accent, fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text(tr("Customer Name (optional)")) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = quoteTitle,
                        onValueChange = { quoteTitle = it },
                        label = { Text(tr("Project Title")) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (isChangeOrder) {
                        val baseContractVal = coBaseBidTxt.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                        val priorApprovedCoTotal = activeProject.changeOrders
                            .filter { it.status == "approved" }
                            .sumOf { it.amount }
                        val updatedContractWithThisCo = baseContractVal + priorApprovedCoTotal + bid

                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = changeOrderReason,
                            onValueChange = { changeOrderReason = it },
                            label = { Text(Phase1UiCopy.text("CO_REASON_LBL", bidLang)) },
                            placeholder = { Text(Phase1UiCopy.text("CO_REASON_HINT", bidLang), color = MastermindColors.Muted) },
                            minLines = 2,
                            maxLines = 4,
                            colors = fieldColors,
                            shape = RoundedCornerShape(9.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = coBaseBidTxt,
                                onValueChange = { raw ->
                                    coBaseBidTxt = raw
                                    onUpdateBaseBid(raw)
                                },
                                label = { Text(Phase1UiCopy.text("CO_BASE_CONTRACT_LBL", bidLang)) },
                                placeholder = { Text("0", color = MastermindColors.Muted) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = fieldColors,
                                shape = RoundedCornerShape(9.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("change_order_base_bid_input")
                            )
                            OutlinedTextField(
                                value = clientInitials,
                                onValueChange = { raw ->
                                    val clean = raw.take(12).uppercase()
                                    clientInitials = clean
                                    clientInitialsTimestamp = if (clean.isNotBlank()) {
                                        SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.US).format(Date())
                                    } else {
                                        ""
                                    }
                                },
                                label = { Text(Phase1UiCopy.text("CO_INITIALS_LBL", bidLang)) },
                                placeholder = { Text(Phase1UiCopy.text("CO_INITIALS_HINT", bidLang), color = MastermindColors.Muted) },
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(9.dp),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .testTag("change_order_initials_input")
                            )
                        }
                        if (clientInitials.isNotBlank() && clientInitialsTimestamp.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "🕒 ${Phase1UiCopy.text("CO_STAMP_PREFIX", bidLang)} $clientInitials ($clientInitialsTimestamp) · ${Phase1UiCopy.text("CO_FIELD_RECORD_BADGE", bidLang)}",
                                color = MastermindColors.Accent2,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                modifier = Modifier.testTag("change_order_initials_timestamp_txt")
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("change_order_contract_total_card"),
                            shape = RoundedCornerShape(9.dp),
                            color = MastermindColors.Card,
                            border = BorderStroke(1.dp, MastermindColors.Accent2.copy(alpha = 0.6f))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    Phase1UiCopy.text("CO_CONTRACT_HDR", bidLang),
                                    color = MastermindColors.Accent2,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp
                                )
                                Text(
                                    "${Phase1UiCopy.text("CO_ORIG_CONTRACT_LBL", bidLang)}: $${formatInt(baseContractVal.roundToInt())} · ${Phase1UiCopy.text("CO_PRIOR_CO_LBL", bidLang)}: +$${formatInt(priorApprovedCoTotal.roundToInt())}",
                                    color = MastermindColors.Muted,
                                    fontSize = 12.sp
                                )
                                Text(
                                    "${Phase1UiCopy.text("CO_THIS_CO_LBL", bidLang)}: +$${formatInt(bid.roundToInt())}",
                                    color = MastermindColors.Ink,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "${Phase1UiCopy.text("CO_UPDATED_TOTAL_LBL", bidLang)}: $${formatInt(updatedContractWithThisCo.roundToInt())}",
                                    color = MastermindColors.Accent,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.5.sp
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = scopeTerms,
                        onValueChange = { scopeTerms = it },
                        label = { Text(tr("Scope & Payment Terms")) },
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
                            tr("Hide internal markup % & wage burden on customer PDF"),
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

                            val nextCoNum = (activeProject.changeOrders.maxOfOrNull { it.number } ?: 0) + 1
                            val coCode = "CO-${nextCoNum.toString().padStart(3, '0')}"
                            val headingText = if (isChangeOrder) "CHANGE ORDER $coCode — FIELD APPROVAL RECORD" else "PROJECT ESTIMATE &amp; PROPOSAL"
                            val escTerms = PrintAndShare.escapeHtml(scopeTerms).replace("\n", "<br/>")
                            val letterhead = PrintAndShare.letterheadHtml(companyProfile, pro.isProUnlocked)
                            val baseContractVal = coBaseBidTxt.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                            val priorApprovedCoTotal = activeProject.changeOrders.filter { it.status == "approved" }.sumOf { it.amount }
                            val updatedContractTotal = baseContractVal + priorApprovedCoTotal + bid
                            val stampDisplay = clientInitialsTimestamp.ifBlank { today }
                            val approvalBadgeHtml = if (isChangeOrder) {
                                buildString {
                                    append("<p style='font-size:12.5px;color:#555;'><b>${PrintAndShare.escapeHtml(Phase1UiCopy.text("CO_FIELD_RECORD_BADGE", bidLang))}</b></p>")
                                    if (clientInitials.isNotBlank()) {
                                        append("<p><b>${PrintAndShare.escapeHtml(Phase1UiCopy.text("CO_INITIALS_LBL", bidLang))}:</b> ${PrintAndShare.escapeHtml(clientInitials)} (${PrintAndShare.escapeHtml(stampDisplay)})</p>")
                                    }
                                    append("<p><b>${PrintAndShare.escapeHtml(Phase1UiCopy.text("CO_ORIG_CONTRACT_LBL", bidLang))}:</b> $${formatInt(baseContractVal.roundToInt())} · <b>${PrintAndShare.escapeHtml(Phase1UiCopy.text("CO_PRIOR_CO_LBL", bidLang))}:</b> +$${formatInt(priorApprovedCoTotal.roundToInt())} · <b>${PrintAndShare.escapeHtml(Phase1UiCopy.text("CO_UPDATED_TOTAL_LBL", bidLang))}:</b> $${formatInt(updatedContractTotal.roundToInt())}</p>")
                                }
                            } else ""

                            val clientSigBlock = if (activeProject.clientSignatureBase64.isNotBlank()) {
                                "<img src='data:image/png;base64,${activeProject.clientSignatureBase64}' style='max-height:68px;max-width:220px;display:block;margin-bottom:4px;' />"
                            } else ""
                            val html = """
                                $letterhead
                                <div style='border-bottom:2px solid #191B1F;padding-bottom:10px;margin-bottom:14px;'>
                                  <h2 style='margin:0;'>$headingText</h2>
                                  <div class='meta' style='margin:4px 0 0 0;'>${safeTitle} · Date: $today</div>
                                </div>
                                $custBlock
                                $scopeItemsHtml
                                $approvalBadgeHtml
                                <h3>Estimate Summary</h3>
                                <table>$pricingRows</table>
                                <h3>Terms &amp; Notes</h3>
                                <p style='font-size:13px;line-height:1.5;'>$escTerms</p>
                                <div style='margin-top:28px;display:flex;justify-content:space-between;gap:24px;'>
                                  <div style='flex:1;'>$clientSigBlock<div style='border-top:1px solid #333;padding-top:6px;font-size:12px;'>Customer Field Acceptance &amp; Date</div></div>
                                  <div style='flex:1;padding-top:${if (clientSigBlock.isNotEmpty()) "72px" else "0px"};'><div style='border-top:1px solid #333;padding-top:6px;font-size:12px;'>Contractor Signature &amp; Date</div></div>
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
                                !pro.isProUnlocked && isChangeOrder -> Phase1UiCopy.text("CO_PRINT_PDF_PRO", bidLang)
                                !pro.isProUnlocked -> "🖨️ Save Customer Quote PDF · PRO"
                                isChangeOrder -> Phase1UiCopy.text("CO_PRINT_PDF", bidLang)
                                else -> "🖨️ Print / Save Customer Quote PDF"
                            },
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp
                        )
                    }
                    if (isChangeOrder) {
                        val baseContractVal = coBaseBidTxt.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                        val priorApprovedCoTotal = activeProject.changeOrders.filter { it.status == "approved" }.sumOf { it.amount }
                        val updatedContractWithThisCo = baseContractVal + priorApprovedCoTotal + bid
                        val updatedContractSavedOnly = baseContractVal + priorApprovedCoTotal

                        val coSlipText = remember(
                            quoteTitle, customerName, changeOrderReason, bid, qtyTxt, unit, jobLabel,
                            clientInitials, clientInitialsTimestamp, baseContractVal, priorApprovedCoTotal, bidLang
                        ) {
                            val todaySlip = SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.US).format(Date())
                            val stampToUse = clientInitialsTimestamp.ifBlank { todaySlip }
                            buildString {
                                appendLine(Phase1UiCopy.text("CO_SLIP_TITLE", bidLang))
                                appendLine("(${Phase1UiCopy.text("CO_FIELD_RECORD_BADGE", bidLang)})")
                                appendLine("${quoteTitle.ifBlank { jobName.ifBlank { "Project" } }}")
                                if (customerName.isNotBlank()) appendLine("Client: $customerName")
                                appendLine("${Phase1UiCopy.text("CO_REASON_LBL", bidLang)}: ${changeOrderReason.ifBlank { "$jobLabel ($qtyTxt $unit)" }}")
                                appendLine("${Phase1UiCopy.text("CO_ORIG_CONTRACT_LBL", bidLang)}: $${formatInt(baseContractVal.roundToInt())}")
                                if (priorApprovedCoTotal > 0.0) {
                                    appendLine("${Phase1UiCopy.text("CO_PRIOR_CO_LBL", bidLang)}: +$${formatInt(priorApprovedCoTotal.roundToInt())}")
                                }
                                appendLine("${Phase1UiCopy.text("CO_THIS_CO_LBL", bidLang)}: +$${formatInt(bid.roundToInt())}")
                                appendLine("${Phase1UiCopy.text("CO_UPDATED_TOTAL_LBL", bidLang)}: $${formatInt(updatedContractWithThisCo.roundToInt())}")
                                if (clientInitials.isNotBlank()) {
                                    appendLine("${Phase1UiCopy.text("CO_STAMP_PREFIX", bidLang)} $clientInitials ($stampToUse)")
                                } else {
                                    appendLine("${Phase1UiCopy.text("CO_SMS_APPROVAL_HINT", bidLang)} ($todaySlip)")
                                }
                            }.trim()
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = {
                                    val desc = changeOrderReason.trim().ifBlank { "$jobLabel ($qtyTxt $unit)" }
                                    val status = if (clientInitials.isNotBlank()) "approved" else "pending"
                                    val stamp = if (clientInitials.isNotBlank()) {
                                        clientInitialsTimestamp.ifBlank {
                                            SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.US).format(Date())
                                        }
                                    } else ""
                                    onAddChangeOrder(
                                        quoteTitle.ifBlank { jobName.ifBlank { "Change Order" } },
                                        desc,
                                        bid,
                                        clientInitials.trim(),
                                        status,
                                        stamp
                                    )
                                    basketMsg = "Saved Change Order CO-${((activeProject.changeOrders.maxOfOrNull { it.number } ?: 0) + 1).toString().padStart(3, '0')} to ${activeProject.name}"
                                    changeOrderReason = ""
                                    clientInitials = ""
                                    clientInitialsTimestamp = ""
                                },
                                shape = RoundedCornerShape(9.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MastermindColors.BlueprintBlue,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("change_order_save_btn")
                            ) {
                                Text(Phase1UiCopy.text("CO_SAVE_BTN", bidLang), fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
                            }
                            Button(
                                onClick = {
                                    PrintAndShare.shareText(context, "Change Order Slip — ${quoteTitle.ifBlank { jobName }}", coSlipText)
                                },
                                shape = RoundedCornerShape(9.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MastermindColors.Accent2,
                                    contentColor = MastermindColors.Accent2DarkInk
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("change_order_sms_btn")
                            ) {
                                Text(Phase1UiCopy.text("CO_SEND_SLIP_BTN", bidLang), fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    PrintAndShare.copyToClipboard(context, "Change Order", coSlipText, Phase1UiCopy.text("COPIED_WORD", bidLang))
                                },
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(1.dp, MastermindColors.Line),
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text(Phase1UiCopy.text("CO_COPY_SLIP_BTN", bidLang), color = MastermindColors.Ink, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        if (activeProject.changeOrders.isEmpty()) {
                            Text(
                                Phase1UiCopy.text("CO_EMPTY_HISTORY", bidLang),
                                color = MastermindColors.Muted,
                                fontSize = 12.sp
                            )
                        } else {
                            Text(
                                "${Phase1UiCopy.text("CO_HISTORY_HDR", bidLang)} (${activeProject.changeOrders.size}) · ${Phase1UiCopy.text("CO_PRIOR_CO_LBL", bidLang)}: $${formatInt(priorApprovedCoTotal.roundToInt())} · ${Phase1UiCopy.text("CO_UPDATED_TOTAL_LBL", bidLang)}: $${formatInt(updatedContractSavedOnly.roundToInt())}",
                                color = MastermindColors.Accent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            activeProject.changeOrders.sortedByDescending { it.number }.forEach { co ->
                                val (stLabel, stColor) = when (co.status) {
                                    "approved" -> Phase1UiCopy.text("CO_APPROVED_CHIP", bidLang) to MastermindColors.Accent2
                                    "declined" -> Phase1UiCopy.text("CO_DECLINED_CHIP", bidLang) to MastermindColors.CoralError
                                    else -> Phase1UiCopy.text("CO_PENDING_CHIP", bidLang) to MastermindColors.Accent
                                }
                                Surface(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    color = MastermindColors.Card,
                                    border = BorderStroke(1.dp, stColor.copy(alpha = 0.5f))
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                "${co.displayCode} · ${co.dateLabel}",
                                                color = MastermindColors.BlueprintBlue,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 12.5.sp
                                            )
                                            Text(
                                                "+$${formatInt(co.amount.roundToInt())}",
                                                color = MastermindColors.Ink,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 13.5.sp
                                            )
                                        }
                                        Text(co.description, color = MastermindColors.Ink, fontSize = 12.5.sp)
                                        if (co.clientInitials.isNotBlank()) {
                                            val ts = co.initialsTimestampLabel.ifBlank { co.dateLabel }
                                            Text(
                                                "${Phase1UiCopy.text("CO_STAMP_PREFIX", bidLang)} ${co.clientInitials} ($ts) — ${Phase1UiCopy.text("CO_FIELD_RECORD_BADGE", bidLang)}",
                                                color = MastermindColors.Accent2,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        } else {
                                            var inlineInit by rememberSaveable(co.id) { mutableStateOf("") }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                OutlinedTextField(
                                                    value = inlineInit,
                                                    onValueChange = { inlineInit = it.take(12).uppercase() },
                                                    placeholder = { Text(Phase1UiCopy.text("CO_INITIALS_HINT", bidLang), color = MastermindColors.Muted) },
                                                    singleLine = true,
                                                    colors = fieldColors,
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.weight(1f)
                                                )
                                                OutlinedButton(
                                                    onClick = {
                                                        if (inlineInit.isNotBlank()) {
                                                            onStampChangeOrderInitials(co.id, inlineInit)
                                                            inlineInit = ""
                                                        }
                                                    },
                                                    enabled = inlineInit.isNotBlank(),
                                                    shape = RoundedCornerShape(8.dp),
                                                    border = BorderStroke(1.dp, MastermindColors.Accent2),
                                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                                ) {
                                                    Text(Phase1UiCopy.text("CO_STAMP_BTN", bidLang), color = MastermindColors.Accent2, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                }
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            OutlinedButton(
                                                onClick = { onCycleChangeOrderStatus(co.id) },
                                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                                shape = RoundedCornerShape(7.dp),
                                                border = BorderStroke(1.dp, stColor)
                                            ) {
                                                Text(stLabel, color = stColor, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                                            }
                                            OutlinedButton(
                                                onClick = { onDeleteChangeOrder(co.id) },
                                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                                                shape = RoundedCornerShape(7.dp),
                                                border = BorderStroke(1.dp, MastermindColors.Line)
                                            ) {
                                                Text("✕", color = MastermindColors.CoralError, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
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
        canonicalAnswerPlain = ans.canonicalPlain,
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
            add("📋 Permit: in Michigan (MRC R105.2), a deck needs a permit unless it is ≤ 200 sq ft, ≤ 30 in above grade, freestanding, ≥ 36 in from the house, and not serving a required exit door.")
            add("🛡️ Guardrail: over 30 in up means a 36 in residential rail (42 in commercial/MBC) with balusters a 4 in sphere can't pass; stair handrails 34–38 in.")
        }
        if (p == "fence") {
            add("📋 Permit: fences over 6 ft need one in many towns (state MRC R105.2 exempts ≤ 7 ft from a building permit in MI, though local zoning caps often apply).")
            add("📐 Property line: build on YOUR side of it — a survey beats a neighbor dispute, and most towns want the finished face out.")
        }
        if (p == "footing") {
            add("📋 Permit: sheds over 200 sq ft (MRC R105.2 in MI) or with permanent foundations usually need a permit; zoning setbacks still apply to smaller sheds.")
        }
        if (p == "roof") {
            add("📋 Permit: a straight tear-off and re-roof in the same material often needs none; new decking, structural changes, or a second layer usually trigger one.")
            add("❄️ Ground snow load (pg): verify county value before truss/rafter orders — e.g., MI runs 20–25 psf southern tier, ~35–40 psf central/west, 50–70+ psf northern Lower, and 70–100+ psf UP (MRC Table R301.2(5)).")
        }
        if (p == "deck" && zoneIdx <= 1) {
            add("❄️ Snow load check: verify local county ground snow load (MI ranges 20–25 psf south to 70–100+ psf UP) for freestanding roofs/pergolas & beam sizing.")
        }
        if (p in listOf("deck", "fence", "footing", "dig")) {
            add("📞 Call 811 (MISS DIG 811 in MI, PA 174) at least 3 business days before digging — hand/soft-dig inside the 48 in caution zone in MI (18–24 in in many other states) and check Positive Response.")
        }
        if (p == "dig") {
            add("📋 Permit & Trench Safety: trenches 4 ft+ need a ladder within 25 ft; trenches 5 ft+ need shoring/benching/sloping under OSHA & MIOSHA Part 9 rules.")
        }
        add("🏛️ Final word is always your local building department (in MI, the 2015 MRC remains active statewide while the 2021 update is stayed; confirm your local edition).")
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
        canonicalAnswerPlain = ans.canonicalPlain,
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
