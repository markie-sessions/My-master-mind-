package com.example.ui.calculators

import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import com.example.model.TapeMeasureParser
import com.example.model.ToolId
import com.example.model.ceilDiv
import com.example.model.formatInt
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
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import com.example.ui.components.tr

@Composable
fun StudWallTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("16") }
    var hTxt by rememberSaveable { mutableStateOf("8") }
    var spIdx by rememberSaveable { mutableIntStateOf(0) }
    var tpIdx by rememberSaveable { mutableIntStateOf(0) }

    val spOpts = listOf("16 in on center", "24 in on center", "12 in on center")
    val spVals = listOf(16.0, 24.0, 12.0)
    val tpOpts = listOf("Double (load-bearing)", "Single")
    val tpVals = listOf(2, 1)

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val h = TapeMeasureParser.parseOrZero(hTxt, true)
    val sp = spVals[spIdx]
    val tp = tpVals[tpIdx]

    val ans = if (l > 0 && h > 0) {
        val spaces = ceilDiv(l * 12.0, sp)
        val base = spaces + 1
        val studs = kotlin.math.ceil(base * 1.15).toInt()
        val plates = tp + 1
        val plateBoards = ceilDiv(l / 8.0 * plates, 1.0)
        val sheets = ceilDiv(l * h, 32.0)
        styledAnswer {
            accent("$studs studs").text(" ($hTxt ft) · ").alt("$plateBoards").text(" 8-ft plate boards ($plates plates) · ")
                .alt("$sheets").text(" 4×8 sheathing sheets per side.")
        }
    } else styledAnswer { text("Enter the wall size.") }

    ToolCard(
        tool = ToolId.STUD_WALL,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Adds 15% extra studs for corners, cripples, and the inevitable bent ones. Openings (doors/windows) not deducted.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Wall length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Wall height (ft)", hTxt, { hTxt = it }, isFeetField = true) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { SelectField("Stud spacing", spOpts, spIdx, { spIdx = it }) }
            Box(Modifier.weight(1f)) { SelectField("Top plate", tpOpts, tpIdx, { tpIdx = it }) }
        }
        BlueprintCanvasBox(760f / 320f) {
            if (l > 0 && h > 0) {
                val base = ceilDiv(l * 12.0, sp) + 1
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val s = min(640f / l.toFloat(), 230f / h.toFloat())
                    val rw = l.toFloat() * s
                    val rh = h.toFloat() * s
                    val x = (760f - rw) / 2f
                    val y = 30f
                    drawRect(MastermindColors.TimberBrown, Offset(x, y), Size(rw, 7f))
                    drawRect(MastermindColors.TimberBrown, Offset(x, y + rh - 7f), Size(rw, 7f))
                    if (tp == 2) drawRect(MastermindColors.TimberBrown, Offset(x, y + 9f), Size(rw, 5f))
                    val n = min(base, 40)
                    for (i in 0 until n) {
                        val sx = x + (rw - 6f) * (if (n == 1) 0f else i.toFloat() / (n - 1))
                        drawRect(MastermindColors.TimberBrown, Offset(sx, y), Size(6f, rh))
                    }
                    val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 17f, true)
                    val cond = if (base > n) " (drawing condensed)" else ""
                    drawContext.canvas.nativeCanvas.drawText("$lTxt ft × $hTxt ft · studs at ${sp.toInt()} in OC$cond", 380f, y + rh + 30f, p)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun StairStringerTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var riseTxt by rememberSaveable { mutableStateOf("48") }
    var targetTxt by rememberSaveable { mutableStateOf("7.25") }
    var treadTxt by rememberSaveable { mutableStateOf("10.5") }
    var widthTxt by rememberSaveable { mutableStateOf("36") }
    var spaceIdx by rememberSaveable { mutableIntStateOf(1) }
    var mountIdx by rememberSaveable { mutableIntStateOf(0) }
    var codeIdx by rememberSaveable { mutableIntStateOf(0) }

    val spaceOpts = listOf("12 in (composite treads)", "16 in (wood treads)")
    val spaceVals = listOf(12.0, 16.0)
    val mountOpts = listOf("Dropped (top step is deck/landing)", "Flush (extra tread at top)")
    val codeOpts = listOf("IRC (7¾\" max riser / 10\" min tread)", "Michigan MRC (8¼\" max / 9\" min)")
    val maxRiser = if (codeIdx == 1) 8.25 else 7.75
    val minTread = if (codeIdx == 1) 9.0 else 10.0

    val rise = TapeMeasureParser.parseOrZero(riseTxt, false)
    val targetRaw = TapeMeasureParser.parseOrZero(targetTxt, false)
    val target = if (targetRaw > 0) targetRaw else 7.25
    val tread = TapeMeasureParser.parseOrZero(treadTxt, false)
    val width = TapeMeasureParser.parseOrZero(widthTxt, false)
    val spacing = spaceVals[spaceIdx]
    val isDrop = mountIdx == 0

    val risers = if (rise > 0) {
        var r = max(1, (rise / target).roundToInt())
        while (rise / r > maxRiser && r < 200) r++
        r
    } else 0
    val actual = if (risers > 0) rise / risers else 0.0
    val treads = if (isDrop) max(0, risers - 1) else risers
    val run = treads * tread
    val hyp = sqrt(rise * rise + run * run)
    val stockFt = listOf(8, 10, 12, 14, 16, 18, 20).firstOrNull { it * 12.0 >= hyp } ?: (ceilDiv(hyp, 24.0) * 2)
    val stringers = if (width > 0) ceilDiv(width, spacing) + 1 else 0
    val throat = if (actual > 0 && tread > 0) 11.25 - (actual * tread) / sqrt(actual * actual + tread * tread) else 0.0
    val angle = if (tread > 0) atan(actual / tread) * 180.0 / PI else 0.0

    val ans = if (rise > 0 && tread > 0 && width > 0) {
        styledAnswer {
            accent("$risers risers").text(" at ").alt("${formatNumber(actual, 2)} in").text(" each · ")
                .bold("$treads treads").text(" at $treadTxt in · total run ")
                .alt("${formatNumber(run, 1)} in (${formatNumber(run / 12.0, 2)} ft)")
            newline().text("Stringers: ").alt("$stringers cut from 2×12 × $stockFt ft")
                .text(" · slope ").alt("${formatNumber(angle, 1)}°")
                .text(" · throat left under the cuts: ").alt("${formatNumber(throat, 1)} in")
            if (throat < 3.5) {
                warn(" — TOO THIN, under 3½ in. Use a longer board or shallower tread.")
            }
            if (tread < minTread) {
                newline().warn("⚠ Tread depth under ${formatNumber(minTread, 0)} in code minimum.")
            }
            if (width < 36.0) {
                newline().warn("⚠ Stair width under 36 in code minimum (R311.7.1).")
            }
            newline().text("Tread boards: $treads treads × $widthTxt in wide.")
        }
    } else styledAnswer { text("Enter rise, tread depth, and width.") }

    ToolCard(
        tool = ToolId.STAIR_STRINGER,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "IRC baseline: max riser 7¾ in, min tread 10 in (also passes MI). Michigan MRC R311.7.5 (R 408.30519): max riser 8¼ in, min tread 9 in. Both: ⅜ in max variance, 36 in min width, 6'-8\" headroom. Throat under 3½ in is too thin.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Total rise (in)", riseTxt, { riseTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Target riser (in)", targetTxt, { targetTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Tread depth (in)", treadTxt, { treadTxt = it }) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Stair width (in)", widthTxt, { widthTxt = it }) }
            Box(Modifier.weight(1.3f)) { SelectField("Stringer spacing", spaceOpts, spaceIdx, { spaceIdx = it }) }
            Box(Modifier.weight(1.3f)) { SelectField("Top mount", mountOpts, mountIdx, { mountIdx = it }) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { SelectField("Stair code standard", codeOpts, codeIdx, { codeIdx = it }) }
        }
        BlueprintCanvasBox(720f / 330f) {
            if (rise > 0 && tread > 0 && width > 0) {
                val sc = size.width / 720f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val s = min(600f / max(run.toFloat(), 1f), 215f / max(rise.toFloat(), 1f))
                    val x0 = 56f
                    val y0 = 292f
                    val path = Path().apply {
                        moveTo(x0, y0)
                        var px = x0
                        var py = y0
                        for (i in 0 until risers) {
                            py -= actual.toFloat() * s
                            lineTo(px, py)
                            if (i < treads) {
                                px += tread.toFloat() * s
                                lineTo(px, py)
                            }
                        }
                    }
                    drawPath(path, MastermindColors.Accent, style = Stroke(3f, join = StrokeJoin.Round))
                    val ix = x0
                    val iy = y0 - actual.toFloat() * s
                    val ex = x0 + run.toFloat() * s
                    val ey = y0 - rise.toFloat() * s + (if (isDrop) actual.toFloat() * s else 0f)
                    drawLine(MastermindColors.Accent.copy(alpha = 0.45f), Offset(ix, iy), Offset(ex, ey), 2f)
                    val thPx = throat.toFloat() * s
                    val ang = atan2(ey - iy, ex - ix)
                    val nx2 = sin(ang)
                    val ny2 = -cos(ang)
                    drawLine(
                        MastermindColors.Accent2,
                        Offset(ix + nx2 * thPx, iy + ny2 * thPx),
                        Offset(ex + nx2 * thPx, ey + ny2 * thPx),
                        2f
                    )
                    val pThroat = makeTextPaint(android.graphics.Color.parseColor("#4CAF7D"), 15f, true, android.graphics.Paint.Align.LEFT)
                    drawContext.canvas.nativeCanvas.drawText("throat ${formatNumber(throat, 1)} in", min(ex + nx2 * thPx + 8f, 580f), ey + ny2 * thPx + 4f, pThroat)
                    val pRun = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 16f, true, android.graphics.Paint.Align.LEFT)
                    drawContext.canvas.nativeCanvas.drawText("total run ${formatNumber(run / 12.0, 2)} ft", x0 + run.toFloat() * s / 2f - 52f, 322f, pRun)
                    withTransform({
                        translate(22f, y0 - rise.toFloat() * s / 2f)
                        rotate(-90f, Offset.Zero)
                    }) {
                        val pRise = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 16f, true)
                        drawContext.canvas.nativeCanvas.drawText("rise ${formatNumber(rise / 12.0, 2)} ft", 0f, 0f, pRise)
                    }
                    val pAng = makeTextPaint(android.graphics.Color.parseColor("#A8A49A"), 15f, false, android.graphics.Paint.Align.RIGHT)
                    drawContext.canvas.nativeCanvas.drawText("${formatNumber(angle, 1)}° slope", 706f, 26f, pAng)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun BoardFeetTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var tTxt by rememberSaveable { mutableStateOf("2") }
    var wTxt by rememberSaveable { mutableStateOf("6") }
    var lTxt by rememberSaveable { mutableStateOf("8") }
    var qTxt by rememberSaveable { mutableStateOf("10") }

    val t = TapeMeasureParser.parseOrZero(tTxt, false)
    val w = TapeMeasureParser.parseOrZero(wTxt, false)
    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val q = TapeMeasureParser.parseOrZero(qTxt, false)

    val ans = if (t > 0 && w > 0 && l > 0 && q > 0) {
        val bfEach = (t * w * l) / 12.0
        val bfTotal = bfEach * q
        styledAnswer {
            text("Each board is ").accent("${formatNumber(bfEach, 2)} board ft")
                .text(" — ${formatNumber(q, 0)} boards = ").alt("${formatNumber(bfTotal, 1)} board ft").text(" total.")
        }
    } else styledAnswer { text("Enter the board size.") }

    ToolCard(
        tool = ToolId.BOARD_FEET,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Thickness (in)", tTxt, { tTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Width (in)", wTxt, { wTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("How many boards", qTxt, { qTxt = it }) }
        }
        BlueprintCanvasBox(760f / 180f) {
            if (l > 0 && w > 0) {
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val bw = 680f
                    val bh = max(14f, min(90f, w.toFloat() * 7f))
                    val x = 40f
                    val y = (180f - bh) / 2f - 8f
                    drawRect(MastermindColors.TimberBrown, Offset(x, y), Size(bw, bh))
                    drawRect(MastermindColors.Accent, Offset(x, y), Size(bw, bh), style = Stroke(2f))
                    val grain = MastermindColors.InputBg.copy(alpha = 0.35f)
                    for (i in 1..5) {
                        val gy = y + bh * i / 6f
                        drawLine(grain, Offset(x, gy), Offset(x + bw, gy), 1f)
                    }
                    val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 17f, true)
                    drawContext.canvas.nativeCanvas.drawText("$lTxt ft long · $wTxt in wide · $tTxt in thick (schematic)", 380f, y + bh + 24f, p)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun FloorFramingTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("40") }
    var wTxt by rememberSaveable { mutableStateOf("28") }
    var sizeIdx by rememberSaveable { mutableIntStateOf(1) }
    var spIdx by rememberSaveable { mutableIntStateOf(0) }

    val sizeOpts = listOf("2×8", "2×10", "2×12")
    val sizeVals = listOf(8, 10, 12)
    val spOpts = listOf("16 in o.c.", "12 in o.c.", "24 in o.c.")
    val spVals = listOf(16, 12, 24)
    val spansTable = mapOf(
        12 to mapOf(8 to 13.5, 10 to 17.25, 12 to 20.58),
        16 to mapOf(8 to 12.25, 10 to 15.42, 12 to 17.83),
        24 to mapOf(8 to 10.25, 10 to 12.58, 12 to 14.58)
    )

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val sizeVal = sizeVals[sizeIdx]
    val sp = spVals[spIdx]
    val maxSpan = spansTable[sp]?.get(sizeVal) ?: 15.42

    val ans = if (l > 0 && w > 0) {
        val spans = max(1, ceilDiv(w, maxSpan))
        val seg = w / spans
        val runs = ceilDiv(l, sp / 12.0) + 1
        val joists = runs * spans
        val stock = ceilDiv(seg, 2.0) * 2
        val rim = 2 * (l + w)
        val sheets = ceilDiv(l * w * 1.05, 32.0)
        val beamLF = (spans - 1) * l
        styledAnswer {
            text("Joists span ${formatNumber(seg, 1)} ft per section (max planning span ${formatNumber(maxSpan, 1)} ft for 2×$sizeVal at $sp in o.c.)")
            newline().text("• Joists: ").alt("$joists").text(" 2×$sizeVal at $stock ft")
            if (spans > 1) {
                text(" · Center beam${if (spans > 2) "s" else ""}: ")
                    .alt("${formatNumber(beamLF, 0)} lin ft").text(" of doubled 2×$sizeVal (posts every ~8 ft)")
            }
            newline().text("• Rim / band board: ").alt("${formatNumber(rim, 0)} lin ft")
                .text(" · Subfloor: ").alt("$sheets sheets").text(" of ¾ in 4×8 (glue + screws)")
        }
    } else styledAnswer { text("Enter the floor size.") }

    ToolCard(
        tool = ToolId.FLOOR_FRAMING,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Span limits are planning figures for #2 SPF at 40 psf live / 10 psf dead load (IRC Table R502.3.1(2)). When the span is too long, a center beam splits it.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Floor length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Floor width / span (ft)", wTxt, { wTxt = it }, isFeetField = true) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { SelectField("Joist size", sizeOpts, sizeIdx, { sizeIdx = it }) }
            Box(Modifier.weight(1f)) { SelectField("Spacing", spOpts, spIdx, { spIdx = it }) }
        }
        BlueprintCanvasBox(760f / 300f) {
            if (l > 0 && w > 0) {
                val spans = max(1, ceilDiv(w, maxSpan))
                val sheets = ceilDiv(l * w * 1.05, 32.0)
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val s = min(620f / l.toFloat(), 210f / w.toFloat())
                    val rw = l.toFloat() * s
                    val rh = w.toFloat() * s
                    val x = (760f - rw) / 2f
                    val y = 30f
                    drawRect(MastermindColors.Accent, Offset(x, y), Size(rw, rh), style = Stroke(3f))
                    val jStep = (sp / 12f) * s
                    val jClr = MastermindColors.Accent.copy(alpha = 0.4f)
                    if (jStep > 2f) {
                        var px = x + jStep
                        while (px < x + rw - 2f) {
                            drawLine(jClr, Offset(px, y), Offset(px, y + rh), 1f)
                            px += jStep
                        }
                    }
                    for (i in 1 until spans) {
                        val py = y + i * (rh / spans)
                        drawLine(MastermindColors.Accent2, Offset(x, py), Offset(x + rw, py), 3f)
                    }
                    val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 17f, true)
                    val beamNote = if (spans > 1) " · green = beam line" else ""
                    drawContext.canvas.nativeCanvas.drawText("joists span the $wTxt ft width$beamNote · subfloor $sheets sheets", 380f, y + rh + 28f, p)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun FlooringLayoutTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("12") }
    var wTxt by rememberSaveable { mutableStateOf("10") }
    var pTxt by rememberSaveable { mutableStateOf("5") }
    var bTxt by rememberSaveable { mutableStateOf("20") }

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val p = TapeMeasureParser.parseOrZero(pTxt, false)
    val b = TapeMeasureParser.parseOrZero(bTxt, false)

    val ans = if (l > 0 && w > 0 && p > 0 && b > 0) {
        val sqft = l * w
        val need = sqft * 1.10
        val boxes = ceilDiv(need, b)
        styledAnswer {
            text("Room is ").accent("${formatNumber(sqft, 0)} sq ft").text(" — buy ")
                .alt("${formatNumber(need, 0)} sq ft").text(" with waste = ")
                .alt("$boxes boxes").text(" at $bTxt sq ft/box.")
        }
    } else styledAnswer { text("Enter the room size.") }

    ToolCard(
        tool = ToolId.FLOORING_LAYOUT,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Straight lay at 10% waste. Diagonal runs closer to 15% — use On The 45 below.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Room length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Room width (ft)", wTxt, { wTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Plank width (in)", pTxt, { pTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Sq ft per box", bTxt, { bTxt = it }) }
        }
        BlueprintCanvasBox(760f / 380f) {
            if (l > 0 && w > 0 && p > 0) {
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val s = min(600f / l.toFloat(), 300f / w.toFloat())
                    val rw = l.toFloat() * s
                    val rh = w.toFloat() * s
                    val x = (760f - rw) / 2f
                    val y = 26f
                    val rowH = max(4f, (p.toFloat() / 12f) * s)
                    drawRect(MastermindColors.Accent, Offset(x, y), Size(rw, rh), style = Stroke(3f))
                    var yy = y
                    var flip = false
                    while (yy < y + rh - 0.5f) {
                        val hPart = min(rowH, y + rh - yy)
                        drawRect(MastermindColors.Accent.copy(alpha = if (flip) 0.13f else 0.05f), Offset(x, yy), Size(rw, hPart))
                        drawRect(MastermindColors.Accent.copy(alpha = 0.55f), Offset(x, yy), Size(rw, hPart), style = Stroke(1f))
                        val seam = if (flip) rw * 0.38f else rw * 0.66f
                        drawLine(MastermindColors.Accent.copy(alpha = 0.55f), Offset(x + seam, yy), Offset(x + seam, yy + hPart), 1f)
                        yy += rowH
                        flip = !flip
                    }
                    val pt = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 18f, true)
                    drawContext.canvas.nativeCanvas.drawText("$lTxt ft × $wTxt ft · $pTxt in planks, staggered seams", 380f, y + rh + 28f, pt)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun OnThe45Tool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("12") }
    var wTxt by rememberSaveable { mutableStateOf("10") }
    var pwTxt by rememberSaveable { mutableStateOf("5") }
    var plTxt by rememberSaveable { mutableStateOf("48") }
    var boxTxt by rememberSaveable { mutableStateOf("20") }

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val pw = TapeMeasureParser.parseOrZero(pwTxt, false)
    val pl = TapeMeasureParser.parseOrZero(plTxt, false)
    val box = max(1.0, TapeMeasureParser.parseOrZero(boxTxt, false))

    val ans = if (l > 0 && w > 0 && pw > 0 && pl > 0) {
        val area = l * w
        val buy = area * 1.15
        val pwF = pw / 12.0
        val lf = buy / pwF
        val boards = ceilDiv(lf, pl / 12.0)
        val boxes = ceilDiv(buy, box)
        val diag = sqrt(l * l + w * w)
        styledAnswer {
            text("Room ").accent("${formatNumber(area, 0)} sq ft").text(" · diagonal lay at 15% waste → buy ")
                .alt("${formatNumber(buy, 0)} sq ft")
            newline().text("• Planks: ").alt("$boards").text(" at $plTxt in (${formatNumber(lf, 0)} lin ft of plank) · Boxes: ")
                .alt("$boxes").text(" at ${formatNumber(box, 0)} sq ft")
            newline().text("• Longest run across the room: ").bold("${formatNumber(diag, 1)} ft")
                .text(" — lay toward the light and the longest sight line")
        }
    } else styledAnswer { text("Enter the room size and plank size.") }

    ToolCard(
        tool = ToolId.ON_THE_45,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Diagonal waste figured at 15% — the corner cuts are real, and this counts them.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Room length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Room width (ft)", wTxt, { wTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Plank width (in)", pwTxt, { pwTxt = it }) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Plank length (in)", plTxt, { plTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Box coverage (sq ft)", boxTxt, { boxTxt = it }) }
        }
        BlueprintCanvasBox(760f / 360f) {
            if (l > 0 && w > 0 && pw > 0) {
                val boards = if (pl > 0) ceilDiv((l * w * 1.15) / (pw / 12.0), pl / 12.0) else 0
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val s = min(600f / l.toFloat(), 260f / w.toFloat())
                    val rw = l.toFloat() * s
                    val rh = w.toFloat() * s
                    val x = (760f - rw) / 2f
                    val y = 36f
                    val pwF = pw.toFloat() / 12f
                    drawRect(MastermindColors.Accent, Offset(x, y), Size(rw, rh), style = Stroke(3f))
                    clipRect(x, y, x + rw, y + rh) {
                        val step = max(6f, pwF * 1.4142f * s)
                        val strokeW = max(1.5f, pwF * s * 0.8f)
                        val lineClr = MastermindColors.Accent.copy(alpha = 0.5f)
                        var x0 = x - rh
                        while (x0 < x + rw) {
                            drawLine(lineClr, Offset(x0, y + rh), Offset(x0 + rh, y), strokeW)
                            x0 += step
                        }
                    }
                    val pt = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 17f, true)
                    drawContext.canvas.nativeCanvas.drawText("45° lay · $boards planks · corner cuts are the waste", 380f, y + rh + 28f, pt)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun TileTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("8") }
    var wTxt by rememberSaveable { mutableStateOf("5") }
    var sizeIdx by rememberSaveable { mutableIntStateOf(0) }

    val sizeOpts = listOf("12×12 in", "12×24 in", "24×24 in", "6×6 in")
    val sizeVals = listOf(1.0, 2.0, 4.0, 0.25)

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val ts = sizeVals[sizeIdx]

    val ans = if (l > 0 && w > 0) {
        val area = l * w
        val tiles = kotlin.math.ceil(area / ts * 1.10).toInt()
        val thinsetCov = if (ts >= 2.0) 45.0 else 60.0
        val thinset = max(1, ceilDiv(area, thinsetCov))
        val groutCov = if (ts <= 0.25) 40.0 else if (ts >= 2.0) 150.0 else 100.0
        val grout = max(1, ceilDiv(area, groutCov))
        styledAnswer {
            accent("$tiles tiles").text(" for ${formatNumber(area, 0)} sq ft · ")
                .alt("$thinset").text(" 50-lb thinset bag${if (thinset > 1) "s" else ""} · ")
                .alt("$grout").text(" grout bag${if (grout > 1) "s" else ""}.")
        }
    } else styledAnswer { text("Enter the area size.") }

    ToolCard(
        tool = ToolId.TILE,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Tiles include 10% for cuts. Thinset: ~60 sq ft/bag standard (45 sq ft for large format). Grout: ~40–150 sq ft/bag depending on tile size.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Width (ft)", wTxt, { wTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1.2f)) { SelectField("Tile size", sizeOpts, sizeIdx, { sizeIdx = it }) }
        }
        BlueprintCanvasBox(760f / 320f) {
            if (l > 0 && w > 0) {
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val s = min(560f / l.toFloat(), 230f / w.toFloat())
                    val rw = l.toFloat() * s
                    val rh = w.toFloat() * s
                    val x = (760f - rw) / 2f
                    val y = 24f
                    drawRect(MastermindColors.Accent, Offset(x, y), Size(rw, rh), style = Stroke(2f))
                    val cell = max(12f, sqrt(ts.toFloat()) * s)
                    val lineClr = MastermindColors.Accent.copy(alpha = 0.45f)
                    var gx = x + cell
                    while (gx < x + rw - 1f) {
                        drawLine(lineClr, Offset(gx, y), Offset(gx, y + rh), 1f)
                        gx += cell
                    }
                    var gy = y + cell
                    while (gy < y + rh - 1f) {
                        drawLine(lineClr, Offset(x, gy), Offset(x + rw, gy), 1f)
                        gy += cell
                    }
                    val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 18f, true)
                    drawContext.canvas.nativeCanvas.drawText("$lTxt ft × $wTxt ft · ${formatNumber(l * w, 0)} sq ft", 380f, y + rh + 28f, p)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun KitchenCabinetsTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var baseTxt by rememberSaveable { mutableStateOf("12") }
    var wallTxt by rememberSaveable { mutableStateOf("10") }
    var wIdx by rememberSaveable { mutableIntStateOf(0) }
    var depthTxt by rememberSaveable { mutableStateOf("25.5") }

    val wOpts = listOf("36 in", "30 in", "24 in")
    val wVals = listOf(3.0, 2.5, 2.0)

    val base = TapeMeasureParser.parseOrZero(baseTxt, true)
    val wallR = TapeMeasureParser.parseOrZero(wallTxt, true)
    val cw = wVals[wIdx]
    val depth = TapeMeasureParser.parseOrZero(depthTxt, false)

    val ans = if (base > 0 || wallR > 0) {
        val baseCount = if (base > 0) (base / cw).roundToInt() else 0
        val wallCount = if (wallR > 0) (wallR / cw).roundToInt() else 0
        val counterSqft = base * (depth / 12.0)
        styledAnswer {
            text("About ").accent("$baseCount base cabinets").text(" and ")
                .alt("$wallCount wall cabinets").text(" at ${(cw * 12).toInt()} in wide · countertop: ")
                .alt("${formatNumber(counterSqft, 1)} sq ft").text(" ($baseTxt linear ft × $depthTxt in deep).")
        }
    } else styledAnswer { text("Enter your cabinet runs.") }

    ToolCard(
        tool = ToolId.KITCHEN_CABINETS,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Counts are planning numbers — real kitchens mix widths, fillers, a sink base, and corner cabinets.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Base run (ft)", baseTxt, { baseTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Wall run (ft)", wallTxt, { wallTxt = it }, isFeetField = true) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { SelectField("Standard cabinet width", wOpts, wIdx, { wIdx = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Counter depth (in)", depthTxt, { depthTxt = it }) }
        }
        BlueprintCanvasBox(760f / 300f) {
            val sc = size.width / 760f
            withTransform({ scale(sc, sc, Offset.Zero) }) {
                val x0 = 60f
                val x1 = 700f
                val yBase = 210f
                val bh = 90f
                val wh = 64f
                val yWall = 56f
                drawLine(MastermindColors.Muted, Offset(30f, 252f), Offset(730f, 252f), 2f)
                if (base > 0) {
                    val baseCount = (base / cw).roundToInt()
                    val s = (x1 - x0) / max(base.toFloat(), 1f)
                    var bx = x0
                    for (i in 0 until baseCount) {
                        val wpx = cw.toFloat() * s
                        drawRect(MastermindColors.TimberBrown, Offset(bx, yBase - bh), Size(wpx, bh))
                        drawRect(MastermindColors.Accent, Offset(bx, yBase - bh), Size(wpx, bh), style = Stroke(2f))
                        bx += wpx
                    }
                    drawRect(MastermindColors.Line, Offset(x0, yBase - bh - 8f), Size((x1 - x0), 8f))
                }
                if (wallR > 0) {
                    val wallCount = (wallR / cw).roundToInt()
                    val s = (x1 - x0) / max(wallR.toFloat(), 1f)
                    var bx = x0
                    for (i in 0 until wallCount) {
                        val wpx = cw.toFloat() * s
                        drawRect(MastermindColors.Accent.copy(alpha = 0.25f), Offset(bx, yWall), Size(wpx, wh))
                        drawRect(MastermindColors.Accent, Offset(bx, yWall), Size(wpx, wh), style = Stroke(2f))
                        bx += wpx
                    }
                }
                val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 17f, true)
                drawContext.canvas.nativeCanvas.drawText(tr("wall cabinets above · base cabinets + countertop below"), 380f, 282f, p)
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun TrimTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("14") }
    var wTxt by rememberSaveable { mutableStateOf("12") }
    var dTxt by rememberSaveable { mutableStateOf("1") }
    var lenIdx by rememberSaveable { mutableIntStateOf(0) }

    val lenOpts = listOf("8 ft sticks", "12 ft sticks", "16 ft sticks")
    val lenVals = listOf(8.0, 12.0, 16.0)

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val d = TapeMeasureParser.parseOrZero(dTxt, false)
    val stick = lenVals[lenIdx]

    val ans = if (l > 0 && w > 0) {
        val per = 2.0 * (l + w)
        val baseLF = max(0.0, per - d * 3.0)
        val casingLF = d * 17.0
        val baseSticks = ceilDiv(baseLF * 1.10, stick)
        val casingSticks = ceilDiv(casingLF * 1.10, stick)

        var rem = kotlin.math.ceil(baseLF * 1.10).toInt()
        val mixParts = mutableListOf<String>()
        listOf(16, 14, 12, 10, 8).forEach { sLen ->
            if (sLen == 8) {
                if (rem > 0) mixParts.add("${ceilDiv(rem.toDouble(), 8.0)}× 8-ft")
            } else {
                val n = rem / sLen
                if (n > 0) {
                    mixParts.add("${n}× ${sLen}-ft")
                    rem -= n * sLen
                }
            }
        }
        val bestMix = mixParts.joinToString(" + ")

        styledAnswer {
            text("Baseboard: ").accent("${formatNumber(baseLF, 0)} linear ft").text(" → ")
                .alt("$baseSticks").text(" ${stick.toInt()}-ft sticks · Door casing: ")
                .accent("${formatNumber(casingLF, 0)} linear ft").text(" → ")
                .alt("$casingSticks").text(" sticks (both include 10% for miters).")
            newline().text("Best stock mix for the baseboard (fewest sticks, least waste): ").alt(bestMix).text(".")
        }
    } else styledAnswer { text("Enter the room size.") }

    ToolCard(
        tool = ToolId.TRIM,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Baseboard: full perimeter minus 3 ft per door. Casing: ~17 linear ft per door for ONE side. Adds 10% for miter mistakes.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Room length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Room width (ft)", wTxt, { wTxt = it }, isFeetField = true) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Doors in room", dTxt, { dTxt = it }) }
            Box(Modifier.weight(1f)) { SelectField("Trim sold in (ft)", lenOpts, lenIdx, { lenIdx = it }) }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun PaintTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("14") }
    var wTxt by rememberSaveable { mutableStateOf("12") }
    var hTxt by rememberSaveable { mutableStateOf("8") }
    var coatsIdx by rememberSaveable { mutableIntStateOf(0) }

    val coatsOpts = listOf("2 coats", "1 coat")
    val coatsVals = listOf(2, 1)

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val h = TapeMeasureParser.parseOrZero(hTxt, true)
    val coats = coatsVals[coatsIdx]

    val ans = if (l > 0 && w > 0 && h > 0) {
        val wallArea = 2.0 * (l + w) * h
        val ceil = l * w
        val wallGal = ceilDiv(wallArea * coats, 350.0)
        val ceilGal = ceilDiv(ceil, 350.0)
        styledAnswer {
            text("Walls: ${formatNumber(wallArea, 0)} sq ft → ").accent("$wallGal gallon${if (wallGal > 1) "s" else ""}")
                .text(" for $coats coat${if (coats > 1) "s" else ""} · Ceiling: ${formatNumber(ceil, 0)} sq ft → ")
                .alt("$ceilGal gallon").text(" (1 coat).")
        }
    } else styledAnswer { text("Enter the room size.") }

    ToolCard(
        tool = ToolId.PAINT,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "One gallon covers ~350 sq ft per coat. Doors and windows not deducted — it comes out in the wash with cutting-in waste.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Room length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Room width (ft)", wTxt, { wTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Ceiling height (ft)", hTxt, { hTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { SelectField("Coats", coatsOpts, coatsIdx, { coatsIdx = it }) }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun DrywallTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("14") }
    var wTxt by rememberSaveable { mutableStateOf("12") }
    var hTxt by rememberSaveable { mutableStateOf("8") }
    var sheetIdx by rememberSaveable { mutableIntStateOf(0) }

    val sheetOpts = listOf("4×8 ft", "4×12 ft")
    val sheetVals = listOf(32.0, 48.0)

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val h = TapeMeasureParser.parseOrZero(hTxt, true)
    val sheet = sheetVals[sheetIdx]

    val ans = if (l > 0 && w > 0 && h > 0) {
        val area = 2.0 * (l + w) * h + l * w
        val sheets = ceilDiv(area * 1.05, sheet)
        val scale4x8 = sheet / 32.0
        val equiv4x8 = sheets * scale4x8
        val mud = max(1, ceilDiv(equiv4x8, 13.0))
        val tape = max(1, ceilDiv(equiv4x8, 20.0))
        val lbsPerSheet = (54.0 * scale4x8).roundToInt()
        val haulLbs = sheets * lbsPerSheet
        styledAnswer {
            accent("$sheets sheets").text(" for ${formatNumber(area, 0)} sq ft (walls + ceiling) · about ")
                .alt("$mud bucket${if (mud > 1) "s" else ""} of mud")
                .text(" and $tape 250-ft tape roll${if (tape > 1) "s" else ""}.")
            newline().text("Haul weight: roughly ").bold("${formatInt(haulLbs)} lbs")
                .text(" of board (½-in, ${sheetOpts[sheetIdx]} at ~$lbsPerSheet lbs a sheet) — plan the truck accordingly.")
        }
    } else styledAnswer { text("Enter the room size.") }

    ToolCard(
        tool = ToolId.DRYWALL,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Walls + ceiling, 5% extra for breakage and bad cuts. Mud and tape at a Level 4 finish: ~1 bucket per 12–14 sheets, one 250-ft tape roll per ~20 sheets.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Room length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Room width (ft)", wTxt, { wTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Ceiling height (ft)", hTxt, { hTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { SelectField("Sheet size", sheetOpts, sheetIdx, { sheetIdx = it }) }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun BacksplashTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("10") }
    var hTxt by rememberSaveable { mutableStateOf("18") }
    var sizeIdx by rememberSaveable { mutableIntStateOf(0) }
    var oTxt by rememberSaveable { mutableStateOf("3") }

    val sizeOpts = listOf("3×6 in subway", "4×4 in", "12×12 in mosaic sheet", "2×12 in")
    val sizeVals = listOf(18.0 / 144.0, 16.0 / 144.0, 1.0, 24.0 / 144.0)

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val h = TapeMeasureParser.parseOrZero(hTxt, false)
    val ts = sizeVals[sizeIdx]
    val o = TapeMeasureParser.parseOrZero(oTxt, false).toInt()

    val ans = if (l > 0 && h > 0) {
        val area = l * (h / 12.0)
        val tiles = ceilDiv(area / ts * 1.10, 1.0)
        val grout = max(1, ceilDiv(area, 40.0))
        styledAnswer {
            accent("$tiles tiles/sheets").text(" for ${formatNumber(area, 1)} sq ft of splash · ")
                .alt("$grout grout bag").text(" · plan cuts around $o outlet${if (o == 1) "" else "s"}.")
        }
    } else styledAnswer { text("Enter the run size.") }

    ToolCard(
        tool = ToolId.BACKSPLASH,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Tiles include 10% for cuts around outlets. Standard splash height is 18 in (counter to wall cabinet).",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Run length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Height (in)", hTxt, { hTxt = it }) }
            Box(Modifier.weight(1.3f)) { SelectField("Tile size", sizeOpts, sizeIdx, { sizeIdx = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Outlets/switches", oTxt, { oTxt = it }) }
        }
        BlueprintCanvasBox(760f / 240f) {
            if (l > 0 && h > 0) {
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val x = 70f
                    val y = 40f
                    val w = 620f
                    val rh = 130f
                    drawRect(MastermindColors.Accent, Offset(x, y), Size(w, rh), style = Stroke(2f))
                    val cw2 = max(16f, w / (l.toFloat() * 2f))
                    val ch2 = max(12f, rh / 3f)
                    val lineClr = MastermindColors.Accent.copy(alpha = 0.45f)
                    var gx = x + cw2
                    while (gx < x + w - 1f) {
                        drawLine(lineClr, Offset(gx, y), Offset(gx, y + rh), 1f)
                        gx += cw2
                    }
                    var gy = y + ch2
                    while (gy < y + rh - 1f) {
                        drawLine(lineClr, Offset(x, gy), Offset(x + w, gy), 1f)
                        gy += ch2
                    }
                    drawRect(MastermindColors.Line, Offset(x, y + rh), Size(w, 14f))
                    val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 17f, true)
                    drawContext.canvas.nativeCanvas.drawText("$lTxt ft run × $hTxt in tall · counter line at bottom", 380f, y + rh + 44f, p)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun ShowerSurroundTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var typeIdx by rememberSaveable { mutableIntStateOf(0) }
    var bwTxt by rememberSaveable { mutableStateOf("5") }
    var swTxt by rememberSaveable { mutableStateOf("2.5") }
    var hTxt by rememberSaveable { mutableStateOf("6") }
    var sizeIdx by rememberSaveable { mutableIntStateOf(0) }

    val typeOpts = listOf("Tub surround (3 walls)", "Walk-in shower (3 walls)")
    val sizeOpts = listOf("12×12 in", "12×24 in", "6×6 in", "24×24 in")
    val sizeVals = listOf(1.0, 2.0, 0.25, 4.0)

    val bw = TapeMeasureParser.parseOrZero(bwTxt, true)
    val sw = TapeMeasureParser.parseOrZero(swTxt, true)
    val h = TapeMeasureParser.parseOrZero(hTxt, true)
    val ts = sizeVals[sizeIdx]

    val ans = if (bw > 0 && sw > 0 && h > 0) {
        val area = (bw + 2 * sw) * h
        val tiles = kotlin.math.ceil(area / ts * 1.12).toInt()
        val backer = ceilDiv(area, 15.0)
        val thinset = max(1, ceilDiv(area, 45.0))
        styledAnswer {
            text("Wet walls: ${formatNumber(area, 0)} sq ft → ").accent("$tiles tiles").text(" · ")
                .alt("$backer").text(" 3×5 backer sheets · ").alt("$thinset").text(" thinset bags.")
        }
    } else styledAnswer { text("Enter the surround size.") }

    ToolCard(
        tool = ToolId.SHOWER_SURROUND,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Walls only — add floor with Tile tool if shower pan. Includes 12% waste. Backer board figured at 3×5 ft sheets.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1.3f)) { SelectField("Type", typeOpts, typeIdx, { typeIdx = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Back wall width (ft)", bwTxt, { bwTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Side wall depth (ft)", swTxt, { swTxt = it }, isFeetField = true) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Tile height (ft)", hTxt, { hTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1.2f)) { SelectField("Tile size", sizeOpts, sizeIdx, { sizeIdx = it }) }
        }
        BlueprintCanvasBox(760f / 300f) {
            if (bw > 0 && sw > 0 && h > 0) {
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val total = (bw + 2 * sw).toFloat()
                    val s = min(640f / total, 190f / h.toFloat())
                    val wBack = bw.toFloat() * s
                    val wSide = sw.toFloat() * s
                    val rh = h.toFloat() * s
                    val x = (760f - (wBack + 2 * wSide)) / 2f
                    val y = 30f
                    val fill = MastermindColors.Accent.copy(alpha = 0.08f)
                    drawRect(fill, Offset(x, y), Size(wSide, rh))
                    drawRect(fill, Offset(x + wSide, y), Size(wBack, rh))
                    drawRect(fill, Offset(x + wSide + wBack, y), Size(wSide, rh))
                    drawRect(MastermindColors.Accent, Offset(x, y), Size(wSide, rh), style = Stroke(2f))
                    drawRect(MastermindColors.Accent, Offset(x + wSide, y), Size(wBack, rh), style = Stroke(2f))
                    drawRect(MastermindColors.Accent, Offset(x + wSide + wBack, y), Size(wSide, rh), style = Stroke(2f))
                    val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 15f, true)
                    drawContext.canvas.nativeCanvas.drawText(tr("side"), x + wSide / 2f, y + rh + 22f, p)
                    drawContext.canvas.nativeCanvas.drawText("back wall $bwTxt ft", x + wSide + wBack / 2f, y + rh + 22f, p)
                    drawContext.canvas.nativeCanvas.drawText(tr("side"), x + wSide + wBack + wSide / 2f, y + rh + 22f, p)
                    drawContext.canvas.nativeCanvas.drawText("unfolded surround · tile height $hTxt ft", 380f, y + rh + 48f, p)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun BathFloorVanityTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("8") }
    var wTxt by rememberSaveable { mutableStateOf("5") }
    var vIdx by rememberSaveable { mutableIntStateOf(0) }
    var sizeIdx by rememberSaveable { mutableIntStateOf(0) }

    val vOpts = listOf("30 in single", "36 in single", "48 in single", "60 in double", "72 in double")
    val vVals = listOf(30, 36, 48, 60, 72)
    val sizeOpts = listOf("12×12 in", "12×24 in", "6×6 in")
    val sizeVals = listOf(1.0, 2.0, 0.25)

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val v = vVals[vIdx]
    val ts = sizeVals[sizeIdx]

    val ans = if (l > 0 && w > 0) {
        val gross = l * w
        val vanitySqft = (v / 12.0) * 1.83
        val area = max(0.0, gross - vanitySqft)
        val tiles = kotlin.math.ceil(area / ts * 1.10).toInt()
        styledAnswer {
            text("Floor tile: ").accent("$tiles tiles").text(" for ${formatNumber(area, 0)} sq ft (vanity footprint out) · vanity top to order: ")
                .alt("${v + 1} in wide × 22 in deep").text(", ${if (v >= 60) "double" else "single"} sink.")
        }
    } else styledAnswer { text("Enter the room size.") }

    ToolCard(
        tool = ToolId.BATH_FLOOR_VANITY,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Vanity footprint deducted from floor tile. Vanity top = vanity width + 1 in overhang, 22 in deep standard.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Room length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Room width (ft)", wTxt, { wTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1.2f)) { SelectField("Vanity width", vOpts, vIdx, { vIdx = it }) }
            Box(Modifier.weight(1f)) { SelectField("Tile size", sizeOpts, sizeIdx, { sizeIdx = it }) }
        }
        AnswerDisplay(ans)
    }
}
