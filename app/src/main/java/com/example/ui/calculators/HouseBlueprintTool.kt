package com.example.ui.calculators

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CrewCutSheet
import com.example.model.CutItem
import com.example.model.Localization
import com.example.model.TapeMeasureParser
import com.example.model.ToolId
import com.example.model.ceilDiv
import com.example.model.formatInt
import com.example.model.formatNumber
import com.example.ui.components.AnswerDisplay
import com.example.ui.components.InputRow
import com.example.ui.components.LocalLanguageCode
import com.example.ui.components.LocalPriceBook
import com.example.ui.components.LocalProAccess
import com.example.ui.components.LocalSyncTakeoffToProject
import com.example.ui.components.SelectField
import com.example.ui.components.TapeMeasureField
import com.example.ui.components.ToolCard
import com.example.ui.components.styledAnswer
import com.example.ui.theme.MastermindColors
import com.example.util.PrintAndShare
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt
import com.example.ui.components.tr

private data class HouseStylePreset(
    val id: String,
    val label: String,
    val lengthFt: String,
    val widthFt: String,
    val storiesIdx: Int,
    val ceilFt: String,
    val pitch: String,
    val roofIdx: Int,
    val bedrooms: Int,
    val bathrooms: Int,
    val hasGarage: Boolean,
    val hasPorch: Boolean,
    val hasPatio: Boolean,
    val hasIsland: Boolean
)

private val HOUSE_PRESETS = listOf(
    HouseStylePreset(
        id = "ranch",
        label = "🏡 Open Ranch",
        lengthFt = "44",
        widthFt = "28",
        storiesIdx = 0,
        ceilFt = "9",
        pitch = "6",
        roofIdx = 0,
        bedrooms = 3,
        bathrooms = 2,
        hasGarage = false,
        hasPorch = true,
        hasPatio = true,
        hasIsland = true
    ),
    HouseStylePreset(
        id = "l_garage",
        label = "🚗 L-Shape + Garage",
        lengthFt = "48",
        widthFt = "30",
        storiesIdx = 0,
        ceilFt = "9",
        pitch = "7",
        roofIdx = 1,
        bedrooms = 3,
        bathrooms = 2,
        hasGarage = true,
        hasPorch = true,
        hasPatio = false,
        hasIsland = true
    ),
    HouseStylePreset(
        id = "craftsman",
        label = "🪵 Craftsman 2-Story",
        lengthFt = "40",
        widthFt = "32",
        storiesIdx = 1,
        ceilFt = "9",
        pitch = "8",
        roofIdx = 0,
        bedrooms = 4,
        bathrooms = 3,
        hasGarage = true,
        hasPorch = true,
        hasPatio = true,
        hasIsland = true
    ),
    HouseStylePreset(
        id = "barndo",
        label = "🏚️ Barndominium",
        lengthFt = "60",
        widthFt = "36",
        storiesIdx = 0,
        ceilFt = "10",
        pitch = "4",
        roofIdx = 0,
        bedrooms = 3,
        bathrooms = 2,
        hasGarage = true,
        hasPorch = true,
        hasPatio = true,
        hasIsland = true
    )
)

internal data class HouseBpData(
    val styleLabel: String,
    val L: Double,
    val W: Double,
    val stories: Int,
    val ceilH: Double,
    val wallH: Double,
    val pitch: Double,
    val roof: String,
    val win: Int,
    val door: Int,
    val rise: Double,
    val slopeLen: Double,
    val roofArea: Double,
    val lotL: Double,
    val lotW: Double,
    val setF: Double,
    val bedrooms: Int,
    val bathrooms: Int,
    val hasGarage: Boolean,
    val hasPorch: Boolean,
    val hasPatio: Boolean,
    val hasIsland: Boolean,
    val rows: List<Pair<String, String>>
)

