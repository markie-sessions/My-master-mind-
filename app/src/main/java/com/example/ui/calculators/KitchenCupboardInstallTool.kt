package com.example.ui.calculators

import android.graphics.Color as AndroidColor
import android.graphics.Paint
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CrewCutSheet
import com.example.model.CutItem
import com.example.model.TapeMeasureParser
import com.example.model.ToolId
import com.example.model.formatInt
import com.example.model.formatNumber
import com.example.ui.components.AnswerDisplay
import com.example.ui.components.BlueprintCanvasBox
import com.example.ui.components.InputRow
import com.example.ui.components.LocalPriceBook
import com.example.ui.components.LocalSendCutSheetToCrewQr
import com.example.ui.components.SelectField
import com.example.ui.components.TapeMeasureField
import com.example.ui.components.ToolCard
import com.example.ui.components.styledAnswer
import com.example.ui.theme.MastermindColors
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt
import com.example.ui.components.tr

private fun fmtIn(inches: Double): String {
    val total16 = (kotlin.math.abs(inches) * 16.0).roundToInt()
    val w = total16 / 16
    var n = total16 % 16
    var d = 16
    while (n > 0 && n % 2 == 0 && d > 1) {
        n /= 2
        d /= 2
    }
    return when {
        n == 0 -> "$w\""
        w == 0 -> "$n/$d\""
        else -> "$w $n/$d\""
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KitchenCupboardInstallTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    val sendCutSheetToQr = LocalSendCutSheetToCrewQr.current
    val priceBook = LocalPriceBook.current

    var layoutIdx by rememberSaveable { mutableIntStateOf(1) } // 0 = Straight, 1 = L-Shape, 2 = U-Shape
    var mainWallTxt by rememberSaveable { mutableStateOf("12") }
    var returnWallTxt by rememberSaveable { mutableStateOf("9") }
    var rightWallTxt by rememberSaveable { mutableStateOf("8") }
    var includeIsland by rememberSaveable { mutableStateOf(false) }
    var islandLenTxt by rememberSaveable { mutableStateOf("6") }

    var ceilIdx by rememberSaveable { mutableIntStateOf(0) } // 8 ft, 9 ft, 10 ft
    var upperHIdx by rememberSaveable { mutableIntStateOf(1) } // 30", 36", 42"
    var studOcIdx by rememberSaveable { mutableIntStateOf(0) } // 16" OC, 24" OC
    var firstStudOffsetTxt by rememberSaveable { mutableStateOf("16") }
    var hasRangeAndHood by rememberSaveable { mutableStateOf(true) }
    var hasFridgeGap by rememberSaveable { mutableStateOf(true) }

    val layoutOpts = listOf("Straight Wall", "L-Shape Corner", "U-Shape Kitchen")
    val ceilOpts = listOf("8 ft (96\") Ceiling", "9 ft (108\") Ceiling", "10 ft (120\") Ceiling")
    val ceilInches = listOf(96.0, 108.0, 120.0)[ceilIdx]
    val upperOpts = listOf("30\" Tall Uppers", "36\" Tall Uppers", "42\" Tall Uppers")
    val upperIn = listOf(30.0, 36.0, 42.0)[upperHIdx]
    val studOpts = listOf("16\" OC Studs", "24\" OC Studs")
    val studOcIn = if (studOcIdx == 0) 16.0 else 24.0

    val mainFt = TapeMeasureParser.parseOrZero(mainWallTxt, true).coerceIn(3.0, 40.0)
    val retFt = if (layoutIdx >= 1) TapeMeasureParser.parseOrZero(returnWallTxt, true).coerceIn(0.0, 30.0) else 0.0
    val rightFt = if (layoutIdx == 2) TapeMeasureParser.parseOrZero(rightWallTxt, true).coerceIn(0.0, 30.0) else 0.0
    val islandFt = if (includeIsland) TapeMeasureParser.parseOrZero(islandLenTxt, true).coerceIn(3.0, 16.0) else 0.0
    val firstStudIn = TapeMeasureParser.parseOrZero(firstStudOffsetTxt, false).coerceIn(1.5, studOcIn)

    val totalWallFt = mainFt + retFt + rightFt
    val cornerCount = layoutIdx // 0 for straight, 1 for L, 2 for U

    // Standard finish heights
    val baseBoxH = 34.5
    val counterThick = 1.5
    val finishCounterH = baseBoxH + counterThick // 36"
    val backsplashH = 18.0
    val ledgerLineH = finishCounterH + backsplashH // 54" wall cleat height!
    val upperTopH = ledgerLineH + upperIn
    val crownGapIn = max(0.0, ceilInches - upperTopH)

    // Appliance cutouts along walls (Range 30" = 2.5ft, Fridge 36" = 3.0ft)
    val applianceRunFt = (if (hasRangeAndHood) 2.5 else 0.0) + (if (hasFridgeGap) 3.0 else 0.0)
    val netBaseCupboardFt = max(2.0, totalWallFt - applianceRunFt - (cornerCount * 3.0)) + islandFt
    val netUpperCupboardFt = max(2.0, totalWallFt - (if (hasRangeAndHood) 2.5 else 0.0) - (if (hasFridgeGap) 3.0 else 0.0) - (cornerCount * 2.0))

    val baseCupboards = max(1, ceil(netBaseCupboardFt / 2.5).toInt()) + cornerCount
    val upperCupboards = max(1, ceil(netUpperCupboardFt / 2.5).toInt()) + cornerCount
    val hoodShortCupboard = if (hasRangeAndHood) 1 else 0
    val fridgeOverCupboard = if (hasFridgeGap) 1 else 0
    val totalCupboardBoxes = baseCupboards + upperCupboards + hoodShortCupboard + fridgeOverCupboard

    // Hardware & installation materials
    val totalRunIn = mainFt * 12.0
    val studXPositions = buildList {
        var x = firstStudIn
        while (x < totalRunIn - 1.5) {
            add(x)
            x += studOcIn
        }
    }
    val totalWallStudHits = max(2, ((totalWallFt * 12.0) / studOcIn).roundToInt())
    val cabinetMountScrews = totalWallStudHits * 4 + (upperCupboards * 4) // #10 x 3" washer-head
    val faceFrameScrews = totalCupboardBoxes * 4 // #8 x 2-1/2" clamp screws
    val pullsAndHingesDoors = (baseCupboards + upperCupboards + hoodShortCupboard + fridgeOverCupboard) * 2
    val toeKickSticks = max(1, ceil((totalWallFt + islandFt) / 8.0).toInt())
    val crownSticks = if (crownGapIn in 1.0..8.0) max(1, ceil(totalWallFt / 8.0).toInt()) else 0
    val fillerStrips = cornerCount + 2
    val ledger1x4Sticks = max(1, ceil(totalWallFt / 8.0).toInt())
    val shimPacks = max(1, ceil(totalCupboardBoxes / 4.0).toInt())

    val boxRateLow = when (upperHIdx) {
        0 -> 220.0
        1 -> 250.0
        else -> 290.0
    }
    val boxRateHigh = when (upperHIdx) {
        0 -> 440.0
        1 -> 500.0
        else -> 575.0
    }
    val hardwareAndTrimCost =
        cabinetMountScrews * 0.25 +
            faceFrameScrews * 0.15 +
            pullsAndHingesDoors * 5.50 +
            shimPacks * 4.50 +
            (toeKickSticks + crownSticks + fillerStrips + ledger1x4Sticks) * priceBook.board * 1.4
    val counterSqFt = max(4.0, ((netBaseCupboardFt - islandFt) + cornerCount * 2.0) * 2.1) + (if (includeIsland) islandFt * 3.0 else 0.0)
    val materialsLow = totalCupboardBoxes * boxRateLow + hardwareAndTrimCost + counterSqFt * 35.0
    val materialsHigh = totalCupboardBoxes * boxRateHigh + hardwareAndTrimCost + counterSqFt * 85.0
    val installedLow = materialsLow + totalCupboardBoxes * 120.0
    val installedHigh = materialsHigh + totalCupboardBoxes * 200.0

    val ans = styledAnswer {
        text("Install Plan — ").bold("${layoutOpts[layoutIdx]}${if (includeIsland) " + ${islandFt.toInt()}' Island" else ""}")
        newline().text("Wall Ledger Line (Bottom of Uppers): ").accent("${fmtIn(ledgerLineH)} off floor")
            .text(" (34.5\" base + 1.5\" top + 18\" splash)")
        newline().text("Upper Tops at ").bold("${fmtIn(upperTopH)}")
            .text(" · Ceiling Gap above Uppers: ").alt(if (crownGapIn == 0.0) "0\" (Flush to ceiling!)" else "${fmtIn(crownGapIn)} (crown/soffit zone)")
        newline().text("Cupboard Boxes: ").bold("$baseCupboards base").text(" + ").bold("${upperCupboards + hoodShortCupboard + fridgeOverCupboard} upper")
            .text(" ($totalCupboardBoxes total units)")
        newline().text("Live Cost Range (Boxes + Tops): ").alt("$${formatInt(materialsLow.roundToInt())} – $${formatInt(materialsHigh.roundToInt())}")
            .text(" (installed ≈ $${formatInt(installedLow.roundToInt())} – $${formatInt(installedHigh.roundToInt())})")
        newline().text("Install Hardware: ").alt("$cabinetMountScrews #10×3\" cabinet screws")
            .text(" · $faceFrameScrews #8×2-1/2\" frame screws · $pullsAndHingesDoors pulls/knobs · $shimPacks shim packs")
        newline().text("Trim & Cleats: ").bold("$toeKickSticks × 8' toe-kick")
            .text(if (crownSticks > 0) " · $crownSticks × 8' crown molding" else "")
            .text(" · $fillerStrips × 3\" fillers · $ledger1x4Sticks × 1×4×8' temp wall ledger")
        newline().text("Main Wall Stud Anchor X-Marks (${studOpts[studOcIdx]}): ")
            .bold(studXPositions.take(10).joinToString(", ") { fmtIn(it) } + if (studXPositions.size > 10) "…" else "")
    }

    ToolCard(
        tool = ToolId.KITCHEN_CUPBOARD_INSTALL,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Pro Installer Tip: Find the HIGHEST spot on the floor first and level your base cupboards from there with shims. Screw a straight 1×4 ledger board along the 54\" laser line so wall cupboards rest level while you drive 3\" washer-head screws into studs.",
        onAddToBasket = onAddToBasket
    ) {
        Text(tr("Kitchen Cupboard Layout Shape:"), color = MastermindColors.Muted, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            layoutOpts.forEachIndexed { idx, label ->
                val sel = layoutIdx == idx
                OutlinedButton(
                    onClick = { layoutIdx = idx },
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, if (sel) MastermindColors.Accent else MastermindColors.Line),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (sel) MastermindColors.Accent.copy(alpha = 0.18f) else MastermindColors.InputBg,
                        contentColor = if (sel) MastermindColors.Accent else MastermindColors.Ink
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("cupboard_layout_$idx")
                ) {
                    Text(label, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Main wall run (ft)", mainWallTxt, { mainWallTxt = it }, isFeetField = true) }
            if (layoutIdx >= 1) {
                Box(Modifier.weight(1f)) { TapeMeasureField("Left/L return (ft)", returnWallTxt, { returnWallTxt = it }, isFeetField = true) }
            }
            if (layoutIdx == 2) {
                Box(Modifier.weight(1f)) { TapeMeasureField("Right U return (ft)", rightWallTxt, { rightWallTxt = it }, isFeetField = true) }
            }
        }

        InputRow {
            Box(Modifier.weight(1f)) { SelectField("Ceiling height", ceilOpts, ceilIdx, { ceilIdx = it }) }
            Box(Modifier.weight(1f)) { SelectField("Upper cupboard height", upperOpts, upperHIdx, { upperHIdx = it }) }
        }

        InputRow {
            Box(Modifier.weight(1f)) { SelectField("Wall stud spacing", studOpts, studOcIdx, { studOcIdx = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("1st stud X-offset (in)", firstStudOffsetTxt, { firstStudOffsetTxt = it }) }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            listOf(
                Triple("🏝️ Add Island", includeIsland) { includeIsland = !includeIsland },
                Triple("🔥 30\" Range + Hood", hasRangeAndHood) { hasRangeAndHood = !hasRangeAndHood },
                Triple("🧊 36\" Fridge Gap", hasFridgeGap) { hasFridgeGap = !hasFridgeGap }
            ).forEach { (lbl, active, toggle) ->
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
                    Text(if (active) "✓ $lbl" else lbl, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }
            }
        }

        if (includeIsland) {
            Spacer(modifier = Modifier.height(6.dp))
            TapeMeasureField("Center Island Length (ft)", islandLenTxt, { islandLenTxt = it }, isFeetField = true)
        }

        Spacer(modifier = Modifier.height(10.dp))
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cupboard_live_cost_card"),
            shape = RoundedCornerShape(11.dp),
            color = MastermindColors.InputBg,
            border = BorderStroke(1.2.dp, MastermindColors.Accent.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                MastermindColors.Accent.copy(alpha = 0.14f),
                                MastermindColors.InputBg
                            )
                        )
                    )
                    .padding(12.dp)
            ) {
                Text(
                    text = "LIVE CUPBOARD & TOPS COST RANGE · $totalCupboardBoxes BOXES",
                    color = MastermindColors.Accent,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.5.sp,
                    letterSpacing = 0.6.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$${formatInt(materialsLow.roundToInt())} – $${formatInt(materialsHigh.roundToInt())}",
                    color = MastermindColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.5.sp
                )
                Text(
                    text = "Stock w/ laminate → semi-custom plywood w/ quartz (${formatNumber(counterSqFt, 0)} sq ft tops + hardware). Pro install adds ~$120–$200/box ($${formatInt(installedLow.roundToInt())} – $${formatInt(installedHigh.roundToInt())} total).",
                    color = MastermindColors.Muted,
                    fontSize = 12.sp,
                    lineHeight = 16.5.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = tr("Main Wall Installation Elevation — 54\" Ledger & Stud Anchor Grid"),
            color = MastermindColors.Muted,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        BlueprintCanvasBox(aspectRatio = 760f / 320f) {
            drawIntoCanvas { dc ->
                val c = dc.nativeCanvas
                c.save()
                val sc = size.width / 760f
                c.scale(sc, sc)

                c.drawRect(0f, 0f, 760f, 320f, Paint().apply { color = AndroidColor.parseColor("#13161C") })

                val xLeft = 72f
                val xRight = 706f
                val wallW = xRight - xLeft
                val yFloor = 282f
                val yCeil = 32f
                val hPxPerIn = (yFloor - yCeil) / ceilInches.toFloat()

                // Stud grid lines behind cabinets
                val studPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.parseColor("#334155")
                    strokeWidth = 2f
                    pathEffect = android.graphics.DashPathEffect(floatArrayOf(6f, 6f), 0f)
                }
                val studLbl = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.parseColor("#94A3B8")
                    textSize = 11f
                    textAlign = Paint.Align.CENTER
                }
                studXPositions.take(12).forEach { sxIn ->
                    val sxPx = xLeft + ((sxIn / totalRunIn).toFloat() * wallW)
                    c.drawLine(sxPx, yCeil, sxPx, yFloor, studPaint)
                    c.drawText("${sxIn.roundToInt()}\"", sxPx, yFloor + 16f, studLbl)
                }

                // Floor & Ceiling lines
                val wallLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.parseColor("#64748B")
                    strokeWidth = 2.5f
                }
                c.drawLine(xLeft - 14f, yFloor, xRight + 14f, yFloor, wallLine)
                c.drawLine(xLeft - 14f, yCeil, xRight + 14f, yCeil, wallLine)

                // Height positions
                val yCounterTop = yFloor - (finishCounterH.toFloat() * hPxPerIn)
                val yBaseTop = yFloor - (baseBoxH.toFloat() * hPxPerIn)
                val yLedger = yFloor - (ledgerLineH.toFloat() * hPxPerIn)
                val yUpperTop = yFloor - (upperTopH.toFloat() * hPxPerIn)

                val baseFill = Paint().apply { color = AndroidColor.parseColor("#3D2B1F") }
                val baseStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.parseColor("#F59E0B")
                    style = Paint.Style.STROKE
                    strokeWidth = 2.5f
                }
                val upperFill = Paint().apply { color = AndroidColor.parseColor("#1E3A5F") }
                val upperStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.parseColor("#60A5FA")
                    style = Paint.Style.STROKE
                    strokeWidth = 2.5f
                }
                val appFill = Paint().apply { color = AndroidColor.parseColor("#1F2937") }

                val totalUnits = max(4, (mainFt / 2.5).roundToInt())
                val boxW = wallW / totalUnits
                for (i in 0 until totalUnits) {
                    val bx = xLeft + i * boxW
                    val isFridge = hasFridgeGap && i == 0
                    val isRange = hasRangeAndHood && i == totalUnits / 2

                    if (isFridge) {
                        val yFridgeTop = yFloor - (72f * hPxPerIn)
                        c.drawRect(bx + 2f, yFridgeTop, bx + boxW - 2f, yFloor, appFill)
                        c.drawRect(bx + 2f, yFridgeTop, bx + boxW - 2f, yFloor, wallLine)
                        c.drawRect(bx + 2f, yUpperTop, bx + boxW - 2f, yFridgeTop - 2f, upperFill)
                        c.drawRect(bx + 2f, yUpperTop, bx + boxW - 2f, yFridgeTop - 2f, upperStroke)
                    } else if (isRange) {
                        c.drawRect(bx + 2f, yCounterTop, bx + boxW - 2f, yFloor, appFill)
                        c.drawRect(bx + 2f, yCounterTop, bx + boxW - 2f, yFloor, wallLine)
                        val yHoodBottom = yCounterTop - (24f * hPxPerIn)
                        c.drawRect(bx + 2f, yUpperTop, bx + boxW - 2f, yHoodBottom, upperFill)
                        c.drawRect(bx + 2f, yUpperTop, bx + boxW - 2f, yHoodBottom, upperStroke)
                    } else {
                        // Base box + toe kick + upper box
                        c.drawRect(bx + 2f, yBaseTop, bx + boxW - 2f, yFloor - (4.5f * hPxPerIn), baseFill)
                        c.drawRect(bx + 2f, yBaseTop, bx + boxW - 2f, yFloor, baseStroke)
                        c.drawRect(bx + 2f, yUpperTop, bx + boxW - 2f, yLedger, upperFill)
                        c.drawRect(bx + 2f, yUpperTop, bx + boxW - 2f, yLedger, upperStroke)
                    }
                }

                // Countertop strip
                c.drawRect(xLeft, yCounterTop, xRight, yBaseTop, Paint().apply { color = AndroidColor.parseColor("#CBD5E1") })

                // 54" Yellow Laser / Ledger line!
                val ledgerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.parseColor("#FACC15")
                    strokeWidth = 3f
                    pathEffect = android.graphics.DashPathEffect(floatArrayOf(12f, 6f), 0f)
                }
                c.drawLine(xLeft - 12f, yLedger, xRight + 12f, yLedger, ledgerPaint)

                // Labels
                val lblLeft = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.parseColor("#FACC15")
                    textSize = 13f
                    isFakeBoldText = true
                }
                val lblDim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.parseColor("#E2E8F0")
                    textSize = 12f
                    isFakeBoldText = true
                }
                c.drawText(tr("54\" LEDGER"), 4f, yLedger + 4f, lblLeft)
                c.drawText("36\"", 16f, yCounterTop + 4f, lblDim)
                c.drawText("CEIL ${ceilInches.toInt()}\"", 6f, yCeil + 12f, lblDim)
                c.drawText("TOP ${upperTopH.toInt()}\"", 6f, yUpperTop + 10f, lblDim)
                c.drawText("STUD X-AXIS (in) — ${studOpts[studOcIdx]}", 390f, 308f, lblDim.apply { textAlign = Paint.Align.CENTER })

                c.restore()
            }
        }

        AnswerDisplay(ans)

        val syncToProject = com.example.ui.components.LocalSyncTakeoffToProject.current
        Spacer(modifier = Modifier.height(10.dp))
        val buildCupboardSheet = {
            val now = System.currentTimeMillis()
            val items = listOf(
                CutItem(now + 1, "1×4 Temp Wall Ledger Line", "${fmtIn(ledgerLineH)} off floor", ledger1x4Sticks, "Level Laser", "Anchor into wall studs at 54\" bottom line"),
                CutItem(now + 2, "Main Wall Stud Screw Marks", studXPositions.take(8).joinToString(", ") { fmtIn(it) }, totalWallStudHits, "90° Square", "Use #10 × 3\" washer-head cabinet screws"),
                CutItem(now + 3, "Toe-Kick Trim Strips", "8' 0\" × 4-1/2\"", toeKickSticks, "45° Outside", "Shim bases level from floor high spot first"),
                CutItem(now + 4, "Base & Upper Fillers", "${fmtIn(upperIn)} / 34-1/2\"", fillerStrips, "Rip Scribe", "Scribe tight against out-of-plumb walls"),
                CutItem(now + 5, "Crown / Soffit Trim", if (crownGapIn > 0) "${fmtIn(crownGapIn)} gap" else "0\" Flush", max(1, crownSticks), "Coping / 45°", "Attach nailer cleat to cabinet top rail")
            )
            CrewCutSheet(
                id = now,
                title = "Kitchen Cupboard Install (${layoutOpts[layoutIdx]})",
                sourceTool = ToolId.KITCHEN_CUPBOARD_INSTALL.titleEn,
                instructions = ans.plain,
                createdAtMillis = now,
                isReceived = false,
                cuts = items
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (syncToProject != null) {
                Button(
                    onClick = {
                        val lines = listOf(
                            "Kitchen Cupboard Boxes" to "$totalCupboardBoxes units ($baseCupboards base + ${upperCupboards + hoodShortCupboard + fridgeOverCupboard} upper)",
                            "Cupboard Install Screws & Shims" to "$cabinetMountScrews #10×3\" mount screws · $faceFrameScrews frame screws · $shimPacks shim packs",
                            "Cupboard Hardware & Trim" to "$pullsAndHingesDoors pulls/knobs · $toeKickSticks toe-kick · $ledger1x4Sticks temp ledger${if (crownSticks > 0) " · $crownSticks crown sticks" else ""}"
                        )
                        syncToProject("Kitchen Cupboards (${layoutOpts[layoutIdx]})", lines, buildCupboardSheet())
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MastermindColors.Accent2,
                        contentColor = MastermindColors.Accent2DarkInk
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("cupboard_sync_basket_btn")
                ) {
                    Text(tr("🧺 Sync Cupboards → Basket + QR"), fontWeight = FontWeight.ExtraBold)
                }
            }

            Button(
                onClick = { sendCutSheetToQr?.invoke(buildCupboardSheet()) },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MastermindColors.Accent,
                    contentColor = MastermindColors.AccentDarkInk
                ),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("cupboard_send_qr_btn")
            ) {
                Text(tr("📲 Send Stud Marks to Crew QR"), fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
