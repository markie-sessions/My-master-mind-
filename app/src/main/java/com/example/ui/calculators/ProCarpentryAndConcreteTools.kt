package com.example.ui.calculators

import android.graphics.Paint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.StockOptimizer
import com.example.model.TapeMeasureParser
import com.example.model.ToolId
import com.example.model.ceilDiv
import com.example.model.formatNumber
import com.example.ui.components.AnswerDisplay
import com.example.ui.components.BlueprintCanvasBox
import com.example.ui.components.InputRow
import com.example.ui.components.SelectField
import com.example.ui.components.TapeMeasureField
import com.example.ui.components.ToolCard
import com.example.ui.components.makeTextPaint
import com.example.ui.components.styledAnswer
import com.example.ui.theme.MastermindColors
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt
import com.example.ui.components.tr

/* ==================== 1. HIP, VALLEY & JACK RAFTERS ==================== */

@Composable
fun HipValleyRafterTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var spanTxt by rememberSaveable { mutableStateOf("24") }
    var pitchTxt by rememberSaveable { mutableStateOf("6") }
    var ohTxt by rememberSaveable { mutableStateOf("12") }
    var spIdx by rememberSaveable { mutableIntStateOf(0) }

    val spOpts = listOf("16 in o.c.", "24 in o.c.", "12 in o.c.")
    val spVals = listOf(16.0, 24.0, 12.0)

    val spanFt = TapeMeasureParser.parseOrZero(spanTxt, true)
    val pitch = TapeMeasureParser.parseOrZero(pitchTxt, false)
    val ohIn = TapeMeasureParser.parseOrZero(ohTxt, false)
    val spIn = spVals[spIdx]

    val runFt = spanFt / 2.0
    val riseFt = runFt * (pitch / 12.0)
    val slopeFactor = sqrt(1.0 + (pitch / 12.0) * (pitch / 12.0))
    val hipSlopeFactor = sqrt(2.0 + (pitch / 12.0) * (pitch / 12.0))

    val commonIn = runFt * 12.0 * slopeFactor + ohIn * slopeFactor
    val hipRunFt = runFt * sqrt(2.0)
    val hipIn = (runFt * 12.0) * hipSlopeFactor + (ohIn * hipSlopeFactor)

    val commonPlumbDeg = atan(pitch / 12.0) * 180.0 / PI
    val commonSeatDeg = 90.0 - commonPlumbDeg
    val hipPlumbDeg = atan(pitch / (12.0 * sqrt(2.0))) * 180.0 / PI
    val hipSeatDeg = 90.0 - hipPlumbDeg
    val cheekDeg = atan(cos(atan(pitch / 12.0))) * 180.0 / PI

    val decIn = spIn * slopeFactor
    val jackCountPerSide = if (runFt > 0 && spIn > 0) max(0, floor((runFt * 12.0) / spIn).toInt() - 1) else 0
    val jackCuts = (1..min(jackCountPerSide, 16)).map { i ->
        max(6.0, commonIn - i * decIn)
    }

    val ans = if (spanFt > 0 && pitch > 0) {
        val jackListStr = if (jackCuts.isNotEmpty()) {
            jackCuts.joinToString(", ") { StockOptimizer.formatInchesReadable(it) }
        } else "None"
        styledAnswer {
            text("Common Rafter: ").accent(StockOptimizer.formatInchesReadable(commonIn))
                .text(" · Hip / Valley Rafter: ").alt(StockOptimizer.formatInchesReadable(hipIn))
            newline().text("Plumb/Seat/Cheek: ").bold(
                "Common ${formatNumber(commonPlumbDeg, 1)}°/${formatNumber(commonSeatDeg, 1)}° · Hip ${formatNumber(hipPlumbDeg, 1)}°/${formatNumber(hipSeatDeg, 1)}° · Jack Cheek ${formatNumber(cheekDeg, 1)}° off edge (45° saw bevel on plumb line)"
            )
            newline().text("Jack decrement: ").alt("${StockOptimizer.formatInchesReadable(decIn)} per ${spIn.toInt()}\"")
                .text(" · ")
                .text("Jack cuts (longest→shortest): ").bold(jackListStr)
        }
    } else styledAnswer { text("Enter building span and roof pitch.") }

    ToolCard(
        tool = ToolId.HIP_VALLEY_RAFTERS,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Tap \"Send to Crew QR\" below to load every Hip, Common & Jack rafter length straight onto your saw guy's phone and Stock Optimizer.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Building span (ft)", spanTxt, { spanTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Pitch (x/12)", pitchTxt, { pitchTxt = it }) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Overhang (in)", ohTxt, { ohTxt = it }) }
            Box(Modifier.weight(1f)) { SelectField("Rafter spacing", spOpts, spIdx, { spIdx = it }) }
        }
        BlueprintCanvasBox(760f / 320f) {
            if (spanFt > 0 && pitch > 0) {
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val boxW = 540f
                    val boxH = 220f
                    val x = (760f - boxW) / 2f
                    val y = 32f
                    drawRect(MastermindColors.Accent, Offset(x, y), Size(boxW, boxH), style = Stroke(3f))
                    val hipInset = min(boxW * 0.34f, boxH / 2f)
                    val ridgeX1 = x + hipInset
                    val ridgeX2 = x + boxW - hipInset
                    val midY = y + boxH / 2f
                    // Ridge
                    drawLine(MastermindColors.Ink, Offset(ridgeX1, midY), Offset(ridgeX2, midY), 3f)
                    // 4 Hip rafters
                    drawLine(MastermindColors.Accent2, Offset(x, y), Offset(ridgeX1, midY), 3f)
                    drawLine(MastermindColors.Accent2, Offset(x, y + boxH), Offset(ridgeX1, midY), 3f)
                    drawLine(MastermindColors.Accent2, Offset(x + boxW, y), Offset(ridgeX2, midY), 3f)
                    drawLine(MastermindColors.Accent2, Offset(x + boxW, y + boxH), Offset(ridgeX2, midY), 3f)
                    // Common & Jack lines
                    val lineClr = MastermindColors.Accent.copy(alpha = 0.55f)
                    val steps = max(2, min(8, jackCuts.size + 1))
                    for (i in 1..steps) {
                        val frac = i.toFloat() / (steps + 1)
                        val jxL = x + hipInset * frac
                        val jLen = (boxH / 2f) * frac
                        drawLine(lineClr, Offset(jxL, y), Offset(jxL, y + jLen), 2f)
                        drawLine(lineClr, Offset(jxL, y + boxH), Offset(jxL, y + boxH - jLen), 2f)
                        val jxR = x + boxW - hipInset * frac
                        drawLine(lineClr, Offset(jxR, y), Offset(jxR, y + jLen), 2f)
                        drawLine(lineClr, Offset(jxR, y + boxH), Offset(jxR, y + boxH - jLen), 2f)
                    }
                    // King & common rafters in center
                    var cx = ridgeX1
                    while (cx <= ridgeX2 + 1f) {
                        drawLine(lineClr, Offset(cx, y), Offset(cx, y + boxH), 1.5f)
                        cx += 28f
                    }
                    val pInk = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 16f, true)
                    drawContext.canvas.nativeCanvas.drawText(
                        "Plan View · Green = 45° Hip/Valley (${StockOptimizer.formatInchesReadable(hipIn)}) · Amber = Jacks",
                        380f, y + boxH + 34f, pInk
                    )
                }
            }
        }
        AnswerDisplay(ans)
    }
}