private fun drawHousePlan(c: Canvas, d: HouseBpData) {
    val garageW = if (d.hasGarage) 22f else 0f
    val totalSpanL = d.L.toFloat() + garageW
    val porchExtraW = if (d.hasPorch) 8f else 0f
    val patioExtraW = if (d.hasPatio) 10f else 0f
    val totalSpanW = d.W.toFloat() + porchExtraW + patioExtraW

    val s = min(610f / totalSpanL, 250f / totalSpanW)
    val w = d.L.toFloat() * s
    val h = d.W.toFloat() * s
    val garPx = garageW * s
    val porchPx = porchExtraW * s
    val patioPx = patioExtraW * s

    val x = (760f - (w + garPx)) / 2f
    val y = 44f + patioPx

    // Optional Rear Patio (above top wall)
    if (d.hasPatio) {
        val patW = w * 0.48f
        val patX = x + w * 0.08f
        c.drawRect(patX, y - patioPx, patX + patW, y, fillPaint(BpPaintColors.amberSoft))
        c.drawRect(patX, y - patioPx, patX + patW, y, strokePaint(BpPaintColors.muted, 2f, dashed = true))
        c.drawText(tr("REAR PATIO"), patX + patW / 2f, y - patioPx / 2f + 4f, textPaint(BpPaintColors.ink, 11.5f))
    }

    // Main House Box
    c.drawRect(x, y, x + w, y + h, strokePaint(BpPaintColors.amber, 3f))

    val pWall = strokePaint(BpPaintColors.muted, 2f)
    val pRoom = textPaint(BpPaintColors.ink, 13.5f)
    val pSub = textPaint(BpPaintColors.blue, 11f, bold = false)

    // Left Zone (Living + Kitchen), Right Zone (Bedrooms + Bathrooms)
    val splitX = x + w * 0.50f
    c.drawLine(splitX, y, splitX, y + h, pWall)
    c.drawLine(x, y + h * 0.54f, splitX, y + h * 0.54f, pWall)

    c.drawText(tr("LIVING / GREAT RM"), x + w * 0.25f, y + h * 0.28f, pRoom)
    c.drawText(tr("KITCHEN"), x + w * 0.25f, y + h * 0.70f, pRoom)
    if (d.hasIsland) {
        val islW = (w * 0.50f) * 0.44f
        val islH = max(14f, h * 0.14f)
        val islX = x + (w * 0.25f) - islW / 2f
        val islY = y + h * 0.78f
        c.drawRect(islX, islY, islX + islW, islY + islH, fillPaint(BpPaintColors.blueSoft))
        c.drawRect(islX, islY, islX + islW, islY + islH, strokePaint(BpPaintColors.blue, 2f))
        c.drawText(tr("ISLAND"), islX + islW / 2f, islY + islH * 0.68f, pSub)
    }

    // Dynamic Bedrooms (Top/Mid Right) & Bathrooms (Bottom Right)
    val rightZoneW = w - (splitX - x)
    val bedAreaH = h * 0.64f
    val bathAreaH = h - bedAreaH
    c.drawLine(splitX, y + bedAreaH, x + w, y + bedAreaH, pWall)

    val bedCols = d.bedrooms.coerceIn(1, 5)
    val bedCellW = rightZoneW / bedCols
    for (i in 0 until bedCols) {
        if (i > 0) {
            val bx = splitX + i * bedCellW
            c.drawLine(bx, y, bx, y + bedAreaH, pWall)
        }
        val label = if (i == 0) "PRIMARY" else "BED ${i + 1}"
        c.drawText(label, splitX + (i + 0.5f) * bedCellW, y + bedAreaH * 0.54f, textPaint(BpPaintColors.ink, if (bedCols >= 4) 10.5f else 12.5f))
    }

    val bathCols = d.bathrooms.coerceIn(1, 4)
    val bathCellW = rightZoneW / bathCols
    for (j in 0 until bathCols) {
        if (j > 0) {
            val bx = splitX + j * bathCellW
            c.drawLine(bx, y + bedAreaH, bx, y + h, pWall)
        }
        c.drawText("BATH ${j + 1}", splitX + (j + 0.5f) * bathCellW, y + bedAreaH + bathAreaH * 0.58f, textPaint(BpPaintColors.blue, if (bathCols >= 3) 10f else 12f))
    }

    // Optional Attached 2-Car Garage Wing
    if (d.hasGarage) {
        val gx = x + w
        val gh = min(h, 22f * s)
        val gy = y + h - gh
        c.drawRect(gx, gy, gx + garPx, gy + gh, fillPaint(BpPaintColors.greenSoft))
        c.drawRect(gx, gy, gx + garPx, gy + gh, strokePaint(BpPaintColors.amber, 2.8f))
        c.drawText(tr("2-CAR GARAGE"), gx + garPx / 2f, gy + gh * 0.45f, textPaint(BpPaintColors.ink, 12.5f))
        c.drawText(tr("22×22 ft"), gx + garPx / 2f, gy + gh * 0.62f, pSub)
        // Twin overhead garage door markers along front wall
        val doorPaint = strokePaint(BpPaintColors.green, 4f)
        c.drawLine(gx + garPx * 0.12f, gy + gh, gx + garPx * 0.44f, gy + gh, doorPaint)
        c.drawLine(gx + garPx * 0.56f, gy + gh, gx + garPx * 0.88f, gy + gh, doorPaint)
    }

    // Optional Covered Front Porch
    if (d.hasPorch) {
        val porchW = w * 0.42f
        val porchX = x + w * 0.08f
        c.drawRect(porchX, y + h, porchX + porchW, y + h + porchPx, fillPaint(BpPaintColors.blueSoft))
        c.drawRect(porchX, y + h, porchX + porchW, y + h + porchPx, strokePaint(BpPaintColors.blue, 2f))
        c.drawText(tr("COVERED PORCH"), porchX + porchW / 2f, y + h + porchPx * 0.62f, textPaint(BpPaintColors.ink, 11f))
    }

    // Entry door marker
    c.drawLine(x + w * 0.22f, y + h, x + w * 0.34f, y + h, strokePaint(BpPaintColors.green, 4.5f))
    c.drawText(tr("ENTRY"), x + w * 0.28f, y + h + porchPx + 22f, textPaint(BpPaintColors.green, 12.5f))

    // Window blue ticks along top wall
    val nw = max(2, ceilDiv(d.win.toDouble(), 2.0))
    val pBlue = strokePaint(BpPaintColors.blue, 4f)
    for (i in 0 until nw) {
        val px = (i + 1) * (w / (nw + 1))
        c.drawLine(x + px - 8f, y, x + px + 8f, y, pBlue)
    }

    val pDim = textPaint(BpPaintColors.ink, 15.5f)
    val dimTopY = if (d.hasPatio) y - patioPx - 12f else y - 14f
    c.drawText("${d.L.toInt()} ft${if (d.hasGarage) " + 22' garage" else ""}", x + (w + garPx) / 2f, dimTopY, pDim)
    c.save()
    c.translate(x - 16f, y + h / 2f)
    c.rotate(-90f)
    c.drawText("${d.W.toInt()} ft", 0f, 0f, pDim)
    c.restore()

    c.drawText(
        "${d.styleLabel} · ${d.bedrooms} Bed / ${d.bathrooms} Bath · ${formatNumber(d.L * d.W * d.stories, 0)} sq ft living",
        380f,
        416f,
        textPaint(BpPaintColors.muted, 13.5f, false)
    )
}

private fun drawHouseElev(c: Canvas, d: HouseBpData, lenFt: Double, isEnd: Boolean, drawDoor: Boolean) {
    val sc = min(600f / lenFt.toFloat(), 200f / d.wallH.toFloat())
    val w2 = lenFt.toFloat() * sc
    val h2 = d.wallH.toFloat() * sc
    val gy = 300f
    val x2 = (760f - w2) / 2f
    val top = gy - h2
    c.drawLine(30f, gy, 730f, gy, strokePaint(BpPaintColors.muted, 2f))
    val pAmber = strokePaint(BpPaintColors.amber, 3f)
    c.drawRect(x2, top, x2 + w2, top + h2, pAmber)
    val pStory = strokePaint(BpPaintColors.amberGrid, 1f)
    for (st in 1 until d.stories) {
        val ly = top + (d.ceilH.toFloat() * sc) * st
        c.drawLine(x2, ly, x2 + w2, ly, pStory)
    }
    val rH = (if (isEnd) d.rise.toFloat() else d.rise.toFloat() * 0.45f) * sc
    val roofPath = Path()
    if (isEnd && d.roof == "gable") {
        roofPath.moveTo(x2 - 12f, top)
        roofPath.lineTo(x2 + w2 / 2f, top - rH)
        roofPath.lineTo(x2 + w2 + 12f, top)
    } else if (isEnd) {
        roofPath.moveTo(x2 - 12f, top)
        roofPath.lineTo(x2 + w2 * 0.18f, top - rH)
        roofPath.lineTo(x2 + w2 * 0.82f, top - rH)
        roofPath.lineTo(x2 + w2 + 12f, top)
    } else {
        roofPath.moveTo(x2 - 12f, top)
        roofPath.lineTo(x2 + w2 + 12f, top - min(rH, h2 * 0.4f))
        roofPath.lineTo(x2 + w2 + 12f, top)
        roofPath.close()
    }
    c.drawPath(roofPath, pAmber)
    val nw = if (isEnd) max(1, (d.win / 6.0).roundToInt()) else max(1, (d.win / 3.0).roundToInt())
    val pWinFill = fillPaint(BpPaintColors.blueSoft)
    val pWinStroke = strokePaint(BpPaintColors.blue, 2f)
    for (st in 0 until d.stories) {
        val wy = gy - (st + 0.35f) * (d.ceilH.toFloat() * sc) - 26f
        for (i in 0 until nw) {
            val wx = x2 + (i + 1) * (w2 / (nw + 1)) - 16f
            c.drawRect(wx, wy, wx + 32f, wy + 44f, pWinFill)
            c.drawRect(wx, wy, wx + 32f, wy + 44f, pWinStroke)
        }
    }
    if (drawDoor) {
        c.drawRect(x2 + w2 / 2f - 20f, 300f - 84f, x2 + w2 / 2f + 20f, 300f, fillPaint(BpPaintColors.greenSoft))
        c.drawRect(x2 + w2 / 2f - 20f, 300f - 84f, x2 + w2 / 2f + 20f, 300f, strokePaint(BpPaintColors.green, 2f))
    }
    val ridgeNote = if (isEnd) " · ridge ≈ ${formatNumber(d.wallH + d.rise, 1)} ft" else ""
    c.drawText("${lenFt.toInt()} ft wide · walls ${d.wallH.toInt()} ft$ridgeNote", 380f, 336f, textPaint(BpPaintColors.ink, 16f))
}

private fun drawHouseRoof(c: Canvas, d: HouseBpData) {
    val s = min(620f / d.L.toFloat(), 220f / d.W.toFloat())
    val w = d.L.toFloat() * s
    val h = d.W.toFloat() * s
    val x = (760f - w) / 2f
    val y = 40f
    c.drawRect(x, y, x + w, y + h, strokePaint(BpPaintColors.amber, 3f))
    val pLine = strokePaint(BpPaintColors.amber, 2f)
    if (d.roof == "gable") {
        c.drawLine(x, y + h / 2f, x + w, y + h / 2f, pLine)
    } else {
        val inset = h / 2f
        c.drawLine(x + inset, y + h / 2f, x + w - inset, y + h / 2f, pLine)
        c.drawLine(x, y, x + inset, y + h / 2f, pLine)
        c.drawLine(x + inset, y + h / 2f, x, y + h, pLine)
        c.drawLine(x + w, y, x + w - inset, y + h / 2f, pLine)
        c.drawLine(x + w - inset, y + h / 2f, x + w, y + h, pLine)
    }
    c.drawText(
        "${d.roof} roof · slope length ${formatNumber(d.slopeLen, 1)} ft · ${formatNumber(d.roofArea, 0)} sq ft",
        380f,
        y + h + 30f,
        textPaint(BpPaintColors.ink, 16f)
    )
}

private fun drawHouseSite(c: Canvas, d: HouseBpData) {
    val s = min(660f / d.lotL.toFloat(), 300f / d.lotW.toFloat())
    val w = d.lotL.toFloat() * s
    val h = d.lotW.toFloat() * s
    val x = (760f - w) / 2f
    val y = 30f
    c.drawRect(x, y, x + w, y + h, strokePaint(BpPaintColors.muted, 2f))
    val si = 10f * s
    val sf2 = d.setF.toFloat() * s
    val sr = 25f * s
    c.drawRect(x + si, y + sr, x + w - si, y + h - sf2, strokePaint(BpPaintColors.amberGrid, 2f, dashed = true))
    val garW = if (d.hasGarage) 22f * s else 0f
    val hw = d.L.toFloat() * s
    val hh = d.W.toFloat() * s
    val hx = x + (w - (hw + garW)) / 2f
    val hy = y + h - sf2 - hh
    c.drawRect(hx, hy, hx + hw, hy + hh, fillPaint(BpPaintColors.amberSoft))
    c.drawRect(hx, hy, hx + hw, hy + hh, strokePaint(BpPaintColors.amber, 3f))
    if (d.hasGarage) {
        val gh = min(hh, 22f * s)
        c.drawRect(hx + hw, hy + hh - gh, hx + hw + garW, hy + hh, fillPaint(BpPaintColors.greenSoft))
        c.drawRect(hx + hw, hy + hh - gh, hx + hw + garW, hy + hh, strokePaint(BpPaintColors.green, 2.5f))
        c.drawText(tr("GARAGE"), hx + hw + garW / 2f, hy + hh - gh / 2f + 4f, textPaint(BpPaintColors.ink, 11f))
    }
    c.drawText("HOUSE ${d.L.toInt()}×${d.W.toInt()}", hx + hw / 2f, hy + hh / 2f + 5f, textPaint(BpPaintColors.ink, 15f))
    c.drawText("dashed = buildable area inside setbacks (front ${d.setF.toInt()} ft · sides 10 ft · rear 25 ft)", 380f, y + h + 26f, textPaint(BpPaintColors.muted, 13.5f, false))
    c.drawText(tr("— STREET —"), 380f, y + h + 52f, textPaint(BpPaintColors.ink, 17f))
    c.drawText(tr("N ↑"), x + w - 16f, y - 10f, textPaint(BpPaintColors.ink, 16f))
}

private fun drawHouseFound(c: Canvas, d: HouseBpData) {
    val garL = if (d.hasGarage) 22f else 0f
    val s = min(610f / (d.L.toFloat() + garL), 260f / d.W.toFloat())
    val w = d.L.toFloat() * s
    val h = d.W.toFloat() * s
    val garPx = garL * s
    val x = (760f - (w + garPx)) / 2f
    val y = 36f
    c.drawRect(x, y, x + w, y + h, strokePaint(BpPaintColors.amber, 3f))
    c.drawRect(x + 9f, y + 9f, x + w - 9f, y + h - 9f, strokePaint(BpPaintColors.amberGrid, 2f))
    if (d.hasGarage) {
        val gh = min(h, 22f * s)
        c.drawRect(x + w, y + h - gh, x + w + garPx, y + h, strokePaint(BpPaintColors.green, 2.8f))
        c.drawText(tr("GARAGE SLAB"), x + w + garPx / 2f, y + h - gh / 2f + 4f, textPaint(BpPaintColors.green, 12f))
    }
    val pHatch = strokePaint(BpPaintColors.mutedSoft, 1f)
    var px = x + 14f
    while (px < x + w - 10f) {
        c.drawLine(px, y + h - 9f, px + 10f, y + 9f, pHatch)
        px += 18f
    }
    val pInk = textPaint(BpPaintColors.ink, 15.5f)
    c.drawText(tr("outer line = footing edge (16 in) · inner line = 8 in wall · slab inside"), 380f, y + h + 28f, pInk)
    c.drawText("${d.L.toInt()} ft${if (d.hasGarage) " + 22' garage slab" else ""}", x + (w + garPx) / 2f, y - 14f, pInk)
}

private fun drawHouseSection(c: Canvas, d: HouseBpData) {
    val gy = 320f
    val sc = min(420f / d.W.toFloat(), 210f / (d.wallH + d.rise).toFloat())
    val wPx = d.W.toFloat() * sc
    val x0 = (760f - wPx) / 2f
    val wallPx = d.wallH.toFloat() * sc
    val risePx = d.rise.toFloat() * sc
    c.drawLine(40f, gy, 720f, gy, strokePaint(BpPaintColors.muted, 2f))
    c.drawRect(x0 + wPx / 2f - 34f, gy, x0 + wPx / 2f + 34f, gy + 30f, fillPaint(BpPaintColors.brown))
    val pAmber = strokePaint(BpPaintColors.amber, 3f)
    val wallPath = Path().apply {
        moveTo(x0, gy)
        lineTo(x0, gy - wallPx)
        lineTo(x0 + wPx, gy - wallPx)
        lineTo(x0 + wPx, gy)
    }
    c.drawPath(wallPath, pAmber)
    c.drawLine(x0, gy - 4f, x0 + wPx, gy - 4f, pAmber)
    val roofPath = Path()
    if (d.roof == "gable") {
        roofPath.moveTo(x0 - 12f, gy - wallPx)
        roofPath.lineTo(x0 + wPx / 2f, gy - wallPx - risePx)
        roofPath.lineTo(x0 + wPx + 12f, gy - wallPx)
    } else {
        roofPath.moveTo(x0 - 12f, gy - wallPx)
        roofPath.lineTo(x0 + wPx * 0.2f, gy - wallPx - risePx)
        roofPath.lineTo(x0 + wPx * 0.8f, gy - wallPx - risePx)
        roofPath.lineTo(x0 + wPx + 12f, gy - wallPx)
    }
    c.drawPath(roofPath, pAmber)
    val pFloor = strokePaint(BpPaintColors.amberGrid, 1f)
    for (st in 1 until d.stories) {
        val ly = gy - (d.ceilH.toFloat() * sc) * st
        c.drawLine(x0, ly, x0 + wPx, ly, pFloor)
    }
    val pLeft = textPaint(BpPaintColors.ink, 14f, true, Paint.Align.LEFT)
    c.drawText("ridge ≈ ${formatNumber(d.wallH + d.rise, 1)} ft", x0 + wPx + 18f, gy - wallPx - risePx + 4f, pLeft)
    c.drawText("walls ${d.wallH.toInt()} ft", x0 + wPx + 18f, gy - wallPx / 2f, pLeft)
    c.drawText(tr("slab 4 in on grade"), x0 + wPx + 18f, gy - 2f, pLeft)
    c.drawText(tr("footing — below frost"), x0 + wPx + 18f, gy + 22f, pLeft)
    c.drawText("cut through the ${d.W.toInt()} ft width", 380f, 386f, textPaint(BpPaintColors.ink, 15f))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlueprintHouseTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean
) {
    val context = LocalContext.current
    val pro = LocalProAccess.current
    val priceBook = LocalPriceBook.current
    val syncToProject = LocalSyncTakeoffToProject.current

    var styleIdx by rememberSaveable { mutableIntStateOf(0) }
    var lTxt by rememberSaveable { mutableStateOf("44") }
    var wTxt by rememberSaveable { mutableStateOf("28") }
    var storiesIdx by rememberSaveable { mutableIntStateOf(0) }
    var ceilTxt by rememberSaveable { mutableStateOf("9") }
    var pitchTxt by rememberSaveable { mutableStateOf("6") }
    var roofIdx by rememberSaveable { mutableIntStateOf(0) }
    var winTxt by rememberSaveable { mutableStateOf("14") }
    var doorTxt by rememberSaveable { mutableStateOf("2") }
    var bedrooms by rememberSaveable { mutableIntStateOf(3) }
    var bathrooms by rememberSaveable { mutableIntStateOf(2) }
    var hasGarage by rememberSaveable { mutableStateOf(false) }
    var hasPorch by rememberSaveable { mutableStateOf(true) }
    var hasPatio by rememberSaveable { mutableStateOf(true) }
    var hasIsland by rememberSaveable { mutableStateOf(true) }

    var lotLTxt by rememberSaveable { mutableStateOf("130") }
    var lotWTxt by rememberSaveable { mutableStateOf("90") }
    var setFTxt by rememberSaveable { mutableStateOf("25") }
    var showPacket by rememberSaveable { mutableStateOf(false) }

    val activePreset = HOUSE_PRESETS[styleIdx.coerceIn(0, HOUSE_PRESETS.lastIndex)]
    val storiesOpts = listOf("1 story", "2 stories")
    val roofOpts = listOf("Gable", "Hip")

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val stories = storiesIdx + 1
    val ceilH = max(1.0, TapeMeasureParser.parseOrZero(ceilTxt, true))
    val pitch = TapeMeasureParser.parseOrZero(pitchTxt, false)
    val roof = if (roofIdx == 0) "gable" else "hip"
    val win = TapeMeasureParser.parseOrZero(winTxt, false).toInt()
    val door = TapeMeasureParser.parseOrZero(doorTxt, false).toInt()
    val lotL = max(10.0, TapeMeasureParser.parseOrZero(lotLTxt, true))
    val lotW = max(10.0, TapeMeasureParser.parseOrZero(lotWTxt, true))
    val setF = TapeMeasureParser.parseOrZero(setFTxt, true)

    val valid = l > 0 && w > 0
    val wallH = stories * ceilH
    val p = 2.0 * (l + w)
    val sf = sqrt(1.0 + (pitch / 12.0) * (pitch / 12.0))
    val rise = (w / 2.0) * (pitch / 12.0)
    val gableArea = if (roof == "gable") w * rise else 0.0
    val garagePerim = if (hasGarage) 66.0 else 0.0
    val garageSlabArea = if (hasGarage) 484.0 else 0.0
    val porchArea = if (hasPorch) 160.0 else 0.0
    val patioArea = if (hasPatio) 192.0 else 0.0

    val gross = p * wallH + gableArea + (garagePerim * ceilH)
    val open = win * 15.0 + door * 21.0 + (if (hasGarage) 126.0 else 0.0)
    val net = max(0.0, gross - open)

    val studsPerStory = ceilDiv(p, 16.0 / 12.0) + 8
    val garageStuds = if (hasGarage) ceilDiv(garagePerim, 16.0 / 12.0) + 10 else 0
    val studs = studsPerStory * stories + (win + door) * 2 + garageStuds
    val roomFactor = 1.6 + (bedrooms * 0.25) + (bathrooms * 0.18)
    val partLF = (l + w) * roomFactor * stories
    val partStuds = ceilDiv(partLF, 16.0 / 12.0)
    val plates = p * 3.0 * stories + garagePerim * 3.0 + partLF * 3.0

    val sheath = ceilDiv(gross * 1.08, 32.0)
    val wrap = max(1, ceilDiv(gross, 850.0))
    val slopeLen = (w / 2.0 + 1.0) * sf
    val garageRoofArea = if (hasGarage) 24.0 * (12.0 * sf) * 2.0 else 0.0
    val porchRoofArea = if (hasPorch) 22.0 * 10.0 * sf else 0.0
    val roofArea = (l + 2.0) * slopeLen * 2.0 + garageRoofArea + porchRoofArea
    val squares = roofArea / 100.0
    val bundles = ceilDiv(squares * 1.10 * 3.0, 1.0)
    val under = max(1, ceilDiv(roofArea, 900.0))
    val pairs = ceilDiv(l + (if (hasGarage) 22.0 else 0.0), 16.0 / 12.0) + 1
    val rafterStock = ceilDiv(slopeLen, 2.0) * 2
    val floorsUp = stories - 1
    val joistsF = if (floorsUp > 0) (ceilDiv(l, 16.0 / 12.0) + 1) * floorsUp else 0
    val subSheets = if (floorsUp > 0) ceilDiv(l * w * 1.05, 32.0) * floorsUp else 0

    val slab = ((l * w + garageSlabArea) * (4.0 / 12.0)) / 27.0 * 1.10
    val outdoorSlab = ((porchArea + patioArea) * (4.0 / 12.0)) / 27.0 * 1.10
    val footing = (p + garagePerim) * 0.033 * 1.10
    val sidingSq = net / 100.0
    val battRolls = ceilDiv(net, 40.0)
    val atticBags = ceilDiv(l * w, 23.0)
    val dryArea = p * wallH + partLF * ceilH * 2.0 + l * w * stories + (if (hasGarage) garagePerim * ceilH + garageSlabArea else 0.0)
    val drySheets = ceilDiv(dryArea * 1.10, 32.0)
    val floorSq = l * w * stories * 1.10
    val paintGal = ceilDiv((p * wallH + partLF * ceilH * 2.0) * 2.0, 350.0)
    val interiorDoors = bedrooms + bathrooms + 2
    val bathFixtures = bathrooms * 3 + (if (hasIsland) 2 else 1)

    val livingSqFt = l * w * stories
    val extraBathLow = max(0, bathrooms - 1) * 8500.0
    val extraBathHigh = max(0, bathrooms - 1) * 15000.0
    val garageLow = if (hasGarage) 26500.0 else 0.0
    val garageHigh = if (hasGarage) 41000.0 else 0.0
    val porchLow = if (hasPorch) 5600.0 else 0.0
    val porchHigh = if (hasPorch) 8800.0 else 0.0
    val patioLow = if (hasPatio) 2700.0 else 0.0
    val patioHigh = if (hasPatio) 4600.0 else 0.0
    val islandLow = if (hasIsland) 2500.0 else 0.0
    val islandHigh = if (hasIsland) 6000.0 else 0.0

    val turnkeyLow = livingSqFt * 150.0 + extraBathLow + garageLow + porchLow + patioLow + islandLow
    val turnkeyHigh = livingSqFt * 275.0 + extraBathHigh + garageHigh + porchHigh + patioHigh + islandHigh
    val estMaterialsCost =
        (slab + footing + outdoorSlab) * priceBook.yd +
            (studs + partStuds) * priceBook.stud +
            (plates / 8.0) * priceBook.board +
            (pairs * 2 + joistsF) * (priceBook.board * 2.2) +
            (sheath + subSheets) * priceBook.sheet +
            wrap * priceBook.rollWrap +
            drySheets * priceBook.sheetDry +
            bundles * priceBook.bundle +
            under * priceBook.roll +
            sidingSq * priceBook.square +
            battRolls * priceBook.rollBatt +
            atticBags * 14.0 +
            paintGal * priceBook.gallon +
            floorSq * priceBook.sqFtFinish +
            win * priceBook.window +
            door * priceBook.door +
            interiorDoors * 210.0 +
            (if (hasGarage) 2400.0 else 0.0) +
            bathrooms * 2800.0 +
            (if (hasIsland) 2600.0 else 0.0)

    val rows = buildList {
        add("House configuration" to "${activePreset.label} · $bedrooms Bed / $bathrooms Bath (${formatNumber(livingSqFt, 0)} sq ft)")
        if (valid) {
            add("Live turnkey build range" to "$${formatInt(turnkeyLow.roundToInt())} – $${formatInt(turnkeyHigh.roundToInt())} ($150–$275/sf + add-ons)")
            add("Est. core materials (Price Book)" to "~$${formatInt(estMaterialsCost.roundToInt())} (excludes land, site & labor)")
        }
        add("Foundation — main${if (hasGarage) " + garage" else ""} slab 4 in" to "${formatNumber(slab, 1)} cu yd concrete")
        if (hasPorch || hasPatio) {
            add("Porch & patio concrete (4 in)" to "${formatNumber(outdoorSlab, 1)} cu yd (${if (hasPorch) "front porch " else ""}${if (hasPatio) "+ rear patio" else ""})")
        }
        add("Foundation — perimeter footing" to "${formatNumber(footing, 1)} cu yd concrete")
        add("Wall studs 2×4/2×6, 16 in o.c." to "$studs studs + $partStuds partition studs")
        add("Plates (top + bottom)" to "${formatNumber(plates, 0)} lin ft")
        add("Wall sheathing 4×8" to "$sheath sheets")
        add("House wrap 9×100" to "$wrap rolls")
        add("Rafters" to "${pairs * 2} at $rafterStock ft · ridge ${l.toInt()} lin ft")
        add("Roofing" to "${formatNumber(squares, 1)} squares · $bundles bundles · $under underlayment rolls")
        add("Siding" to "${formatNumber(sidingSq, 1)} squares (net of openings)")
        add("Insulation — wall batts" to "$battRolls rolls · attic blown-in $atticBags bags (R-38)")
        add("Floor systems (upper floors)" to (if (floorsUp > 0) "$joistsF joists · $subSheets subfloor sheets" else "none — slab on grade"))
        add("Drywall 4×8" to "$drySheets sheets")
        add("Flooring" to "${formatNumber(floorSq, 0)} sq ft with waste")
        add("Paint (2 coats, walls)" to "$paintGal gallons")
        add("Windows & doors" to "$win windows · $door exterior doors · $interiorDoors interior doors${if (hasGarage) " + 2 garage doors (9×7)" else ""}")
        add("Plumbing & Kitchen spec" to "$bathFixtures rough-in fixtures ($bathrooms baths)${if (hasIsland) " · Center Kitchen Island included" else ""}")
    }

    val d = HouseBpData(
        styleLabel = activePreset.label,
        L = l,
        W = w,
        stories = stories,
        ceilH = ceilH,
        wallH = wallH,
        pitch = pitch,
        roof = roof,
        win = win,
        door = door,
        rise = rise,
        slopeLen = slopeLen,
        roofArea = roofArea,
        lotL = lotL,
        lotW = lotW,
        setF = setF,
        bedrooms = bedrooms,
        bathrooms = bathrooms,
        hasGarage = hasGarage,
        hasPorch = hasPorch,
        hasPatio = hasPatio,
        hasIsland = hasIsland,
        rows = rows
    )

    val houseSheet = remember(d) {
        val now = System.currentTimeMillis()
        CrewCutSheet(
            id = now,
            title = "${l.toInt()}×${w.toInt()} ${activePreset.label} ($bedrooms BD/$bathrooms BA)",
            sourceTool = "Blueprint Studio — House",
            material = "$stories story · ${ceilH.toInt()} ft ceilings · $roof roof ($pitchTxt/12)",
            instructions = "Walls ${wallH.toInt()} ft (${stories}×${ceilH.toInt()} ft). $bedrooms bedrooms, $bathrooms baths${if (hasGarage) ", 22×22 2-car garage" else ""}${if (hasIsland) ", kitchen island" else ""}. Check window/door rough openings before cutting headers.",
            cuts = listOf(
                CutItem(now + 1, "Wall & Partition Studs (16\" OC)", "${ceilH.toInt()} ft (less plates)", studs + partStuds, "90° Square", "Crown studs same way"),
                CutItem(now + 2, "Floor / Ceiling Joists (${w.toInt()}' span)", "${w.toInt()} ft", (ceilDiv(l, 16.0 / 12.0) + 1) * max(1, stories), "90° Square", "16 in OC"),
                CutItem(now + 3, "Rafters / Slope ($pitchTxt/12)", "${formatNumber(d.slopeLen, 1)} ft", pairs * 2, "Plumb + Seat", "Match overhang tail")
            )
        )
    }

    val ans = if (valid) {
        styledAnswer {
            bold("${activePreset.label} — $lTxt×$wTxt ft · $bedrooms Bed / $bathrooms Bath · $stories stor${if (stories > 1) "ies" else "y"}, $pitchTxt/12 $roof:")
            rows.drop(1).forEach { (k, v) ->
                newline().text("• $k: ").alt(v)
            }
        }
    } else styledAnswer { text("Enter the house size.") }

    ToolCard(
        tool = ToolId.BLUEPRINT_HOUSE,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Pick a style preset, dial in Bedrooms/Bathrooms & add-ons, then sync straight to your Project Basket & Crew Cut List.",
        onAddToBasket = null
    ) {
        Text(tr("1. Choose House Style Preset (tap to apply, customize anything below):"), color = MastermindColors.Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            HOUSE_PRESETS.forEachIndexed { idx, preset ->
                val sel = styleIdx == idx
                OutlinedButton(
                    onClick = {
                        styleIdx = idx
                        lTxt = preset.lengthFt
                        wTxt = preset.widthFt
                        storiesIdx = preset.storiesIdx
                        ceilTxt = preset.ceilFt
                        pitchTxt = preset.pitch
                        roofIdx = preset.roofIdx
                        bedrooms = preset.bedrooms
                        bathrooms = preset.bathrooms
                        hasGarage = preset.hasGarage
                        hasPorch = preset.hasPorch
                        hasPatio = preset.hasPatio
                        hasIsland = preset.hasIsland
                    },
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, if (sel) MastermindColors.Accent else MastermindColors.Line),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (sel) MastermindColors.Accent.copy(alpha = 0.18f) else MastermindColors.InputBg,
                        contentColor = if (sel) MastermindColors.Accent else MastermindColors.Ink
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("house_preset_${preset.id}")
                ) {
                    Text(preset.label, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MastermindColors.InputBg,
                border = BorderStroke(1.dp, MastermindColors.Line),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = { if (bedrooms > 1) bedrooms -= 1 },
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp).testTag("house_bed_minus"),
                        shape = RoundedCornerShape(8.dp)
                    ) { Text("−", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp) }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(tr("BEDROOMS"), color = MastermindColors.Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("$bedrooms", color = MastermindColors.Ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    OutlinedButton(
                        onClick = { if (bedrooms < 5) bedrooms += 1 },
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp).testTag("house_bed_plus"),
                        shape = RoundedCornerShape(8.dp)
                    ) { Text("+", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp) }
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MastermindColors.InputBg,
                border = BorderStroke(1.dp, MastermindColors.Line),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = { if (bathrooms > 1) bathrooms -= 1 },
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp).testTag("house_bath_minus"),
                        shape = RoundedCornerShape(8.dp)
                    ) { Text("−", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp) }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(tr("BATHS"), color = MastermindColors.Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("$bathrooms", color = MastermindColors.Ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    OutlinedButton(
                        onClick = { if (bathrooms < 4) bathrooms += 1 },
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp).testTag("house_bath_plus"),
                        shape = RoundedCornerShape(8.dp)
                    ) { Text("+", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp) }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            listOf(
                Triple("🚗 + 2-Car Garage", hasGarage) { hasGarage = !hasGarage },
                Triple("🏡 + Front Porch", hasPorch) { hasPorch = !hasPorch },
                Triple("☀️ + Rear Patio", hasPatio) { hasPatio = !hasPatio },
                Triple("🏝️ + Kitchen Island", hasIsland) { hasIsland = !hasIsland }
            ).forEachIndexed { idx, (label, active, onClickToggle) ->
                OutlinedButton(
                    onClick = onClickToggle,
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, if (active) MastermindColors.Accent2 else MastermindColors.Line),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (active) MastermindColors.Accent2.copy(alpha = 0.16f) else MastermindColors.InputBg,
                        contentColor = if (active) MastermindColors.Accent2 else MastermindColors.Ink
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("house_addon_$idx")
                ) {
                    Text(if (active) "✓ $label" else label, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Width (ft)", wTxt, { wTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { SelectField("Stories", storiesOpts, storiesIdx, { storiesIdx = it }) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Ceiling/story (ft)", ceilTxt, { ceilTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Roof pitch (x/12)", pitchTxt, { pitchTxt = it }) }
            Box(Modifier.weight(1f)) { SelectField("Roof style", roofOpts, roofIdx, { roofIdx = it }) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Windows", winTxt, { winTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Exterior doors", doorTxt, { doorTxt = it }) }
        }

        if (valid) {
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("house_live_cost_card"),
                shape = RoundedCornerShape(11.dp),
                color = MastermindColors.InputBg,
                border = BorderStroke(1.2.dp, MastermindColors.Accent2.copy(alpha = 0.65f))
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
                    Text(
                        text = "LIVE BLUEPRINT COST RANGE · ${formatNumber(livingSqFt, 0)} SQ FT LIVING",
                        color = MastermindColors.Accent2,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.5.sp,
                        letterSpacing = 0.6.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$${formatInt(turnkeyLow.roundToInt())} – $${formatInt(turnkeyHigh.roundToInt())}",
                        color = MastermindColors.Ink,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 19.sp
                    )
                    Text(
                        text = "Turnkey build ($150–$275/sq ft + garage, baths, porch & island). Core materials w/ your Price Book ≈ $${formatInt(estMaterialsCost.roundToInt())}.",
                        color = MastermindColors.Muted,
                        fontSize = 12.sp,
                        lineHeight = 16.5.sp
                    )
                }
            }

            val headings = listOf(
                "Floor Plan (customizable rooms, garage & island)" to ((760f / 430f) to { c: Canvas -> drawHousePlan(c, d) }),
                "Front Elevation" to ((760f / 360f) to { c: Canvas -> drawHouseElev(c, d, d.L, false, true) }),
                "Back Elevation" to ((760f / 360f) to { c: Canvas -> drawHouseElev(c, d, d.L, false, false) }),
                "Left End Elevation" to ((760f / 360f) to { c: Canvas -> drawHouseElev(c, d, d.W, true, false) }),
                "Right End Elevation" to ((760f / 360f) to { c: Canvas -> drawHouseElev(c, d, d.W, true, false) }),
                "Roof Plan" to ((760f / 330f) to { c: Canvas -> drawHouseRoof(c, d) })
            )
            headings.forEach { (lbl, spec) ->
                Text(lbl, style = MaterialTheme.typography.titleMedium, color = MastermindColors.Ink, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
                NativeBlueprintCanvas(spec.first, zoomTitle = "House — $lbl", drawBlock = spec.second)
            }

            Spacer(modifier = Modifier.height(10.dp))
            InputRow {
                Box(Modifier.weight(1f)) { TapeMeasureField("Lot length (ft)", lotLTxt, { lotLTxt = it }, isFeetField = true) }
                Box(Modifier.weight(1f)) { TapeMeasureField("Lot width (ft)", lotWTxt, { lotWTxt = it }, isFeetField = true) }
                Box(Modifier.weight(1f)) { TapeMeasureField("Front setback (ft)", setFTxt, { setFTxt = it }, isFeetField = true) }
            }

            Text(tr("Site Plan (house on the lot)"), style = MaterialTheme.typography.titleMedium, color = MastermindColors.Ink, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
            NativeBlueprintCanvas(760f / 430f, zoomTitle = "House — Site Plan") { drawHouseSite(it, d) }

            Text(tr("Foundation Plan"), style = MaterialTheme.typography.titleMedium, color = MastermindColors.Ink, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
            NativeBlueprintCanvas(760f / 380f, zoomTitle = "House — Foundation Plan") { drawHouseFound(it, d) }

            Text(tr("Building Section (cut through the house)"), style = MaterialTheme.typography.titleMedium, color = MastermindColors.Ink, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
            NativeBlueprintCanvas(760f / 400f, zoomTitle = "House — Building Section") { drawHouseSection(it, d) }
        }

        AnswerDisplay(ans)

        if (valid && syncToProject != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    val syncLines = listOf(
                        "House Concrete Slab & Footing" to "${formatNumber(slab + footing + outdoorSlab, 1)} cu yd concrete",
                        "House Framing Studs" to "${studs + partStuds} studs + ${formatNumber(plates, 0)} lin ft plates",
                        "Wall Sheathing 4×8" to "$sheath sheets + $wrap house wrap rolls",
                        "Roofing Shingles & Underlayment" to "$bundles bundles (${formatNumber(squares, 1)} sq) + $under rolls",
                        "Drywall 4×8 & Paint" to "$drySheets sheets + $paintGal gal paint",
                        "Flooring (${activePreset.label})" to "${formatNumber(floorSq, 0)} sq ft"
                    )
                    syncToProject("House Blueprint (${l.toInt()}×${w.toInt()})", syncLines, houseSheet)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 50.dp)
                    .testTag("house_sync_basket_btn"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MastermindColors.Accent,
                    contentColor = MastermindColors.AccentDarkInk
                )
            ) {
                Text(tr("🧺 Sync Whole House → Basket & Cut List"), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = { if (valid) showPacket = !showPacket },
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .testTag("house_packet_btn"),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MastermindColors.Accent2,
                contentColor = MastermindColors.Accent2DarkInk
            )
        ) {
            Text(Localization.btn("📋 GENERATE HOUSE BLUEPRINT PACKET", LocalLanguageCode.current), fontWeight = FontWeight.ExtraBold, fontSize = 15.5.sp)
        }

        AnimatedVisibility(visible = showPacket && valid) {
            val today = SimpleDateFormat("MMMM d, yyyy", Locale.US).format(Date())
            val sub = "${activePreset.label} · $bedrooms BD/$bathrooms BA · $stories stor${if (stories > 1) "ies" else "y"} · Walls ${wallH.toInt()} ft · Roof $pitchTxt/12 $roof · Generated $today"
            PacketSurface(
                title = "BLUEPRINT PACKET — ${l.toInt()}×${w.toInt()} House",
                subtitle = sub,
                rows = rows,
                footnote = "Planning takeoff only — verify structure, snow load and code locally before building. My Mastermind · a Mark Richard Sessions project.",
                printButtonText = "🖨️ Print / Save Packet as PDF",
                crewSheet = houseSheet,
                onPrint = { qrB64 ->
                    val imgs = listOf(
                        "Floor Plan" to PrintAndShare.bitmapToBase64Png(760, 430) { drawHousePlan(it, d) },
                        "Front Elevation" to PrintAndShare.bitmapToBase64Png(760, 360) { drawHouseElev(it, d, d.L, false, true) },
                        "Back Elevation" to PrintAndShare.bitmapToBase64Png(760, 360) { drawHouseElev(it, d, d.L, false, false) },
                        "Left End Elevation" to PrintAndShare.bitmapToBase64Png(760, 360) { drawHouseElev(it, d, d.W, true, false) },
                        "Right End Elevation" to PrintAndShare.bitmapToBase64Png(760, 360) { drawHouseElev(it, d, d.W, true, false) },
                        "Roof Plan" to PrintAndShare.bitmapToBase64Png(760, 330) { drawHouseRoof(it, d) },
                        "Site Plan" to PrintAndShare.bitmapToBase64Png(760, 430) { drawHouseSite(it, d) },
                        "Foundation Plan" to PrintAndShare.bitmapToBase64Png(760, 380) { drawHouseFound(it, d) },
                        "Building Section" to PrintAndShare.bitmapToBase64Png(760, 400) { drawHouseSection(it, d) }
                    )
                    val qrHtml = if (qrB64 != null) "<div style='text-align:center;margin:12px 0;'><img style='width:160px;height:160px;background:#fff;padding:6px;border:1px solid #333;' src='data:image/png;base64,$qrB64' /><div style='font-size:11px;color:#555;'>Snap with My Mastermind Crew QR to load cuts &amp; instructions</div></div>" else ""
                    val escSub = PrintAndShare.escapeHtml(sub)
                    val letterhead = PrintAndShare.letterheadHtml(pro.companyProfile, pro.isProUnlocked)
                    val html = """
                        $letterhead
                        <h2>BLUEPRINT PACKET — ${l.toInt()}×${w.toInt()} House</h2>
                        <div class="meta">$escSub</div>
                        ${imgs.joinToString("") { "<h3>${PrintAndShare.escapeHtml(it.first)}</h3><img src='data:image/png;base64,${it.second}' />" }}
                        <h3>Whole-House Materials List</h3>
                        <table>${rows.joinToString("") { "<tr><td>${PrintAndShare.escapeHtml(it.first)}</td><td class='val'>${PrintAndShare.escapeHtml(it.second)}</td></tr>" }}</table>
                        $qrHtml
                        <div class="foot">My Mastermind · a Mark Richard Sessions project.</div>
                    """.trimIndent()
                    PrintAndShare.printHtml(context, "House_Blueprint_Packet", html)
                },
                drawings = listOf(
                    "Floor Plan" to ((760f / 430f) to { c -> drawHousePlan(c, d) }),
                    "Front Elevation" to ((760f / 360f) to { c -> drawHouseElev(c, d, d.L, false, true) }),
                    "Roof Plan" to ((760f / 330f) to { c -> drawHouseRoof(c, d) }),
                    "Site Plan" to ((760f / 430f) to { c -> drawHouseSite(c, d) }),
                    "Foundation Plan" to ((760f / 380f) to { c -> drawHouseFound(c, d) }),
                    "Building Section" to ((760f / 400f) to { c -> drawHouseSection(c, d) })
                )
            )
        }
    }
}
