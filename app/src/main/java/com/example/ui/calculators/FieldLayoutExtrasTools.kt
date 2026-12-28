package com.example.ui.calculators

import android.graphics.Color as AndroidColor
import android.graphics.Paint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.model.formatNumber
import com.example.ui.components.AnswerDisplay
import com.example.ui.components.BlueprintCanvasBox
import com.example.ui.components.InputRow
import com.example.ui.components.LocalSendCutSheetToCrewQr
import com.example.ui.components.SelectField
import com.example.ui.components.TapeMeasureField
import com.example.ui.components.ToolCard
import com.example.ui.components.styledAnswer
import com.example.ui.theme.MastermindColors
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt
import com.example.ui.components.tr

private fun fmtFracInches(inches: Double): String {
    val neg = inches < 0.0
    val total16ths = (abs(inches) * 16.0).roundToInt()
    val whole = total16ths / 16
    var num = total16ths % 16
    var den = 16
    while (num > 0 && num % 2 == 0 && den > 1) {
        num /= 2
        den /= 2
    }
    val prefix = if (neg && total16ths > 0) "-" else ""
    return when {
        num == 0 -> "$prefix$whole\""
        whole == 0 -> "$prefix$num/$den\""
        else -> "$prefix$whole $num/$den\""
    }
}

/* ==================== 1. CONDUIT OFFSET, SADDLE & 90° STUB-UP ==================== */

private data class BendAngleSpec(
    val label: String,
    val degrees: Double,
    val mult: Double,
    val shrinkPerInch: Double
)

private val OFFSET_ANGLES = listOf(
    BendAngleSpec("10° (Shallow)", 10.0, 5.76, 0.0625),
    BendAngleSpec("22.5° (Standard low)", 22.5, 2.61, 0.1875),
    BendAngleSpec("30° (Most common)", 30.0, 2.00, 0.25),
    BendAngleSpec("45° (Steep / tight)", 45.0, 1.414, 0.375),
    BendAngleSpec("60° (Sharp)", 60.0, 1.155, 0.5625)
)

