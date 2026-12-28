package com.example.ui.calculators

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.model.BuildHousePermitChecks
import com.example.model.BuildHousePhase
import com.example.model.BuildHousePlanState
import com.example.model.JobPhotoEntry
import com.example.model.Localization
import com.example.model.SavedProject
import com.example.model.ToolId
import com.example.model.formatInt
import com.example.model.formatNumber
import com.example.ui.components.LocalLanguageCode
import com.example.ui.components.LocalPriceBook
import com.example.ui.components.LocalProAccess
import com.example.ui.components.LocalSendCutSheetToCrewQr
import com.example.ui.components.LocalSyncTakeoffToProject
import com.example.ui.components.SelectField
import com.example.ui.components.TapeMeasureField
import com.example.ui.components.ToolCard
import com.example.ui.theme.MastermindColors
import com.example.util.PrintAndShare
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt
import com.example.ui.components.tr

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuildAHouseTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    houseState: BuildHousePlanState,
    activeProject: SavedProject,
    onUpdateHouseState: ((BuildHousePlanState) -> BuildHousePlanState) -> Unit,
    onSelectPhase: (Int) -> Unit,
    onTogglePhaseDone: (Int) -> Unit,
    onSetPhaseBudgetOverride: (Int, String) -> Unit,
    onSetPhaseNote: (Int, String) -> Unit,
    onTogglePermitCheck: (String) -> Unit,
    onSavePhoto: (Bitmap, String, String, String?) -> Unit,
    onDeletePhoto: (Long) -> Unit
) {
    val context = LocalContext.current
    val langCode = LocalLanguageCode.current
    val pro = LocalProAccess.current
    val priceBook = LocalPriceBook.current
    val syncToProject = LocalSyncTakeoffToProject.current
    val sendCutSheet = LocalSendCutSheetToCrewQr.current

    val calc = remember(houseState, priceBook) {
        calculateBuildHousePlan(houseState, priceBook)
    }

    val activePhaseIdx = houseState.currentPhaseIdx.coerceIn(0, calc.phases.lastIndex)
    val activeReport = calc.phases[activePhaseIdx]

    val phaseEffectiveCosts = remember(calc, houseState.phaseBudgetOverrides) {
        calc.phases.mapIndexed { idx, report ->
            val override = houseState.phaseBudgetOverrides[idx]?.toDoubleOrNull()
            override ?: report.autoEstimatedTotal
        }
    }
    val rollingTotalBudget = remember(phaseEffectiveCosts) { phaseEffectiveCosts.sum() }
    val completedPhasesCount = remember(houseState.phaseCompleted) {
        (0..6).count { houseState.phaseCompleted[it] == true }
    }
    val completedSpend = remember(phaseEffectiveCosts, houseState.phaseCompleted) {
        phaseEffectiveCosts.mapIndexed { idx, cost ->
            if (houseState.phaseCompleted[idx] == true) cost else 0.0
        }.sum()
    }
    val remainingSpend = max(0.0, rollingTotalBudget - completedSpend)

    var photoCaption by rememberSaveable(activePhaseIdx) { mutableStateOf("") }
    var pendingCamera by remember { mutableStateOf(false) }
    var photoError by remember { mutableStateOf<String?>(null) }

    fun persistPhasePhoto(bmp: Bitmap, exifCaptureLabel: String?) {
        val tag = activeReport.phase.photoTag
        val cap = photoCaption.trim().ifBlank { "${activeReport.phase.fullTitle} field log" }
        onSavePhoto(bmp, tag, cap, exifCaptureLabel)
        photoCaption = ""
        photoError = null
    }

    val takePreviewLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp ->
        if (bmp != null) persistPhasePhoto(bmp, exifCaptureLabel = null)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && pendingCamera) {
            pendingCamera = false
            runCatching { takePreviewLauncher.launch(null) }
                .onFailure { photoError = "Camera unavailable — tap Pick Photo to attach from gallery." }
        } else {
            pendingCamera = false
            if (!granted) {
                photoError = "Camera permission denied — tap Pick Photo to attach from gallery."
            }
        }
    }

    val pickPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val exifTs = readExifCaptureTimestampLabel(context, uri)
            val bmp = decodeProofBitmap(context, uri, 1080)
            if (bmp != null) persistPhasePhoto(bmp, exifCaptureLabel = exifTs)
            else photoError = "Could not load selected image."
        }
    }

    val phasePhotos: List<JobPhotoEntry> = remember(activeProject.photoLog, activeReport.phase.photoTag) {
        activeProject.photoLog.filter { it.phaseTag == activeReport.phase.photoTag }
    }

    ToolCard(
        tool = ToolId.BUILD_A_HOUSE,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = null,
        noteText = "Walks in order from Phase 1 Footprint & Permits through Foundation, Framing, Roof & Exterior, MEP Rough-Ins, Interior Finishes, and Final Grading & Sod. Excludes stairs, structural headers, excavation, septic/well, appliances, permits/impact fees & tree work. Saved on this device.",
        onAddToBasket = null
    ) {
        // 1. WHOLE-HOUSE ROLLING BUDGET & PROGRESS DASHBOARD
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MastermindColors.InputBg,
            border = BorderStroke(1.2.dp, MastermindColors.Accent2.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("build_house_budget_header")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                MastermindColors.Accent2.copy(alpha = 0.14f),
                                MastermindColors.InputBg
                            )
                        )
                    )
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ROLLING HOUSE BUDGET · ${formatNumber(calc.livingSqFt, 0)} SQ FT",
                        color = MastermindColors.Accent2,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.5.sp,
                        letterSpacing = 0.6.sp
                    )
                    Text(
                        text = "$completedPhasesCount / 7 Phases Complete",
                        color = if (completedPhasesCount == 7) MastermindColors.Accent2 else MastermindColors.Accent,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp
                    )
                }
                Text(
                    text = buildString {
                        append("📌 Active Job Plan: ${activeProject.name}")
                        if (activeProject.jobAddress.isNotBlank()) {
                            append(" · ${activeProject.jobAddress}")
                        }
                    },
                    color = MastermindColors.BlueprintBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$${formatInt(rollingTotalBudget.roundToInt())}",
                    color = MastermindColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    modifier = Modifier.testTag("build_house_rolling_total")
                )
                val rollupPerSqFt = if (calc.livingSqFt > 0.0) rollingTotalBudget / calc.livingSqFt else 0.0
                Text(
                    text = "Done so far: $${formatInt(completedSpend.roundToInt())} · Remaining: $${formatInt(remainingSpend.roundToInt())} · Rollup ≈ $${formatNumber(rollupPerSqFt, 0)}/sq ft",
                    color = MastermindColors.Muted,
                    fontSize = 12.sp
                )
                Text(
                    text = "${calc.tierLabel} guide: $${formatInt(calc.tierRatePerSqFt.roundToInt())}/sq ft (~$${formatInt(calc.tierBenchmarkTotal.roundToInt())}). The 7-phase itemized rollup governs.",
                    color = MastermindColors.Accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Text(
                    text = "Excluded scope: ${calc.excludedScope.joinToString(" · ")}",
                    color = MastermindColors.Muted,
                    fontSize = 10.5.sp,
                    lineHeight = 14.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { completedPhasesCount / 7f },
                    color = MastermindColors.Accent2,
                    trackColor = MastermindColors.Line,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.height(8.dp))
                // 7-phase cost allocation micro-bars
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    calc.phases.forEachIndexed { idx, rep ->
                        val weight = max(0.04f, (phaseEffectiveCosts[idx] / max(1.0, rollingTotalBudget)).toFloat())
                        val isActive = idx == activePhaseIdx
                        val isDone = houseState.phaseCompleted[idx] == true
                        Box(
                            modifier = Modifier
                                .weight(weight)
                                .height(8.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    when {
                                        isActive -> MastermindColors.Accent
                                        isDone -> MastermindColors.Accent2
                                        else -> MastermindColors.BlueprintBlue.copy(alpha = 0.45f)
                                    }
                                )
                                .clickable { onSelectPhase(idx) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 2. ORDERED 7-PHASE STEPPER RAIL
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            itemsIndexed(calc.phases, key = { idx, _ -> idx }) { idx, rep ->
                val isSelected = idx == activePhaseIdx
                val isDone = houseState.phaseCompleted[idx] == true
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = when {
                        isSelected -> MastermindColors.Accent
                        isDone -> MastermindColors.Accent2.copy(alpha = 0.16f)
                        else -> MastermindColors.InputBg
                    },
                    border = BorderStroke(
                        1.dp,
                        when {
                            isSelected -> MastermindColors.Accent
                            isDone -> MastermindColors.Accent2
                            else -> MastermindColors.Line
                        }
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable { onSelectPhase(idx) }
                        .testTag("build_house_phase_tab_$idx")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${if (isDone) "✓ " else ""}${idx + 1}. ${Localization.housePhaseShort(rep.phase, langCode)}",
                            color = when {
                                isSelected -> MastermindColors.AccentDarkInk
                                isDone -> MastermindColors.Accent2
                                else -> MastermindColors.Ink
                            },
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp
                        )
                        Text(
                            text = "$${formatInt(phaseEffectiveCosts[idx].roundToInt())}",
                            color = if (isSelected) MastermindColors.AccentDarkInk.copy(alpha = 0.8f) else MastermindColors.Muted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3. SHARED FOOTPRINT SUMMARY BANNER (shown on Phases 2-7 so user sees pulled inputs)
        if (activePhaseIdx > 0) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MastermindColors.Card,
                border = BorderStroke(1.dp, MastermindColors.Line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pulled from P1: ${calc.l.toInt()}×${calc.w.toInt()} ft · ${calc.stories}-story · ${calc.bedrooms} BD/${calc.bathrooms} BA · ${calc.pitch.toInt()}/12 ${calc.roofStyle}",
                        color = MastermindColors.Muted,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { onSelectPhase(0) },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MastermindColors.BlueprintBlue),
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                    ) {
                        Text(tr("Edit P1"), color = MastermindColors.BlueprintBlue, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // 4. ACTIVE PHASE HEADER + STATUS BADGE
        val phaseDone = houseState.phaseCompleted[activePhaseIdx] == true
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${activeReport.phase.emoji} ${tr(activeReport.phase.fullTitle)}",
                    color = MastermindColors.Accent,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.5.sp
                )
                Text(
                    text = tr(activeReport.phase.summaryHint),
                    color = MastermindColors.Muted,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (phaseDone) MastermindColors.Accent2.copy(alpha = 0.2f) else MastermindColors.InputBg,
                border = BorderStroke(1.dp, if (phaseDone) MastermindColors.Accent2 else MastermindColors.Line)
            ) {
                Text(
                    text = if (phaseDone) "✓ COMPLETE" else "IN PROGRESS",
                    color = if (phaseDone) MastermindColors.Accent2 else MastermindColors.Muted,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 5. PHASE-SPECIFIC INPUTS (P1 sets house footprint + permits; P5 optional climate; P7 driveway option)
        when (activeReport.phase) {
            BuildHousePhase.FOOTPRINT_PERMITS -> {
                PhaseOneFootprintPermitInputs(
                    houseState = houseState,
                    onUpdateHouseState = onUpdateHouseState,
                    onTogglePermitCheck = onTogglePermitCheck
                )
            }
            BuildHousePhase.MEP_ROUGH_INS -> {
                val climateOpts = listOf(
                    "Very cold (Upper Midwest / New England)",
                    "Cold (Midwest / Mid-Atlantic)",
                    "Moderate",
                    "Warm / hot (South / Southwest)"
                )
                SelectField(
                    label = "Climate zone for furnace & AC sizing",
                    options = climateOpts,
                    selectedIndex = houseState.climateZoneIdx.coerceIn(0, 3),
                    onSelect = { idx -> onUpdateHouseState { it.copy(climateZoneIdx = idx) } }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            BuildHousePhase.FINAL_GRADING_LANDSCAPING -> {
                val driveOpts = listOf("Crushed Stone / Gravel Driveway", "4\" Concrete Driveway")
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(Modifier.weight(1.4f)) {
                        SelectField(
                            label = "Driveway surface",
                            options = driveOpts,
                            selectedIndex = houseState.driveSurfaceIdx.coerceIn(0, 1),
                            onSelect = { idx -> onUpdateHouseState { it.copy(driveSurfaceIdx = idx) } }
                        )
                    }
                    Box(Modifier.weight(1f)) {
                        TapeMeasureField(
                            label = "Drive width (ft)",
                            value = houseState.driveWidthFt,
                            onValueChange = { v -> onUpdateHouseState { it.copy(driveWidthFt = v) } },
                            isFeetField = true
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
            else -> Unit
        }

        // 6. DRAWN PHASE PLAN (PINCH-TO-ZOOM ENABLED)
        Text(
            text = "Drawn Plan — ${activeReport.drawingTitle}",
            color = MastermindColors.Ink,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        val showLotError = calc.lotValidationError != null &&
            (activeReport.phase == BuildHousePhase.FOOTPRINT_PERMITS || activeReport.phase == BuildHousePhase.FINAL_GRADING_LANDSCAPING)
        if (showLotError) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MastermindColors.CoralError.copy(alpha = 0.14f),
                border = BorderStroke(1.2.dp, MastermindColors.CoralError),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("build_house_lot_validation_error")
            ) {
                Text(
                    text = "⚠️ ${calc.lotValidationError} Update Lot L, Lot W, or Front Setback in Phase 1 to draw the site plan.",
                    color = MastermindColors.CoralError,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        } else {
            NativeBlueprintCanvas(
                aspectRatio = activeReport.aspectRatio,
                zoomTitle = activeReport.phase.fullTitle,
                drawBlock = activeReport.drawBlock
            )
        }
        if (activeReport.phase == BuildHousePhase.MEP_ROUGH_INS && calc.hvacExceedsResidentialClass) {
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(9.dp),
                color = MastermindColors.CoralError.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, MastermindColors.CoralError),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "⚠️ Heating load (~${formatInt(calc.heatBtuRaw.roundToInt())} BTU/hr at ×1.0 envelope factor) exceeds standard single residential class (120,000 BTU/hr). Dual/zoned or commercial equipment requires Manual J sizing.",
                    color = MastermindColors.CoralError,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 7. PHASE MATERIALS LIST + 1-TAP BASKET & CREW QR
        Surface(
            shape = RoundedCornerShape(11.dp),
            color = MastermindColors.InputBg,
            border = BorderStroke(1.dp, MastermindColors.Line),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(11.dp)) {
                Text(
                    text = tr("Materials & Quantities (derived from Phase 1 inputs)"),
                    color = MastermindColors.Accent,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                activeReport.materialRows.forEachIndexed { rIdx, (k, v) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = tr(k),
                            color = MastermindColors.Muted,
                            fontSize = 12.5.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = tr(v),
                            color = MastermindColors.Ink,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }
                    if (rIdx < activeReport.materialRows.lastIndex) {
                        HorizontalDivider(color = MastermindColors.Line.copy(alpha = 0.5f))
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Field check: ${activeReport.inspectionNote}",
                    color = MastermindColors.BlueprintBlue,
                    fontSize = 11.5.sp,
                    lineHeight = 15.5.sp
                )

                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (syncToProject != null) {
                        Button(
                            onClick = {
                                syncToProject(
                                    activeReport.phase.fullTitle,
                                    activeReport.basketLines,
                                    activeReport.crewCutSheet
                                )
                            },
                            shape = RoundedCornerShape(9.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MastermindColors.Accent,
                                contentColor = MastermindColors.AccentDarkInk
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("build_house_add_phase_basket_btn")
                        ) {
                            Text(tr("🧺 Add Phase to Basket"), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        }
                    }
                    if (activeReport.crewCutSheet != null && sendCutSheet != null) {
                        OutlinedButton(
                            onClick = { sendCutSheet(activeReport.crewCutSheet) },
                            shape = RoundedCornerShape(9.dp),
                            border = BorderStroke(1.dp, MastermindColors.Accent2),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(tr("📲 Send Cuts to Crew QR"), color = MastermindColors.Accent2, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 8. PHASE BUDGET SLICE + COMPLETE TOGGLE + NOTES
        val currentOverride = houseState.phaseBudgetOverrides[activePhaseIdx] ?: ""
        val effectivePhaseCost = phaseEffectiveCosts[activePhaseIdx]
        val sharePct = if (rollingTotalBudget > 0.0) (effectivePhaseCost / rollingTotalBudget * 100.0).roundToInt() else 0

        Surface(
            shape = RoundedCornerShape(11.dp),
            color = MastermindColors.Card,
            border = BorderStroke(1.dp, MastermindColors.Accent2.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("build_house_phase_budget_card")
        ) {
            Column(modifier = Modifier.padding(11.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Phase ${activePhaseIdx + 1} Budget Slice ($sharePct% of house)",
                        color = MastermindColors.Accent2,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "$${formatInt(effectivePhaseCost.roundToInt())}",
                        color = MastermindColors.Ink,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Auto-estimate: $${formatInt(activeReport.estimatedMaterialCost.roundToInt())} materials + $${formatInt(activeReport.estimatedLaborAndSubCost.roundToInt())} labor/subs = $${formatInt(activeReport.autoEstimatedTotal.roundToInt())}",
                    color = MastermindColors.Muted,
                    fontSize = 11.5.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        TapeMeasureField(
                            label = "Your actual / quoted slice ($, blank = auto)",
                            value = currentOverride,
                            onValueChange = { onSetPhaseBudgetOverride(activePhaseIdx, it) }
                        )
                    }
                    if (currentOverride.isNotBlank()) {
                        OutlinedButton(
                            onClick = { onSetPhaseBudgetOverride(activePhaseIdx, "") },
                            shape = RoundedCornerShape(9.dp),
                            border = BorderStroke(1.dp, MastermindColors.Line),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(tr("Reset"), color = MastermindColors.Muted, fontSize = 12.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                TapeMeasureField(
                    label = "Phase notes / subcontractor or inspection dates",
                    value = houseState.phaseNotes[activePhaseIdx] ?: "",
                    onValueChange = { onSetPhaseNote(activePhaseIdx, it) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { onTogglePhaseDone(activePhaseIdx) },
                    shape = RoundedCornerShape(9.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (phaseDone) MastermindColors.Accent2 else MastermindColors.InputBg,
                        contentColor = if (phaseDone) MastermindColors.Accent2DarkInk else MastermindColors.Ink
                    ),
                    border = if (phaseDone) null else BorderStroke(1.dp, MastermindColors.Accent2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("build_house_phase_done_btn")
                ) {
                    Text(
                        text = if (phaseDone) "✓ Phase ${activePhaseIdx + 1} Marked Complete (Tap to Reopen)" else "✓ Mark Phase ${activePhaseIdx + 1} Complete & Roll Budget",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 9. PHASE PHOTO LOG (SAVED OFFLINE PER PHASE)
        Surface(
            shape = RoundedCornerShape(11.dp),
            color = MastermindColors.InputBg,
            border = BorderStroke(1.dp, MastermindColors.Line),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("build_house_phase_photo_log")
        ) {
            Column(modifier = Modifier.padding(11.dp)) {
                Text(
                    text = "📷 Phase ${activePhaseIdx + 1} Photo Log (${phasePhotos.size} saved on device)",
                    color = MastermindColors.Accent,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                TapeMeasureField(
                    label = "Photo caption (optional)",
                    value = photoCaption,
                    onValueChange = { photoCaption = it },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                                PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                runCatching { takePreviewLauncher.launch(null) }
                                    .onFailure { photoError = "Camera unavailable — tap Pick Photo to attach from gallery." }
                            } else {
                                pendingCamera = true
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        shape = RoundedCornerShape(9.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MastermindColors.Accent,
                            contentColor = MastermindColors.AccentDarkInk
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("build_house_snap_photo_btn")
                    ) {
                        Text(tr("📸 Snap Photo"), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            pickPhotoLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, MastermindColors.Accent2),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("build_house_pick_photo_btn")
                    ) {
                        Text(tr("🖼️ Pick Photo"), color = MastermindColors.Accent2, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
                if (!photoError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(photoError!!, color = MastermindColors.CoralError, fontSize = 12.sp)
                }
                if (phasePhotos.isEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "No photos logged for ${activeReport.phase.shortTitle} yet. Photos save on this device to the active job.",
                        color = MastermindColors.Muted,
                        fontSize = 12.sp
                    )
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                    phasePhotos.forEach { entry ->
                        val bmp = remember(entry.filePath) {
                            runCatching {
                                val file = File(entry.filePath)
                                if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
                            }.getOrNull()
                        }
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = MastermindColors.Card,
                            border = BorderStroke(1.dp, MastermindColors.Line),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entry.caption, color = MastermindColors.Ink, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                        Text(entry.timestampLabel, color = MastermindColors.Muted, fontSize = 11.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { onDeletePhoto(entry.id) },
                                        shape = RoundedCornerShape(7.dp),
                                        border = BorderStroke(1.dp, MastermindColors.Line),
                                        modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                                    ) {
                                        Text("✕", color = MastermindColors.CoralError, fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (bmp != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = entry.caption,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(145.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .border(1.dp, MastermindColors.Line, RoundedCornerShape(8.dp))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 10. SEQUENTIAL PHASE PREV / NEXT BUTTONS + PRINT COMPLETE 7-PHASE PACKET
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (activePhaseIdx > 0) {
                OutlinedButton(
                    onClick = { onSelectPhase(activePhaseIdx - 1) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MastermindColors.Line),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("build_house_prev_phase_btn")
                ) {
                    Text("← Phase $activePhaseIdx", color = MastermindColors.Ink, fontWeight = FontWeight.Bold)
                }
            }
            if (activePhaseIdx < calc.phases.lastIndex) {
                Button(
                    onClick = { onSelectPhase(activePhaseIdx + 1) },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MastermindColors.Accent,
                        contentColor = MastermindColors.AccentDarkInk
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("build_house_next_phase_btn")
                ) {
                    Text("Next: Phase ${activePhaseIdx + 2} →", fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                val today = SimpleDateFormat("MMMM d, yyyy", Locale.US).format(Date())
                val letterhead = PrintAndShare.letterheadHtml(pro.companyProfile, pro.isProUnlocked)
                val summarySub = "${calc.styleLabel} · ${calc.l.toInt()}×${calc.w.toInt()} ft (${formatNumber(calc.livingSqFt, 0)} sq ft) · ${calc.bedrooms} BD/${calc.bathrooms} BA · Rolling Total: $${formatInt(rollingTotalBudget.roundToInt())} · $today"
                val phaseBlocks = calc.phases.mapIndexed { idx, rep ->
                    val imgB64 = PrintAndShare.bitmapToBase64Png(760, 400, rep.drawBlock)
                    val effCost = phaseEffectiveCosts[idx]
                    val doneStr = if (houseState.phaseCompleted[idx] == true) "COMPLETE" else "Pending"
                    val rowsHtml = rep.materialRows.joinToString("") { (k, v) ->
                        "<tr><td>${PrintAndShare.escapeHtml(k)}</td><td class='val'>${PrintAndShare.escapeHtml(v)}</td></tr>"
                    }
                    """
                    <div style='page-break-inside:avoid;margin-bottom:18px;'>
                      <h3>${PrintAndShare.escapeHtml(rep.phase.fullTitle)} — $${formatInt(effCost.roundToInt())} ($doneStr)</h3>
                      <img src='data:image/png;base64,$imgB64' />
                      <table>$rowsHtml</table>
                      <div style='font-size:11.5px;color:#444;margin-top:4px;'>${PrintAndShare.escapeHtml(rep.inspectionNote)}</div>
                    </div>
                    """.trimIndent()
                }.joinToString("")
                val excludedHtml = calc.excludedScope.joinToString(" · ") { PrintAndShare.escapeHtml(it) }
                val lotWarningHtml = calc.lotValidationError?.let {
                    "<div style='border:1px solid #b91c1c;background:#fef2f2;color:#991b1b;padding:8px;margin-bottom:12px;font-size:12px;'><b>Lot/Setback Warning:</b> ${PrintAndShare.escapeHtml(it)}</div>"
                } ?: ""
                val rollupPerSqFtPdf = if (calc.livingSqFt > 0.0) rollingTotalBudget / calc.livingSqFt else 0.0
                val html = """
                    $letterhead
                    <h2>BUILD-A-HOUSE 7-PHASE PLAN &amp; BUDGET PACKET</h2>
                    <div class="meta">${PrintAndShare.escapeHtml(summarySub)} · Rollup ≈ $${formatNumber(rollupPerSqFtPdf, 0)}/sq ft</div>
                    <div class="meta" style="margin-bottom:8px;"><b>Tier Guide vs Rollup:</b> ${PrintAndShare.escapeHtml(calc.tierLabel)} guide is $${formatInt(calc.tierRatePerSqFt.roundToInt())}/sq ft (~$${formatInt(calc.tierBenchmarkTotal.roundToInt())}). The 7-phase itemized rollup ($${formatInt(rollingTotalBudget.roundToInt())}) governs.</div>
                    $lotWarningHtml
                    $phaseBlocks
                    <div style='border:1px solid #999;padding:8px;margin-top:10px;font-size:11.5px;color:#333;'><b>Excluded Scope (not priced in this packet):</b> $excludedHtml</div>
                    <div class="foot">Planning takeoff &amp; budget rollup only. My Mastermind · a Mark Richard Sessions project.</div>
                """.trimIndent()
                PrintAndShare.printHtml(context, "Build_A_House_7Phase_Packet", html)
            },
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MastermindColors.Accent2,
                contentColor = MastermindColors.Accent2DarkInk
            ),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 50.dp)
                .testTag("build_house_print_packet_btn")
        ) {
            Text(tr("🖨️ Print Full 7-Phase House Packet PDF"), fontWeight = FontWeight.ExtraBold, fontSize = 14.5.sp)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PhaseOneFootprintPermitInputs(
    houseState: BuildHousePlanState,
    onUpdateHouseState: ((BuildHousePlanState) -> BuildHousePlanState) -> Unit,
    onTogglePermitCheck: (String) -> Unit
) {
    Text(tr("1A. House Preset & Layout (feeds all 7 phases):"), color = MastermindColors.Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(6.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        BUILD_HOUSE_PRESETS.forEachIndexed { idx, preset ->
            val sel = houseState.styleIdx == idx
            OutlinedButton(
                onClick = {
                    onUpdateHouseState {
                        it.copy(
                            styleIdx = idx,
                            lengthFt = preset.lengthFt,
                            widthFt = preset.widthFt,
                            stories = preset.stories,
                            ceilFt = preset.ceilFt,
                            pitch = preset.pitch,
                            roofIdx = preset.roofIdx,
                            bedrooms = preset.bedrooms,
                            bathrooms = preset.bathrooms,
                            hasGarage = preset.hasGarage,
                            hasPorch = preset.hasPorch,
                            hasPatio = preset.hasPatio,
                            hasIsland = preset.hasIsland
                        )
                    }
                },
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, if (sel) MastermindColors.Accent else MastermindColors.Line),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (sel) MastermindColors.Accent.copy(alpha = 0.18f) else MastermindColors.InputBg,
                    contentColor = if (sel) MastermindColors.Accent else MastermindColors.Ink
                ),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(preset.label, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StepperBox(
            label = "BEDROOMS",
            value = houseState.bedrooms,
            onMinus = { onUpdateHouseState { it.copy(bedrooms = max(1, it.bedrooms - 1)) } },
            onPlus = { onUpdateHouseState { it.copy(bedrooms = minOf(5, it.bedrooms + 1)) } },
            modifier = Modifier.weight(1f)
        )
        StepperBox(
            label = "BATHS",
            value = houseState.bathrooms,
            onMinus = { onUpdateHouseState { it.copy(bathrooms = max(1, it.bathrooms - 1)) } },
            onPlus = { onUpdateHouseState { it.copy(bathrooms = minOf(4, it.bathrooms + 1)) } },
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(modifier = Modifier.height(8.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            Triple("🚗 2-Car Garage", houseState.hasGarage) { onUpdateHouseState { it.copy(hasGarage = !it.hasGarage) } },
            Triple("🏡 Front Porch", houseState.hasPorch) { onUpdateHouseState { it.copy(hasPorch = !it.hasPorch) } },
            Triple("☀️ Rear Patio", houseState.hasPatio) { onUpdateHouseState { it.copy(hasPatio = !it.hasPatio) } },
            Triple("🏝️ Kitchen Island", houseState.hasIsland) { onUpdateHouseState { it.copy(hasIsland = !it.hasIsland) } }
        ).forEach { (label, active, toggle) ->
            OutlinedButton(
                onClick = toggle,
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, if (active) MastermindColors.Accent2 else MastermindColors.Line),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (active) MastermindColors.Accent2.copy(alpha = 0.16f) else MastermindColors.InputBg,
                    contentColor = if (active) MastermindColors.Accent2 else MastermindColors.Ink
                ),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(if (active) "✓ $label" else label, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(Modifier.weight(1f)) {
            TapeMeasureField("Length (ft)", houseState.lengthFt, { v -> onUpdateHouseState { it.copy(lengthFt = v) } }, isFeetField = true)
        }
        Box(Modifier.weight(1f)) {
            TapeMeasureField("Width (ft)", houseState.widthFt, { v -> onUpdateHouseState { it.copy(widthFt = v) } }, isFeetField = true)
        }
        Box(Modifier.weight(1f)) {
            SelectField(
                label = "Stories",
                options = listOf("1 story", "2 stories"),
                selectedIndex = (houseState.stories - 1).coerceIn(0, 1),
                onSelect = { idx -> onUpdateHouseState { it.copy(stories = idx + 1) } }
            )
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(Modifier.weight(1f)) {
            TapeMeasureField("Ceiling (ft)", houseState.ceilFt, { v -> onUpdateHouseState { it.copy(ceilFt = v) } }, isFeetField = true)
        }
        Box(Modifier.weight(1f)) {
            TapeMeasureField("Pitch (x/12)", houseState.pitch, { v -> onUpdateHouseState { it.copy(pitch = v) } })
        }
        Box(Modifier.weight(1f)) {
            SelectField(
                label = "Roof",
                options = listOf("Gable", "Hip"),
                selectedIndex = houseState.roofIdx.coerceIn(0, 1),
                onSelect = { idx -> onUpdateHouseState { it.copy(roofIdx = idx) } }
            )
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(Modifier.weight(1f)) {
            TapeMeasureField("Lot L (ft)", houseState.lotLengthFt, { v -> onUpdateHouseState { it.copy(lotLengthFt = v) } }, isFeetField = true)
        }
        Box(Modifier.weight(1f)) {
            TapeMeasureField("Lot W (ft)", houseState.lotWidthFt, { v -> onUpdateHouseState { it.copy(lotWidthFt = v) } }, isFeetField = true)
        }
        Box(Modifier.weight(1f)) {
            TapeMeasureField("Setback (ft)", houseState.frontSetbackFt, { v -> onUpdateHouseState { it.copy(frontSetbackFt = v) } }, isFeetField = true)
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(Modifier.weight(1.4f)) {
            SelectField(
                label = "Finish Tier (budget rate)",
                options = listOf("Builder Basic", "Mid-Range", "Custom High"),
                selectedIndex = houseState.finishLevelIdx.coerceIn(0, 2),
                onSelect = { idx -> onUpdateHouseState { it.copy(finishLevelIdx = idx) } }
            )
        }
        Box(Modifier.weight(1f)) {
            TapeMeasureField("Windows", houseState.winCount, { v -> onUpdateHouseState { it.copy(winCount = v) } })
        }
        Box(Modifier.weight(1f)) {
            TapeMeasureField("Ext. Doors", houseState.doorCount, { v -> onUpdateHouseState { it.copy(doorCount = v) } })
        }
    }

    Spacer(modifier = Modifier.height(6.dp))
    TapeMeasureField(
        label = "City / County Permit Office & Parcel ID (optional)",
        value = houseState.permitJurisdiction,
        onValueChange = { v -> onUpdateHouseState { it.copy(permitJurisdiction = v) } },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(8.dp))
    Text(tr("1B. Permits, Setbacks & 811 Locate Checklist (NO tree work):"), color = MastermindColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
    Spacer(modifier = Modifier.height(4.dp))
    BuildHousePermitChecks.ITEMS.forEach { (checkId, text) ->
        val checked = checkId in houseState.permitChecksDone
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (checked) MastermindColors.Accent2.copy(alpha = 0.14f) else MastermindColors.InputBg,
            border = BorderStroke(1.dp, if (checked) MastermindColors.Accent2 else MastermindColors.Line),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp)
                .defaultMinSize(minHeight = 46.dp)
                .clickable { onTogglePermitCheck(checkId) }
                .testTag("build_house_permit_$checkId")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (checked) "☑" else "☐",
                    color = if (checked) MastermindColors.Accent2 else MastermindColors.Muted,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = text,
                    color = if (checked) MastermindColors.Ink else MastermindColors.Muted,
                    fontSize = 12.sp,
                    fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
    Spacer(modifier = Modifier.height(10.dp))
}

@Composable
private fun StepperBox(
    label: String,
    value: Int,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MastermindColors.InputBg,
        border = BorderStroke(1.dp, MastermindColors.Line),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = onMinus,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                shape = RoundedCornerShape(8.dp)
            ) { Text("−", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp) }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(label, color = MastermindColors.Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("$value", color = MastermindColors.Ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            }
            OutlinedButton(
                onClick = onPlus,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                shape = RoundedCornerShape(8.dp)
            ) { Text("+", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp) }
        }
    }
}
