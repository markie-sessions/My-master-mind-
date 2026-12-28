package com.example.ui.calculators

import android.graphics.Paint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import com.example.model.TapeMeasureParser
import com.example.model.ToolId
import com.example.model.ceilDiv
import com.example.model.floorDiv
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
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt
import com.example.ui.components.tr

@Composable
fun ConcreteSlabTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("10") }
    var wTxt by rememberSaveable { mutableStateOf("10") }
    var tTxt by rememberSaveable { mutableStateOf("4") }

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val t = TapeMeasureParser.parseOrZero(tTxt, false)
    val yardsW = (l * w * (t / 12.0)) / 27.0 * 1.10
    val bags80 = ceilDiv(yardsW, 0.60 / 27.0)
    val bags60 = ceilDiv(yardsW, 0.45 / 27.0)

    val ans = if (l > 0 && w > 0 && t > 0) {
        val lbs = bags80 * 80
        val trips = max(1, ceilDiv(lbs.toDouble(), 1500.0))
        styledAnswer {
            text("You need ").accent("${formatNumber(yardsW, 2)} cu yd").text(" of concrete (with waste) — or ")
                .alt("$bags80").text(" 80-lb bags / ").alt("$bags60").text(" 60-lb bags.")
                .newline()
                .text("Hauling the 80s yourself? That's ").bold("${formatInt(lbs)} lbs")
                .text(" — about ").bold("$trips trip${if (trips > 1) "s" else ""}")
                .text(" in a half-ton pickup (~1,500 lb payload). Past a yard or so, ready-mix delivery usually wins.")
        }
    } else styledAnswer { text("Enter the slab size.") }

    ToolCard(
        tool = ToolId.CONCRETE_SLAB,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Includes 10% extra for waste and uneven ground.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Length (ft)", lTxt, { lTxt = it }, isFeetField = true, testTagName = "cL") }
            Box(Modifier.weight(1f)) { TapeMeasureField("Width (ft)", wTxt, { wTxt = it }, isFeetField = true, testTagName = "cW") }
            Box(Modifier.weight(1f)) { TapeMeasureField("Thickness (in)", tTxt, { tTxt = it }, isFeetField = false, testTagName = "cT") }
        }
        BlueprintCanvasBox(760f / 330f) {
            if (l > 0 && w > 0) {
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val s = min(560f / l.toFloat(), 250f / w.toFloat())
                    val rw = l.toFloat() * s
                    val rh = w.toFloat() * s
                    val x = (760f - rw) / 2f
                    val y = 24f
                    drawRect(MastermindColors.Accent, Offset(x, y), Size(rw, rh), style = Stroke(3f))
                    val gridClr = MastermindColors.Accent.copy(alpha = 0.35f)
                    var gx = x + s
                    while (gx < x + rw - 1f) {
                        drawLine(gridClr, Offset(gx, y), Offset(gx, y + rh), 1f)
                        gx += s
                    }
                    var gy = y + s
                    while (gy < y + rh - 1f) {
                        drawLine(gridClr, Offset(x, gy), Offset(x + rw, gy), 1f)
                        gy += s
                    }
                    val pMain = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 20f, true)
                    drawContext.canvas.nativeCanvas.drawText("${formatNumber(l, 1).trimEnd('0').trimEnd('.')} ft", x + rw / 2f, y + rh + 28f, pMain)
                    withTransform({
                        translate(x - 16f, y + rh / 2f)
                        rotate(-90f, Offset.Zero)
                    }) {
                        drawContext.canvas.nativeCanvas.drawText("${formatNumber(w, 1).trimEnd('0').trimEnd('.')} ft", 0f, 0f, pMain)
                    }
                    val pSub = makeTextPaint(android.graphics.Color.parseColor("#A8A49A"), 16f, false)
                    drawContext.canvas.nativeCanvas.drawText("each square = 1 ft · thickness $tTxt in", 380f, 320f, pSub)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun ConcreteWallTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("40") }
    var hTxt by rememberSaveable { mutableStateOf("4") }
    var tTxt by rememberSaveable { mutableStateOf("8") }

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val h = TapeMeasureParser.parseOrZero(hTxt, true)
    val t = TapeMeasureParser.parseOrZero(tTxt, false)
    val yards = (l * h * (t / 12.0)) / 27.0 * 1.10

    val ans = if (l > 0 && h > 0 && t > 0) {
        styledAnswer {
            text("You need ").accent("${formatNumber(yards, 2)} cu yd").text(" of concrete (with waste) for a $lTxt ft × $hTxt ft × $tTxt in wall.")
        }
    } else styledAnswer { text("Enter the wall size.") }

    ToolCard(
        tool = ToolId.CONCRETE_WALL,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Includes 10% extra. Rebar not included — figure separately by your local code.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Height (ft)", hTxt, { hTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Thickness (in)", tTxt, { tTxt = it }, isFeetField = false) }
        }
        BlueprintCanvasBox(760f / 240f) {
            if (l > 0 && h > 0) {
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val s = min(620f / l.toFloat(), 150f / h.toFloat())
                    val rw = l.toFloat() * s
                    val rh = h.toFloat() * s
                    val x = (760f - rw) / 2f
                    val y = 30f
                    drawRect(MastermindColors.Accent.copy(alpha = 0.12f), Offset(x, y), Size(rw, rh))
                    drawRect(MastermindColors.Accent, Offset(x, y), Size(rw, rh), style = Stroke(3f))
                    val step = max(18f, s * 2f)
                    var gx = x + step
                    while (gx < x + rw - 1f) {
                        drawLine(MastermindColors.Accent.copy(alpha = 0.4f), Offset(gx, y), Offset(gx, y + rh), 1f)
                        gx += step
                    }
                    val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 18f, true)
                    drawContext.canvas.nativeCanvas.drawText("$lTxt ft long · $hTxt ft tall · $tTxt in thick", 380f, y + rh + 28f, p)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun BlockWallTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("40") }
    var hTxt by rememberSaveable { mutableStateOf("8") }
    var fillIdx by rememberSaveable { mutableIntStateOf(0) }
    val fillOptions = listOf("No grout fill", "Vertical cores at 32 in o.c.", "Fill every cell")
    val fillFactors = listOf(0.0, 0.3, 1.0)

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val h = TapeMeasureParser.parseOrZero(hTxt, true)
    val fill = fillFactors[fillIdx]

    val ans = if (l > 0 && h > 0) {
        val area = l * h
        val blocks = kotlin.math.ceil(area * 1.125 * 1.05).toInt()
        val mortar = ceilDiv(blocks.toDouble(), 13.0)
        val grout = area * fill * 1.12 / 100.0
        styledAnswer {
            text("Wall area ").bold("${formatNumber(area, 0)} sq ft")
            newline().text("• Blocks: ").alt("$blocks").text(" (8×8×16, with breakage)")
            newline().text("• Mortar: ").alt("$mortar bags").text(" of 80 lb premix")
            if (fill > 0) {
                newline().text("• Grout for cores: ").alt("${formatNumber(grout, 1)} cu yd")
            } else {
                newline().text("• No grout fill figured")
            }
        }
    } else styledAnswer { text("Enter the wall size.") }

    ToolCard(
        tool = ToolId.BLOCK_WALL,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Standard 8×8×16 block with ⅜ in mortar joints — 1.125 blocks per sq ft of wall, plus 5% breakage. Mortar figured on 80 lb premix bags at ~13 blocks a bag.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Wall length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Wall height (ft)", hTxt, { hTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1.3f)) { SelectField("Cell fill", fillOptions, fillIdx, { fillIdx = it }) }
        }
        BlueprintCanvasBox(760f / 280f) {
            if (l > 0 && h > 0) {
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val s = min(620f / l.toFloat(), 170f / h.toFloat())
                    val rw = l.toFloat() * s
                    val rh = h.toFloat() * s
                    val x = (760f - rw) / 2f
                    val y = 200f - rh
                    drawRect(MastermindColors.Accent, Offset(x, y), Size(rw, rh), style = Stroke(3f))
                    val bh = (8f / 12f) * s
                    val bl2 = (16f / 12f) * s
                    val lineClr = MastermindColors.Accent.copy(alpha = 0.35f)
                    var py = y + bh
                    while (py < y + rh - 2f) {
                        drawLine(lineClr, Offset(x, py), Offset(x + rw, py), 1f)
                        py += bh
                    }
                    var px = x + bl2
                    while (px < x + rw - 2f) {
                        drawLine(lineClr, Offset(px, y), Offset(px, y + rh), 1f)
                        px += bl2
                    }
                    val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 17f, true)
                    drawContext.canvas.nativeCanvas.drawText(tr("running bond — courses at 8 in, joints staggered"), 380f, 240f, p)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun RebarGridTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("30") }
    var wTxt by rememberSaveable { mutableStateOf("24") }
    var spaceIdx by rememberSaveable { mutableIntStateOf(1) }
    var sizeIdx by rememberSaveable { mutableIntStateOf(1) }

    val spaceOpts = listOf("12 in o.c.", "18 in o.c.", "24 in o.c.")
    val spaceVals = listOf(12.0, 18.0, 24.0)
    val sizeOpts = listOf("#3 (⅜ in)", "#4 (½ in)", "#5 (⅝ in)")
    val sizeWeights = listOf(0.376, 0.668, 1.043)

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val sp = spaceVals[spaceIdx]
    val bw = sizeWeights[sizeIdx]

    val ans = if (l > 0 && w > 0) {
        val clearL = max(0.0, l - 0.5) // 3 in. clearance each side = 0.5 ft total
        val clearW = max(0.0, w - 0.5)
        val c1 = if (clearW > 0.0) floorDiv(clearW, sp / 12.0) + 1 else 0
        val c2 = if (clearL > 0.0) floorDiv(clearL, sp / 12.0) + 1 else 0
        val lf = c1 * clearL + c2 * clearW
        val sticks = ceilDiv(lf * 1.05, 20.0)
        val lbs = (lf * bw).roundToInt()
        styledAnswer {
            text("Bars: ").alt("${c1 + c2}").text(" total ($c1 one way, $c2 the other) at ${sp.toInt()} in o.c.")
            newline().text("• Clear grid: ${formatNumber(clearL, 1)}×${formatNumber(clearW, 1)} ft (3 in. clear each edge)")
            newline().text("• Total bar: ").alt("${formatNumber(lf, 0)} lin ft").text(" ≈ ").alt("$sticks sticks").text(" at 20 ft (5% lap/cut allowance)")
            newline().text("• Weight: about ").alt("$lbs lb").text(" — matters for the truck, not just the count")
        }
    } else styledAnswer { text("Enter the slab size.") }

    ToolCard(
        tool = ToolId.REBAR_GRID,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Computed on clear slab dimensions (minus 3 in. each edge). Sticks figured at 20 ft with 5% for laps and cuts — verify Class B lap tables for structural slabs. Chairs/dobies are separate.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Slab length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Slab width (ft)", wTxt, { wTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { SelectField("Grid spacing", spaceOpts, spaceIdx, { spaceIdx = it }) }
            Box(Modifier.weight(1f)) { SelectField("Bar size", sizeOpts, sizeIdx, { sizeIdx = it }) }
        }
        BlueprintCanvasBox(760f / 300f) {
            if (l > 0 && w > 0) {
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val s = min(600f / l.toFloat(), 200f / w.toFloat())
                    val rw = l.toFloat() * s
                    val rh = w.toFloat() * s
                    val x = (760f - rw) / 2f
                    val y = 30f
                    drawRect(MastermindColors.Accent, Offset(x, y), Size(rw, rh), style = Stroke(3f))
                    val barClr = MastermindColors.BlueprintBlue.copy(alpha = 0.55f)
                    val inset = min(min(rw, rh) * 0.25f, 0.25f * s) // 3 in. clear edge inset
                    val step = (sp.toFloat() / 12f) * s
                    if (step > 2f && rw > inset * 2f && rh > inset * 2f) {
                        var px = x + inset
                        while (px <= x + rw - inset + 0.5f) {
                            drawLine(barClr, Offset(px, y + inset), Offset(px, y + rh - inset), 1.5f)
                            px += step
                        }
                        var py = y + inset
                        while (py <= y + rh - inset + 0.5f) {
                            drawLine(barClr, Offset(x + inset, py), Offset(x + rw - inset, py), 1.5f)
                            py += step
                        }
                    }
                    val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 17f, true)
                    drawContext.canvas.nativeCanvas.drawText("grid at ${sp.toInt()} in both ways · 3 in clear of all edges", 380f, y + rh + 28f, p)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun FenceRunTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("100") }
    var sTxt by rememberSaveable { mutableStateOf("8") }
    var styleIdx by rememberSaveable { mutableIntStateOf(0) }
    var gapTxt by rememberSaveable { mutableStateOf("0.5") }
    var depthIdx by rememberSaveable { mutableIntStateOf(0) }

    val styleOpts = listOf("Pre-built panels", "Pickets (5.5 in wide)")
    val depthOpts = listOf("24 in — standard", "36 in — frost depth", "42 in — MI frost (MRC R403.1.4)")

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val s = TapeMeasureParser.parseOrZero(sTxt, true)
    val gap = max(0.0, TapeMeasureParser.parseOrZero(gapTxt, false))
    val isPanel = styleIdx == 0

    val ans = if (l > 0 && s > 0) {
        val postWidthIn = 3.5 // actual 4×4 post width
        val sections = ceilDiv(l, s)
        val fullSections = floorDiv(l, s)
        val lastLenFt = (l - fullSections * s).coerceAtLeast(0.0)
        val hasShortLast = lastLenFt > 0.01
        val posts = sections + 1
        val rails = if (isPanel) 0 else sections * 2
        val bagsPerPost = when (depthIdx) {
            2 -> 5
            1 -> 4
            else -> 2
        }
        val bags = posts * bagsPerPost
        val pitchIn = 5.5 + gap
        val fullClearIn = max(0.0, s * 12.0 - postWidthIn)
        val lastClearIn = max(0.0, lastLenFt * 12.0 - postWidthIn)
        val perFullSec = if (fullClearIn > 0.0) max(1, kotlin.math.ceil((fullClearIn - gap) / pitchIn).toInt()) else 0
        val perLastSec = if (hasShortLast && lastClearIn > 0.0) max(1, kotlin.math.ceil((lastClearIn - gap) / pitchIn).toInt()) else 0
        val totalPickets = fullSections * perFullSec + perLastSec
        styledAnswer {
            text("For a $lTxt ft run in $sTxt ft sections: ").accent("$posts posts").text(" · ")
            if (isPanel) {
                alt("$sections panels")
                if (hasShortLast) text(" ($fullSections full + 1 trimmed to ${formatNumber(lastLenFt, 1)} ft)")
                text(" · ").alt("0 loose rails").text(" (rails included in panels)")
            } else {
                alt("$totalPickets pickets")
                if (hasShortLast) {
                    text(" ($fullSections×$perFullSec + $perLastSec on ${formatNumber(lastLenFt, 1)} ft end section)")
                } else {
                    text(" ($perFullSec per section)")
                }
                text(" · ").alt("$rails rails").text(" (2 per section)")
            }
            text(" · ").alt("$bags 50-lb bags")
                .text(" of post concrete — that's ").bold("${formatInt(bags * 50)} lbs").text(" of bags to haul.")
        }
    } else styledAnswer { text("Enter the run length.") }

    ToolCard(
        tool = ToolId.FENCE_RUN,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Posts = sections + 1. Pre-built panels include their own rails (0 extra rails). Pickets deduct 3.5 in. actual 4×4 post width and size the last short section separately. Concrete: 2 bags (24 in), 4 bags (36 in frost), or 5 bags (42 in MI frost, MRC R403.1.4).",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Run length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Section length (ft)", sTxt, { sTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1.3f)) { SelectField("Style", styleOpts, styleIdx, { styleIdx = it }) }
        }
        InputRow {
            if (!isPanel) {
                Box(Modifier.weight(1f)) { TapeMeasureField("Gap between pickets (in)", gapTxt, { gapTxt = it }) }
            }
            Box(Modifier.weight(1.3f)) { SelectField("Post hole depth", depthOpts, depthIdx, { depthIdx = it }) }
        }
        BlueprintCanvasBox(760f / 260f) {
            if (l > 0 && s > 0) {
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val sections = ceilDiv(l, s)
                    val x0 = 40f
                    val x1 = 720f
                    val base = 200f
                    val top = 60f
                    val n = min(sections, 14)
                    val sw = (x1 - x0) / n
                    drawLine(MastermindColors.Muted, Offset(20f, base), Offset(740f, base), 2f)
                    if (isPanel) {
                        val panelClr = MastermindColors.Accent.copy(alpha = 0.22f)
                        for (i in 0 until n) {
                            drawRect(panelClr, Offset(x0 + i * sw + 4f, top + 8f), Size(sw - 8f, base - top - 16f))
                            drawRect(MastermindColors.Accent, Offset(x0 + i * sw + 4f, top + 8f), Size(sw - 8f, base - top - 16f), style = Stroke(2f))
                        }
                    } else {
                        drawLine(MastermindColors.Accent, Offset(x0, top + 34f), Offset(x1, top + 34f), 3f)
                        drawLine(MastermindColors.Accent, Offset(x0, top + 92f), Offset(x1, top + 92f), 3f)
                        val picketClr = MastermindColors.Accent.copy(alpha = 0.35f)
                        for (i in 0 until n) {
                            var px = x0 + i * sw + 5f
                            while (px < x0 + (i + 1) * sw - 6f) {
                                drawRect(picketClr, Offset(px, top + 8f), Size(5f, base - top - 8f))
                                px += 9f
                            }
                        }
                    }
                    for (i in 0..n) {
                        drawRect(MastermindColors.TimberBrown, Offset(x0 + i * sw - 4f, top), Size(8f, base - top))
                    }
                    val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 17f, true)
                    val extra = if (sections > n) " (drawing condensed)" else ""
                    drawContext.canvas.nativeCanvas.drawText("$lTxt ft run · $sections sections$extra (schematic)", 380f, 238f, p)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun MulchGravelTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("20") }
    var wTxt by rememberSaveable { mutableStateOf("4") }
    var dTxt by rememberSaveable { mutableStateOf("3") }
    var matIdx by rememberSaveable { mutableIntStateOf(0) }

    val matOpts = listOf("Mulch (2 cu ft bags)", "Gravel (0.5 cu ft bags)", "Topsoil (1 cu ft bags)")
    val bagVols = listOf(2.0, 0.5, 1.0)

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val d = TapeMeasureParser.parseOrZero(dTxt, false)
    val bag = bagVols[matIdx]

    val ans = if (l > 0 && w > 0 && d > 0) {
        val cuft = l * w * (d / 12.0)
        val yards = cuft / 27.0
        val bags = ceilDiv(cuft, bag)
        styledAnswer {
            text("You need ").accent("${formatNumber(yards, 2)} cu yd").text(" by truck — or ").alt("$bags bags")
                .text(" at $bag cu ft each.")
        }
    } else styledAnswer { text("Enter the bed size.") }

    ToolCard(
        tool = ToolId.MULCH_GRAVEL,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Depth guide: 3 in mulch over fabric, 4 in gravel drives, 2 in topsoil topdress.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Width (ft)", wTxt, { wTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Depth (in)", dTxt, { dTxt = it }) }
            Box(Modifier.weight(1.4f)) { SelectField("Material", matOpts, matIdx, { matIdx = it }) }
        }
        BlueprintCanvasBox(760f / 300f) {
            if (l > 0 && w > 0) {
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val s = min(560f / l.toFloat(), 210f / w.toFloat())
                    val rw = l.toFloat() * s
                    val rh = w.toFloat() * s
                    val x = (760f - rw) / 2f
                    val y = 20f
                    drawRect(MastermindColors.Accent2.copy(alpha = 0.16f), Offset(x, y), Size(rw, rh))
                    drawRect(MastermindColors.Accent2, Offset(x, y), Size(rw, rh), style = Stroke(3f))
                    val rows = max(2, (rh / 16f).roundToInt())
                    val dotClr = MastermindColors.Accent2.copy(alpha = 0.5f)
                    for (r in 0 until rows) {
                        var gx = x + 10f + ((r % 2) * 14f)
                        while (gx < x + rw - 6f) {
                            drawCircle(dotClr, 3.2f, Offset(gx, y + 10f + r * 16f))
                            gx += 28f
                        }
                    }
                    val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 19f, true)
                    drawContext.canvas.nativeCanvas.drawText("$lTxt ft × $wTxt ft · $dTxt in deep", 380f, y + rh + 28f, p)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun SodTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("50") }
    var wTxt by rememberSaveable { mutableStateOf("30") }
    var rollIdx by rememberSaveable { mutableIntStateOf(0) }
    val rollOpts = listOf("Standard roll (10 sq ft)", "Small roll (9 sq ft)")
    val rollVals = listOf(10.0, 9.0)

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val roll = rollVals[rollIdx]

    val ans = if (l > 0 && w > 0) {
        val area = l * w
        val withWaste = area * 1.07
        val rolls = ceilDiv(withWaste, roll)
        val pallets = ceilDiv(withWaste, 450.0)
        styledAnswer {
            text("${formatNumber(area, 0)} sq ft of lawn → order ").accent("${formatNumber(withWaste, 0)} sq ft")
                .text(" with waste = ").alt("$rolls rolls").text(" or ").alt("$pallets pallet${if (pallets > 1) "s" else ""}")
                .text(" (450 sq ft each).")
        }
    } else styledAnswer { text("Enter the yard size.") }

    ToolCard(
        tool = ToolId.SOD,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Pallet figured at 450 sq ft. Includes 7% extra for cuts and edges.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Width (ft)", wTxt, { wTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1.4f)) { SelectField("Roll size", rollOpts, rollIdx, { rollIdx = it }) }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun PaverPatioTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("12") }
    var wTxt by rememberSaveable { mutableStateOf("10") }
    var sizeIdx by rememberSaveable { mutableIntStateOf(0) }
    val sizeOpts = listOf("16×16 in patio stone", "12×12 in patio stone", "Brick paver 4×8 in")
    val sizeVals = listOf(1.78, 1.0, 0.22)

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val ps = sizeVals[sizeIdx]

    val ans = if (l > 0 && w > 0) {
        val area = l * w
        val count = kotlin.math.ceil(area / ps * 1.10).toInt()
        val gravel = (area * (4.0 / 12.0)) / 27.0
        val sand = (area * (1.0 / 12.0)) / 27.0
        styledAnswer {
            accent("$count pavers").text(" for ${formatNumber(area, 0)} sq ft · base: ")
                .alt("${formatNumber(gravel, 2)} cu yd gravel").text(" + ")
                .alt("${formatNumber(sand, 2)} cu yd sand").text(".")
        }
    } else styledAnswer { text("Enter the patio size.") }

    ToolCard(
        tool = ToolId.PAVER_PATIO,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Base: 4 in compacted gravel + 1 in bedding sand. Pavers include 10% for cuts and breakage.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Width (ft)", wTxt, { wTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1.4f)) { SelectField("Paver size", sizeOpts, sizeIdx, { sizeIdx = it }) }
        }
        BlueprintCanvasBox(760f / 300f) {
            if (l > 0 && w > 0) {
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val s = min(560f / l.toFloat(), 210f / w.toFloat())
                    val rw = l.toFloat() * s
                    val rh = w.toFloat() * s
                    val x = (760f - rw) / 2f
                    val y = 20f
                    drawRect(MastermindColors.Accent, Offset(x, y), Size(rw, rh), style = Stroke(2f))
                    val cell = max(14f, sqrt(ps.toFloat()) * s * 0.9f)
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
                    drawContext.canvas.nativeCanvas.drawText("$lTxt ft × $wTxt ft patio", 380f, y + rh + 28f, p)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun ExcavationTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("44") }
    var wTxt by rememberSaveable { mutableStateOf("32") }
    var dTxt by rememberSaveable { mutableStateOf("1") }
    var soilIdx by rememberSaveable { mutableIntStateOf(1) }
    var truckTxt by rememberSaveable { mutableStateOf("12") }

    val soilOpts = listOf("Sand / gravel (swells ~12%)", "Common soil (swells ~25%)", "Clay (swells ~35%)")
    val swells = listOf(1.12, 1.25, 1.35)

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val d = TapeMeasureParser.parseOrZero(dTxt, true)
    val truck = max(1.0, TapeMeasureParser.parseOrZero(truckTxt, false))
    val swell = swells[soilIdx]

    val ans = if (l > 0 && w > 0 && d > 0) {
        val bank = l * w * d / 27.0
        val loose = bank * swell
        val loads = ceilDiv(loose, truck)
        val tons = (bank * 1.35).roundToInt()
        styledAnswer {
            text("In the ground: ").accent("${formatNumber(bank, 1)} cu yd").text(" (bank) · Dug loose: ")
                .alt("${formatNumber(loose, 1)} cu yd").text(" — about $tons tons")
            newline().text("• Truck loads: ").alt("$loads").text(" at ${formatNumber(truck, 0)} cu yd a load")
            newline().text("• What goes back as compacted fill is roughly the bank number — the extra loose dirt is your spoil pile or your haul-away")
        }
    } else styledAnswer { text("Enter the dig size.") }

    ToolCard(
        tool = ToolId.EXCAVATION,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Bank yards are what's in the ground; loose yards are what's on the truck — the difference is swell.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Dig length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Dig width (ft)", wTxt, { wTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Dig depth (ft)", dTxt, { dTxt = it }, isFeetField = true) }
        }
        InputRow {
            Box(Modifier.weight(1.4f)) { SelectField("Soil type", soilOpts, soilIdx, { soilIdx = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Truck size (cu yd)", truckTxt, { truckTxt = it }) }
        }
        BlueprintCanvasBox(760f / 260f) {
            if (l > 0 && w > 0) {
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val s = min(560f / l.toFloat(), 150f / w.toFloat())
                    val rw = l.toFloat() * s
                    val rh = w.toFloat() * s
                    val x = (760f - rw) / 2f
                    val y = 30f
                    drawRect(MastermindColors.Accent, Offset(x, y), Size(rw, rh), style = Stroke(3f))
                    val hatch = MastermindColors.Accent.copy(alpha = 0.3f)
                    var px = x + 10f
                    while (px < x + rw - 4f) {
                        drawLine(hatch, Offset(px, y + rh), Offset(px + 10f, y), 1f)
                        px += 16f
                    }
                    val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 17f, true)
                    drawContext.canvas.nativeCanvas.drawText("$lTxt × $wTxt ft dig, $dTxt ft deep", 380f, y + rh + 30f, p)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun DeckBuilderTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("16") }
    var wTxt by rememberSaveable { mutableStateOf("12") }
    var hTxt by rememberSaveable { mutableStateOf("3") }
    var spaceIdx by rememberSaveable { mutableIntStateOf(0) }
    var footingIdx by rememberSaveable { mutableIntStateOf(1) }

    val spaceOpts = listOf("16 in o.c.", "12 in o.c. (diagonal / composite)", "24 in o.c.")
    val spaceVals = listOf(16.0, 12.0, 24.0)
    val footingOpts = listOf("36 in — standard frost (4 bags)", "42 in — MI frost MRC R403.1.4 (5 bags)")

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val h = TapeMeasureParser.parseOrZero(hTxt, true)
    val sp = spaceVals[spaceIdx]
    val bagsPerHole = if (footingIdx == 1) 5 else 4
    val footingDepthIn = if (footingIdx == 1) 42 else 36

    val ans = if (l > 0 && w > 0) {
        val rows = ceilDiv(w * 12.0, 5.625)
        val boards = kotlin.math.ceil(rows * 1.05).toInt()
        val joists = ceilDiv(l, sp / 12.0) + 1
        val posts = (ceilDiv(l, 6.0) + 1) * 2
        val bags = posts * bagsPerHole
        val screws = rows * joists * 2
        val screwBox = max(1, ceilDiv(screws.toDouble(), 350.0))
        styledAnswer {
            text("Decking: ").alt("$boards boards").text(" at $lTxt ft ($rows rows + waste)")
            newline().text("• Joists: ").alt("$joists").text(" 2×8 at ${sp.toInt()} in o.c., $wTxt ft long · Ledger: ")
                .bold("$lTxt lin ft").text(" · Beams: ").alt("${formatNumber(4 * l, 0)} lin ft").text(" (2 lines, doubled)")
            newline().text("• Posts: ").alt("$posts").text(" 4×4 or 6×6 · Footing concrete: ").alt("$bags bags").text(" of 80 lb ($bagsPerHole a hole, $footingDepthIn in frost)")
            if (h > 2.5) {
                val railLF = l + 2 * w
                val bal = ceilDiv(railLF * 12.0, 5.0)
                newline().text("• Railing (deck over 30 in): ").alt("${formatNumber(railLF, 0)} lin ft")
                    .text(" on 3 sides · ").alt("$bal balusters").text(" (under a 4 in gap, code) · top + mid rail boards: ")
                    .bold("${formatNumber(railLF * 2, 0)} lin ft")
            }
            newline().text("• Deck screws: about ").alt("$screwBox × 5 lb boxes").text(" ($screws screws at 2 per crossing)")
        }
    } else styledAnswer { text("Enter the deck size.") }

    ToolCard(
        tool = ToolId.DECK_BUILDER,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "5/4 decking at 5.5 in wide with a ⅛ in gap. Footings: 12 in holes (42 in Michigan statewide frost depth per MRC R403.1.4 takes 5×80-lb bags). Railing (36 in residential) figured when deck > 30 in high.",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Length along house (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Width out from house (ft)", wTxt, { wTxt = it }, isFeetField = true) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Height above ground (ft)", hTxt, { hTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1.3f)) { SelectField("Joist spacing", spaceOpts, spaceIdx, { spaceIdx = it }) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { SelectField("Footing frost depth", footingOpts, footingIdx, { footingIdx = it }) }
        }
        BlueprintCanvasBox(760f / 330f) {
            if (l > 0 && w > 0) {
                val rows = max(1, ceilDiv(w * 12.0, 5.625))
                val postsHalf = max(2, ceilDiv(l, 6.0) + 1)
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val s = min(640f / l.toFloat(), 240f / w.toFloat())
                    val rw = l.toFloat() * s
                    val rh = w.toFloat() * s
                    val x = (760f - rw) / 2f
                    val y = 30f
                    drawRect(MastermindColors.Accent, Offset(x, y), Size(rw, rh), style = Stroke(3f))
                    val lineClr = MastermindColors.Accent.copy(alpha = 0.45f)
                    val rowPx = rh / rows
                    for (i in 1 until rows) {
                        val py = y + i * rowPx
                        drawLine(lineClr, Offset(x, py), Offset(x + rw, py), 1f)
                    }
                    for (i in 0 until postsHalf) {
                        val px = x + (i.toFloat() / max(1, postsHalf - 1)) * rw
                        drawRect(MastermindColors.TimberBrown, Offset(px - 4f, y + rh * 0.45f - 4f), Size(8f, 8f))
                        drawRect(MastermindColors.TimberBrown, Offset(px - 4f, y + rh - 8f), Size(8f, 8f))
                    }
                    val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 17f, true)
                    drawContext.canvas.nativeCanvas.drawText("$rows board rows · house side at top", 380f, y + rh + 28f, p)
                }
            }
        }
        AnswerDisplay(ans)
    }
}