/* ==================== 2. SQUARE-UP 3-4-5 & GABLE RAKE WALL ==================== */

@Composable
fun SquareUpRakeTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var modeIdx by rememberSaveable { mutableIntStateOf(0) } // 0 = Square-Up Diag, 1 = Gable Rake Wall
    var lenTxt by rememberSaveable { mutableStateOf("20") }
    var widTxt by rememberSaveable { mutableStateOf("12") }
    var pitchTxt by rememberSaveable { mutableStateOf("6") }
    var baseTxt by rememberSaveable { mutableStateOf("0") }
    var spIdx by rememberSaveable { mutableIntStateOf(0) }

    val spOpts = listOf("16 in o.c.", "24 in o.c.", "12 in o.c.")
    val spVals = listOf(16.0, 24.0, 12.0)

    val lFt = TapeMeasureParser.parseOrZero(lenTxt, true)
    val wFt = TapeMeasureParser.parseOrZero(widTxt, true)
    val pitch = TapeMeasureParser.parseOrZero(pitchTxt, false)
    val baseIn = TapeMeasureParser.parseOrZero(baseTxt, false)
    val spIn = spVals[spIdx]

    val ans = if (modeIdx == 0) {
        if (lFt > 0 && wFt > 0) {
            val diagFt = sqrt(lFt * lFt + wFt * wFt)
            val mult = max(1, (min(lFt, wFt) / 3.0).toInt().coerceAtMost(5))
            val c3 = 3 * mult
            val c4 = 4 * mult
            val c5 = 5 * mult
            val cornerAngle = atan(wFt / lFt) * 180.0 / PI
            styledAnswer {
                text("Exact Diagonal: ").accent(StockOptimizer.formatInchesReadable(diagFt * 12.0))
                    .text(" (${formatNumber(diagFt, 3)} ft)")
                newline().text("3-4-5 Corner Check: ").alt("${c3}' × ${c4}' → ${c5}' diagonal")
                    .text(" · layout angle ${formatNumber(cornerAngle, 1)}°")
            }
        } else styledAnswer { text("Enter length and width to check diagonal.") }
    } else {
        if (lFt > 0 && pitch > 0) {
            val runIn = lFt * 12.0
            val count = max(1, floor(runIn / spIn).toInt())
            val rakeAngle = atan(pitch / 12.0) * 180.0 / PI
            val stepIn = spIn * (pitch / 12.0)
            val studs = (1..min(count, 20)).map { i -> baseIn + i * stepIn }
            val studsList = studs.joinToString(", ") { StockOptimizer.formatInchesReadable(it) }
            styledAnswer {
                text("Rake top-plate angle: ").accent("${formatNumber(rakeAngle, 1)}°")
                    .text(" · increment ").alt("+${StockOptimizer.formatInchesReadable(stepIn)}").text(" per ${spIn.toInt()}\"")
                newline().text("Rake stud cuts (low→ridge): ").bold(studsList)
            }
        } else styledAnswer { text("Enter gable half-span (run) and pitch.") }
    }

    ToolCard(
        tool = ToolId.SQUARE_UP_RAKE,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = if (modeIdx == 0) {
            "Pull corner-to-corner both ways. When both diagonals match to within 1/8\", your forms or walls are dead square."
        } else {
            "Lengths shown are long-point top to square bottom. Tap \"Send to Crew QR\" to put every stud length in your cut guy's hand."
        },
        onAddToBasket = onAddToBasket
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { modeIdx = 0 },
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, if (modeIdx == 0) MastermindColors.Accent else MastermindColors.Line),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (modeIdx == 0) MastermindColors.Accent.copy(alpha = 0.18f) else MastermindColors.InputBg,
                    contentColor = if (modeIdx == 0) MastermindColors.Accent else MastermindColors.Ink
                )
            ) {
                Text(tr("📐 Square-Up 3-4-5"), fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
            }
            OutlinedButton(
                onClick = { modeIdx = 1 },
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, if (modeIdx == 1) MastermindColors.Accent else MastermindColors.Line),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (modeIdx == 1) MastermindColors.Accent.copy(alpha = 0.18f) else MastermindColors.InputBg,
                    contentColor = if (modeIdx == 1) MastermindColors.Accent else MastermindColors.Ink
                )
            ) {
                Text(tr("🪚 Gable Rake Studs"), fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        if (modeIdx == 0) {
            InputRow {
                Box(Modifier.weight(1f)) { TapeMeasureField("Side A / Length (ft)", lenTxt, { lenTxt = it }, isFeetField = true) }
                Box(Modifier.weight(1f)) { TapeMeasureField("Side B / Width (ft)", widTxt, { widTxt = it }, isFeetField = true) }
            }
        } else {
            InputRow {
                Box(Modifier.weight(1f)) { TapeMeasureField("Half-span / Run (ft)", lenTxt, { lenTxt = it }, isFeetField = true) }
                Box(Modifier.weight(1f)) { TapeMeasureField("Roof pitch (x/12)", pitchTxt, { pitchTxt = it }) }
            }
            InputRow {
                Box(Modifier.weight(1f)) { TapeMeasureField("Low-end base height (in)", baseTxt, { baseTxt = it }) }
                Box(Modifier.weight(1f)) { SelectField("Stud spacing", spOpts, spIdx, { spIdx = it }) }
            }
        }

        BlueprintCanvasBox(760f / 290f) {
            val sc = size.width / 760f
            withTransform({ scale(sc, sc, Offset.Zero) }) {
                if (modeIdx == 0 && lFt > 0 && wFt > 0) {
                    val s = min(540f / lFt.toFloat(), 190f / wFt.toFloat())
                    val rw = lFt.toFloat() * s
                    val rh = wFt.toFloat() * s
                    val x = (760f - rw) / 2f
                    val y = 30f
                    drawRect(MastermindColors.Accent, Offset(x, y), Size(rw, rh), style = Stroke(3f))
                    val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    drawLine(MastermindColors.Accent2, Offset(x, y + rh), Offset(x + rw, y), 3f, pathEffect = dash)
                    val diagFt = sqrt(lFt * lFt + wFt * wFt)
                    val pGreen = makeTextPaint(android.graphics.Color.parseColor("#4CAF7D"), 17f, true)
                    drawContext.canvas.nativeCanvas.drawText(
                        "Diag = ${StockOptimizer.formatInchesReadable(diagFt * 12.0)}",
                        380f, y + rh / 2f - 8f, pGreen
                    )
                    val pInk = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 16f, true)
                    drawContext.canvas.nativeCanvas.drawText("$lenTxt ft × $widTxt ft", 380f, y + rh + 32f, pInk)
                } else if (modeIdx == 1 && lFt > 0 && pitch > 0) {
                    val runIn = lFt * 12.0
                    val peakIn = baseIn + runIn * (pitch / 12.0)
                    val s = min(560f / runIn.toFloat(), 190f / max(peakIn.toFloat(), 12f))
                    val rw = runIn.toFloat() * s
                    val x = (760f - rw) / 2f
                    val baseY = 236f
                    val peakY = baseY - peakIn.toFloat() * s
                    val lowY = baseY - baseIn.toFloat() * s
                    val pth = Path().apply {
                        moveTo(x, baseY)
                        lineTo(x + rw, baseY)
                        lineTo(x + rw, peakY)
                        lineTo(x, lowY)
                        close()
                    }
                    drawPath(pth, MastermindColors.Accent, style = Stroke(3f))
                    val count = max(1, floor(runIn / spIn).toInt())
                    for (i in 1..min(count, 24)) {
                        val sx = x + (i * spIn.toFloat()) * s
                        val topY = baseY - (baseIn + i * spIn * (pitch / 12.0)).toFloat() * s
                        if (sx <= x + rw) {
                            drawLine(MastermindColors.TimberBrown, Offset(sx, baseY), Offset(sx, topY), 5f)
                        }
                    }
                    val pInk = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 16f, true)
                    drawContext.canvas.nativeCanvas.drawText(
                        "Gable Rake · $count studs at ${spIn.toInt()}\" OC · ${formatNumber(atan(pitch / 12.0) * 180.0 / PI, 1)}° bevel",
                        380f, 268f, pInk
                    )
                }
            }
        }
        AnswerDisplay(ans)
    }
}

