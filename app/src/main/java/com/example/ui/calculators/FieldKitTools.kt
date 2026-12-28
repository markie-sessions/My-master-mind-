package com.example.ui.calculators

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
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
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan
import com.example.ui.components.tr

/* ==================== 1. DIGITAL LEVEL, PLUMB & ROOF PITCH FINDER ==================== */

@Composable
fun DigitalLevelPitchTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var sensorAvailable by remember { mutableStateOf(true) }
    var rawAngleDeg by remember { mutableFloatStateOf(0f) }
    var tareOffsetDeg by rememberSaveable { mutableFloatStateOf(0f) }
    var isHeld by rememberSaveable { mutableStateOf(false) }
    var heldAngleDeg by rememberSaveable { mutableFloatStateOf(0f) }
    var wasLevelBuzz by remember { mutableStateOf(false) }

    DisposableEffect(expanded) {
        if (!expanded) {
            onDispose { }
        } else {
            val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            val sensor = sm?.getDefaultSensor(Sensor.TYPE_GRAVITY)
                ?: sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            if (sm == null || sensor == null) {
                sensorAvailable = false
                onDispose { }
            } else {
                sensorAvailable = true
                var smoothAngle = 0f
                var first = true
                val listener = object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent?) {
                        val vals = event?.values ?: return
                        if (vals.size < 3) return
                        val ax = vals[0]
                        val ay = vals[1]
                        val az = vals[2]
                        // Tilt relative to screen short edge / edge resting on beam or rafter
                        val deg = (atan2(ax.toDouble(), max(0.001, hypotxy(ay.toDouble(), az.toDouble()))) * 180.0 / PI).toFloat()
                        // If held upright portrait edge against a post/rafter, atan2(ax, ay) gives tilt vs vertical/horizontal smoothly
                        val edgeDeg = (atan2(ax.toDouble(), ay.toDouble()) * 180.0 / PI).toFloat()
                        val chosen = if (abs(az) > max(abs(ax), abs(ay)) * 1.4f) deg else edgeDeg
                        val alpha = 0.22f
                        smoothAngle = if (first) {
                            first = false
                            chosen
                        } else {
                            smoothAngle + alpha * (chosen - smoothAngle)
                        }
                        if (!isHeld) {
                            rawAngleDeg = smoothAngle
                        }
                    }

                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
                }
                sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
                onDispose {
                    sm.unregisterListener(listener)
                }
            }
        }
    }

    val liveAngle = (if (isHeld) heldAngleDeg else rawAngleDeg) - tareOffsetDeg
    // Normalize into [-90, 90] and compute acute tilt from level (0) or plumb (90)
    val clampedDeg = liveAngle.coerceIn(-90f, 90f)
    val absDeg = abs(clampedDeg.toDouble())
    val distFromLevel = absDeg
    val distFromPlumb = abs(90.0 - absDeg)
    val isPlumbMode = distFromPlumb < distFromLevel
    val isDeadOn = (isPlumbMode && distFromPlumb <= 0.35) || (!isPlumbMode && distFromLevel <= 0.35)

    LaunchedEffect(isDeadOn, expanded) {
        if (expanded && isDeadOn && !wasLevelBuzz) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasLevelBuzz = isDeadOn
    }

    val tanVal = if (absDeg < 85.0) tan(absDeg * PI / 180.0) else Double.POSITIVE_INFINITY
    val pitchRise = if (absDeg < 85.0) min(24.0, tanVal * 12.0) else 0.0
    val gradePct = if (absDeg < 85.0) tanVal * 100.0 else 0.0
    val inPerFt = if (absDeg < 85.0) tanVal * 12.0 else 0.0

    val statusText = when {
        !sensorAvailable -> "No tilt sensor detected on this device/emulator"
        isDeadOn && isPlumbMode -> "DEAD PLUMB (90.0°)"
        isDeadOn -> "DEAD LEVEL (0.0°)"
        isPlumbMode -> "Near Plumb (${formatNumber(distFromPlumb, 1)}° off vertical)"
        else -> "${formatNumber(pitchRise, 1)} / 12 pitch (${formatNumber(gradePct, 1)}% grade)"
    }

    val ans = styledAnswer {
        text("Reading: ").accent("${formatNumber(absDeg, 1)}°")
        if (absDeg < 85.0) {
            text(" · Pitch: ").alt("${formatNumber(pitchRise, 1)} / 12")
                .text(" · Slope: ").bold("${formatNumber(inPerFt, 2)} in/ft (${formatNumber(gradePct, 1)}%)")
        } else {
            text(" · Orientation: ").alt("Vertical Plumb Check")
        }
        newline().bold(statusText)
    }

    ToolCard(
        tool = ToolId.DIGITAL_LEVEL_PITCH,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Set the bottom or side edge of your phone flat on a rafter, fascia, beam, or drain pipe. Tap Zero to match any existing slope.",
        onAddToBasket = null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    if (!isHeld) {
                        heldAngleDeg = rawAngleDeg
                        isHeld = true
                    } else {
                        isHeld = false
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("level_hold_btn"),
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, if (isHeld) MastermindColors.Accent else MastermindColors.Line),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isHeld) MastermindColors.Accent.copy(alpha = 0.2f) else MastermindColors.InputBg,
                    contentColor = if (isHeld) MastermindColors.Accent else MastermindColors.Ink
                )
            ) {
                Text(if (isHeld) "❄️ HELD (Tap Release)" else "⏸ Hold Reading", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
            }

            OutlinedButton(
                onClick = {
                    tareOffsetDeg = if (tareOffsetDeg != 0f) 0f else (if (isHeld) heldAngleDeg else rawAngleDeg)
                },
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("level_zero_btn"),
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, if (tareOffsetDeg != 0f) MastermindColors.Accent2 else MastermindColors.Line),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (tareOffsetDeg != 0f) MastermindColors.Accent2.copy(alpha = 0.18f) else MastermindColors.InputBg,
                    contentColor = if (tareOffsetDeg != 0f) MastermindColors.Accent2 else MastermindColors.Ink
                )
            ) {
                Text(if (tareOffsetDeg != 0f) "↺ Reset Zero" else "🎯 Zero / Match", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        BlueprintCanvasBox(760f / 260f) {
            val sc = size.width / 760f
            withTransform({ scale(sc, sc, Offset.Zero) }) {
                // Bubble vial tube
                val tubeX = 110f
                val tubeY = 58f
                val tubeW = 540f
                val tubeH = 68f
                drawRoundRect(
                    color = if (isDeadOn) MastermindColors.Accent2.copy(alpha = 0.18f) else MastermindColors.Card,
                    topLeft = Offset(tubeX, tubeY),
                    size = Size(tubeW, tubeH),
                    cornerRadius = CornerRadius(34f, 34f)
                )
                drawRoundRect(
                    color = if (isDeadOn) MastermindColors.Accent2 else MastermindColors.Accent,
                    topLeft = Offset(tubeX, tubeY),
                    size = Size(tubeW, tubeH),
                    cornerRadius = CornerRadius(34f, 34f),
                    style = Stroke(3f)
                )
                // Center tolerance hairlines
                val midX = 380f
                drawLine(MastermindColors.Muted, Offset(midX - 28f, tubeY + 4f), Offset(midX - 28f, tubeY + tubeH - 4f), 2.5f)
                drawLine(MastermindColors.Muted, Offset(midX + 28f, tubeY + 4f), Offset(midX + 28f, tubeY + tubeH - 4f), 2.5f)

                // Bubble position
                val bubbleNorm = (clampedDeg / 45f).coerceIn(-1f, 1f)
                val bubbleX = midX + bubbleNorm * (tubeW / 2f - 36f)
                drawCircle(
                    color = if (isDeadOn) MastermindColors.Accent2 else MastermindColors.Accent,
                    radius = 24f,
                    center = Offset(bubbleX, tubeY + tubeH / 2f)
                )

                // Visual slope beam below tube
                val cx = 380f
                val cy = 198f
                val halfLen = 120f
                val rad = (clampedDeg * PI / 180.0).toFloat()
                val dx = cos(rad) * halfLen
                val dy = sin(rad) * halfLen
                drawLine(MastermindColors.Muted, Offset(cx - halfLen, cy), Offset(cx + halfLen, cy), 2f)
                drawLine(
                    if (isDeadOn) MastermindColors.Accent2 else MastermindColors.Accent,
                    Offset(cx - dx, cy - dy),
                    Offset(cx + dx, cy + dy),
                    6f
                )

                val pBig = makeTextPaint(
                    if (isDeadOn) android.graphics.Color.parseColor("#4CAF7D")
                    else android.graphics.Color.parseColor("#E8A33D"),
                    22f,
                    true
                )
                val headerReadout = if (absDeg < 85.0) {
                    "${formatNumber(absDeg, 1)}°   |   ${formatNumber(pitchRise, 1)}/12 pitch"
                } else {
                    "${formatNumber(absDeg, 1)}°   |   Plumb Check"
                }
                drawContext.canvas.nativeCanvas.drawText(
                    headerReadout,
                    380f, 38f, pBig
                )
                val pSub = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 15f, true)
                drawContext.canvas.nativeCanvas.drawText(statusText, 380f, 245f, pSub)
            }
        }
        AnswerDisplay(ans)
    }
}