@Composable
fun DrivewayTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit
) {
    var lTxt by rememberSaveable { mutableStateOf("50") }
    var wTxt by rememberSaveable { mutableStateOf("12") }
    var matIdx by rememberSaveable { mutableIntStateOf(0) }

    val matOpts = listOf("Gravel (4 in deep)", "Concrete (4 in)", "Asphalt (2 in surface)")
    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)

    val ans = if (l > 0 && w > 0) {
        val area = l * w
        styledAnswer {
            text("Driveway area ").bold("${formatNumber(area, 0)} sq ft")
            newline().text("• ")
            when (matIdx) {
                0 -> {
                    val yd = area * (4.0 / 12.0) / 27.0 * 1.10
                    text("Gravel: ").alt("${formatNumber(yd, 1)} cu yd").text(" ≈ ").alt("${formatNumber(yd * 1.35, 1)} tons").text(" at 4 in deep")
                }
                1 -> {
                    val yd = area * (4.0 / 12.0) / 27.0 * 1.10
                    text("Concrete: ").alt("${formatNumber(yd, 1)} cu yd").text(" at 4 in · Forms: ")
                        .bold("${formatNumber(2 * (l + w), 0)} lin ft").text(" of 2×4 · Mesh/rebar grid: see the Rebar tool at 18 in")
                }
                else -> {
                    val tons = area * 2.0 * 12.2 / 2000.0
                    text("Asphalt: ").alt("${formatNumber(tons, 1)} tons").text(" at 2 in compacted · Plus base gravel underneath")
                }
            }
        }
    } else styledAnswer { text("Enter the driveway size.") }

    ToolCard(
        tool = ToolId.DRIVEWAY,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Gravel includes 10% for settling and spread. Asphalt tons at ~110 lb per sq YARD per inch of thickness (≈12 lb per sq ft per inch).",
        onAddToBasket = onAddToBasket
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Width (ft)", wTxt, { wTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1.4f)) { SelectField("Material", matOpts, matIdx, { matIdx = it }) }
        }
        BlueprintCanvasBox(760f / 260f) {
            if (l > 0 && w > 0) {
                val sc = size.width / 760f
                withTransform({ scale(sc, sc, Offset.Zero) }) {
                    val s = min(620f / l.toFloat(), 150f / w.toFloat())
                    val rw = l.toFloat() * s
                    val rh = w.toFloat() * s
                    val x = (760f - rw) / 2f
                    val y = 36f
                    drawRect(MastermindColors.Muted.copy(alpha = 0.25f), Offset(x, y), Size(rw, rh))
                    drawRect(MastermindColors.Accent, Offset(x, y), Size(rw, rh), style = Stroke(3f))
                    val p = makeTextPaint(android.graphics.Color.parseColor("#F2F0EB"), 17f, true)
                    drawContext.canvas.nativeCanvas.drawText("$lTxt × $wTxt ft · ${formatNumber(l * w, 0)} sq ft", 380f, y + rh + 28f, p)
                }
            }
        }
        AnswerDisplay(ans)
    }
}
