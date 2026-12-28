package com.example.ui.calculators

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CrewCutSheet
import com.example.model.CrewQrCodec
import com.example.model.CutItem
import com.example.model.FieldUiCopy
import com.example.model.Localization
import com.example.model.Phase1UiCopy
import com.example.model.ProLimits
import com.example.model.StockLengthPreset
import com.example.model.StockOptimizer
import com.example.model.ToolCutBuilder
import com.example.model.ToolId
import com.example.model.formatNumber
import com.example.ui.components.LocalLanguageCode
import com.example.ui.components.LocalProAccess
import com.example.ui.components.SelectField
import com.example.ui.components.ToolCard
import com.example.ui.theme.MastermindColors
import com.example.util.CrewCutSpeech
import com.example.util.PrintAndShare
import com.example.util.QrCodeUtils
import java.util.Locale
import com.example.ui.components.tr

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CrewQrTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    cutSheets: List<CrewCutSheet>,
    activeCutSheetId: Long?,
    onSelectSheet: (Long) -> Unit,
    onUpdateSheet: (CrewCutSheet) -> Unit,
    onDeleteSheet: (Long) -> Unit,
    onCreateBlankSheet: () -> Unit,
    onToggleCutDone: (Long, Long) -> Unit,
    onOpenScanner: () -> Unit,
    onOpenZoomedQr: (CrewCutSheet) -> Unit,
    crewTranslateBusy: Boolean = false,
    crewTranslateError: String? = null,
    onTranslateSheet: (Long, Boolean) -> Unit = { _, _ -> },
    onOpenInviteQr: () -> Unit = {},
    onTranslateSheetToLang: (Long, String) -> Unit = { id, code -> onTranslateSheet(id, code == "es") }
) {
    val context = LocalContext.current
    val pro = LocalProAccess.current
    val langCode = LocalLanguageCode.current
    val activeSheet = remember(cutSheets, activeCutSheetId) {
        cutSheets.firstOrNull { it.id == activeCutSheetId } ?: cutSheets.firstOrNull()
    }

    var ttsReady by remember { mutableStateOf(false) }
    var autoReadNext by rememberSaveable { mutableStateOf(false) }
    var lastSpokenText by remember { mutableStateOf<String?>(null) }

    val tts = remember(context) {
        var holder: TextToSpeech? = null
        holder = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
            }
        }
        holder
    }

    LaunchedEffect(ttsReady, langCode) {
        if (ttsReady) {
            val targetLocale = CrewCutSpeech.ttsLocale(langCode)
            val res = tts.setLanguage(targetLocale)
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setLanguage(Locale.US)
            }
        }
    }

    DisposableEffect(tts) {
        onDispose {
            runCatching {
                tts.stop()
                tts.shutdown()
            }
        }
    }

    fun speakLine(line: String, idTag: String) {
        lastSpokenText = line
        if (ttsReady) {
            tts.speak(line, TextToSpeech.QUEUE_FLUSH, null, idTag)
        }
    }

    fun speakCut(cut: CutItem) {
        speakLine(CrewCutSpeech.formatCutForSpeech(cut, langCode), "cut_${cut.id}")
    }

    // Mode: 0 = Saw Crew Checkoff View, 1 = Foreman Edit & QR Generator
    var modeIdx by rememberSaveable(activeSheet?.id) {
        mutableIntStateOf(if (activeSheet?.isReceived == true) 0 else 1)
    }

    LaunchedEffect(activeSheet?.id, activeSheet?.isReceived) {
        if (activeSheet != null) {
            modeIdx = if (activeSheet.isReceived) 0 else 1
        }
    }

    var newLabel by rememberSaveable { mutableStateOf("") }
    var newLength by rememberSaveable { mutableStateOf("") }
    var newQty by rememberSaveable { mutableStateOf("1") }
    var newAngleIdx by rememberSaveable { mutableIntStateOf(0) }
    var newNote by rememberSaveable { mutableStateOf("") }

    val voiceCutLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK && activeSheet != null) {
            val spoken = res.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrBlank()) {
                val parsed = CrewCutSpeech.parseVoiceCutPhrase(spoken)
                if (parsed.length.isNotBlank()) {
                    val nextCut = CutItem(
                        id = System.currentTimeMillis() + (0..999).random(),
                        label = parsed.label,
                        length = parsed.length,
                        qty = parsed.qty,
                        angle = parsed.angle,
                        note = "Voice",
                        done = false
                    )
                    onUpdateSheet(activeSheet.copy(cuts = activeSheet.cuts + nextCut))
                    Toast.makeText(context, "${FieldUiCopy.text("VOICE_ADDED", langCode)} ${parsed.qty}× ${parsed.length} (${parsed.label})", Toast.LENGTH_SHORT).show()
                } else {
                    newLabel = parsed.label
                    newQty = parsed.qty.toString()
                    val presetIdx = ToolCutBuilder.ANGLE_PRESETS.indexOfFirst { it.equals(parsed.angle, ignoreCase = true) }
                    if (presetIdx >= 0) newAngleIdx = presetIdx
                    Toast.makeText(context, "\"${parsed.label}\" — ${FieldUiCopy.text("VOICE_ENTER_LEN", langCode)}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    ToolCard(
        tool = ToolId.CREW_QR,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = null,
        noteText = Phase1UiCopy.text("SAW_NOTE_OFFLINE", langCode),
        onAddToBasket = null
    ) {
        // Primary Foreman / Saw Crew actions
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onOpenScanner,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("crew_qr_scan_btn"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MastermindColors.Accent,
                    contentColor = MastermindColors.AccentDarkInk
                )
            ) {
                Text(Localization.btn("📷 Scan Foreman QR", langCode), fontWeight = FontWeight.ExtraBold, fontSize = 14.5.sp)
            }

            val authoredCount = cutSheets.count { !it.isReceived }
            val atFreeSheetCap = !pro.isProUnlocked && authoredCount >= ProLimits.FREE_MAX_AUTHORED_CUT_SHEETS
            OutlinedButton(
                onClick = {
                    if (atFreeSheetCap) pro.onRequirePro() else onCreateBlankSheet()
                },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("crew_qr_new_sheet_btn"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (atFreeSheetCap) MastermindColors.Accent else MastermindColors.Accent2)
            ) {
                Text(
                    text = if (atFreeSheetCap) "+ New Cut Sheet · PRO" else Localization.btn("+ New Cut Sheet", langCode),
                    color = if (atFreeSheetCap) MastermindColors.Accent else MastermindColors.Accent2,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            OutlinedButton(
                onClick = onOpenInviteQr,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("crew_qr_invite_app_btn"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MastermindColors.Line)
            ) {
                Text(Phase1UiCopy.text("CREW_INVITE_BTN", langCode), color = MastermindColors.Ink, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
            }
        }

        if (cutSheets.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "Saved Cut Sheets (${cutSheets.size}):",
                color = MastermindColors.Muted,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                cutSheets.forEach { sheet ->
                    val selected = sheet.id == activeSheet?.id
                    val tag = if (sheet.isReceived) "📥 " else "📐 "
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) MastermindColors.Accent else MastermindColors.InputBg,
                        border = BorderStroke(1.dp, if (selected) MastermindColors.Accent else MastermindColors.Line),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clickable { onSelectSheet(sheet.id) }
                    ) {
                        Text(
                            text = "$tag${sheet.title.take(26)}",
                            color = if (selected) MastermindColors.AccentDarkInk else MastermindColors.Ink,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }

        if (activeSheet == null) {
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MastermindColors.InputBg,
                border = BorderStroke(1.dp, MastermindColors.Line)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        tr("No active cut sheet yet."),
                        color = MastermindColors.Ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "• Saw guy: tap \"📷 Scan Foreman QR\" above to snap a picture of the foreman's QR code.\n" +
                            "• Foreman / Layout guy: calculate a floor, wall, deck, stair, or blueprint, then tap \"📲 Send to Crew QR\" — or tap \"+ New Cut Sheet\" above.",
                        color = MastermindColors.Muted,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.height(14.dp))

            // Mode switcher: Saw Crew View vs Foreman QR View vs Stock Optimizer
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val crewSelected = modeIdx == 0
                val foremanSelected = modeIdx == 1
                val optSelected = modeIdx == 2
                OutlinedButton(
                    onClick = { modeIdx = 0 },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("crew_qr_mode_saw"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (crewSelected) MastermindColors.Accent2 else MastermindColors.Line),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (crewSelected) MastermindColors.Accent2.copy(alpha = 0.18f) else MastermindColors.InputBg,
                        contentColor = if (crewSelected) MastermindColors.Accent2 else MastermindColors.Ink
                    )
                ) {
                    Text(tr("🪚 Saw Crew Cuts"), fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                }
                OutlinedButton(
                    onClick = { modeIdx = 1 },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("crew_qr_mode_foreman"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (foremanSelected) MastermindColors.Accent else MastermindColors.Line),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (foremanSelected) MastermindColors.Accent.copy(alpha = 0.18f) else MastermindColors.InputBg,
                        contentColor = if (foremanSelected) MastermindColors.Accent else MastermindColors.Ink
                    )
                ) {
                    Text(tr("📲 Edit & Show QR"), fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                }
                OutlinedButton(
                    onClick = { modeIdx = 2 },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("crew_qr_mode_optimizer"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (optSelected) MastermindColors.Accent else MastermindColors.Line),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (optSelected) MastermindColors.Accent.copy(alpha = 0.18f) else MastermindColors.InputBg,
                        contentColor = if (optSelected) MastermindColors.Accent else MastermindColors.Ink
                    )
                ) {
                    Text(
                        text = if (pro.isProUnlocked) "📏 Cut Optimizer" else "📏 Cut Optimizer · PRO",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    )
                }
                var translateMenuExpanded by remember { mutableStateOf(false) }
                val activeLangOpt = remember(langCode) {
                    Localization.SUPPORTED_LANGUAGES.firstOrNull { it.code == langCode }
                        ?: Localization.SUPPORTED_LANGUAGES.first()
                }
                Box {
                    OutlinedButton(
                        onClick = { translateMenuExpanded = true },
                        enabled = !crewTranslateBusy,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("crew_qr_translate_btn"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MastermindColors.Accent2),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MastermindColors.InputBg,
                            contentColor = MastermindColors.Accent2
                        )
                    ) {
                        if (crewTranslateBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = MastermindColors.Accent2,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = if (crewTranslateBusy) {
                                "Translating…"
                            } else {
                                "🌎 Translate (${activeLangOpt.flag} ${activeLangOpt.code.uppercase()}) ▾"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    DropdownMenu(
                        expanded = translateMenuExpanded,
                        onDismissRequest = { translateMenuExpanded = false }
                    ) {
                        Localization.SUPPORTED_LANGUAGES.forEach { langOpt ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${langOpt.flag} ${langOpt.nativeName} (${langOpt.name})",
                                        fontWeight = if (langOpt.code == langCode) FontWeight.ExtraBold else FontWeight.Medium
                                    )
                                },
                                onClick = {
                                    translateMenuExpanded = false
                                    onTranslateSheetToLang(activeSheet.id, langOpt.code)
                                }
                            )
                        }
                    }
                }
            }

            if (!crewTranslateError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = crewTranslateError,
                    color = MastermindColors.CoralError,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val doneCount = activeSheet.cuts.count { it.done }
            val totalCount = activeSheet.cuts.size

            if (modeIdx == 2) {
                if (!pro.isProUnlocked) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MastermindColors.InputBg,
                        border = BorderStroke(1.2.dp, MastermindColors.Accent)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                tr("📏 STOCK-LENGTH CUT OPTIMIZER [PRO]"),
                                color = MastermindColors.Accent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Automatically nests your ${activeSheet.cuts.size} cut list lines onto standard 8', 10', 12' & 16' lumber with blade kerf and waste %, then loads the shopping list right into your Crew QR.",
                                color = MastermindColors.Ink,
                                fontSize = 13.5.sp,
                                lineHeight = 19.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { pro.onRequirePro() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("unlock_optimizer_pro_btn"),
                                shape = RoundedCornerShape(9.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MastermindColors.Accent,
                                    contentColor = MastermindColors.AccentDarkInk
                                )
                            ) {
                                Text(tr("⭐ Unlock Cut Optimizer in Pro"), fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                } else {
                    StockOptimizerPanel(
                        sheet = activeSheet,
                        onAppendPlanToInstructions = { planSummary ->
                            val cleanBase = activeSheet.instructions.substringBefore("\n\n[Stock Plan]").trim()
                            val updatedInst = if (cleanBase.isBlank()) {
                                "[Stock Plan] $planSummary"
                            } else {
                                "$cleanBase\n\n[Stock Plan] $planSummary"
                            }
                            onUpdateSheet(activeSheet.copy(instructions = updatedInst))
                            modeIdx = 1
                        }
                    )
                }
            } else if (modeIdx == 0) {
                // ===== SAW CREW CHECKOFF VIEW =====
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MastermindColors.InputBg,
                    border = BorderStroke(1.dp, MastermindColors.Accent2.copy(alpha = 0.7f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    activeSheet.title,
                                    color = MastermindColors.Ink,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                )
                                if (activeSheet.material.isNotBlank() || activeSheet.foreman.isNotBlank()) {
                                    Text(
                                        listOfNotNull(
                                            activeSheet.material.takeIf { it.isNotBlank() },
                                            activeSheet.foreman.takeIf { it.isNotBlank() }?.let { "Foreman: $it" }
                                        ).joinToString(" · "),
                                        color = MastermindColors.Accent,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            if (totalCount > 0) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MastermindColors.Accent2.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, MastermindColors.Accent2)
                                ) {
                                    Text(
                                        "$doneCount/$totalCount",
                                        color = MastermindColors.Accent2,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        if (activeSheet.instructions.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(9.dp),
                                color = MastermindColors.Accent.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, MastermindColors.Accent.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        tr("INSTRUCTIONS:"),
                                        color = MastermindColors.Accent,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        activeSheet.instructions,
                                        color = MastermindColors.Ink,
                                        fontSize = 14.sp,
                                        lineHeight = 19.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (activeSheet.cuts.isEmpty()) {
                    Text(
                        tr("No individual cut lengths listed — follow instructions above or switch to Edit & Show QR to add pieces."),
                        color = MastermindColors.Muted,
                        fontSize = 13.5.sp
                    )
                } else {
                    // GIANT SUNLIGHT-READABLE SAW-STATION "NEXT CUT" FOCUS CARD
                    var focusPendingIdx by rememberSaveable(activeSheet.id) { mutableIntStateOf(0) }
                    val pendingCuts = activeSheet.cuts.filter { !it.done }

                    if (pendingCuts.isNotEmpty()) {
                        val safeIdx = focusPendingIdx.coerceIn(0, pendingCuts.lastIndex)
                        val focusCut = pendingCuts[safeIdx]
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .testTag("saw_station_next_cut_card"),
                            shape = RoundedCornerShape(14.dp),
                            color = MastermindColors.Card,
                            border = BorderStroke(2.dp, MastermindColors.Accent)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${Phase1UiCopy.text("SAW_NEXT_CUT_HDR", langCode)} (${safeIdx + 1}/${pendingCuts.size})",
                                        color = MastermindColors.Accent,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(7.dp),
                                        color = MastermindColors.Accent2.copy(alpha = 0.2f),
                                        border = BorderStroke(1.dp, MastermindColors.Accent2)
                                    ) {
                                        Text(
                                            text = "CUT ×${focusCut.qty} · ${focusCut.angle}",
                                            color = MastermindColors.Accent2,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = focusCut.length,
                                    color = MastermindColors.Ink,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 34.sp,
                                    lineHeight = 38.sp,
                                    modifier = Modifier.testTag("saw_station_next_cut_len")
                                )
                                Text(
                                    text = focusCut.label + if (focusCut.note.isNotBlank()) " — ${focusCut.note}" else "",
                                    color = MastermindColors.Muted,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (pendingCuts.size > 1) {
                                        OutlinedButton(
                                            onClick = {
                                                focusPendingIdx = if (safeIdx > 0) safeIdx - 1 else pendingCuts.lastIndex
                                            },
                                            shape = RoundedCornerShape(9.dp),
                                            border = BorderStroke(1.dp, MastermindColors.Line),
                                            modifier = Modifier
                                                .defaultMinSize(minHeight = 56.dp)
                                                .testTag("saw_station_prev_btn")
                                        ) {
                                            Text(Phase1UiCopy.text("SAW_PREV_BTN", langCode), color = MastermindColors.Ink, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                        }
                                    }
                                    Button(
                                        onClick = {
                                            onToggleCutDone(activeSheet.id, focusCut.id)
                                            focusPendingIdx = 0
                                            if (autoReadNext && pro.isProUnlocked) {
                                                val upcoming = activeSheet.cuts.firstOrNull { it.id != focusCut.id && !it.done }
                                                if (upcoming != null) {
                                                    speakCut(upcoming)
                                                } else {
                                                    speakLine(
                                                        CrewCutSpeech.formatAllCutsComplete(langCode),
                                                        "done_all"
                                                    )
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MastermindColors.Accent2,
                                            contentColor = MastermindColors.Accent2DarkInk
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 56.dp)
                                            .testTag("saw_station_done_next_btn")
                                    ) {
                                        Text(
                                            text = if (pendingCuts.size > 1) {
                                                Phase1UiCopy.text("SAW_DONE_NEXT_BTN", langCode)
                                            } else {
                                                Phase1UiCopy.text("SAW_DONE_FINISH_BTN", langCode)
                                            },
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.5.sp
                                        )
                                    }
                                    if (pendingCuts.size > 1) {
                                        OutlinedButton(
                                            onClick = {
                                                focusPendingIdx = (safeIdx + 1) % pendingCuts.size
                                            },
                                            shape = RoundedCornerShape(9.dp),
                                            border = BorderStroke(1.dp, MastermindColors.Line),
                                            modifier = Modifier
                                                .defaultMinSize(minHeight = 56.dp)
                                                .testTag("saw_station_skip_btn")
                                        ) {
                                            Text(Phase1UiCopy.text("SAW_SKIP_BTN", langCode), color = MastermindColors.Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = MastermindColors.Accent2.copy(alpha = 0.16f),
                            border = BorderStroke(1.5.dp, MastermindColors.Accent2)
                        ) {
                            Text(
                                text = "${Phase1UiCopy.text("SAW_ALL_DONE_BANNER", langCode)} ($doneCount/$totalCount)",
                                color = MastermindColors.Accent2,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.5.sp,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }

                    // Hands-Free "Read Next Cut" Voice Mode (Pro) + 1-Tap Share Text
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = MastermindColors.Card,
                        border = BorderStroke(
                            1.dp,
                            if (pro.isProUnlocked) MastermindColors.Accent else MastermindColors.Accent.copy(alpha = 0.6f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (!pro.isProUnlocked) {
                                            pro.onRequirePro()
                                        } else {
                                            val nextCut = activeSheet.cuts.firstOrNull { !it.done }
                                            if (nextCut != null) {
                                                speakCut(nextCut)
                                            } else {
                                                speakLine(
                                                    CrewCutSpeech.formatAllCutsComplete(langCode),
                                                    "done_all"
                                                )
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("crew_read_next_cut_btn"),
                                    shape = RoundedCornerShape(9.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MastermindColors.Accent,
                                        contentColor = MastermindColors.AccentDarkInk
                                    )
                                ) {
                                    Text(
                                        text = if (pro.isProUnlocked) "🔊 Read Next Cut" else "🔊 Read Next Cut · PRO",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.5.sp
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        if (!pro.isProUnlocked) {
                                            pro.onRequirePro()
                                        } else {
                                            autoReadNext = !autoReadNext
                                        }
                                    },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("crew_auto_next_cut_btn"),
                                    shape = RoundedCornerShape(9.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (autoReadNext && pro.isProUnlocked) MastermindColors.Accent2 else MastermindColors.Line
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (autoReadNext && pro.isProUnlocked) MastermindColors.Accent2.copy(alpha = 0.16f) else MastermindColors.InputBg,
                                        contentColor = if (autoReadNext && pro.isProUnlocked) MastermindColors.Accent2 else MastermindColors.Ink
                                    )
                                ) {
                                    Text(
                                        text = when {
                                            !pro.isProUnlocked -> "🎙️ Auto-Read · PRO"
                                            autoReadNext -> "🎙️ Auto-Read: ON"
                                            else -> "🎙️ Auto-Read: OFF"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        val txt = buildString {
                                            appendLine("${activeSheet.title} — Cut Sheet ($doneCount/$totalCount done)")
                                            if (activeSheet.material.isNotBlank()) appendLine("Material: ${activeSheet.material}")
                                            if (activeSheet.instructions.isNotBlank()) appendLine("Instructions: ${activeSheet.instructions}")
                                            appendLine()
                                            activeSheet.cuts.forEach {
                                                val mark = if (it.done) "[DONE]" else "[CUT]"
                                                appendLine("$mark ${it.qty}× ${it.length} (${it.angle}) — ${it.label} ${it.note}".trim())
                                            }
                                        }
                                        PrintAndShare.shareText(context, activeSheet.title, txt)
                                    },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("crew_saw_share_text_btn"),
                                    shape = RoundedCornerShape(9.dp),
                                    border = BorderStroke(1.dp, MastermindColors.Line)
                                ) {
                                    Text(Phase1UiCopy.text("SAW_SHARE_CUT_LIST_BTN", langCode), color = MastermindColors.Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                            if (!lastSpokenText.isNullOrBlank() && pro.isProUnlocked) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "🗣️ $lastSpokenText",
                                        color = MastermindColors.Muted,
                                        fontSize = 12.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            runCatching { tts.stop() }
                                            lastSpokenText = null
                                        },
                                        modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, MastermindColors.Line)
                                    ) {
                                        Text(tr("Stop"), color = MastermindColors.Ink, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    activeSheet.cuts.forEach { cut ->
                        val handleToggleCut = {
                            val wasDone = cut.done
                            onToggleCutDone(activeSheet.id, cut.id)
                            if (!wasDone && autoReadNext && pro.isProUnlocked) {
                                val nextCut = activeSheet.cuts.firstOrNull { it.id != cut.id && !it.done }
                                if (nextCut != null) {
                                    speakCut(nextCut)
                                } else {
                                    speakLine(
                                        CrewCutSpeech.formatAllCutsComplete(langCode),
                                        "done_all"
                                    )
                                }
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .defaultMinSize(minHeight = 58.dp)
                                .clickable { handleToggleCut() },
                            shape = RoundedCornerShape(10.dp),
                            color = if (cut.done) MastermindColors.InputBg.copy(alpha = 0.65f) else MastermindColors.InputBg,
                            border = BorderStroke(
                                1.dp,
                                if (cut.done) MastermindColors.Accent2.copy(alpha = 0.55f) else MastermindColors.Line
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = cut.done,
                                    onCheckedChange = { handleToggleCut() },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = MastermindColors.Accent2,
                                        uncheckedColor = MastermindColors.Muted,
                                        checkmarkColor = MastermindColors.Accent2DarkInk
                                    )
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = cut.length,
                                            color = if (cut.done) MastermindColors.Muted else MastermindColors.Accent,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 18.sp,
                                            textDecoration = if (cut.done) TextDecoration.LineThrough else TextDecoration.None
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MastermindColors.Card,
                                                border = BorderStroke(1.dp, MastermindColors.Line)
                                            ) {
                                                Text(
                                                    text = "×${cut.qty}",
                                                    color = MastermindColors.Ink,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 13.sp,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MastermindColors.Accent2.copy(alpha = 0.16f)
                                            ) {
                                                Text(
                                                    text = cut.angle,
                                                    color = MastermindColors.Accent2,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = cut.label + (if (cut.note.isNotBlank()) " — ${cut.note}" else ""),
                                        color = if (cut.done) MastermindColors.Muted else MastermindColors.Ink,
                                        fontSize = 13.5.sp
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    if (doneCount == totalCount && totalCount > 0) {
                        Text(
                            text = "✅ All $totalCount cuts checked off — ready to install!",
                            color = MastermindColors.Accent2,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (doneCount < totalCount) {
                            OutlinedButton(
                                onClick = {
                                    onUpdateSheet(activeSheet.copy(cuts = activeSheet.cuts.map { it.copy(done = true) }))
                                },
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(1.dp, MastermindColors.Accent2)
                            ) {
                                Text(tr("✓ Check All"), color = MastermindColors.Accent2, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (doneCount > 0) {
                            OutlinedButton(
                                onClick = {
                                    onUpdateSheet(activeSheet.copy(cuts = activeSheet.cuts.map { it.copy(done = false) }))
                                },
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(1.dp, MastermindColors.Line)
                            ) {
                                Text(tr("↺ Reset Checks"), color = MastermindColors.Ink, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            } else {
                // ===== FOREMAN EDIT & QR GENERATOR VIEW =====
                val payload = remember(activeSheet) { CrewQrCodec.encode(activeSheet) }
                val qrBmp: Bitmap? = remember(payload) { QrCodeUtils.generateQrBitmap(payload, 540) }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MastermindColors.InputBg,
                    border = BorderStroke(1.dp, MastermindColors.Accent.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            tr("FOREMAN QR CODE — LET SAW CREW SNAP THIS"),
                            color = MastermindColors.Accent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        if (qrBmp != null) {
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .size(210.dp)
                                    .clickable { onOpenZoomedQr(activeSheet) }
                                    .testTag("crew_qr_preview_img")
                            ) {
                                Image(
                                    bitmap = qrBmp.asImageBitmap(),
                                    contentDescription = "Crew QR Code for ${activeSheet.title}",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onOpenZoomedQr(activeSheet) },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("crew_qr_zoom_btn"),
                                shape = RoundedCornerShape(9.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MastermindColors.Accent,
                                    contentColor = MastermindColors.AccentDarkInk
                                )
                            ) {
                                Text(tr("🔍 Full-Screen QR"), fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    val txt = buildString {
                                        appendLine("${activeSheet.title} — Cut Sheet")
                                        if (activeSheet.material.isNotBlank()) appendLine("Material: ${activeSheet.material}")
                                        if (activeSheet.instructions.isNotBlank()) appendLine("Instructions: ${activeSheet.instructions}")
                                        appendLine()
                                        activeSheet.cuts.forEach {
                                            appendLine("• ${it.qty}× ${it.length} (${it.angle}) — ${it.label} ${it.note}".trim())
                                        }
                                    }
                                    PrintAndShare.shareText(context, activeSheet.title, txt)
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(1.dp, MastermindColors.Line)
                            ) {
                                Text(tr("📤 Share Text"), color = MastermindColors.Ink, fontWeight = FontWeight.SemiBold)
                            }
                            OutlinedButton(
                                onClick = {
                                    val qrB64 = qrBmp?.let { PrintAndShare.qrBitmapToBase64Png(it) }
                                    val escTitle = PrintAndShare.escapeHtml(activeSheet.title)
                                    val escMat = PrintAndShare.escapeHtml(activeSheet.material)
                                    val escForeman = PrintAndShare.escapeHtml(activeSheet.foreman)
                                    val escInst = PrintAndShare.escapeHtml(activeSheet.instructions)
                                    val letterhead = PrintAndShare.letterheadHtml(pro.companyProfile, pro.isProUnlocked)
                                    val html = """
                                        $letterhead
                                        <h2>$escTitle — Crew Cut Sheet</h2>
                                        <div class="meta">$escMat ${if (activeSheet.foreman.isNotBlank()) "· Foreman: $escForeman" else ""}</div>
                                        ${if (qrB64 != null) "<div style='text-align:center;margin:10px 0;'><img style='width:180px;height:180px;background:#fff;padding:6px;border:1px solid #333;' src='data:image/png;base64,$qrB64' /><div style='font-size:11px;color:#555;'>Snap with My Mastermind Crew QR</div></div>" else ""}
                                        ${if (activeSheet.instructions.isNotBlank()) "<p><b>Instructions:</b> $escInst</p>" else ""}
                                        <table>
                                          ${activeSheet.cuts.joinToString("") { "<tr><td><b>${PrintAndShare.escapeHtml(it.length)}</b> (${PrintAndShare.escapeHtml(it.angle)})</td><td>${PrintAndShare.escapeHtml(it.label)} ${PrintAndShare.escapeHtml(it.note)}</td><td class='val'>×${it.qty}</td></tr>" }}
                                        </table>
                                    """.trimIndent()
                                    PrintAndShare.printHtml(context, activeSheet.title, html)
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(1.dp, MastermindColors.Line)
                            ) {
                                Text(tr("🖨️ Print Cut Sheet"), color = MastermindColors.Ink, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Edit Sheet Details
                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MastermindColors.Accent,
                    unfocusedBorderColor = MastermindColors.Line,
                    focusedTextColor = MastermindColors.Ink,
                    unfocusedTextColor = MastermindColors.Ink,
                    focusedContainerColor = MastermindColors.InputBg,
                    unfocusedContainerColor = MastermindColors.InputBg,
                    focusedLabelColor = MastermindColors.Muted,
                    unfocusedLabelColor = MastermindColors.Muted
                )

                OutlinedTextField(
                    value = activeSheet.title,
                    onValueChange = { onUpdateSheet(activeSheet.copy(title = it)) },
                    label = { Text(tr("Job / Room Title")) },
                    singleLine = true,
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
                        value = activeSheet.material,
                        onValueChange = { onUpdateSheet(activeSheet.copy(material = it)) },
                        label = { Text(tr("Material / Stock")) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = activeSheet.foreman,
                        onValueChange = { onUpdateSheet(activeSheet.copy(foreman = it)) },
                        label = { Text(tr("Foreman")) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.weight(0.8f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = activeSheet.instructions,
                    onValueChange = { onUpdateSheet(activeSheet.copy(instructions = it)) },
                    label = { Text(tr("Crew Instructions (gaps, layout direction, blade/notes)")) },
                    minLines = 2,
                    maxLines = 4,
                    colors = fieldColors,
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Cuts on this Sheet (${activeSheet.cuts.size}):",
                    color = MastermindColors.Ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                activeSheet.cuts.forEach { cut ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MastermindColors.InputBg)
                            .border(1.dp, MastermindColors.Line, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${cut.qty}×  ${cut.length}  ·  ${cut.angle}",
                                color = MastermindColors.Accent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp
                            )
                            Text(
                                cut.label + (if (cut.note.isNotBlank()) " (${cut.note})" else ""),
                                color = MastermindColors.Ink,
                                fontSize = 13.sp
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                onUpdateSheet(activeSheet.copy(cuts = activeSheet.cuts.filterNot { it.id == cut.id }))
                            },
                            modifier = Modifier.defaultMinSize(minWidth = 44.dp, minHeight = 44.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MastermindColors.Line)
                        ) {
                            Text("✕", color = MastermindColors.CoralError, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MastermindColors.Line)
                Spacer(modifier = Modifier.height(10.dp))

                // Add New Cut Form
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        FieldUiCopy.text("ADD_CUT_HDR", langCode),
                        color = MastermindColors.Accent2,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, CrewCutSpeech.ttsLocale(langCode).toLanguageTag())
                                putExtra(RecognizerIntent.EXTRA_PROMPT, FieldUiCopy.text("VOICE_CUT_BTN", langCode))
                            }
                            runCatching { voiceCutLauncher.launch(intent) }
                                .onFailure {
                                    Toast.makeText(context, FieldUiCopy.text("VOICE_UNAVAILABLE", langCode), Toast.LENGTH_SHORT).show()
                                }
                        },
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, MastermindColors.BlueprintBlue),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("crew_qr_voice_cut_btn")
                    ) {
                        Text(FieldUiCopy.text("VOICE_CUT_BTN", langCode), color = MastermindColors.BlueprintBlue, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newLength,
                        onValueChange = { newLength = it },
                        label = { Text(tr("Length (e.g. 42 3/8\")")) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.weight(1.4f)
                    )
                    OutlinedTextField(
                        value = newQty,
                        onValueChange = { newQty = it.filter { ch -> ch.isDigit() } },
                        label = { Text(tr("Qty")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = fieldColors,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.weight(0.6f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        SelectField(
                            label = "Cut / Angle",
                            options = ToolCutBuilder.ANGLE_PRESETS,
                            selectedIndex = newAngleIdx,
                            onSelect = { newAngleIdx = it }
                        )
                    }
                    OutlinedTextField(
                        value = newLabel,
                        onValueChange = { newLabel = it },
                        label = { Text(tr("Piece Label")) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.weight(1.2f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = newNote,
                    onValueChange = { newNote = it },
                    label = { Text(tr("Note (optional, e.g. Left corner)")) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (newLength.isNotBlank()) {
                                val nextCut = CutItem(
                                    id = System.currentTimeMillis() + (0..999).random(),
                                    label = newLabel.ifBlank { "Cut #${activeSheet.cuts.size + 1}" },
                                    length = newLength.trim(),
                                    qty = newQty.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                                    angle = ToolCutBuilder.ANGLE_PRESETS[newAngleIdx],
                                    note = newNote.trim(),
                                    done = false
                                )
                                onUpdateSheet(activeSheet.copy(cuts = activeSheet.cuts + nextCut))
                                newLength = ""
                                newLabel = ""
                                newQty = "1"
                                newNote = ""
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("crew_qr_add_cut_btn"),
                        shape = RoundedCornerShape(9.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MastermindColors.Accent2,
                            contentColor = MastermindColors.Accent2DarkInk
                        )
                    ) {
                        Text(tr("+ Add Cut"), fontWeight = FontWeight.ExtraBold)
                    }
                    OutlinedButton(
                        onClick = { onDeleteSheet(activeSheet.id) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, MastermindColors.CoralError)
                    ) {
                        Text(tr("Delete Sheet"), color = MastermindColors.CoralError, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StockOptimizerPanel(
    sheet: CrewCutSheet,
    onAppendPlanToInstructions: (String) -> Unit
) {
    val presetOpts = StockLengthPreset.entries
    val kerfOpts = listOf("1/8\" (standard saw blade)" to 0.125, "3/32\" (thin kerf)" to 0.09375, "0\" (no kerf)" to 0.0)

    var presetIdx by rememberSaveable { mutableIntStateOf(0) }
    var kerfIdx by rememberSaveable { mutableIntStateOf(0) }

    val result = remember(sheet.cuts, presetIdx, kerfIdx) {
        StockOptimizer.optimize(
            cuts = sheet.cuts,
            preset = presetOpts[presetIdx],
            kerfInches = kerfOpts[kerfIdx].second
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MastermindColors.InputBg,
        border = BorderStroke(1.dp, MastermindColors.Accent.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                tr("📏 STOCK-LENGTH CUT OPTIMIZER"),
                color = MastermindColors.Accent,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                tr("Groups your cut lengths onto standard 8', 10', 12', and 16' lumber to minimize scrap at the miter saw."),
                color = MastermindColors.Muted,
                fontSize = 12.5.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1.2f)) {
                    SelectField(
                        label = "Stock board lengths",
                        options = presetOpts.map { it.label },
                        selectedIndex = presetIdx,
                        onSelect = { presetIdx = it }
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    SelectField(
                        label = "Blade kerf",
                        options = kerfOpts.map { it.first },
                        selectedIndex = kerfIdx,
                        onSelect = { kerfIdx = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (result.boards.isEmpty()) {
                Text(
                    "No numeric cut lengths <= ${(presetOpts[presetIdx].lengthsFt.maxOrNull() ?: 16)}' found on this sheet yet. Add exact lengths like 42 3/8\" or 6' 4\" in Edit & Show QR.",
                    color = MastermindColors.Muted,
                    fontSize = 13.5.sp
                )
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = MastermindColors.Card,
                    border = BorderStroke(1.dp, MastermindColors.Accent2)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            "BUY: ${result.shoppingSummary()}",
                            color = MastermindColors.Accent2,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.5.sp
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            "${result.boards.size} stock board${if (result.boards.size == 1) "" else "s"} · Waste: ${formatNumber(result.wastePercent, 1)}%",
                            color = MastermindColors.Ink,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                result.boards.forEach { board ->
                    val piecesSummary = board.pieces.joinToString(" + ") { p ->
                        StockOptimizer.formatInchesReadable(p.inches)
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = MastermindColors.Card,
                        border = BorderStroke(1.dp, MastermindColors.Line)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "Board #${board.boardNumber} (${board.stockFt}' stock)",
                                    color = MastermindColors.Accent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp
                                )
                                Text(
                                    "Scrap: ${StockOptimizer.formatInchesReadable(board.scrapInches)}",
                                    color = MastermindColors.Muted,
                                    fontSize = 12.5.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                piecesSummary,
                                color = MastermindColors.Ink,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                if (result.skippedLabels.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Skipped (non-numeric or longer than stock): ${result.skippedLabels.joinToString(", ")}",
                        color = MastermindColors.Muted,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                val compactPlanText = buildString {
                    append("Buy ${result.shoppingSummary()} (${formatNumber(result.wastePercent, 1)}% waste). ")
                    append(
                        result.boards.take(8).joinToString(" | ") { b ->
                            "#${b.boardNumber}(${b.stockFt}'): " + b.pieces.joinToString("+") {
                                StockOptimizer.formatInchesReadable(it.inches)
                            }
                        }
                    )
                    if (result.boards.size > 8) append(" | +${result.boards.size - 8} more boards")
                }
                Button(
                    onClick = { onAppendPlanToInstructions(compactPlanText) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("crew_qr_append_stock_plan"),
                    shape = RoundedCornerShape(9.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MastermindColors.Accent2,
                        contentColor = MastermindColors.Accent2DarkInk
                    )
                ) {
                    Text(tr("📲 Put Stock Plan into Crew QR"), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                }
            }
        }
    }
}