private fun hypotxy(a: Double, b: Double): Double = sqrt(a * a + b * b)

/* ==================== 2. TAPE-MEASURE MATH & EQUAL-SPACE DIVIDER ==================== */

@Composable
fun TapeMathSpacerTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean
) {
    var modeIdx by rememberSaveable { mutableIntStateOf(0) } // 0 = Arithmetic, 1 = Equal Spacer
    var valATxt by rememberSaveable { mutableStateOf("14' 7 5/8\"") }
    var valBTxt by rememberSaveable { mutableStateOf("3' 11 3/4\"") }
    var opIdx by rememberSaveable { mutableIntStateOf(1) } // 0=+, 1=-, 2=×, 3=÷
    var runTxt by rememberSaveable { mutableStateOf("120") }
    var pieceWTxt by rememberSaveable { mutableStateOf("1 1/2") }
    var targetMaxGapTxt by rememberSaveable { mutableStateOf("4") }
    var spaceCountTxt by rememberSaveable { mutableStateOf("") }

    val ops = listOf("+ Add", "− Subtract", "× Multiply", "÷ Divide")

    fun parseInchesSmart(raw: String): Double {
        val s = raw.trim()
        if (s.isEmpty()) return 0.0
        return if ("'" in s || "ft" in s.lowercase()) {
            TapeMeasureParser.parseOrZero(s.replace("ft", "'", ignoreCase = true), isFeetField = true) * 12.0
        } else {
            TapeMeasureParser.parseOrZero(s, isFeetField = false)
        }
    }

    val ans = if (modeIdx == 0) {
        val aIn = parseInchesSmart(valATxt)
        val bRaw = if (opIdx >= 2) TapeMeasureParser.parseOrZero(valBTxt, false) else parseInchesSmart(valBTxt)
        val resIn = when (opIdx) {
            0 -> aIn + bRaw
            1 -> aIn - bRaw
            2 -> aIn * bRaw
            else -> if (bRaw > 0.0) aIn / bRaw else 0.0
        }
        val sign = if (resIn < 0) "-" else ""
        val absIn = abs(resIn)
        styledAnswer {
            text("Result: ").accent("$sign${formatSixteenth(absIn)}")
                .text(" · ").alt("${formatNumber(resIn, 3)} in")
                .text(" (${formatNumber(resIn / 12.0, 3)} ft)")
            newline().text("Inputs parsed: ${formatSixteenth(aIn)} ${listOf("+", "−", "×", "÷")[opIdx]} ${if (opIdx >= 2) formatNumber(bRaw, 3) else formatSixteenth(bRaw)}")
        }
    } else {
        val runIn = parseInchesSmart(runTxt)
        val pieceW = TapeMeasureParser.parseOrZero(pieceWTxt, false)
        val maxGap = max(0.25, TapeMeasureParser.parseOrZero(targetMaxGapTxt, false))
        val explicitSpaces = spaceCountTxt.trim().toIntOrNull()?.coerceIn(1, 40)
        val spaces = explicitSpaces ?: max(1, ceilDiv(runIn + pieceW, maxGap + pieceW))
        val pieceCount = max(0, spaces - 1)
        val clearGap = if (spaces > 0) max(0.0, (runIn - pieceCount * pieceW) / spaces) else 0.0
        val ocStep = clearGap + pieceW
        val marks = (1..min(pieceCount, 18)).map { idx ->
            val leftEdge = clearGap * idx + pieceW * (idx - 1)
            formatSixteenth(leftEdge)
        }
        if (runIn > 0) {
            val marksText = if (marks.isNotEmpty()) marks.joinToString(", ") else "Single open bay (${formatSixteenth(clearGap)})"
            styledAnswer {
                text("$spaces equal bays · ").accent("Clear gap = ${formatSixteenth(clearGap)}")
                    .text(" · ").alt("$pieceCount pieces @ ${formatSixteenth(ocStep)} o.c.")
                newline().text("Layout marks (left edge from start): ").bold(marksText)
            }
        } else styledAnswer { text("Enter total run in inches or feet (e.g. 120 or 10').") }
    }

    ToolCard(
        tool = ToolId.TAPE_MATH_SPACER,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = if (modeIdx == 0) {
            "Enter feet-inches like 14' 7 5/8\" or plain inches like 43 3/16\". Rounds readout cleanly to the nearest 1/16\" mark on your tape."
        } else {
            "IRC railing code requires balusters under 4\" clear gap. Leave \"Exact spaces\" blank to auto-calculate code-compliant uniform spacing."
        },
        onAddToBasket = null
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
                Text(tr("📏 Tape Math"), fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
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
                Text(tr("📐 Equal Spacer"), fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        if (modeIdx == 0) {
            InputRow {
                Box(Modifier.weight(1.1f)) {
                    TapeMeasureField("Measure A (e.g. 14' 7 5/8\")", valATxt, { valATxt = it }, isFeetField = true)
                }
                Box(Modifier.weight(0.9f)) {
                    SelectField("Operation", ops, opIdx, { opIdx = it })
                }
                Box(Modifier.weight(1.1f)) {
                    TapeMeasureField(
                        label = if (opIdx >= 2) "Number (e.g. 3)" else "Measure B (e.g. 3' 11 3/4\")",
                        value = valBTxt,
                        onValueChange = { valBTxt = it },
                        isFeetField = opIdx < 2
                    )
                }
            }
        } else {
            InputRow {
                Box(Modifier.weight(1f)) {
                    TapeMeasureField("Total span / opening (in or ft')", runTxt, { runTxt = it }, isFeetField = true)
                }
                Box(Modifier.weight(1f)) {
                    TapeMeasureField("Piece thickness (in, 0 for centerlines)", pieceWTxt, { pieceWTxt = it })
                }
            }
            InputRow {
                Box(Modifier.weight(1f)) {
                    TapeMeasureField("Max clear gap (in, e.g. 4)", targetMaxGapTxt, { targetMaxGapTxt = it })
                }
                Box(Modifier.weight(1f)) {
                    TapeMeasureField("Exact spaces (optional override)", spaceCountTxt, { spaceCountTxt = it }, placeholder = "auto")
                }
            }

            // Scaled ruler visual for Equal Spacer
            val runIn = parseInchesSmart(runTxt)
            val pieceW = TapeMeasureParser.parseOrZero(pieceWTxt, false)
            val maxGap = max(0.25, TapeMeasureParser.parseOrZero(targetMaxGapTxt, false))
            val explicitSpaces = spaceCountTxt.trim().toIntOrNull()?.coerceIn(1, 40)
            val spaces = explicitSpaces ?: max(1, ceilDiv(runIn + pieceW, maxGap + pieceW))
            val pieceCount = max(0, spaces - 1)
            val clearGap = if (spaces > 0) max(0.0, (runIn - pieceCount * pieceW) / spaces) else 0.0

            if (runIn > 0) {
                BlueprintCanvasBox(760f / 220f) {
                    val sc = size.width / 760f
                    withTransform({ scale(sc, sc, Offset.Zero) }) {
                        val x0 = 60f
                        val rw = 640f
                        val pxPerIn = rw / runIn.toFloat()
                        val yTop = 58f
                        val yBot = 148f
                        drawRect(MastermindColors.Muted, Offset(x0, yTop), Size(rw, yBot - yTop), style = Stroke(2.5f))
                        for (i in 1..min(pieceCount, 28)) {
                            val leftIn = clearGap * i + pieceW * (i - 1)
                            val px = x0 + leftIn.toFloat() * pxPerIn
                            val pw = max(4f, pieceW.toFloat() * pxPerIn)
                            if (pieceW > 0.05) {
                                drawRect(MastermindColors.Accent, Offset(px, yTop + 2f), Size(pw, yBot - yTop - 4f))
                            } else {
                                drawLine(MastermindColors.Accent2, Offset(px, yTop - 10f), Offset(px, yBot + 10f), 3f)
                            }
                        }
                        val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 16f, true)
                        drawContext.canvas.nativeCanvas.drawText(
                            "$spaces bays × ${formatSixteenth(clearGap)} clear gap ($pieceCount pieces)",
                            380f, 188f, p
                        )
                    }
                }
            }
        }
        AnswerDisplay(ans)
    }
}

fun formatSixteenth(inches: Double): String {
    val sixteenths = (inches * 16.0).roundToInt()
    val whole = sixteenths / 16
    var num = sixteenths % 16
    var den = 16
    if (num > 0) {
        while (num % 2 == 0) {
            num /= 2
            den /= 2
        }
    }
    val frac = if (num > 0) " $num/$den" else ""
    return if (whole >= 12) {
        val ft = whole / 12
        val inRem = whole % 12
        if (inRem == 0 && frac.isEmpty()) "$ft'" else "$ft' $inRem$frac\""
    } else {
        "$whole$frac\""
    }
}