private val EMT_TAKEUPS = listOf(
    Triple("1/2\" EMT", 5.0, 0.5),
    Triple("3/4\" EMT", 6.0, 0.75),
    Triple("1\" EMT", 8.0, 1.0),
    Triple("1-1/4\" EMT", 11.0, 1.25)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConduitBendOffsetTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    val sendCutSheetToQr = LocalSendCutSheetToCrewQr.current

    var modeIdx by rememberSaveable { mutableIntStateOf(0) } // 0 = Offset, 1 = 3-Pt Saddle, 2 = 90 Stub
    var sizeIdx by rememberSaveable { mutableIntStateOf(1) } // default 3/4" EMT
    var angleIdx by rememberSaveable { mutableIntStateOf(2) } // default 30°
    var saddleIdx by rememberSaveable { mutableIntStateOf(0) } // 0 = 45/22.5, 1 = 30/15
    var riseInTxt by rememberSaveable { mutableStateOf("4") }
    var distToObsTxt by rememberSaveable { mutableStateOf("24") }
    var stubHtTxt by rememberSaveable { mutableStateOf("18") }

    val modes = listOf("2-Bend Offset", "3-Point Saddle", "90° Stub-Up")
    val saddleModes = listOf("45° Center / 22.5° Outers", "30° Center / 15° Outers")

    val (conduitLabel, takeUpIn, _) = EMT_TAKEUPS[sizeIdx]
    val angleSpec = OFFSET_ANGLES[angleIdx]
    val riseIn = TapeMeasureParser.parseOrZero(riseInTxt, false).coerceIn(0.5, 48.0)
    val distToObsIn = TapeMeasureParser.parseOrZero(distToObsTxt, false).coerceIn(1.0, 240.0)
    val stubHtIn = TapeMeasureParser.parseOrZero(stubHtTxt, false).coerceIn(takeUpIn + 1.0, 120.0)

    val shrinkIn = when (modeIdx) {
        0 -> riseIn * angleSpec.shrinkPerInch
        1 -> riseIn * (if (saddleIdx == 0) 0.1875 else 0.125)
        else -> 0.0
    }
    val bendSpacingIn = when (modeIdx) {
        0 -> riseIn * angleSpec.mult
        1 -> riseIn * (if (saddleIdx == 0) 2.5 else 3.86)
        else -> 0.0
    }
    val mark1In = when (modeIdx) {
        0 -> max(1.0, distToObsIn + shrinkIn - bendSpacingIn)
        1 -> max(1.0, distToObsIn + shrinkIn) // center mark
        else -> max(0.5, stubHtIn - takeUpIn) // 90 stub mark
    }
    val mark2In = when (modeIdx) {
        0 -> mark1In + bendSpacingIn
        1 -> max(0.5, mark1In - bendSpacingIn) // outer 1
        else -> 0.0
    }
    val mark3In = if (modeIdx == 1) mark1In + bendSpacingIn else 0.0

    val ans = styledAnswer {
        when (modeIdx) {
            0 -> {
                text("2-Bend ${angleSpec.label} Offset on ").bold(conduitLabel)
                newline().text("Distance between bends: ").accent(fmtFracInches(bendSpacingIn))
                    .text(" (").bold("${formatNumber(angleSpec.mult, 2)}×").text(" multiplier)")
                newline().text("Total shrink: ").alt(fmtFracInches(shrinkIn))
                    .text(" · Mark #1 at ").bold(fmtFracInches(mark1In))
                    .text(" · Mark #2 at ").bold(fmtFracInches(mark2In))
            }
            1 -> {
                val centerDeg = if (saddleIdx == 0) "45°" else "30°"
                val outerDeg = if (saddleIdx == 0) "22.5°" else "15°"
                text("3-Point Saddle ($centerDeg / $outerDeg) on ").bold(conduitLabel)
                newline().text("Center mark (shifted for shrink): ").accent(fmtFracInches(mark1In))
                    .text(" (shrink ").alt(fmtFracInches(shrinkIn)).text(")")
                newline().text("Outer bends: ").bold("±${fmtFracInches(bendSpacingIn)}").text(" each side → ")
                    .bold("${fmtFracInches(mark2In)} & ${fmtFracInches(mark3In)}")
            }
            else -> {
                text("90° Stub-Up on ").bold(conduitLabel)
                newline().text("Deduct take-up: ").alt(fmtFracInches(takeUpIn))
                    .text(" → Hook tape & mark pipe at ").accent(fmtFracInches(mark1In))
                newline().text("Align arrow/star at mark and pull full 90° to finish at ").bold(fmtFracInches(stubHtIn)).text(" overall.")
            }
        }
    }

    ToolCard(
        tool = ToolId.CONDUIT_BEND_OFFSET,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Standard bender take-ups: 1/2\"=5\", 3/4\"=6\", 1\"=8\", 1-1/4\"=11\". Always double-check arrow direction before pulling.",
        onAddToBasket = onAddToBasket
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            modes.forEachIndexed { idx, label ->
                val sel = modeIdx == idx
                OutlinedButton(
                    onClick = { modeIdx = idx },
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, if (sel) MastermindColors.Accent else MastermindColors.Line),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (sel) MastermindColors.Accent.copy(alpha = 0.18f) else MastermindColors.InputBg,
                        contentColor = if (sel) MastermindColors.Accent else MastermindColors.Ink
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("conduit_mode_$idx")
                ) {
                    Text(label, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        InputRow {
            Box(Modifier.weight(1f)) {
                SelectField(
                    label = "Conduit size",
                    options = EMT_TAKEUPS.map { it.first },
                    selectedIndex = sizeIdx,
                    onSelect = { sizeIdx = it }
                )
            }
            if (modeIdx == 0) {
                Box(Modifier.weight(1.2f)) {
                    SelectField(
                        label = "Bend angle",
                        options = OFFSET_ANGLES.map { it.label },
                        selectedIndex = angleIdx,
                        onSelect = { angleIdx = it }
                    )
                }
            } else if (modeIdx == 1) {
                Box(Modifier.weight(1.2f)) {
                    SelectField(
                        label = "Saddle angles",
                        options = saddleModes,
                        selectedIndex = saddleIdx,
                        onSelect = { saddleIdx = it }
                    )
                }
            }
        }

        InputRow {
            if (modeIdx == 2) {
                Box(Modifier.weight(1f)) {
                    TapeMeasureField("Desired stub-up height (in)", stubHtTxt, { stubHtTxt = it })
                }
            } else {
                Box(Modifier.weight(1f)) {
                    TapeMeasureField("Obstacle / offset height (in)", riseInTxt, { riseInTxt = it })
                }
                Box(Modifier.weight(1f)) {
                    TapeMeasureField(
                        if (modeIdx == 0) "Box to obstacle edge (in)" else "End to obstacle center (in)",
                        distToObsTxt,
                        { distToObsTxt = it }
                    )
                }
            }
        }

        AnswerDisplay(ans)

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Scale Bending Layout — ${modes[modeIdx]}",
            color = MastermindColors.Muted,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        BlueprintCanvasBox(aspectRatio = 760f / 260f) {
            drawIntoCanvas { dc ->
                val canvas = dc.nativeCanvas
                canvas.save()
                val sc = size.width / 760f
                canvas.scale(sc, sc)

                val bgPaint = Paint().apply { color = AndroidColor.parseColor("#14161A") }
                canvas.drawRect(0f, 0f, 760f, 260f, bgPaint)
                val pipePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.parseColor("#9BA4B5")
                    strokeWidth = 10f
                    style = Paint.Style.STROKE
                    strokeCap = Paint.Cap.ROUND
                    strokeJoin = Paint.Join.ROUND
                }
                val markPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.parseColor("#F59E0B")
                    strokeWidth = 4f
                }
                val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.parseColor("#F1F5F9")
                    textSize = 20f
                    textAlign = Paint.Align.CENTER
                }
                val accentText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.parseColor("#F59E0B")
                    textSize = 21f
                    isFakeBoldText = true
                    textAlign = Paint.Align.CENTER
                }

                when (modeIdx) {
                    0 -> {
                        val path = android.graphics.Path().apply {
                            moveTo(60f, 180f)
                            lineTo(280f, 180f)
                            lineTo(440f, 95f)
                            lineTo(700f, 95f)
                        }
                        canvas.drawPath(path, pipePaint)
                        canvas.drawLine(280f, 155f, 280f, 210f, markPaint)
                        canvas.drawLine(440f, 70f, 440f, 125f, markPaint)
                        canvas.drawText("M1: ${fmtFracInches(mark1In)}", 280f, 236f, accentText)
                        canvas.drawText("M2: ${fmtFracInches(mark2In)}", 440f, 52f, accentText)
                        canvas.drawText("${fmtFracInches(bendSpacingIn)} C-to-C (${angleSpec.degrees}°)", 380f, 150f, textPaint)
                    }
                    1 -> {
                        val path = android.graphics.Path().apply {
                            moveTo(60f, 180f)
                            lineTo(250f, 180f)
                            lineTo(380f, 100f)
                            lineTo(510f, 180f)
                            lineTo(700f, 180f)
                        }
                        canvas.drawPath(path, pipePaint)
                        canvas.drawLine(250f, 155f, 250f, 205f, markPaint)
                        canvas.drawLine(380f, 75f, 380f, 130f, markPaint)
                        canvas.drawLine(510f, 155f, 510f, 205f, markPaint)
                        canvas.drawText("L: ${fmtFracInches(mark2In)}", 235f, 234f, accentText)
                        canvas.drawText("C: ${fmtFracInches(mark1In)}", 380f, 54f, accentText)
                        canvas.drawText("R: ${fmtFracInches(mark3In)}", 525f, 234f, accentText)
                    }
                    else -> {
                        val path = android.graphics.Path().apply {
                            moveTo(90f, 190f)
                            lineTo(470f, 190f)
                            quadTo(530f, 190f, 530f, 130f)
                            lineTo(530f, 45f)
                        }
                        canvas.drawPath(path, pipePaint)
                        canvas.drawLine(470f, 165f, 470f, 215f, markPaint)
                        canvas.drawText("Arrow Mark: ${fmtFracInches(mark1In)}", 340f, 238f, accentText)
                        canvas.drawText("Stub ${fmtFracInches(stubHtIn)}", 615f, 115f, textPaint)
                    }
                }
                canvas.restore()
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                val now = System.currentTimeMillis()
                val items = when (modeIdx) {
                    0 -> listOf(
                        CutItem(now + 1, "Mark #1 (${angleSpec.degrees}°)", fmtFracInches(mark1In), 1, "${angleSpec.degrees}° Offset", "Start bend"),
                        CutItem(now + 2, "Mark #2 (${angleSpec.degrees}°)", fmtFracInches(mark2In), 1, "${angleSpec.degrees}° Reverse", "Spacing ${fmtFracInches(bendSpacingIn)}, shrink ${fmtFracInches(shrinkIn)}")
                    )
                    1 -> listOf(
                        CutItem(now + 1, "Outer Left", fmtFracInches(mark2In), 1, if (saddleIdx == 0) "22.5°" else "15°", "Saddle outer"),
                        CutItem(now + 2, "Center", fmtFracInches(mark1In), 1, if (saddleIdx == 0) "45°" else "30°", "Clearance ${fmtFracInches(riseIn)}"),
                        CutItem(now + 3, "Outer Right", fmtFracInches(mark3In), 1, if (saddleIdx == 0) "22.5°" else "15°", "Saddle outer")
                    )
                    else -> listOf(
                        CutItem(now + 1, "$conduitLabel Stub Mark", fmtFracInches(mark1In), 1, "90° Stub", "Finish height ${fmtFracInches(stubHtIn)} (take-up ${fmtFracInches(takeUpIn)})")
                    )
                }
                sendCutSheetToQr?.invoke(
                    CrewCutSheet(
                        id = now,
                        title = "$conduitLabel — ${modes[modeIdx]}",
                        sourceTool = ToolId.CONDUIT_BEND_OFFSET.titleEn,
                        instructions = ans.plain,
                        createdAtMillis = now,
                        isReceived = false,
                        cuts = items
                    )
                )
            },
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MastermindColors.Accent,
                contentColor = MastermindColors.AccentDarkInk
            ),
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("conduit_send_qr_btn")
        ) {
            Text(tr("📲 Send Bend Marks to Crew QR"), fontWeight = FontWeight.ExtraBold)
        }
    }
}

