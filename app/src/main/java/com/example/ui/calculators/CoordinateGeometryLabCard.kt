package com.example.ui.calculators

import android.graphics.Color as AndroidColor
import android.graphics.Paint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.formatNumber
import com.example.ui.theme.MastermindColors
import com.example.util.PrintAndShare
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt
import com.example.ui.components.tr

private data class GridChallenge(
    val title: String,
    val prompt: String,
    val hint: String,
    val check: (x1: Double, y1: Double, x2: Double, y2: Double) -> Boolean
)

private val GRID_CHALLENGES = listOf(
    GridChallenge(
        title = "Slope y = mx + b (Roof Pitch)",
        prompt = "Plot a line passing through Point A (0, 2) with Slope m = 0.5 (a 6/12 roof pitch!).",
        hint = "Keep Point A at (0, 2), then move Point B 2 units right & 1 unit up (e.g., (4, 4) or (6, 5)).",
        check = { x1, y1, x2, y2 ->
            val dx = x2 - x1
            abs(dx) > 0.01 && abs(((y2 - y1) / dx) - 0.5) < 0.02 && abs((y1 - ((y2 - y1) / dx) * x1) - 2.0) < 0.05
        }
    ),
    GridChallenge(
        title = "Pythagorean 3-4-5 Square Corner",
        prompt = "Build a right triangle with horizontal Run a = 6 and vertical Rise b = 8 so Diagonal c = 10.",
        hint = "Place Point A at (0, 0) and Point B at (6, 8) — or any two points 6 apart horizontally and 8 apart vertically!",
        check = { x1, y1, x2, y2 ->
            abs(abs(x2 - x1) - 6.0) < 0.05 && abs(abs(y2 - y1) - 8.0) < 0.05
        }
    ),
    GridChallenge(
        title = "45° Diagonal Floor / Angle",
        prompt = "Plot a 45° diagonal line (Slope m = 1.0, 12/12 pitch) anywhere on the X-Y grid.",
        hint = "Make Rise Δy equal to Run Δx with the same sign (for example A(1, 1) and B(6, 6)).",
        check = { x1, y1, x2, y2 ->
            val dx = x2 - x1
            abs(dx) > 0.1 && abs(((y2 - y1) / dx) - 1.0) < 0.02
        }
    ),
    GridChallenge(
        title = "Floorplan Room Area = 48 sq ft",
        prompt = "Plot a rectangular room footprint whose Area (Δx × Δy) equals 48 sq ft (e.g., 6 × 8 or 4 × 12).",
        hint = "Switch to Area/Footprint mode or keep Width = 6 and Length = 8 (such as A(1, 1) and B(7, 9)).",
        check = { x1, y1, x2, y2 ->
            val area = abs(x2 - x1) * abs(y2 - y1)
            abs(area - 48.0) < 0.1
        }
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CoordinateGeometryLabCard(
    solvedChallenges: List<Int> = emptyList(),
    onChallengeSolved: (Int) -> Unit = {}
) {
    val context = LocalContext.current

    var lessonMode by rememberSaveable { mutableIntStateOf(0) } // 0 = Slope y=mx+b, 1 = Pythagorean, 2 = Room Area
    var quadMode by rememberSaveable { mutableIntStateOf(0) }   // 0 = 4-Quadrant (-8..8), 1 = Jobsite Q1 (0..16)
    var activePoint by rememberSaveable { mutableIntStateOf(1) } // 0 = Move A, 1 = Move B

    var x1 by rememberSaveable { mutableDoubleStateOf(0.0) }
    var y1 by rememberSaveable { mutableDoubleStateOf(1.0) }
    var x2 by rememberSaveable { mutableDoubleStateOf(6.0) }
    var y2 by rememberSaveable { mutableDoubleStateOf(4.0) }

    var challengeOpen by rememberSaveable { mutableStateOf(false) }
    var challengeIdx by rememberSaveable { mutableIntStateOf(0) }
    var challengeFeedback by rememberSaveable { mutableStateOf<String?>(null) }

    val minCoord = if (quadMode == 0) -8 else 0
    val maxCoord = if (quadMode == 0) 8 else 16
    val spanCoord = (maxCoord - minCoord).toFloat()

    val dx = x2 - x1
    val dy = y2 - y1
    val absDx = abs(dx)
    val absDy = abs(dy)
    val dist = hypot(dx, dy)
    val hasSlope = absDx > 1e-6
    val slope = if (hasSlope) dy / dx else Double.POSITIVE_INFINITY
    val bIntercept = if (hasSlope) y1 - slope * x1 else Double.NaN
    val pitchOver12 = if (hasSlope) abs(slope) * 12.0 else Double.POSITIVE_INFINITY
    val angleDeg = Math.toDegrees(atan2(absDy, absDx))
    val areaSqFt = absDx * absDy
    val perimeterFt = 2.0 * (absDx + absDy)

    Column(modifier = Modifier.fillMaxWidth()) {
        // Mode switcher
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            listOf(
                "📈 Slope y = mx + b",
                "📐 Pythagorean a²+b²=c²",
                "🏠 Room X-Y Footprint"
            ).forEachIndexed { idx, label ->
                val sel = lessonMode == idx
                OutlinedButton(
                    onClick = { lessonMode = idx },
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, if (sel) MastermindColors.Accent else MastermindColors.Line),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (sel) MastermindColors.Accent.copy(alpha = 0.18f) else MastermindColors.InputBg,
                        contentColor = if (sel) MastermindColors.Accent else MastermindColors.Ink
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("xy_mode_$idx")
                ) {
                    Text(label, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Quadrant & Tap Target Toggle
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = {
                    quadMode = if (quadMode == 0) 1 else 0
                    if (quadMode == 1) {
                        x1 = x1.coerceIn(0.0, 16.0)
                        y1 = y1.coerceIn(0.0, 16.0)
                        x2 = x2.coerceIn(0.0, 16.0)
                        y2 = y2.coerceIn(0.0, 16.0)
                    } else {
                        x1 = x1.coerceIn(-8.0, 8.0)
                        y1 = y1.coerceIn(-8.0, 8.0)
                        x2 = x2.coerceIn(-8.0, 8.0)
                        y2 = y2.coerceIn(-8.0, 8.0)
                    }
                },
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, MastermindColors.Line),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(
                    text = if (quadMode == 0) "⊞ 4-Quadrant (-8 to +8)" else "◰ Jobsite Q1 (0 to 16)",
                    color = MastermindColors.Ink,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp
                )
            }

            OutlinedButton(
                onClick = { activePoint = if (activePoint == 0) 1 else 0 },
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.2.dp, if (activePoint == 0) MastermindColors.BlueprintBlue else MastermindColors.Accent),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (activePoint == 0) MastermindColors.BlueprintBlue.copy(alpha = 0.16f) else MastermindColors.Accent.copy(alpha = 0.16f)
                ),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("xy_toggle_point_btn")
            ) {
                Text(
                    text = if (activePoint == 0) "👆 Tap Grid Moves: A (${x1.toInt()}, ${y1.toInt()})" else "👆 Tap Grid Moves: B (${x2.toInt()}, ${y2.toInt()})",
                    color = if (activePoint == 0) MastermindColors.BlueprintBlue else MastermindColors.Accent,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Interactive Touch Cartesian Coordinate Plane
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(MastermindColors.InputBg)
                .border(1.5.dp, MastermindColors.Line, RoundedCornerShape(12.dp))
                .pointerInput(quadMode, activePoint) {
                    detectTapGestures { offset ->
                        val pad = size.width * 0.08f
                        val usable = size.width - 2f * pad
                        if (usable > 0f) {
                            val rawGx = minCoord + ((offset.x - pad) / usable) * spanCoord
                            val rawGy = maxCoord - ((offset.y - pad) / usable) * spanCoord
                            val snappedX = rawGx.roundToInt().coerceIn(minCoord, maxCoord).toDouble()
                            val snappedY = rawGy.roundToInt().coerceIn(minCoord, maxCoord).toDouble()
                            if (activePoint == 0) {
                                x1 = snappedX
                                y1 = snappedY
                            } else {
                                x2 = snappedX
                                y2 = snappedY
                            }
                            challengeFeedback = null
                        }
                    }
                }
                .testTag("xy_coordinate_canvas")
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawIntoCanvas { dc ->
                    val c = dc.nativeCanvas
                    val w = size.width
                    val h = size.height
                    val pad = w * 0.08f
                    val usable = w - 2f * pad

                    fun toPxX(gx: Double): Float = pad + (((gx.toFloat() - minCoord) / spanCoord) * usable)
                    fun toPxY(gy: Double): Float = pad + (((maxCoord - gy.toFloat()) / spanCoord) * usable)

                    c.drawRect(0f, 0f, w, h, Paint().apply { color = AndroidColor.parseColor("#0F172A") })

                    val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = AndroidColor.parseColor("#1E293B")
                        strokeWidth = 2f
                    }
                    val axisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = AndroidColor.parseColor("#94A3B8")
                        strokeWidth = 4f
                    }
                    val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = AndroidColor.parseColor("#94A3B8")
                        textSize = (w * 0.028f).coerceAtLeast(18f)
                        textAlign = Paint.Align.CENTER
                    }

                    val step = if (quadMode == 0) 1 else 2
                    for (g in minCoord..maxCoord) {
                        val px = toPxX(g.toDouble())
                        val py = toPxY(g.toDouble())
                        c.drawLine(px, pad, px, h - pad, gridPaint)
                        c.drawLine(pad, py, w - pad, py, gridPaint)
                        if (g % step == 0 && (quadMode == 1 || g != 0)) {
                            val axY = toPxY(0.0).coerceIn(pad, h - pad)
                            val axX = toPxX(0.0).coerceIn(pad, w - pad)
                            c.drawText(g.toString(), px, axY + numPaint.textSize + 4f, numPaint)
                            c.drawText(g.toString(), axX - numPaint.textSize * 0.9f, py + numPaint.textSize * 0.35f, numPaint)
                        }
                    }

                    // Axes X and Y
                    val zeroX = toPxX(0.0).coerceIn(pad, w - pad)
                    val zeroY = toPxY(0.0).coerceIn(pad, h - pad)
                    c.drawLine(pad, zeroY, w - pad, zeroY, axisPaint)
                    c.drawLine(zeroX, pad, zeroX, h - pad, axisPaint)

                    val axisTagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = AndroidColor.parseColor("#F59E0B")
                        textSize = (w * 0.034f).coerceAtLeast(22f)
                        isFakeBoldText = true
                    }
                    c.drawText(tr("X"), w - pad + 10f, zeroY + 6f, axisTagPaint)
                    c.drawText(tr("Y"), zeroX + 10f, pad - 6f, axisTagPaint)

                    val px1 = toPxX(x1)
                    val py1 = toPxY(y1)
                    val px2 = toPxX(x2)
                    val py2 = toPxY(y2)

                    if (lessonMode == 2) {
                        // Room / Footprint Rectangle
                        val left = minOf(px1, px2)
                        val right = maxOf(px1, px2)
                        val top = minOf(py1, py2)
                        val bottom = maxOf(py1, py2)
                        c.drawRect(left, top, right, bottom, Paint().apply { color = AndroidColor.parseColor("#33F59E0B") })
                        c.drawRect(left, top, right, bottom, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = AndroidColor.parseColor("#F59E0B")
                            style = Paint.Style.STROKE
                            strokeWidth = 5f
                        })
                        // Diagonal inside rectangle
                        c.drawLine(px1, py1, px2, py2, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = AndroidColor.parseColor("#34D399")
                            strokeWidth = 4f
                            pathEffect = android.graphics.DashPathEffect(floatArrayOf(12f, 8f), 0f)
                        })
                    } else {
                        // Rise & Run right triangle
                        val cornerX = px2
                        val cornerY = py1
                        val runPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = AndroidColor.parseColor("#F59E0B")
                            strokeWidth = 5f
                            pathEffect = android.graphics.DashPathEffect(floatArrayOf(10f, 6f), 0f)
                        }
                        val risePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = AndroidColor.parseColor("#34D399")
                            strokeWidth = 5f
                            pathEffect = android.graphics.DashPathEffect(floatArrayOf(10f, 6f), 0f)
                        }
                        c.drawLine(px1, py1, cornerX, cornerY, runPaint)
                        c.drawLine(cornerX, cornerY, px2, py2, risePaint)

                        // Extended line for slope mode, or crisp hypotenuse for Pythagorean
                        val hypPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = AndroidColor.parseColor("#38BDF8")
                            strokeWidth = 6f
                            strokeCap = Paint.Cap.ROUND
                        }
                        if (lessonMode == 0 && hasSlope) {
                            val extLeftY = slope * minCoord + bIntercept
                            val extRightY = slope * maxCoord + bIntercept
                            c.save()
                            c.clipRect(pad, pad, w - pad, h - pad)
                            c.drawLine(toPxX(minCoord.toDouble()), toPxY(extLeftY), toPxX(maxCoord.toDouble()), toPxY(extRightY), hypPaint.apply { alpha = 150 })
                            c.restore()
                        }
                        c.drawLine(px1, py1, px2, py2, hypPaint.apply { alpha = 255 })
                    }

                    // Plot Points A & B
                    val pAPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.parseColor("#38BDF8") }
                    val pBPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.parseColor("#F59E0B") }
                    val dotR = (w * 0.02f).coerceAtLeast(10f)
                    c.drawCircle(px1, py1, dotR, pAPaint)
                    c.drawCircle(px2, py2, dotR, pBPaint)

                    val ptLbl = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = AndroidColor.WHITE
                        textSize = (w * 0.032f).coerceAtLeast(20f)
                        isFakeBoldText = true
                    }
                    c.drawText("A(${x1.toInt()},${y1.toInt()})", (px1 + 12f).coerceAtMost(w - 110f), (py1 - 12f).coerceAtLeast(36f), ptLbl)
                    c.drawText("B(${x2.toInt()},${y2.toInt()})", (px2 + 12f).coerceAtMost(w - 110f), (py2 - 12f).coerceAtLeast(36f), ptLbl)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick 1-unit Stepper Controls for Precision with Gloves or Classrooms
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PointStepperBox(
                title = "Point A (${x1.toInt()}, ${y1.toInt()})",
                accent = MastermindColors.BlueprintBlue,
                onDecX = { if (x1 > minCoord) x1 -= 1.0; challengeFeedback = null },
                onIncX = { if (x1 < maxCoord) x1 += 1.0; challengeFeedback = null },
                onDecY = { if (y1 > minCoord) y1 -= 1.0; challengeFeedback = null },
                onIncY = { if (y1 < maxCoord) y1 += 1.0; challengeFeedback = null },
                modifier = Modifier.weight(1f)
            )
            PointStepperBox(
                title = "Point B (${x2.toInt()}, ${y2.toInt()})",
                accent = MastermindColors.Accent,
                onDecX = { if (x2 > minCoord) x2 -= 1.0; challengeFeedback = null },
                onIncX = { if (x2 < maxCoord) x2 += 1.0; challengeFeedback = null },
                onDecY = { if (y2 > minCoord) y2 -= 1.0; challengeFeedback = null },
                onIncY = { if (y2 < maxCoord) y2 += 1.0; challengeFeedback = null },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Real-Time Algebra & Geometry + Construction Readout Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(11.dp),
            color = MastermindColors.InputBg,
            border = BorderStroke(1.dp, MastermindColors.Accent2)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = tr("LIVE MATH ↔ CONSTRUCTION READOUT"),
                    color = MastermindColors.Accent2,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Δx (Run / Base) = ${formatNumber(absDx, 1)}   ·   Δy (Rise / Height) = ${formatNumber(absDy, 1)}",
                    color = MastermindColors.Ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                if (lessonMode == 0) {
                    val mTxt = if (hasSlope) formatNumber(slope, 3) else "Undefined (Vertical 90°)"
                    val eqTxt = if (hasSlope) {
                        val bSign = if (bIntercept >= 0) "+ ${formatNumber(bIntercept, 2)}" else "− ${formatNumber(abs(bIntercept), 2)}"
                        "y = ${formatNumber(slope, 2)}x $bSign"
                    } else "x = ${x1.toInt()}"
                    val pitchTxt = if (hasSlope) "${formatNumber(pitchOver12, 2)} / 12" else "Vertical Wall"
                    Text("Algebra Slope & Equation:  m = $mTxt   |   $eqTxt", color = MastermindColors.Accent, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                    Text("Jobsite Roof Pitch & Angle:  $pitchTxt pitch  ·  ${formatNumber(angleDeg, 1)}°  ·  Slope Length c = ${formatNumber(dist, 2)}", color = MastermindColors.Ink, fontSize = 13.sp)
                } else if (lessonMode == 1) {
                    val a2 = absDx * absDx
                    val b2 = absDy * absDy
                    val c2 = a2 + b2
                    Text("Pythagorean Theorem:  ${formatNumber(absDx, 1)}² + ${formatNumber(absDy, 1)}² = ${formatNumber(a2, 1)} + ${formatNumber(b2, 1)} = ${formatNumber(c2, 1)} → c = √${formatNumber(c2, 1)} = ${formatNumber(dist, 3)}", color = MastermindColors.Accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    val isTriple = absDx > 0 && absDy > 0 && abs(dist - dist.roundToInt()) < 0.001
                    val trigTxt = if (dist > 0) "sin θ=${formatNumber(absDy / dist, 3)} · cos θ=${formatNumber(absDx / dist, 3)}" else ""
                    Text("3-4-5 Corner Diagonal:  ${formatNumber(dist, 2)} (∠ = ${formatNumber(angleDeg, 1)}°)${if (isTriple) "  ★ Exact Integer Triple!" else ""}  $trigTxt", color = MastermindColors.Ink, fontSize = 12.5.sp)
                } else {
                    Text("Room Area = ${formatNumber(absDx, 1)} × ${formatNumber(absDy, 1)} = ${formatNumber(areaSqFt, 1)} sq ft", color = MastermindColors.Accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Perimeter = ${formatNumber(perimeterFt, 1)} lin ft  ·  Corner-to-Corner Diagonal = ${formatNumber(dist, 2)} ft", color = MastermindColors.Ink, fontSize = 13.sp)
                    Text("Corners: (${x1.toInt()},${y1.toInt()}) · (${x2.toInt()},${y1.toInt()}) · (${x2.toInt()},${y2.toInt()}) · (${x1.toInt()},${y2.toInt()})", color = MastermindColors.Muted, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Interactive Classroom Challenge Toggle + Print Graph Worksheet
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = { challengeOpen = !challengeOpen; challengeFeedback = null },
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, MastermindColors.Accent),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("xy_challenge_toggle_btn")
            ) {
                Text(if (challengeOpen) "▾ Hide Class Challenge" else "🎯 Try Class X-Y Challenge", color = MastermindColors.Accent, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = {
                    val bSignHtml = if (bIntercept >= 0) "+ ${formatNumber(bIntercept, 2)}" else "− ${formatNumber(abs(bIntercept), 2)}"
                    val eqLine = if (hasSlope) "y = ${formatNumber(slope, 2)}x $bSignHtml (Pitch ${formatNumber(pitchOver12, 1)}/12)" else "x = ${x1.toInt()} (Vertical Line)"
                    val html = """
                        <h2>My Mastermind — X-Y Coordinate &amp; Construction Math Worksheet</h2>
                        <div class="meta">Student: ________________________ · Class / Trade: ________________________ · Date: ____________</div>
                        <table>
                          <tr><td><strong>Plotted Points</strong></td><td class="val">A(${x1.toInt()}, ${y1.toInt()})  to  B(${x2.toInt()}, ${y2.toInt()})</td></tr>
                          <tr><td><strong>Run (Δx) &amp; Rise (Δy)</strong></td><td class="val">Δx = ${formatNumber(absDx, 1)}  |  Δy = ${formatNumber(absDy, 1)}</td></tr>
                          <tr><td><strong>Slope Formula m = Δy / Δx</strong></td><td class="val">${PrintAndShare.escapeHtml(eqLine)}</td></tr>
                          <tr><td><strong>Pythagorean c = √(Δx² + Δy²)</strong></td><td class="val">${formatNumber(dist, 2)} units (Angle ${formatNumber(angleDeg, 1)}°)</td></tr>
                          <tr><td><strong>Footprint Area &amp; Perimeter</strong></td><td class="val">${formatNumber(areaSqFt, 1)} sq units · ${formatNumber(perimeterFt, 1)} perimeter</td></tr>
                        </table>
                        <p><strong>Classroom Task:</strong> Show your algebraic steps below for slope, equation <em>y = mx + b</em>, and diagonal check:</p>
                        <div style="height:120px;border:1px solid #999;border-radius:6px;"></div>
                        <div class="foot">My Mastermind · Trade School, Algebra &amp; Geometry Lab</div>
                    """.trimIndent()
                    PrintAndShare.printHtml(context, "XY_Coordinate_Lab_Worksheet", html)
                },
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, MastermindColors.Accent2),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(tr("🖨️ Print X-Y Worksheet"), color = MastermindColors.Accent2, fontWeight = FontWeight.Bold)
            }
        }

        if (challengeOpen) {
            Spacer(modifier = Modifier.height(8.dp))
            val normIdx = challengeIdx % GRID_CHALLENGES.size
            val ch = GRID_CHALLENGES[normIdx]
            val alreadySolved = normIdx in solvedChallenges
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(11.dp),
                color = MastermindColors.Card,
                border = BorderStroke(1.dp, if (alreadySolved) MastermindColors.Accent2 else MastermindColors.Accent)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "CHALLENGE #${challengeIdx + 1}: ${ch.title}",
                            color = MastermindColors.Accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = if (alreadySolved) "★ SOLVED (${solvedChallenges.size}/${GRID_CHALLENGES.size})" else "${solvedChallenges.size}/${GRID_CHALLENGES.size} Solved",
                            color = if (alreadySolved) MastermindColors.Accent2 else MastermindColors.Muted,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text(ch.prompt, color = MastermindColors.Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Hint: ${ch.hint}", color = MastermindColors.Muted, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val ok = ch.check(x1, y1, x2, y2)
                                if (ok) {
                                    onChallengeSolved(normIdx)
                                }
                                challengeFeedback = if (ok) "✅ NAILED IT! Your coordinates A(${x1.toInt()},${y1.toInt()}) & B(${x2.toInt()},${y2.toInt()}) match perfectly!" else "❌ Not quite yet — adjust A or B on the X-Y grid using the hint above."
                            },
                            shape = RoundedCornerShape(9.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MastermindColors.Accent2,
                                contentColor = MastermindColors.Accent2DarkInk
                            ),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(tr("Check My Graph"), fontWeight = FontWeight.ExtraBold)
                        }
                        OutlinedButton(
                            onClick = {
                                challengeIdx = (challengeIdx + 1) % GRID_CHALLENGES.size
                                challengeFeedback = null
                            },
                            shape = RoundedCornerShape(9.dp),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(tr("Next Challenge →"), color = MastermindColors.Ink, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (challengeFeedback != null) {
                        Text(
                            text = challengeFeedback!!,
                            color = if (challengeFeedback!!.startsWith("✅")) MastermindColors.Accent2 else MastermindColors.CoralError,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PointStepperBox(
    title: String,
    accent: androidx.compose.ui.graphics.Color,
    onDecX: () -> Unit,
    onIncX: () -> Unit,
    onDecY: () -> Unit,
    onIncY: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MastermindColors.InputBg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(tr("X:"), color = MastermindColors.Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = onDecX, shape = RoundedCornerShape(7.dp), modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) { Text("−", fontWeight = FontWeight.Bold) }
                OutlinedButton(onClick = onIncX, shape = RoundedCornerShape(7.dp), modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) { Text("+", fontWeight = FontWeight.Bold) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Y:"), color = MastermindColors.Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = onDecY, shape = RoundedCornerShape(7.dp), modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) { Text("−", fontWeight = FontWeight.Bold) }
                OutlinedButton(onClick = onIncY, shape = RoundedCornerShape(7.dp), modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) { Text("+", fontWeight = FontWeight.Bold) }
            }
        }
    }
}