/* ==================== 3. SONOTUBES, ROUND SLABS & ARCHES ==================== */

@Composable
fun RoundConcreteArchTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var modeIdx by rememberSaveable { mutableIntStateOf(0) } // 0 = Sonotubes, 1 = Round Slab, 2 = Arch Radius
    var diamTxt by rememberSaveable { mutableStateOf("12") }
    var depthTxt by rememberSaveable { mutableStateOf("42") }
    var countTxt by rememberSaveable { mutableStateOf("6") }

    val m = TapeMeasureParser.parseOrZero(diamTxt, modeIdx == 1)
    val d = TapeMeasureParser.parseOrZero(depthTxt, false)
    val cnt = max(1, TapeMeasureParser.parseOrZero(countTxt, false).toInt())

    val ans = when (modeIdx) {
        0 -> {
            if (m > 0 && d > 0) {
                val rFt = (m / 12.0) / 2.0
                val volOneCuFt = PI * rFt * rFt * (d / 12.0)
                val yd = (volOneCuFt * cnt) / 27.0 * 1.10
                val bags80 = ceilDiv(yd, 0.60 / 27.0)
                val bags60 = ceilDiv(yd, 0.45 / 27.0)
                val bagsPerPier = formatNumber((volOneCuFt / 27.0 * 1.10) / (0.60 / 27.0), 1)
                styledAnswer {
                    accent("$bags80 bags (80-lb)").text(" or ").alt("$bags60 (60-lb)")
                        .text(" · ").alt("${formatNumber(yd, 2)} cu yd").text(" total for $cnt × ${diamTxt}\" tubes (${depthTxt}\" deep)")
                    newline().text("About ").bold("$bagsPerPier bags (80-lb) per pier").text(" (includes 10% waste).")
                }
            } else styledAnswer { text("Enter tube diameter, depth, and count.") }
        }
        1 -> {
            if (m > 0 && d > 0) {
                val area = PI * (m / 2.0) * (m / 2.0)
                val yd = (area * (d / 12.0)) / 27.0 * 1.10
                val bags80 = ceilDiv(yd, 0.60 / 27.0)
                val circum = PI * m
                styledAnswer {
                    accent("${formatNumber(yd, 2)} cu yd").text(" (or ").alt("$bags80").text(" 80-lb bags)")
                        .text(" · area ").bold("${formatNumber(area, 0)} sq ft")
                    newline().text("Bendable edge form needed: ").alt("${formatNumber(circum, 1)} lin ft")
                }
            } else styledAnswer { text("Enter slab diameter and thickness.") }
        }
        else -> {
            if (m > 0 && d > 0) {
                val wIn = m
                val hIn = d
                val rIn = (wIn * wIn) / (8.0 * hIn) + (hIn / 2.0)
                val halfRatio = min(1.0, wIn / (2.0 * rIn))
                val rawArcIn = 2.0 * rIn * asin(halfRatio)
                val arcLenIn = if (hIn > wIn / 2.0) 2.0 * PI * rIn - rawArcIn else rawArcIn
                val quarterH = sqrt(max(0.0, rIn * rIn - (wIn / 4.0) * (wIn / 4.0))) - (rIn - hIn)
                styledAnswer {
                    text("Swing Radius: ").accent(StockOptimizer.formatInchesReadable(rIn))
                        .text(" · Arc Length: ").alt(StockOptimizer.formatInchesReadable(arcLenIn))
                    newline().text("Height at 1/4 span: ").bold(StockOptimizer.formatInchesReadable(quarterH))
                        .text(" (mark center drop ${StockOptimizer.formatInchesReadable(rIn - hIn)} below springline to swing trammel).")
                }
            } else styledAnswer { text("Enter arch opening width and rise.") }
        }
    }

    ToolCard(
        tool = ToolId.ROUND_CONCRETE_ARCH,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Uses true π·r² geometry plus 10% concrete waste. Arch radius formula: R = W²/(8H) + H/2.",
        onAddToBasket = onAddToBasket
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Sonotubes", "Round Slab", "Arch Radius").forEachIndexed { idx, lbl ->
                val sel = modeIdx == idx
                OutlinedButton(
                    onClick = {
                        modeIdx = idx
                        when (idx) {
                            0 -> { diamTxt = "12"; depthTxt = "42"; countTxt = "6" }
                            1 -> { diamTxt = "14"; depthTxt = "4" }
                            2 -> { diamTxt = "36"; depthTxt = "10" }
                        }
                    },
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, if (sel) MastermindColors.Accent else MastermindColors.Line),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (sel) MastermindColors.Accent.copy(alpha = 0.18f) else MastermindColors.InputBg,
                        contentColor = if (sel) MastermindColors.Accent else MastermindColors.Ink
                    )
                ) {
                    Text(lbl, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        InputRow {
            Box(Modifier.weight(1f)) {
                TapeMeasureField(
                    label = when (modeIdx) {
                        0 -> "Tube diameter (in)"
                        1 -> "Slab diameter (ft)"
                        else -> "Opening width (in)"
                    },
                    value = diamTxt,
                    onValueChange = { diamTxt = it },
                    isFeetField = modeIdx == 1
                )
            }
            Box(Modifier.weight(1f)) {
                TapeMeasureField(
                    label = when (modeIdx) {
                        0 -> "Depth (in)"
                        1 -> "Thickness (in)"
                        else -> "Arch rise (in)"
                    },
                    value = depthTxt,
                    onValueChange = { depthTxt = it }
                )
            }
            if (modeIdx == 0) {
                Box(Modifier.weight(0.8f)) {
                    TapeMeasureField("Pier count", countTxt, { countTxt = it })
                }
            }
        }
        BlueprintCanvasBox(760f / 260f) {
            val sc = size.width / 760f
            withTransform({ scale(sc, sc, Offset.Zero) }) {
                when (modeIdx) {
                    0 -> {
                        val showCount = min(cnt, 8)
                        val r = 30f
                        val spacing = min(84f, 640f / max(showCount, 1))
                        val startX = 380f - ((showCount - 1) * spacing) / 2f
                        for (i in 0 until showCount) {
                            val cx = startX + i * spacing
                            drawCircle(MastermindColors.Accent.copy(alpha = 0.15f), r, Offset(cx, 115f))
                            drawCircle(MastermindColors.Accent, r, Offset(cx, 115f), style = Stroke(3f))
                        }
                        val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 16f, true)
                        drawContext.canvas.nativeCanvas.drawText("$cnt piers · ${diamTxt}\" dia × ${depthTxt}\" deep", 380f, 195f, p)
                    }
                    1 -> {
                        val r = 90f
                        drawCircle(MastermindColors.Accent.copy(alpha = 0.14f), r, Offset(380f, 120f))
                        drawCircle(MastermindColors.Accent, r, Offset(380f, 120f), style = Stroke(3f))
                        drawLine(MastermindColors.Accent2, Offset(380f - r, 120f), Offset(380f + r, 120f), 2f)
                        val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 16f, true)
                        drawContext.canvas.nativeCanvas.drawText("Ø ${diamTxt} ft · ${depthTxt}\" thick", 380f, 236f, p)
                    }
                    else -> {
                        if (m > 0 && d > 0) {
                            val chordPx = 420f
                            val risePx = min(130f, max(24f, (d / m).toFloat() * chordPx))
                            val x0 = 380f - chordPx / 2f
                            val x1 = 380f + chordPx / 2f
                            val yBase = 190f
                            val archPath = Path().apply {
                                moveTo(x0, yBase)
                                quadraticTo(380f, yBase - risePx * 2f, x1, yBase)
                            }
                            drawPath(archPath, MastermindColors.Accent, style = Stroke(3.5f))
                            drawLine(MastermindColors.Muted, Offset(x0, yBase), Offset(x1, yBase), 2f)
                            drawLine(MastermindColors.Accent2, Offset(380f, yBase), Offset(380f, yBase - risePx), 2.5f)
                            val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 16f, true)
                            drawContext.canvas.nativeCanvas.drawText("Chord ${diamTxt}\" · Rise ${depthTxt}\"", 380f, 224f, p)
                        }
                    }
                }
            }
        }
        AnswerDisplay(ans)
    }
}