/* ==================== 2. LASER TRANSIT GRADE & CUT/FILL SHEET ==================== */

private data class GradeStation(
    val id: Long,
    val label: String,
    val rodReadingTxt: String
)

@Composable
fun LaserGradeCutFillTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var benchmarkTxt by rememberSaveable { mutableStateOf("4.50") }
    var padLenTxt by rememberSaveable { mutableStateOf("24") }
    var padWidTxt by rememberSaveable { mutableStateOf("20") }
    var newStationName by rememberSaveable { mutableStateOf("") }
    var newStationRod by rememberSaveable { mutableStateOf("4.65") }

    val stations = remember {
        mutableStateListOf(
            GradeStation(1L, "NW Corner", "4.45"),
            GradeStation(2L, "NE Corner", "4.52"),
            GradeStation(3L, "SW Corner", "4.75"),
            GradeStation(4L, "SE Corner", "4.82"),
            GradeStation(5L, "Center Pad", "4.60")
        )
    }

    val benchFt = TapeMeasureParser.parseOrZero(benchmarkTxt, true)
    val padL = TapeMeasureParser.parseOrZero(padLenTxt, true)
    val padW = TapeMeasureParser.parseOrZero(padWidTxt, true)

    // Higher rod reading = ground is LOWER = FILL (+); Lower rod reading = ground is HIGH = CUT (-)
    val evaluated = stations.map { st ->
        val rodFt = TapeMeasureParser.parseOrZero(st.rodReadingTxt, true)
        val diffIn = (rodFt - benchFt) * 12.0
        val status = when {
            abs(diffIn) <= 0.125 -> "ON GRADE"
            diffIn > 0 -> "FILL"
            else -> "CUT"
        }
        Triple(st, diffIn, status)
    }

    val avgDiffIn = if (evaluated.isNotEmpty()) evaluated.sumOf { it.second } / evaluated.size else 0.0
    val padArea = padL * padW
    val netCuYd = (avgDiffIn / 12.0) * padArea / 27.0
    val absCuYd = abs(netCuYd)
    val gravelTons = absCuYd * 1.45

    val ans = styledAnswer {
        text("Target Rod: ").bold("${formatNumber(benchFt, 2)} ft").text(" · Pad Area: ").bold("${formatNumber(padArea, 0)} sq ft")
        newline().text("Average pad balance: ")
        when {
            abs(avgDiffIn) <= 0.125 -> alt("✓ ON GRADE (±1/8\")")
            avgDiffIn > 0 -> alt("Needs FILL +${formatNumber(avgDiffIn, 2)}\" avg (≈ ${formatNumber(absCuYd, 1)} cu yd / ${formatNumber(gravelTons, 1)} tons base)")
            else -> bold("Needs CUT ${formatNumber(abs(avgDiffIn), 2)}\" avg (≈ ${formatNumber(absCuYd, 1)} cu yd spoil)")
        }
        evaluated.forEach { (st, diffIn, status) ->
            val arrow = when (status) {
                "FILL" -> "+${formatNumber(diffIn, 2)}\" FILL"
                "CUT" -> "-${formatNumber(abs(diffIn), 2)}\" CUT"
                else -> "✓ ON GRADE"
            }
            newline().text("• ${st.label} (rod ${st.rodReadingTxt}): ").bold(arrow)
        }
    }

    ToolCard(
        tool = ToolId.LASER_GRADE_CUT_FILL,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Laser transit rule: BIGGER number on the rod = ground is LOWER (needs FILL). SMALLER number on the rod = ground is HIGH (needs CUT).",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Target / Benchmark rod (ft)", benchmarkTxt, { benchmarkTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Pad length (ft)", padLenTxt, { padLenTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Pad width (ft)", padWidTxt, { padWidTxt = it }, isFeetField = true) }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(tr("Station Rod Readings (decimal ft or 4' 6\"):"), color = MastermindColors.Muted, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(6.dp))

        evaluated.forEachIndexed { idx, (st, diffIn, status) ->
            val badgeColor = when (status) {
                "FILL" -> MastermindColors.Accent2
                "CUT" -> MastermindColors.CoralError
                else -> MastermindColors.Accent
            }
            val badgeText = when (status) {
                "FILL" -> "FILL +${formatNumber(diffIn, 2)}\""
                "CUT" -> "CUT ${formatNumber(abs(diffIn), 2)}\""
                else -> "✓ GRADE"
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                shape = RoundedCornerShape(9.dp),
                color = MastermindColors.InputBg,
                border = BorderStroke(1.dp, MastermindColors.Line)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = st.label,
                        color = MastermindColors.Ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Box(modifier = Modifier.width(108.dp)) {
                        TapeMeasureField(
                            label = "Rod (ft)",
                            value = st.rodReadingTxt,
                            onValueChange = { next -> stations[idx] = st.copy(rodReadingTxt = next) },
                            isFeetField = true
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = badgeColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, badgeColor)
                    ) {
                        Text(
                            text = badgeText,
                            color = badgeColor,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Box(Modifier.weight(1.2f)) {
                TapeMeasureField("Add station (e.g. Apron)", newStationName, { newStationName = it })
            }
            Box(Modifier.weight(0.8f)) {
                TapeMeasureField("Rod (ft)", newStationRod, { newStationRod = it }, isFeetField = true)
            }
            OutlinedButton(
                onClick = {
                    val label = newStationName.trim().ifBlank { "Point #${stations.size + 1}" }
                    stations.add(GradeStation(System.currentTimeMillis(), label, newStationRod.ifBlank { benchmarkTxt }))
                    newStationName = ""
                },
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, MastermindColors.Accent2),
                modifier = Modifier
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("laser_add_station_btn")
            ) {
                Text(tr("+ Station"), color = MastermindColors.Accent2, fontWeight = FontWeight.Bold)
            }
        }

        AnswerDisplay(ans)

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = tr("Pad Cut / Fill Elevation Map"),
            color = MastermindColors.Muted,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        BlueprintCanvasBox(aspectRatio = 760f / 260f) {
            drawIntoCanvas { dc ->
                val canvas = dc.nativeCanvas
                canvas.save()
                val sc = size.width / 760f
                canvas.scale(sc, sc)

                val bg = Paint().apply { color = AndroidColor.parseColor("#14161A") }
                canvas.drawRect(0f, 0f, 760f, 260f, bg)
                val padBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.parseColor("#F59E0B")
                    style = Paint.Style.STROKE
                    strokeWidth = 3f
                }
                val padFill = Paint().apply { color = AndroidColor.parseColor("#1D222B") }
                canvas.drawRect(120f, 34f, 640f, 226f, padFill)
                canvas.drawRect(120f, 34f, 640f, 226f, padBorder)

                val coords = listOf(
                    185f to 78f,
                    575f to 78f,
                    185f to 188f,
                    575f to 188f,
                    380f to 132f
                )
                evaluated.take(5).forEachIndexed { idx, (st, diffIn, status) ->
                    val (cx, cy) = coords[idx]
                    val col = when (status) {
                        "FILL" -> AndroidColor.parseColor("#34D399")
                        "CUT" -> AndroidColor.parseColor("#FB7185")
                        else -> AndroidColor.parseColor("#F59E0B")
                    }
                    val dotP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = col }
                    canvas.drawCircle(cx, cy - 12f, 10f, dotP)
                    val txtP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = AndroidColor.parseColor("#F8FAFC")
                        textSize = 18f
                        textAlign = Paint.Align.CENTER
                        isFakeBoldText = true
                    }
                    val valP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = col
                        textSize = 18f
                        textAlign = Paint.Align.CENTER
                        isFakeBoldText = true
                    }
                    canvas.drawText(st.label, cx, cy + 14f, txtP)
                    val txt = when (status) {
                        "FILL" -> "+${formatNumber(diffIn, 1)}\" FILL"
                        "CUT" -> "-${formatNumber(abs(diffIn), 1)}\" CUT"
                        else -> "ON GRADE"
                    }
                    canvas.drawText(txt, cx, cy + 34f, valP)
                }
                canvas.restore()
            }
        }
    }
}
