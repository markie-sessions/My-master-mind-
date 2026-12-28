package com.example.ui.calculators

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.ReceiptScanUiState
import com.example.model.ChecklistItemState
import com.example.model.CrewTimeLog
import com.example.model.JobExpense
import com.example.model.FieldUiCopy
import com.example.model.JobsiteChecklists
import com.example.model.Localization
import com.example.model.ProLimits
import com.example.model.PunchSignOffRecord
import com.example.model.SavedProject
import com.example.model.ToolId
import com.example.model.formatInt
import com.example.model.formatNumber
import com.example.ui.components.ClientSignatureDialog
import com.example.ui.components.LocalLanguageCode
import com.example.ui.components.LocalProAccess
import com.example.ui.components.SelectField
import com.example.ui.components.ToolCard
import com.example.ui.theme.MastermindColors
import com.example.util.CrewCutSpeech
import com.example.util.PrintAndShare
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import com.example.ui.components.tr

/* ==================== 1. JOBSITE INSPECTION & PUNCH-LIST SIGN-OFF ==================== */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JobsiteChecklistTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    jobName: String,
    items: List<ChecklistItemState>,
    onToggleItem: (String) -> Unit,
    onAddCustomItem: (phase: String, text: String) -> Unit,
    onDeleteItem: (String) -> Unit,
    onResetPhase: (String) -> Unit,
    punchSignOffs: List<PunchSignOffRecord> = emptyList(),
    onSavePunchSignOff: (phase: String, signerName: String, signatureBase64: String) -> Unit = { _, _, _ -> }
) {
    val context = LocalContext.current
    val pro = LocalProAccess.current
    val langCode = LocalLanguageCode.current
    val phases = JobsiteChecklists.PHASES
    var phaseIdx by rememberSaveable { mutableIntStateOf(0) }
    var customTxt by rememberSaveable { mutableStateOf("") }
    var voiceStatusMsg by rememberSaveable { mutableStateOf<String?>(null) }

    val voicePunchLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val spoken = res.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrBlank()) {
                val activeP = phases[phaseIdx.coerceIn(0, phases.lastIndex)]
                onAddCustomItem(activeP, spoken.replaceFirstChar { it.uppercase() })
                voiceStatusMsg = "${FieldUiCopy.text("VOICE_ADDED", langCode)} $spoken"
            }
        }
    }

    val activePhase = phases[phaseIdx.coerceIn(0, phases.lastIndex)]
    val phaseItems = items.filter { it.phase == activePhase }
    val doneCount = phaseItems.count { it.done }
    val totalCount = phaseItems.size

    ToolCard(
        tool = ToolId.JOBSITE_CHECKLIST,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = null,
        noteText = "Saved per job (${jobName.ifBlank { "My project" }}). Catches small misses (hanger nails, rebar chairs, nail plates, ledger flashing) and stores signer name, signature & date right on the punch-list PDF.",
        onAddToBasket = null
    ) {
        Text(
            text = "${tr("Active Job:")} ${jobName.ifBlank { tr("My project") }}",
            color = MastermindColors.Accent,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            phases.forEachIndexed { idx, label ->
                val sel = idx == phaseIdx
                val pItems = items.filter { it.phase == label }
                val pDone = pItems.count { it.done }
                OutlinedButton(
                    onClick = { phaseIdx = idx },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("checklist_phase_$idx"),
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, if (sel) MastermindColors.Accent else MastermindColors.Line),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (sel) MastermindColors.Accent.copy(alpha = 0.18f) else MastermindColors.InputBg,
                        contentColor = if (sel) MastermindColors.Accent else MastermindColors.Ink
                    )
                ) {
                    Text("${tr(label)} ($pDone/${pItems.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (doneCount == totalCount && totalCount > 0) {
                    "${FieldUiCopy.text("READY_INSP", langCode)} ($doneCount/$totalCount)"
                } else {
                    "${FieldUiCopy.text("CHECKED_LBL", langCode)} $doneCount / $totalCount"
                },
                color = if (doneCount == totalCount && totalCount > 0) MastermindColors.Accent2 else MastermindColors.Ink,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.5.sp
            )
            if (doneCount > 0) {
                OutlinedButton(
                    onClick = { onResetPhase(activePhase) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MastermindColors.Line)
                ) {
                    Text("↺ ${FieldUiCopy.text("RESET_BTN", langCode)}", color = MastermindColors.Muted, fontSize = 12.5.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        phaseItems.forEach { item ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .defaultMinSize(minHeight = 52.dp)
                    .clickable { onToggleItem(item.id) },
                shape = RoundedCornerShape(10.dp),
                color = if (item.done) MastermindColors.InputBg.copy(alpha = 0.65f) else MastermindColors.InputBg,
                border = BorderStroke(
                    1.dp,
                    if (item.done) MastermindColors.Accent2.copy(alpha = 0.6f) else MastermindColors.Line
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = item.done,
                        onCheckedChange = { onToggleItem(item.id) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = MastermindColors.Accent2,
                            uncheckedColor = MastermindColors.Muted,
                            checkmarkColor = MastermindColors.Accent2DarkInk
                        )
                    )
                    Text(
                        text = tr(item.text),
                        color = if (item.done) MastermindColors.Muted else MastermindColors.Ink,
                        fontSize = 13.5.sp,
                        lineHeight = 18.sp,
                        textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None,
                        modifier = Modifier.weight(1f)
                    )
                    if (item.isCustom) {
                        OutlinedButton(
                            onClick = { onDeleteItem(item.id) },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MastermindColors.Line)
                        ) {
                            Text("✕", color = MastermindColors.CoralError, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MastermindColors.InputBg,
            unfocusedContainerColor = MastermindColors.InputBg,
            focusedBorderColor = MastermindColors.Accent,
            unfocusedBorderColor = MastermindColors.Line,
            focusedTextColor = MastermindColors.Ink,
            unfocusedTextColor = MastermindColors.Ink,
            focusedLabelColor = MastermindColors.Muted,
            unfocusedLabelColor = MastermindColors.Muted
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = customTxt,
                onValueChange = { customTxt = it },
                label = { Text(FieldUiCopy.text("ADD_PUNCH_HINT", langCode)) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(9.dp),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    if (customTxt.isNotBlank()) {
                        onAddCustomItem(activePhase, customTxt)
                        customTxt = ""
                    }
                },
                modifier = Modifier
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("checklist_add_custom_btn"),
                shape = RoundedCornerShape(9.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MastermindColors.Accent2,
                    contentColor = MastermindColors.Accent2DarkInk
                )
            ) {
                Text(FieldUiCopy.text("ADD_BTN", langCode), fontWeight = FontWeight.ExtraBold)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        OutlinedButton(
            onClick = {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, CrewCutSpeech.ttsLocale(langCode).toLanguageTag())
                    putExtra(RecognizerIntent.EXTRA_PROMPT, FieldUiCopy.text("SPEAK_PUNCH", langCode))
                }
                runCatching { voicePunchLauncher.launch(intent) }
                    .onFailure { voiceStatusMsg = FieldUiCopy.text("VOICE_UNAVAILABLE", langCode) }
            },
            shape = RoundedCornerShape(9.dp),
            border = BorderStroke(1.dp, MastermindColors.BlueprintBlue),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("checklist_voice_punch_btn")
        ) {
            Text(
                text = "${FieldUiCopy.text("SPEAK_PUNCH", langCode)} ($activePhase)",
                color = MastermindColors.BlueprintBlue,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
        if (!voiceStatusMsg.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(voiceStatusMsg!!, color = MastermindColors.Accent2, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }

        val savedSignOff = remember(punchSignOffs, activePhase) {
            punchSignOffs.firstOrNull { it.phase == activePhase }
        }
        var signerNameTxt by rememberSaveable(activePhase, savedSignOff?.signerName) {
            mutableStateOf(savedSignOff?.signerName.orEmpty())
        }
        var showSignOffDialog by rememberSaveable { mutableStateOf(false) }

        Spacer(modifier = Modifier.height(10.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = MastermindColors.InputBg,
            border = BorderStroke(
                1.dp,
                if (!savedSignOff?.signatureBase64.isNullOrBlank()) MastermindColors.Accent2 else MastermindColors.Line
            )
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (!savedSignOff?.signatureBase64.isNullOrBlank()) {
                        "✍️ Signed off by ${savedSignOff?.signerName?.ifBlank { "Inspector / Lead" }} · ${savedSignOff?.signedDateLabel}"
                    } else {
                        "✍️ In-App Phase Sign-Off (saved with job & printed on PDF)"
                    },
                    color = if (!savedSignOff?.signatureBase64.isNullOrBlank()) MastermindColors.Accent2 else MastermindColors.Ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
                OutlinedTextField(
                    value = signerNameTxt,
                    onValueChange = { signerNameTxt = it },
                    label = { Text(tr("Signer Name (Lead / Foreman / Inspector)")) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("punch_signer_name_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { showSignOffDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("punch_capture_sig_btn"),
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, MastermindColors.Accent2)
                    ) {
                        Text(
                            if (!savedSignOff?.signatureBase64.isNullOrBlank()) "🔄 Update Signature" else "✍️ Capture Signature & Date",
                            color = MastermindColors.Accent2,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }
                    if (!savedSignOff?.signatureBase64.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = { onSavePunchSignOff(activePhase, "", "") },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            shape = RoundedCornerShape(9.dp),
                            border = BorderStroke(1.dp, MastermindColors.Line)
                        ) {
                            Text(tr("Clear"), color = MastermindColors.Muted, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        if (showSignOffDialog) {
            ClientSignatureDialog(
                existingBase64 = savedSignOff?.signatureBase64.orEmpty(),
                onSaveBase64 = { b64 ->
                    onSavePunchSignOff(activePhase, signerNameTxt.trim(), b64)
                },
                onClearSignature = {
                    onSavePunchSignOff(activePhase, "", "")
                },
                onDismiss = { showSignOffDialog = false }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                if (!pro.isProUnlocked) {
                    pro.onRequirePro()
                } else {
                    val today = SimpleDateFormat("MMMM d, yyyy", Locale.US).format(Date())
                    val escJob = PrintAndShare.escapeHtml(jobName.ifBlank { "Jobsite" })
                    val escPhase = PrintAndShare.escapeHtml(activePhase)
                    val letterhead = PrintAndShare.letterheadHtml(pro.companyProfile, pro.isProUnlocked)
                    val rowsHtml = phaseItems.joinToString("") { item ->
                        val mark = if (item.done) "☑" else "☐"
                        "<tr><td style='width:36px;font-size:18px;text-align:center;'>$mark</td><td>${PrintAndShare.escapeHtml(item.text)}</td><td class='val'>${if (item.done) "PASS" else "OPEN"}</td></tr>"
                    }
                    val signerNameDisplay = savedSignOff?.signerName?.ifBlank { signerNameTxt.trim() }.orEmpty()
                    val signedDateDisplay = savedSignOff?.signedDateLabel?.ifBlank { today }.orEmpty()
                    val sigBlockHtml = if (!savedSignOff?.signatureBase64.isNullOrBlank()) {
                        "<img src='data:image/png;base64,${savedSignOff!!.signatureBase64}' style='max-height:66px;max-width:240px;display:block;margin-bottom:4px;' />" +
                            "<div style='border-top:1px solid #333;padding-top:6px;font-size:12px;'>" +
                            "Signed by: <b>${PrintAndShare.escapeHtml(signerNameDisplay.ifBlank { "Authorized Signer" })}</b> · ${PrintAndShare.escapeHtml(signedDateDisplay)}" +
                            "</div>"
                    } else {
                        "<div style='border-top:1px solid #333;padding-top:6px;font-size:12px;'>Lead / Foreman Sign-Off &amp; Date (not signed in-app)</div>"
                    }
                    val html = """
                        $letterhead
                        <h2>INSPECTION &amp; PUNCH-LIST SIGN-OFF</h2>
                        <div class="meta">$escJob · $escPhase · $today ($doneCount/$totalCount complete)</div>
                        <table>$rowsHtml</table>
                        <div style='margin-top:28px;display:flex;justify-content:space-between;gap:24px;'>
                          <div style='flex:1;'>$sigBlockHtml</div>
                          <div style='flex:1;padding-top:${if (!savedSignOff?.signatureBase64.isNullOrBlank()) "70px" else "0px"};'><div style='border-top:1px solid #333;padding-top:6px;font-size:12px;'>Customer / Inspector Sign-Off &amp; Date</div></div>
                        </div>
                        <div class="foot">My Mastermind · a Mark Richard Sessions project.</div>
                    """.trimIndent()
                    PrintAndShare.printHtml(context, "Inspection_SignOff", html)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("checklist_print_pdf_btn"),
            shape = RoundedCornerShape(9.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MastermindColors.Accent,
                contentColor = MastermindColors.AccentDarkInk
            )
        ) {
            Text(
                if (pro.isProUnlocked) "🖨️ Print Inspection Sign-Off PDF" else "🖨️ Print Sign-Off PDF · PRO",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp
            )
        }
    }
}

/* ==================== 2. RECEIPT & JOB PROFIT TRACKER ==================== */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JobExpenseTrackerTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    activeProject: SavedProject,
    basketTotalDollars: Double,
    onBidAmountChange: (String) -> Unit,
    onAddExpense: (vendor: String, category: String, amount: Double) -> Unit,
    onDeleteExpense: (Long) -> Unit,
    onAddCrewLog: (crewName: String, workers: Int, hours: Double, loadedRate: Double, note: String) -> Unit = { _, _, _, _, _ -> },
    onDeleteCrewLog: (Long) -> Unit = {},
    receiptScanState: ReceiptScanUiState = ReceiptScanUiState.Idle,
    onScanReceiptPhoto: (Bitmap) -> Unit = {},
    onClearReceiptScanState: () -> Unit = {}
) {
    val context = LocalContext.current
    val pro = LocalProAccess.current
    val categories = listOf("Materials / Yard", "Subcontractor / Crew", "Dump / Fuel", "Tool / Rental", "Permit / Misc")

    var vendorTxt by rememberSaveable { mutableStateOf("") }
    var amountTxt by rememberSaveable { mutableStateOf("") }
    var catIdx by rememberSaveable { mutableIntStateOf(0) }

    var crewLabelTxt by rememberSaveable { mutableStateOf("Framing / Field Crew") }
    var workersTxt by rememberSaveable { mutableStateOf("3") }
    var hoursTxt by rememberSaveable { mutableStateOf("8") }
    var rateTxt by rememberSaveable { mutableStateOf("35") }
    var crewNoteTxt by rememberSaveable { mutableStateOf("") }

    val expenses = activeProject.expenses
    val crewLogs = activeProject.crewLogs
    val spentReceipts = expenses.sumOf { it.amount }
    val totalCrewLabor = crewLogs.sumOf { it.totalLaborCost }
    val totalCrewManHours = crewLogs.sumOf { it.workers * it.hours }
    val bidVal = activeProject.quotedBidAmount.toDoubleOrNull() ?: 0.0
    val effectiveCost = spentReceipts + totalCrewLabor
    val netProfit = bidVal - effectiveCost
    val marginPct = if (bidVal > 0.0) (netProfit / bidVal) * 100.0 else 0.0
    val atFreeExpenseCap = !pro.isProUnlocked && expenses.size >= ProLimits.FREE_MAX_EXPENSES_PER_JOB

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MastermindColors.InputBg,
        unfocusedContainerColor = MastermindColors.InputBg,
        focusedBorderColor = MastermindColors.Accent,
        unfocusedBorderColor = MastermindColors.Line,
        focusedTextColor = MastermindColors.Ink,
        unfocusedTextColor = MastermindColors.Ink,
        focusedLabelColor = MastermindColors.Muted,
        unfocusedLabelColor = MastermindColors.Muted
    )

    ToolCard(
        tool = ToolId.JOB_EXPENSES,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = null,
        noteText = "Log yard receipts & daily crew hours on the jobsite so true net profit never vanishes. Free tracks up to 2 receipts per job + crew hours; Pro removes limits & prints Job Cost PDFs.",
        onAddToBasket = null
    ) {
        Text(
            "Active Job: ${activeProject.name.ifBlank { "My project" }}",
            color = MastermindColors.Accent,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = activeProject.quotedBidAmount,
            onValueChange = { raw ->
                val cleaned = raw.filter { it.isDigit() || it == '.' }
                onBidAmountChange(cleaned)
            },
            label = { Text(tr("Quoted Customer Bid Price ($)")) },
            placeholder = { Text(tr("e.g. 6500"), color = MastermindColors.Muted) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            colors = fieldColors,
            shape = RoundedCornerShape(9.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        val profitColor = when {
            bidVal <= 0.0 -> MastermindColors.Muted
            marginPct >= 20.0 -> MastermindColors.Accent2
            marginPct >= 5.0 -> MastermindColors.Accent
            else -> MastermindColors.CoralError
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MastermindColors.InputBg,
            border = BorderStroke(1.2.dp, profitColor)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(tr("📊 PROFIT PULSE"), color = profitColor, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (bidVal > 0.0) {
                        val sign = if (netProfit < 0) "-" else ""
                        "${sign}$${formatInt(kotlin.math.abs(netProfit).roundToInt())} left (${formatNumber(marginPct, 1)}% margin)"
                    } else {
                        "Total Cost Logged: $${formatNumber(effectiveCost, 2)} (enter Quoted Bid above to see margin)"
                    },
                    color = MastermindColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Receipts: $${formatNumber(spentReceipts, 2)} · Crew Labor: $${formatNumber(totalCrewLabor, 2)} (${formatNumber(totalCrewManHours, 1)} man-hrs)" +
                        (if (basketTotalDollars > 0.0) " · Basket est: $${formatInt(basketTotalDollars.roundToInt())}" else ""),
                    color = MastermindColors.Muted,
                    fontSize = 12.5.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            "+ Log Receipt / Job Cost" + (if (!pro.isProUnlocked) " (${expenses.size}/${ProLimits.FREE_MAX_EXPENSES_PER_JOB} free)" else ""),
            color = MastermindColors.Ink,
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp
        )
        Spacer(modifier = Modifier.height(6.dp))

        var pendingReceiptCamera by remember { mutableStateOf(false) }
        var receiptHelperMsg by remember { mutableStateOf<String?>(null) }

        val snapReceiptLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.TakePicturePreview()
        ) { bmp: Bitmap? ->
            if (bmp != null) {
                receiptHelperMsg = null
                onScanReceiptPhoto(bmp)
            }
        }

        val receiptCameraPermLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted && pendingReceiptCamera) {
                pendingReceiptCamera = false
                runCatching { snapReceiptLauncher.launch(null) }
                    .onFailure { receiptHelperMsg = "Camera unavailable — tap Pick Receipt instead." }
            } else {
                pendingReceiptCamera = false
                if (!granted) receiptHelperMsg = "Camera permission denied — tap Pick Receipt to choose a photo."
            }
        }

        val pickReceiptLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri: Uri? ->
            if (uri != null) {
                val bmp = decodeProofBitmap(context, uri, 1280)
                if (bmp != null) {
                    receiptHelperMsg = null
                    onScanReceiptPhoto(bmp)
                } else {
                    receiptHelperMsg = "Could not load receipt image."
                }
            }
        }

        val voiceExpenseLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult()
        ) { res ->
            if (res.resultCode == Activity.RESULT_OK) {
                val spoken = res.data
                    ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                    ?.firstOrNull()
                    ?.trim()
                if (!spoken.isNullOrBlank()) {
                    val amountMatch = Regex("""\$?\s*(\d+(?:\.\d{1,2})?)""").find(spoken)
                    if (amountMatch != null) {
                        amountTxt = amountMatch.groupValues[1]
                        val cleanVendor = spoken.replace(amountMatch.value, "")
                            .replace(Regex("\\b(dollars?|bucks?|cents?)\\b", RegexOption.IGNORE_CASE), "")
                            .trim()
                        if (cleanVendor.isNotBlank()) vendorTxt = cleanVendor
                    } else {
                        vendorTxt = spoken
                    }
                }
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = {
                    if (atFreeExpenseCap) {
                        pro.onRequirePro()
                    } else {
                        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                            PackageManager.PERMISSION_GRANTED
                        if (hasPerm) {
                            runCatching { snapReceiptLauncher.launch(null) }
                                .onFailure { receiptHelperMsg = "Camera unavailable — tap Pick Receipt instead." }
                        } else {
                            pendingReceiptCamera = true
                            receiptCameraPermLauncher.launch(Manifest.permission.CAMERA)
                        }
                    }
                },
                shape = RoundedCornerShape(9.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MastermindColors.Accent,
                    contentColor = MastermindColors.AccentDarkInk
                ),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("snap_receipt_ai_btn")
            ) {
                Text(Localization.ui("AI_RECEIPT_SNAP", LocalLanguageCode.current), fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp)
            }
            OutlinedButton(
                onClick = {
                    if (atFreeExpenseCap) {
                        pro.onRequirePro()
                    } else {
                        pickReceiptLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                },
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, MastermindColors.Accent2),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("pick_receipt_ai_btn")
            ) {
                Text(Localization.ui("AI_RECEIPT_PICK", LocalLanguageCode.current), color = MastermindColors.Accent2, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
            }
            OutlinedButton(
                onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Say vendor and amount, e.g. Home Depot 148.50")
                    }
                    runCatching { voiceExpenseLauncher.launch(intent) }
                        .onFailure { receiptHelperMsg = "Voice keyboard unavailable here — type expense below." }
                },
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, MastermindColors.Line),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("voice_expense_btn")
            ) {
                Text(Localization.ui("VOICE_EXPENSE", LocalLanguageCode.current), color = MastermindColors.Ink, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
            }
        }

        if (!receiptHelperMsg.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(receiptHelperMsg!!, color = MastermindColors.Accent, fontSize = 12.sp)
        }

        when (receiptScanState) {
            ReceiptScanUiState.Idle -> Unit
            ReceiptScanUiState.Scanning -> {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(9.dp),
                    color = MastermindColors.InputBg,
                    border = BorderStroke(1.dp, MastermindColors.Accent)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.defaultMinSize(minWidth = 20.dp, minHeight = 20.dp), color = MastermindColors.Accent, strokeWidth = 2.5.dp)
                        Text(tr("🤖 Reading receipt vendor, category & total…"), color = MastermindColors.Ink, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            is ReceiptScanUiState.Success -> {
                val rec = receiptScanState.receipt
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("receipt_ai_success_card"),
                    shape = RoundedCornerShape(9.dp),
                    color = MastermindColors.InputBg,
                    border = BorderStroke(1.dp, MastermindColors.Accent2)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "✅ Auto-logged ${rec.vendor} — $${formatNumber(rec.amount, 2)}",
                                color = MastermindColors.Accent2,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                            Text(
                                "${rec.category}${if (rec.note.isNotBlank()) " · ${rec.note}" else ""}",
                                color = MastermindColors.Muted,
                                fontSize = 12.sp
                            )
                        }
                        OutlinedButton(onClick = onClearReceiptScanState, modifier = Modifier.defaultMinSize(minHeight = 40.dp)) {
                            Text("OK", fontSize = 11.5.sp)
                        }
                    }
                }
            }
            is ReceiptScanUiState.Error -> {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(9.dp),
                    color = MastermindColors.InputBg,
                    border = BorderStroke(1.dp, MastermindColors.CoralError)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(receiptScanState.message, color = MastermindColors.CoralError, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        OutlinedButton(onClick = onClearReceiptScanState, modifier = Modifier.defaultMinSize(minHeight = 40.dp)) {
                            Text(tr("Dismiss"), fontSize = 11.5.sp)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = vendorTxt,
                onValueChange = { vendorTxt = it },
                label = { Text(tr("Vendor / Item (e.g. Menards)")) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(9.dp),
                modifier = Modifier.weight(1.3f)
            )
            OutlinedTextField(
                value = amountTxt,
                onValueChange = { amountTxt = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text(tr("Amount ($)")) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = fieldColors,
                shape = RoundedCornerShape(9.dp),
                modifier = Modifier.weight(0.75f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Box(modifier = Modifier.weight(1.2f)) {
                SelectField("Category", categories, catIdx, { catIdx = it })
            }
            Button(
                onClick = {
                    if (atFreeExpenseCap) {
                        pro.onRequirePro()
                    } else {
                        val amt = amountTxt.toDoubleOrNull() ?: 0.0
                        if (amt > 0.0) {
                            onAddExpense(vendorTxt, categories[catIdx], amt)
                            vendorTxt = ""
                            amountTxt = ""
                        }
                    }
                },
                modifier = Modifier
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("add_job_expense_btn"),
                shape = RoundedCornerShape(9.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (atFreeExpenseCap) MastermindColors.Accent else MastermindColors.Accent2,
                    contentColor = if (atFreeExpenseCap) MastermindColors.AccentDarkInk else MastermindColors.Accent2DarkInk
                )
            ) {
                Text(if (atFreeExpenseCap) "+ Log · PRO" else "+ Log Receipt", fontWeight = FontWeight.ExtraBold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = MastermindColors.Line)
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            tr("⏱️ Daily Crew Hours Log (feeds live profit margin)"),
            color = MastermindColors.Accent,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.5.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = workersTxt,
                onValueChange = { workersTxt = it.filter { ch -> ch.isDigit() } },
                label = { Text(tr("Workers")) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = fieldColors,
                shape = RoundedCornerShape(9.dp),
                modifier = Modifier.weight(0.85f).testTag("crew_log_workers_input")
            )
            OutlinedTextField(
                value = hoursTxt,
                onValueChange = { hoursTxt = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text(tr("Hrs each")) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = fieldColors,
                shape = RoundedCornerShape(9.dp),
                modifier = Modifier.weight(0.9f).testTag("crew_log_hours_input")
            )
            OutlinedTextField(
                value = rateTxt,
                onValueChange = { rateTxt = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text(tr("Loaded $/hr")) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = fieldColors,
                shape = RoundedCornerShape(9.dp),
                modifier = Modifier.weight(1.1f).testTag("crew_log_rate_input")
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = crewNoteTxt,
                onValueChange = { crewNoteTxt = it },
                label = { Text(tr("Phase / Task Note (optional)")) },
                placeholder = { Text(crewLabelTxt, color = MastermindColors.Muted) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(9.dp),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    val w = workersTxt.toIntOrNull()?.coerceAtLeast(1) ?: 1
                    val h = hoursTxt.toDoubleOrNull()?.coerceAtLeast(0.5) ?: 8.0
                    val r = rateTxt.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 35.0
                    onAddCrewLog(crewLabelTxt, w, h, r, crewNoteTxt)
                    crewNoteTxt = ""
                },
                shape = RoundedCornerShape(9.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MastermindColors.Accent,
                    contentColor = MastermindColors.AccentDarkInk
                ),
                modifier = Modifier
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("add_crew_shift_btn")
            ) {
                Text(tr("+ Log Shift"), fontWeight = FontWeight.ExtraBold)
            }
        }

        if (crewLogs.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            crewLogs.forEach { log: CrewTimeLog ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    shape = RoundedCornerShape(9.dp),
                    color = MastermindColors.InputBg,
                    border = BorderStroke(1.dp, MastermindColors.Accent.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${log.workers} workers × ${formatNumber(log.hours, 1)} hrs @ $${formatNumber(log.loadedRate, 0)}/hr",
                                color = MastermindColors.Ink,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            Text(
                                "${log.dateLabel}${if (log.note.isNotBlank()) " · ${log.note}" else " · ${log.crewName}"}",
                                color = MastermindColors.Muted,
                                fontSize = 12.sp
                            )
                        }
                        Text(
                            "$${formatNumber(log.totalLaborCost, 2)}",
                            color = MastermindColors.Accent2,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = { onDeleteCrewLog(log.id) },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MastermindColors.Line)
                        ) {
                            Text("✕", color = MastermindColors.CoralError, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (expenses.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            expenses.forEach { exp: JobExpense ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    shape = RoundedCornerShape(9.dp),
                    color = MastermindColors.InputBg,
                    border = BorderStroke(1.dp, MastermindColors.Line)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(exp.vendor, color = MastermindColors.Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                "${exp.category}${if (exp.dateLabel.isNotBlank()) " · ${exp.dateLabel}" else ""}",
                                color = MastermindColors.Muted,
                                fontSize = 12.sp
                            )
                        }
                        Text(
                            "$${formatNumber(exp.amount, 2)}",
                            color = MastermindColors.Accent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = { onDeleteExpense(exp.id) },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MastermindColors.Line)
                        ) {
                            Text("✕", color = MastermindColors.CoralError, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (expenses.isNotEmpty() || crewLogs.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MastermindColors.Line)
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    if (!pro.isProUnlocked) {
                        pro.onRequirePro()
                    } else {
                        val escJob = PrintAndShare.escapeHtml(activeProject.name.ifBlank { "My project" })
                        val letterhead = PrintAndShare.letterheadHtml(pro.companyProfile, pro.isProUnlocked)
                        val rowsHtml = expenses.joinToString("") { exp ->
                            "<tr><td>${PrintAndShare.escapeHtml(exp.vendor)}</td><td>${PrintAndShare.escapeHtml(exp.category)} (${PrintAndShare.escapeHtml(exp.dateLabel)})</td><td class='val'>$${formatNumber(exp.amount, 2)}</td></tr>"
                        }
                        val laborHtml = if (crewLogs.isNotEmpty()) {
                            "<h3>Crew Labor Time Logs (${formatNumber(totalCrewManHours, 1)} man-hours)</h3><table>" +
                                crewLogs.joinToString("") { log ->
                                    "<tr><td>${log.workers} workers × ${formatNumber(log.hours, 1)}h @ $${formatNumber(log.loadedRate, 0)}/h</td><td>${PrintAndShare.escapeHtml(log.note.ifBlank { log.crewName })} (${PrintAndShare.escapeHtml(log.dateLabel)})</td><td class='val'>$${formatNumber(log.totalLaborCost, 2)}</td></tr>"
                                } + "</table>"
                        } else ""
                        val bidSummary = if (bidVal > 0.0) {
                            "<p><b>Quoted Bid:</b> $${formatNumber(bidVal, 2)} &nbsp;·&nbsp; <b>Receipts:</b> $${formatNumber(spentReceipts, 2)} &nbsp;·&nbsp; <b>Crew Labor:</b> $${formatNumber(totalCrewLabor, 2)} &nbsp;·&nbsp; <b>Net Remaining:</b> $${formatNumber(netProfit, 2)} (${formatNumber(marginPct, 1)}%)</p>"
                        } else {
                            "<p><b>Receipts:</b> $${formatNumber(spentReceipts, 2)} &nbsp;·&nbsp; <b>Crew Labor:</b> $${formatNumber(totalCrewLabor, 2)} &nbsp;·&nbsp; <b>Total Logged Cost:</b> $${formatNumber(effectiveCost, 2)}</p>"
                        }
                        val html = """
                            $letterhead
                            <h2>JOB COST &amp; PROFIT LEDGER — $escJob</h2>
                            $bidSummary
                            ${if (expenses.isNotEmpty()) "<h3>Material &amp; Sub Receipts</h3><table>$rowsHtml</table>" else ""}
                            $laborHtml
                            <div class="foot">My Mastermind · a Mark Richard Sessions project.</div>
                        """.trimIndent()
                        PrintAndShare.printHtml(context, "Job_Costs_$escJob", html)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("print_job_expenses_pdf_btn"),
                shape = RoundedCornerShape(9.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MastermindColors.Accent,
                    contentColor = MastermindColors.AccentDarkInk
                )
            ) {
                Text(
                    if (pro.isProUnlocked) "🖨️ Print Job Cost Ledger PDF" else "🖨️ Print Job Cost PDF · PRO",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
