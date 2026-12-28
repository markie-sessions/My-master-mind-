package com.example.ui.calculators

import android.graphics.Paint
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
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
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt
import com.example.ui.components.tr

@Composable
fun PoleBarnTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("40") }
    var wTxt by rememberSaveable { mutableStateOf("30") }
    var hTxt by rememberSaveable { mutableStateOf("12") }
    var spIdx by rememberSaveable { mutableIntStateOf(0) }
    var pitchTxt by rememberSaveable { mutableStateOf("4") }

    val spOpts = listOf("8 ft", "10 ft", "12 ft")
    val spVals = listOf(8.0, 10.0, 12.0)

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val h = TapeMeasureParser.parseOrZero(hTxt, true)
    val sp = spVals[spIdx]
    val pitch = TapeMeasureParser.parseOrZero(pitchTxt, false)

    val ans = if (l > 0 && w > 0 && h > 0) {
        val perPosts = 2 * (ceilDiv(l, sp) + 1) + 2 * (ceilDiv(w, sp) - 1)
        val slope = sqrt(1.0 + (pitch / 12.0) * (pitch / 12.0))
        val roofArea = l * (w / 2.0) * slope * 2.0
        val roofPanels = ceilDiv(l, 3.0) * 2
        val girtRows = max(2, (h / 2.0).roundToInt())
        val girtLF = 2.0 * (l + w) * girtRows
        val purlinRows = (ceilDiv((w / 2.0) * slope, 2.0) + 1) * 2
        val purlinLF = purlinRows * l
        val sidingSheets = ceilDiv(2.0 * (l + w), 3.0)
        styledAnswer {
            accent("$perPosts posts").text(" (6×6, ${sp.toInt()} ft spacing) · roof: ")
                .alt("${formatNumber(roofArea, 0)} sq ft").text(", about ")
                .alt("$roofPanels metal panels").text(" (3 ft wide, both slopes) · girts: ")
                .alt("${formatNumber(girtLF, 0)} linear ft").text(" · purlins: ")
                .alt("${formatNumber(purlinLF, 0)} linear ft").text(" · siding: about ")
                .alt("$sidingSheets sheets").text(" around the walls.")
        }
    } else styledAnswer { text("Enter the building size.") }

    ToolCard(
        tool = ToolId.POLE_BARN,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Planning estimate only — trusses, headers, doors, and local snow-load code change the real list. Metal figured as 3-ft-wide panels.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Building length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Building width (ft)", wTxt, { wTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Eave height (ft)", hTxt, { hTxt = it }, isFeetField = true) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { SelectField("Post spacing (ft)", spOpts, spIdx, { spIdx = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Roof pitch (x/12)", pitchTxt, { pitchTxt = it }) }
        }
        BlueprintCanvasBox(760f / 340f) {
            if (l > 0 && w > 0 && h > 0) {
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val s = min(420f / w.toFloat(), 180f / h.toFloat())
                    val bw = w.toFloat() * s
                    val bh = h.toFloat() * s
                    val x = (760f - bw) / 2f
                    val y = 250f - bh
                    val rise = (w.toFloat() / 2f) * (pitch.toFloat() / 12f) * s
                    val roofPath = Path().apply {
                        moveTo(x - 16f, y)
                        lineTo(380f, y - rise)
                        lineTo(x + bw + 16f, y)
                    }
                    drawPath(roofPath, MastermindColors.Accent, style = Stroke(3f))
                    drawRect(MastermindColors.Accent, Offset(x, y), Size(bw, bh), style = Stroke(2f))
                    val np = max(2, (w / sp).roundToInt() + 1)
                    for (i in 0 until np) {
                        val px = x + (bw - 8f) * (if (np == 1) 0f else i.toFloat() / (np - 1))
                        drawRect(MastermindColors.TimberBrown, Offset(px, y), Size(8f, bh))
                    }
                    drawLine(MastermindColors.Muted, Offset(30f, 250f), Offset(730f, 250f), 2f)
                    val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 17f, true)
                    drawContext.canvas.nativeCanvas.drawText("$wTxt ft wide × $hTxt ft eaves · $pitchTxt/12 pitch · $lTxt ft long", 380f, 292f, p)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun RoofingShinglesTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("40") }
    var wTxt by rememberSaveable { mutableStateOf("30") }
    var pitchTxt by rememberSaveable { mutableStateOf("6") }
    var ohTxt by rememberSaveable { mutableStateOf("12") }
    var wasteIdx by rememberSaveable { mutableIntStateOf(0) }

    val wasteOpts = listOf("10% — simple roof", "15% — cut-up roof")
    val wasteVals = listOf(1.10, 1.15)

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val pitch = TapeMeasureParser.parseOrZero(pitchTxt, false)
    val ohIn = TapeMeasureParser.parseOrZero(ohTxt, false)
    val oh = ohIn / 12.0
    val waste = wasteVals[wasteIdx]

    val ans = if (l > 0 && w > 0) {
        val sf = sqrt(1.0 + (pitch / 12.0) * (pitch / 12.0))
        val slopeLen = (w / 2.0 + oh) * sf
        val area = (l + 2.0 * oh) * slopeLen * 2.0
        val squares = area / 100.0
        val buySq = squares * waste
        val bundles = ceilDiv(buySq * 3.0, 1.0)
        val under = max(1, ceilDiv(area, 900.0))
        val iwCourses = max(1, ceilDiv((ohIn + 30.0) * sf, 36.0))
        val iw = max(1, ceilDiv(2.0 * (l + 2.0 * oh) * (iwCourses * 3.0), 180.0))
        val ridgeLen = l + 2.0 * oh
        val ridgeB = max(1, ceilDiv(ridgeLen, 25.0))
        val dripLF = 2.0 * (l + 2.0 * oh) + 4.0 * slopeLen
        val dripPcs = ceilDiv(dripLF * 1.05, 10.0)
        val nails = (buySq * 2.5).roundToInt()

        styledAnswer {
            text("Roof area ").accent("${formatNumber(area, 0)} sq ft").text(" = ${formatNumber(squares, 1)} squares · with waste, buy ")
                .alt("${formatNumber(buySq, 1)} squares")
            newline().text("• Shingles: ").alt("$bundles bundles").text(" (3 per square)")
            newline().text("• Underlayment: ").alt("$under rolls").text(" synthetic · Ice & water shield: ").alt("$iw rolls").text(" (eaves)")
            newline().text("• Ridge cap: ").alt("$ridgeB bundles").text(" for ${formatNumber(ridgeLen, 1)} ft of ridge · Drip edge: ")
                .alt("$dripPcs pieces").text(" (${formatNumber(dripLF, 0)} lin ft)")
            newline().text("• Roofing nails: about ").alt("$nails lb").text(" · Slope length (eave to ridge): ")
                .bold("${formatNumber(slopeLen, 1)} ft")
        }
    } else styledAnswer { text("Enter the building size.") }

    ToolCard(
        tool = ToolId.ROOFING_SHINGLES,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Gable roof figured. 3 bundles per square. Synthetic underlayment at ~900 sq ft/roll. Ice & water shield covers eave to 24 in inside wall line.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Building length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Building width (ft)", wTxt, { wTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Roof pitch (x/12)", pitchTxt, { pitchTxt = it }) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Overhang (eave & gable, in)", ohTxt, { ohTxt = it }) }
            Box(Modifier.weight(1.3f)) { SelectField("Waste", wasteOpts, wasteIdx, { wasteIdx = it }) }
        }
        BlueprintCanvasBox(760f / 300f) {
            if (l > 0 && w > 0) {
                val sf = sqrt(1.0 + (pitch / 12.0) * (pitch / 12.0))
                val slopeLen = (w / 2.0 + oh) * sf
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val halfRunBase = 210f
                    val rawPitchRatio = (pitch.toFloat().coerceAtLeast(0.5f)) / 12f
                    val rawRise = rawPitchRatio * halfRunBase
                    val maxDrawRise = 165f
                    val roofScale = if (rawRise > maxDrawRise) maxDrawRise / rawRise else 1f
                    val bw = (halfRunBase * 2f) * roofScale
                    val bh = rawRise * roofScale
                    val bx = 380f - bw / 2f
                    val by = 240f
                    val path = Path().apply {
                        moveTo(bx, by)
                        lineTo(bx + bw / 2f, by - bh)
                        lineTo(bx + bw, by)
                    }
                    drawPath(path, MastermindColors.Accent, style = Stroke(3f))
                    drawLine(MastermindColors.Muted, Offset(40f, by), Offset(720f, by), 2f)
                    drawLine(
                        MastermindColors.Accent2,
                        Offset(bx + bw / 2f, by - bh),
                        Offset(bx + bw / 2f, by),
                        2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                    )
                    val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 17f, true)
                    drawContext.canvas.nativeCanvas.drawText("$pitchTxt/12 true pitch · slope ${formatNumber(slopeLen, 1)} ft", 380f, 282f, p)
                    drawContext.canvas.nativeCanvas.drawText(tr("ridge"), bx + bw / 2f, by - bh - 12f, p)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun RafterFramingTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var wTxt by rememberSaveable { mutableStateOf("28") }
    var lTxt by rememberSaveable { mutableStateOf("40") }
    var pitchTxt by rememberSaveable { mutableStateOf("6") }
    var ohTxt by rememberSaveable { mutableStateOf("12") }
    var spIdx by rememberSaveable { mutableIntStateOf(0) }

    val spOpts = listOf("16 in o.c.", "24 in o.c.")
    val spVals = listOf(16.0, 24.0)

    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val pitch = TapeMeasureParser.parseOrZero(pitchTxt, false)
    val oh = TapeMeasureParser.parseOrZero(ohTxt, false) / 12.0
    val sp = spVals[spIdx]

    val ans = if (w > 0 && l > 0) {
        val sf = sqrt(1.0 + (pitch / 12.0) * (pitch / 12.0))
        val run = w / 2.0
        val rise = run * (pitch / 12.0)
        val len = (run + oh) * sf
        val stock = ceilDiv(len, 2.0) * 2
        val pairs = ceilDiv(l, sp / 12.0) + 1
        val rafters = pairs * 2
        val joistStock = ceilDiv(w, 2.0) * 2
        styledAnswer {
            text("Rafter line length ").accent("${formatNumber(len, 2)} ft").text(" (${formatNumber(len * 12.0, 1)} in) — buy ")
                .alt("$stock ft stock")
            newline().text("• Rafters: ").alt("$rafters").text(" ($pairs pairs at ${sp.toInt()} in o.c.) · Ridge board: ")
                .alt("$lTxt lin ft")
            newline().text("• Ceiling joists: ").alt("$pairs").text(" at $joistStock ft · Collar ties: ").alt("$pairs")
            newline().text("• Rise: ").bold("${formatNumber(rise, 2)} ft").text(" over a ${formatNumber(run, 1)} ft run — ridge height above the wall plate is the rise")
        }
    } else styledAnswer { text("Enter the building size.") }

    ToolCard(
        tool = ToolId.RAFTER_FRAMING,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Rafter length is the line length — plumb cut to tail. Subtract half the ridge thickness (¾ in of run) at layout. Stock rounded up to even 2 ft.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Building width / span (ft)", wTxt, { wTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Building length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Roof pitch (x/12)", pitchTxt, { pitchTxt = it }) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Overhang / tail (in)", ohTxt, { ohTxt = it }) }
            Box(Modifier.weight(1f)) { SelectField("Spacing", spOpts, spIdx, { spIdx = it }) }
        }
        BlueprintCanvasBox(760f / 320f) {
            if (w > 0 && l > 0) {
                val run = w.toFloat() / 2f
                val rise = run * (pitch.toFloat() / 12f)
                val sf = sqrt(1f + (pitch.toFloat() / 12f) * (pitch.toFloat() / 12f))
                val len = (run + oh.toFloat()) * sf
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val bx = 90f
                    val by = 260f
                    val s = min(560f / (run + oh.toFloat() + 2f), 200f / (rise + 1f))
                    val rw = (run + oh.toFloat()) * s
                    val rh = rise * s
                    val runPx = run * s
                    drawLine(MastermindColors.Accent, Offset(bx, by), Offset(bx + rw, by - rh), 3f)
                    drawLine(MastermindColors.Muted, Offset(bx, by), Offset(bx + rw, by), 2f)
                    drawLine(
                        MastermindColors.Muted,
                        Offset(bx + runPx, by - rh),
                        Offset(bx + runPx, by),
                        2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                    )
                    val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 17f, true)
                    drawContext.canvas.nativeCanvas.drawText("run ${formatNumber(run.toDouble(), 1)} ft", bx + runPx / 2f, by + 24f, p)
                    drawContext.canvas.nativeCanvas.drawText("rise ${formatNumber(rise.toDouble(), 1)} ft", bx + runPx + 44f, by - rh / 2f, p)
                    withTransform({
                        translate(bx + rw / 2f - 10f, by - rh / 2f - 14f)
                        rotate((-atan2(rh, rw) * 180f / PI.toFloat()), Offset.Zero)
                    }) {
                        drawContext.canvas.nativeCanvas.drawText("rafter ${formatNumber(len.toDouble(), 1)} ft", 0f, 0f, p)
                    }
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun WallSheathingTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("40") }
    var wTxt by rememberSaveable { mutableStateOf("30") }
    var hTxt by rememberSaveable { mutableStateOf("9") }
    var pitchTxt by rememberSaveable { mutableStateOf("6") }

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val h = TapeMeasureParser.parseOrZero(hTxt, true)
    val pitch = TapeMeasureParser.parseOrZero(pitchTxt, false)

    val ans = if (l > 0 && w > 0 && h > 0) {
        val perim = 2.0 * (l + w)
        val rise = (w / 2.0) * (pitch / 12.0)
        val gable = if (pitch > 0) w * rise else 0.0
        val area = perim * h + gable
        val sheets = ceilDiv(area * 1.08, 32.0)
        val wrap = max(1, ceilDiv(area, 850.0))
        styledAnswer {
            text("Wall area ").accent("${formatNumber(area, 0)} sq ft").text(" (gable adds ${formatNumber(gable, 0)})")
            newline().text("• Sheathing: ").alt("$sheets sheets").text(" of 4×8")
            newline().text("• House wrap: ").alt("$wrap rolls").text(" (9×100 ft) · Sheathing nails: about ")
                .alt("${(sheets * 0.9).roundToInt()} lb").text(" of 8d")
        }
    } else styledAnswer { text("Enter the building size.") }

    ToolCard(
        tool = ToolId.WALL_SHEATHING,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "4×8 sheets, openings not deducted (they come back as waste and blocking). House wrap figured on a 9×100 ft roll at ~850 sq ft real coverage.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Building length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Building width (ft)", wTxt, { wTxt = it }, isFeetField = true) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Wall height (ft)", hTxt, { hTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Gable pitch (x/12, 0=none)", pitchTxt, { pitchTxt = it }) }
        }
        BlueprintCanvasBox(760f / 280f) {
            if (l > 0 && w > 0 && h > 0) {
                val rise = (w.toFloat() / 2f) * (pitch.toFloat() / 12f)
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val s = min(620f / l.toFloat(), 170f / h.toFloat())
                    val rw = l.toFloat() * s
                    val rh = h.toFloat() * s
                    val x = (760f - rw) / 2f
                    val y = 210f - rh
                    drawRect(MastermindColors.Accent, Offset(x, y), Size(rw, rh), style = Stroke(3f))
                    val seamClr = MastermindColors.Accent.copy(alpha = 0.35f)
                    var px = x + 4f * s
                    while (px < x + rw - 2f) {
                        drawLine(seamClr, Offset(px, y), Offset(px, y + rh), 1f)
                        px += 4f * s
                    }
                    if (pitch > 0) {
                        val gr = rise * s
                        val gPath = Path().apply {
                            moveTo(x, y)
                            lineTo(x + rw / 2f, y - gr)
                            lineTo(x + rw, y)
                        }
                        drawPath(gPath, MastermindColors.Accent, style = Stroke(3f))
                    }
                    val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 17f, true)
                    drawContext.canvas.nativeCanvas.drawText("$lTxt ft × $hTxt ft wall · sheet seams every 4 ft", 380f, 248f, p)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun SidingSoffitTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("40") }
    var wTxt by rememberSaveable { mutableStateOf("30") }
    var hTxt by rememberSaveable { mutableStateOf("9") }
    var pitchTxt by rememberSaveable { mutableStateOf("6") }
    var winTxt by rememberSaveable { mutableStateOf("12") }
    var doorTxt by rememberSaveable { mutableStateOf("2") }
    var typeIdx by rememberSaveable { mutableIntStateOf(0) }
    var expTxt by rememberSaveable { mutableStateOf("5") }

    val typeOpts = listOf(
        "Vinyl (sold by the square)",
        "Fiber cement lap (6 in board, 5 in exposure)",
        "Wood lap (enter exposure below)"
    )

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val h = TapeMeasureParser.parseOrZero(hTxt, true)
    val pitch = TapeMeasureParser.parseOrZero(pitchTxt, false)
    val win = TapeMeasureParser.parseOrZero(winTxt, false)
    val door = TapeMeasureParser.parseOrZero(doorTxt, false)
    val exp = max(0.5, TapeMeasureParser.parseOrZero(expTxt, false))

    val ans = if (l > 0 && w > 0 && h > 0) {
        val perim = 2.0 * (l + w)
        val rise = (w / 2.0) * (pitch / 12.0)
        val gross = perim * h + (if (pitch > 0) w * rise else 0.0)
        val open = win * 15.0 + door * 21.0
        val net = max(0.0, gross - open)
        val sq = net / 100.0
        val sf2 = sqrt(1.0 + (pitch / 12.0) * (pitch / 12.0))
        val slopeLen = (w / 2.0) * sf2
        val soffit = 2.0 * l
        val fascia = 2.0 * l + 4.0 * slopeLen
        val jch = kotlin.math.ceil((perim + win * 12.0 + door * 20.0) * 1.05).toInt()
        styledAnswer {
            text("Net wall ").accent("${formatNumber(net, 0)} sq ft").text(" = ${formatNumber(sq, 1)} squares (openings ${formatNumber(open, 0)} sq ft out)")
            newline().text("• ")
            if (typeIdx == 0) {
                val bs = sq * 1.05
                text("Vinyl: ").alt("${formatNumber(bs, 1)} squares").text(" to buy ≈ ")
                    .alt("${ceilDiv(bs, 2.0)} boxes").text(" (2 squares a box) · Corner posts: ").bold("4")
                    .text(" · Starter strip: ").bold("${formatNumber(perim, 0)} lin ft")
            } else {
                val e2 = if (typeIdx == 1) 5.0 else exp
                val lf = net / (e2 / 12.0) * 1.10
                text("Lap siding at $e2 in exposure: ").alt("${formatNumber(lf, 0)} lin ft")
                    .text(" ≈ ").alt("${ceilDiv(lf, 12.0)} boards").text(" at 12 ft")
            }
            newline().text("• Soffit: ").alt("${formatNumber(soffit, 0)} sq ft").text(" (12 in eaves) · Fascia: ")
                .alt("${formatNumber(fascia, 0)} lin ft").text(" · J-channel: about ").alt("$jch lin ft")
        }
    } else styledAnswer { text("Enter the building size.") }

    ToolCard(
        tool = ToolId.SIDING_SOFFIT,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Windows figured at 15 sq ft, doors at 21. Vinyl: ~2 squares per box. Soffit figured on a 12 in eave.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Building length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Building width (ft)", wTxt, { wTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Wall height (ft)", hTxt, { hTxt = it }, isFeetField = true) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Gable pitch (x/12)", pitchTxt, { pitchTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Windows", winTxt, { winTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Exterior doors", doorTxt, { doorTxt = it }) }
        }
        InputRow {
            Box(Modifier.weight(1.4f)) { SelectField("Siding type", typeOpts, typeIdx, { typeIdx = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Lap exposure (in)", expTxt, { expTxt = it }) }
        }
        BlueprintCanvasBox(760f / 280f) {
            if (l > 0 && w > 0 && h > 0) {
                val perim = 2.0 * (l + w)
                val rise = (w / 2.0) * (pitch / 12.0)
                val gross = perim * h + (if (pitch > 0) w * rise else 0.0)
                val net = max(0.0, gross - (win * 15.0 + door * 21.0))
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val s = min(620f / l.toFloat(), 170f / h.toFloat())
                    val rw = l.toFloat() * s
                    val rh = h.toFloat() * s
                    val x = (760f - rw) / 2f
                    val y = 210f - rh
                    drawRect(MastermindColors.Accent, Offset(x, y), Size(rw, rh), style = Stroke(3f))
                    val step = max(4f, (5f / 12f) * s * 2f)
                    val lapClr = MastermindColors.Accent.copy(alpha = 0.35f)
                    var py = y + step
                    while (py < y + rh - 2f) {
                        drawLine(lapClr, Offset(x, py), Offset(x + rw, py), 1f)
                        py += step
                    }
                    if (pitch > 0) {
                        val gr = rise.toFloat() * s
                        val gPath = Path().apply {
                            moveTo(x, y)
                            lineTo(x + rw / 2f, y - gr)
                            lineTo(x + rw, y)
                        }
                        drawPath(gPath, MastermindColors.Accent, style = Stroke(3f))
                    }
                    val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 17f, true)
                    drawContext.canvas.nativeCanvas.drawText("lap lines at exposure · net ${formatNumber(net, 0)} sq ft", 380f, 248f, p)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun InsulationTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("40") }
    var wTxt by rememberSaveable { mutableStateOf("30") }
    var hTxt by rememberSaveable { mutableStateOf("9") }
    var winTxt by rememberSaveable { mutableStateOf("12") }
    var doorTxt by rememberSaveable { mutableStateOf("2") }
    var rIdx by rememberSaveable { mutableIntStateOf(1) }

    val rOpts = listOf("R-30", "R-38", "R-49")
    val rVals = listOf(30.0, 38.0, 49.0)

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val h = TapeMeasureParser.parseOrZero(hTxt, true)
    val win = TapeMeasureParser.parseOrZero(winTxt, false)
    val door = TapeMeasureParser.parseOrZero(doorTxt, false)
    val rVal = rVals[rIdx]

    val ans = if (l > 0 && w > 0 && h > 0) {
        val perim = 2.0 * (l + w)
        val net = max(0.0, perim * h - win * 15.0 - door * 21.0)
        val attic = l * w
        val rolls = ceilDiv(net, 40.0)
        val bags = ceilDiv(attic / 23.0 * (rVal / 38.0), 1.0)
        val depth = rVal / 3.5
        styledAnswer {
            text("Walls: ").accent("${formatNumber(net, 0)} sq ft").text(" net → ")
                .alt("$rolls batt rolls").text(" (15 in × 32 ft, ~40 sq ft each)")
            newline().text("• Attic: ").bold("${formatNumber(attic, 0)} sq ft").text(" at R-${rVal.toInt()} ≈ ")
                .bold("${formatNumber(depth, 1)} in").text(" of cellulose → ").alt("$bags bags").text(" blown-in")
            newline().text("• Rim joist / band: ").alt("${formatNumber(perim, 0)} lin ft")
                .text(" — the most-forgotten air leak in the house; foam or cut-and-cobble it")
        }
    } else styledAnswer { text("Enter the building size.") }

    ToolCard(
        tool = ToolId.INSULATION,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Wall batts figured on 15 in rolls covering ~40 sq ft each. Blown-in bags figured for cellulose (~23 sq ft/bag at R-38).",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Building length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Building width (ft)", wTxt, { wTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Wall height (ft)", hTxt, { hTxt = it }, isFeetField = true) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Windows", winTxt, { winTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Exterior doors", doorTxt, { doorTxt = it }) }
            Box(Modifier.weight(1f)) { SelectField("Attic target", rOpts, rIdx, { rIdx = it }) }
        }
        BlueprintCanvasBox(760f / 260f) {
            val depth = rVal / 3.5
            val sc = size.width / 760f
            withTransform({ scale(sc, sc, Offset.Zero) }) {
                val x = 180f
                val y = 40f
                val rw = 400f
                val rh = 150f
                drawRect(MastermindColors.Accent, Offset(x, y), Size(rw, rh), style = Stroke(3f))
                drawRect(MastermindColors.InsulationPink.copy(alpha = 0.35f), Offset(x + 4f, y + 4f), Size(rw - 8f, rh - 8f))
                var px = x + 40f
                while (px < x + rw - 10f) {
                    drawLine(MastermindColors.TimberBrown, Offset(px, y), Offset(px, y + rh), 5f)
                    px += 52f
                }
                val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 16f, true)
                drawContext.canvas.nativeCanvas.drawText("wall section — batts between studs · attic blown to ${formatNumber(depth, 1)} in", 380f, 232f, p)
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun MetalRoofingTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("40") }
    var wTxt by rememberSaveable { mutableStateOf("30") }
    var pitchTxt by rememberSaveable { mutableStateOf("6") }
    var ohTxt by rememberSaveable { mutableStateOf("12") }

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val pitch = TapeMeasureParser.parseOrZero(pitchTxt, false)
    val oh = TapeMeasureParser.parseOrZero(ohTxt, false) / 12.0

    val ans = if (l > 0 && w > 0) {
        val sf = sqrt(1.0 + (pitch / 12.0) * (pitch / 12.0))
        val slopeLen = (w / 2.0 + oh) * sf
        val area = (l + 2.0 * oh) * slopeLen * 2.0
        val perSide = ceilDiv(l + 2.0 * oh, 3.0)
        val panels = perSide * 2
        val screws = kotlin.math.ceil(area * 0.8).toInt()
        val trim = 3.0 * (l + 2.0 * oh) + 4.0 * slopeLen
        val under = max(1, ceilDiv(area, 900.0))
        styledAnswer {
            text("Panels: ").alt("$panels").text(" ($perSide per side), cut to ")
                .alt("${formatNumber(slopeLen, 1)} ft").text(" · Roof area ${formatNumber(area, 0)} sq ft")
            newline().text("• Screws: about ").alt(formatInt(screws)).text(" · Trim (ridge, rake, eave): ")
                .alt("${formatNumber(trim, 0)} lin ft")
            newline().text("• Underlayment: ").alt("$under rolls").text(" · Closure strips: ")
                .bold("${perSide * 4} pieces").text(" (top + bottom, both sides)")
        }
    } else styledAnswer { text("Enter the building size.") }

    ToolCard(
        tool = ToolId.METAL_ROOFING,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Panels figured at 3 ft coverage. Order panels cut to the slope length — eave to ridge, overhang included.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Building length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Building width (ft)", wTxt, { wTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Roof pitch (x/12)", pitchTxt, { pitchTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Eave overhang (in)", ohTxt, { ohTxt = it }) }
        }
        BlueprintCanvasBox(760f / 280f) {
            if (l > 0 && w > 0) {
                val sf = sqrt(1.0 + (pitch / 12.0) * (pitch / 12.0))
                val slopeLen = (w / 2.0 + oh) * sf
                val panels = ceilDiv(l + 2.0 * oh, 3.0) * 2
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val bx = 110f
                    val by = 220f
                    val bw = 420f
                    val bh = min(150f, (pitch.toFloat() / 12f) * 420f * 0.8f)
                    val path = Path().apply {
                        moveTo(bx, by)
                        lineTo(bx + bw / 2f, by - bh)
                        lineTo(bx + bw, by)
                    }
                    drawPath(path, MastermindColors.Accent, style = Stroke(3f))
                    val ribClr = MastermindColors.Accent.copy(alpha = 0.4f)
                    var px = bx + 30f
                    while (px < bx + bw) {
                        val t = kotlin.math.abs(px - (bx + bw / 2f)) / (bw / 2f)
                        val ry = by - bh * (1f - t)
                        drawLine(ribClr, Offset(px, by), Offset(px, ry), 1f)
                        px += 30f
                    }
                    val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 17f, true)
                    drawContext.canvas.nativeCanvas.drawText("$pitchTxt/12 · panels ${formatNumber(slopeLen, 1)} ft long · $panels total", 380f, 258f, p)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun GuttersTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("40") }
    var sidesIdx by rememberSaveable { mutableIntStateOf(0) }

    val sidesOpts = listOf("2 sides (gable roof)", "4 sides (hip roof)")
    val sidesVals = listOf(2, 4)

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val sides = sidesVals[sidesIdx]

    val ans = if (l > 0) {
        val lf = l * sides
        val sections = ceilDiv(lf, 10.0)
        val spouts = max(1, (l / 35.0).roundToInt()) * sides
        val elbows = spouts * 3
        val hangers = ceilDiv(lf, 2.0)
        val caps = sides * 2
        styledAnswer {
            text("Gutter: ").alt("${formatNumber(lf, 0)} lin ft").text(" = ").alt("$sections sections").text(" at 10 ft")
            newline().text("• Downspouts: ").alt("$spouts").text(" · Elbows: ").alt("$elbows").text(" · Splash blocks: ").bold("$spouts")
            newline().text("• Hangers: ").alt("$hangers").text(" (every 2 ft) · End caps: ").bold("$caps")
                .text(" · Sealant: ").bold("${ceilDiv(sections.toDouble(), 6.0)} tubes")
        }
    } else styledAnswer { text("Enter the eave length.") }

    ToolCard(
        tool = ToolId.GUTTERS,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Downspouts figured about every 35 ft of gutter, 3 elbows each (2 at top, 1 at shoe). Hangers every 2 ft. 10 ft gutter sections.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Eave length per side (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1.3f)) { SelectField("Eaves with gutters", sidesOpts, sidesIdx, { sidesIdx = it }) }
        }
        BlueprintCanvasBox(760f / 240f) {
            if (l > 0) {
                val lf = l * sides
                val spouts = max(1, (l / 35.0).roundToInt()) * sides
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    drawRect(MastermindColors.Accent, Offset(130f, 70f), Size(500f, 26f), style = Stroke(3f))
                    for (i in 0 until spouts) {
                        val px = 160f + i * (440f / max(1, spouts - 1))
                        drawLine(MastermindColors.BlueprintBlue, Offset(px, 96f), Offset(px, 170f), 5f)
                    }
                    val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 17f, true)
                    drawContext.canvas.nativeCanvas.drawText("${formatNumber(lf, 0)} ft of gutter · $spouts downspouts", 380f, 216f, p)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun ElectricalLoadTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var sqTxt by rememberSaveable { mutableStateOf("1500") }
    var rangeIdx by rememberSaveable { mutableIntStateOf(0) }
    var dryerIdx by rememberSaveable { mutableIntStateOf(0) }
    var whIdx by rememberSaveable { mutableIntStateOf(0) }
    var acIdx by rememberSaveable { mutableIntStateOf(2) }
    var extraTxt by rememberSaveable { mutableStateOf("0") }

    val yesNo8k = listOf("Yes (8,000 VA)", "No / gas")
    val yesNo5k = listOf("Yes (5,000 VA)", "No / gas")
    val yesNo45 = listOf("Yes (4,500 VA)", "No / gas")
    val acOpts = listOf("No AC", "2 ton", "3 ton", "4 ton", "5 ton")
    val acVals = listOf(0.0, 3400.0, 5100.0, 6800.0, 8500.0)

    val sq = TapeMeasureParser.parseOrZero(sqTxt, false)
    val rg = if (rangeIdx == 0) 8000.0 else 0.0
    val dr = if (dryerIdx == 0) 5000.0 else 0.0
    val wh = if (whIdx == 0) 4500.0 else 0.0
    val ac = acVals[acIdx]
    val ex = TapeMeasureParser.parseOrZero(extraTxt, false)

    val ans = if (sq > 0) {
        val gen = sq * 3.0 + 4500.0
        val genD = min(gen, 3000.0) + max(0.0, gen - 3000.0) * 0.35
        val apps = listOf(rg, dr, wh, ex).filter { it > 0 }
        val appSum = apps.sum()
        val appD = if (apps.size >= 4) appSum * 0.75 else appSum
        val total = genD + appD + ac
        val amps = total / 240.0
        val panel = listOf(100, 125, 150, 200, 225, 400).firstOrNull { it >= amps } ?: 400
        val circuits = ceilDiv(sq * 3.0, 1440.0) + (if (rg > 0) 1 else 0) + (if (dr > 0) 1 else 0) + (if (wh > 0) 1 else 0) + (if (ac > 0) 2 else 0) + 2
        styledAnswer {
            text("Estimated demand ≈ ").accent("${formatInt(total.roundToInt())} VA").text(" → ")
                .alt("${amps.roundToInt()} amps").text(" of demand")
            newline().text("• Service / panel: ").alt("$panel amp").text(" panel is the planning answer")
            if (amps > 110 && panel < 200) text(" — most builders round to 200 for EV and hot-tub headroom")
            newline().text("• Branch circuits: roughly ").alt("$circuits").text(" to lay out (general + dedicated) · General lighting load: ")
                .text("${formatInt(genD.roundToInt())} VA after demand · Appliances: ${formatInt(appD.roundToInt())} VA")
        }
    } else styledAnswer { text("Enter the house size.") }

    ToolCard(
        tool = ToolId.ELECTRICAL_LOAD,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Simplified planning estimate (3 VA/sq ft general lighting + kitchen/laundry + appliance allowances) — not a full NEC 220.42/220.82/220.53 worksheet. A licensed electrician's load calc governs.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("House size (sq ft)", sqTxt, { sqTxt = it }) }
            Box(Modifier.weight(1f)) { SelectField("Electric range", yesNo8k, rangeIdx, { rangeIdx = it }) }
            Box(Modifier.weight(1f)) { SelectField("Electric dryer", yesNo5k, dryerIdx, { dryerIdx = it }) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { SelectField("Electric water heater", yesNo45, whIdx, { whIdx = it }) }
            Box(Modifier.weight(1f)) { SelectField("AC size", acOpts, acIdx, { acIdx = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Other big loads (VA)", extraTxt, { extraTxt = it }) }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun PlumbingDfuTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var wcTxt by rememberSaveable { mutableStateOf("2") }
    var tubTxt by rememberSaveable { mutableStateOf("2") }
    var lavTxt by rememberSaveable { mutableStateOf("3") }
    var kitTxt by rememberSaveable { mutableStateOf("1") }
    var dwTxt by rememberSaveable { mutableStateOf("1") }
    var cwTxt by rememberSaveable { mutableStateOf("1") }

    val wc = TapeMeasureParser.parseOrZero(wcTxt, false)
    val tub = TapeMeasureParser.parseOrZero(tubTxt, false)
    val lav = TapeMeasureParser.parseOrZero(lavTxt, false)
    val kit = TapeMeasureParser.parseOrZero(kitTxt, false)
    val dw = TapeMeasureParser.parseOrZero(dwTxt, false)
    val cw = TapeMeasureParser.parseOrZero(cwTxt, false)

    val dfu = (wc * 3 + tub * 2 + lav * 1 + kit * 2 + dw * 2 + cw * 2).roundToInt()
    val wsfu = wc * 2.2 + tub * 1.4 + lav * 0.7 + kit * 1.4 + dw * 1.4 + cw * 1.4
    val drain = when {
        dfu <= 42 -> "3 in"
        dfu <= 216 -> "4 in"
        dfu <= 480 -> "5 in"
        else -> "6 in"
    }
    val svc = when {
        wsfu <= 12.0 -> "¾ in"
        wsfu <= 40.0 -> "1 in"
        wsfu <= 90.0 -> "1¼ in"
        else -> "1½ in or larger"
    }

    val ans = styledAnswer {
        text("Drainage load: ").accent("$dfu DFU").text(" → building drain ").alt(drain).text(" (planning read)")
        newline().text("• Water load: ").bold("${formatNumber(wsfu, 1)} WSFU").text(" → water service ").alt(svc)
        newline().text("• Branch drains: toilet 3 in · tub/shower 2 in · lav 1½ in · kitchen 2 in · washer 2 in with a standpipe")
    }

    ToolCard(
        tool = ToolId.PLUMBING_DFU,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Private-use fixture units (IPC-style): toilet 3 DFU, tub/shower 2, lav 1, kitchen sink 2, dishwasher 2, washer 2.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Toilets", wcTxt, { wcTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Tubs / showers", tubTxt, { tubTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Sinks / lavs", lavTxt, { lavTxt = it }) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Kitchen sinks", kitTxt, { kitTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Dishwashers", dwTxt, { dwTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Clothes washers", cwTxt, { cwTxt = it }) }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun HvacSizeTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var sqTxt by rememberSaveable { mutableStateOf("1500") }
    var ceilTxt by rememberSaveable { mutableStateOf("9") }
    var zoneIdx by rememberSaveable { mutableIntStateOf(2) }
    var insIdx by rememberSaveable { mutableIntStateOf(1) }

    val zoneOpts = listOf(
        "Very cold (Upper Midwest / New England)",
        "Cold (Midwest / Mid-Atlantic)",
        "Moderate",
        "Warm / hot (South / Southwest)"
    )
    val hfVals = listOf(50.0, 42.0, 32.0, 25.0)
    val cptVals = listOf(700.0, 625.0, 600.0, 525.0)

    val insOpts = listOf("Older / leaky (×1.25)", "Average (×1.0)", "New / tight, modern code (×0.65)")
    val insVals = listOf(1.25, 1.0, 0.65)

    val sq = TapeMeasureParser.parseOrZero(sqTxt, false)
    val ceilH = max(1.0, TapeMeasureParser.parseOrZero(ceilTxt, true))
    val hf = hfVals[zoneIdx]
    val cpt = cptVals[zoneIdx]
    val ins = insVals[insIdx]

    val ans = if (sq > 0) {
        val adj = (ceilH / 8.0) * ins
        val heat = sq * hf * adj
        val tonsRaw = (sq / cpt) * adj
        val tons = max(1.5, (tonsRaw * 2.0).roundToInt() / 2.0)
        val furn = listOf(40000, 60000, 80000, 100000, 120000).firstOrNull { it >= heat }
        styledAnswer {
            text("Heating load ≈ ").accent("${formatInt(heat.roundToInt())} BTU/hr").text(" → ")
            if (furn != null) {
                text("furnace ").alt("${formatInt(furn)} BTU")
                    .text(" class (at 96% AFUE that's ~${(furn * 0.96 / 1000.0).roundToInt()}k delivered)")
            } else {
                warn("exceeds single residential class (>120,000 BTU/hr) — size dual/zoned systems or commercial equipment via Manual J")
            }
            newline().text("• Cooling: ").alt("$tons tons").text(" AC (≈ ${formatInt((tons * 12000).roundToInt())} BTU) · Airflow ≈ ")
                .alt("${formatInt((tons * 400).roundToInt())} CFM")
            newline().text("• If the number lands between residential sizes, the smaller unit usually serves better — long runs beat short blasts")
        }
    } else styledAnswer { text("Enter the house size.") }

    ToolCard(
        tool = ToolId.HVAC_SIZE,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Heating at zone BTU/sq ft, cooling by sq ft/ton, adjusted for ceiling height and tightness. When in doubt, Manual J wins.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("House size (sq ft)", sqTxt, { sqTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Ceiling height (ft)", ceilTxt, { ceilTxt = it }, isFeetField = true) }
        }
        InputRow {
            Box(Modifier.weight(1.2f)) { SelectField("Climate", zoneOpts, zoneIdx, { zoneIdx = it }) }
            Box(Modifier.weight(1.2f)) { SelectField("Insulation & sealing", insOpts, insIdx, { insIdx = it }) }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun SepticTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var brIdx by rememberSaveable { mutableIntStateOf(2) }
    var soilIdx by rememberSaveable { mutableIntStateOf(1) }

    val brOpts = listOf("1", "2", "3", "4", "5", "6")
    val tankSizes = mapOf(1 to 1000, 2 to 1000, 3 to 1000, 4 to 1200, 5 to 1500, 6 to 1750)
    val soilOpts = listOf("Sand — drinks fast", "Loam — average", "Clay — slow")
    val soilRates = listOf(0.8, 0.5, 0.3)

    val br = brIdx + 1
    val rate = soilRates[soilIdx]
    val tank = tankSizes[br] ?: 1000
    val flow = br * 150
    val fieldA = flow / rate
    val trench = ceilDiv(fieldA, 3.0)

    val ans = styledAnswer {
        text("Design flow: ").accent("$flow gal/day").text(" ($br bedrooms)")
        newline().text("• Tank: ").alt("${formatInt(tank)} gallons").text(" (typical minimums by bedroom count)")
        newline().text("• Drain field: ").alt("${formatInt(fieldA.roundToInt())} sq ft").text(" of trench bottom ≈ ")
            .alt("$trench lin ft").text(" of 3 ft wide trench")
    }

    ToolCard(
        tool = ToolId.SEPTIC,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Flow figured at 150 gallons a day per bedroom. Field sized by soil application rate over 3 ft wide trenches. Never skip the perc test.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { SelectField("Bedrooms", brOpts, brIdx, { brIdx = it }) }
            Box(Modifier.weight(1.5f)) { SelectField("Soil", soilOpts, soilIdx, { soilIdx = it }) }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun BudgetEstimatorTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var sqTxt by rememberSaveable { mutableStateOf("1500") }
    var lvlIdx by rememberSaveable { mutableIntStateOf(1) }

    val lvlOpts = listOf(
        "Builder basic — $150/sq ft",
        "Mid-range — $200/sq ft",
        "High finish — $275/sq ft",
        "Custom — $350/sq ft"
    )
    val rates = listOf(150.0, 200.0, 275.0, 350.0)
    val phases = listOf(
        "Site prep & excavation" to 4,
        "Foundation" to 9,
        "Framing & structure" to 18,
        "Roofing" to 5,
        "Exterior finishes" to 6,
        "Windows & doors" to 5,
        "Plumbing" to 6,
        "Electrical" to 5,
        "HVAC" to 6,
        "Insulation" to 2,
        "Drywall" to 5,
        "Interior finishes (floors, cabinets, trim, paint)" to 21,
        "Kitchen & bath fixtures" to 6,
        "Permits & fees" to 2
    )

    val sq = TapeMeasureParser.parseOrZero(sqTxt, false)
    val rate = rates[lvlIdx]
    val money: (Double) -> String = { n -> "$${formatInt(n.roundToInt())}" }

    val ans = if (sq > 0) {
        val total = sq * rate
        styledAnswer {
            text("Build total ≈ ").alt(money(total)).text(" at $${rate.toInt()}/sq ft (range ${money(total * 0.85)} – ${money(total * 1.15)})")
            phases.forEach { (name, pct) ->
                newline().text("• $name: ").bold(money(total * pct / 100.0))
            }
            newline().text("• Contingency (10%, hold it apart): ").alt(money(total * 0.10))
        }
    } else styledAnswer { text("Enter the house size.") }

    ToolCard(
        tool = ToolId.BUDGET_ESTIMATOR,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "2026 national planning ranges — your zip code can swing these 30% either way, and land, well/septic and utility hookups are NOT in this number.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("House size (sq ft)", sqTxt, { sqTxt = it }) }
            Box(Modifier.weight(1.4f)) { SelectField("Finish level", lvlOpts, lvlIdx, { lvlIdx = it }) }
        }
        BlueprintCanvasBox(760f / 430f) {
            if (sq > 0) {
                val total = sq * rate
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val maxP = 21f
                    var yy = 20f
                    val pLabel = makeTextPaint(android.graphics.Color.parseColor("#A8A49A"), 14.5f, false, Paint.Align.LEFT)
                    val pVal = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 14.5f, true, Paint.Align.LEFT)
                    phases.forEach { (name, pct) ->
                        val bw = (pct / maxP) * 330f
                        val shortName = if (name.length > 30) name.take(30) + "…" else name
                        drawContext.canvas.nativeCanvas.drawText(shortName, 16f, yy + 14f, pLabel)
                        drawRect(MastermindColors.Accent, Offset(300f, yy), Size(bw, 16f))
                        drawContext.canvas.nativeCanvas.drawText(money(total * pct / 100.0), 308f + bw, yy + 14f, pVal)
                        yy += 29f
                    }
                }
            }
        }
        AnswerDisplay(ans)
    }
}
