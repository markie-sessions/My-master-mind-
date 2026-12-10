package com.example.ui.calculators

import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.material3.OutlinedButton
import com.example.model.CrewCutSheet
import com.example.model.CrewQrCodec
import com.example.model.CutItem
import com.example.model.Localization
import com.example.model.TapeMeasureParser
import com.example.model.ToolId
import com.example.model.ceilDiv
import com.example.model.formatInt
import com.example.model.formatNumber
import com.example.ui.components.AnswerDisplay
import com.example.ui.components.BlueprintCanvasBox
import com.example.ui.components.BlueprintZoomDialog
import com.example.ui.components.InputRow
import com.example.ui.components.LocalProAccess
import com.example.ui.components.LocalSendCutSheetToCrewQr
import com.example.ui.components.SelectField
import com.example.ui.components.TapeMeasureField
import com.example.ui.components.ToolCard
import com.example.ui.components.makeTextPaint
import com.example.ui.components.styledAnswer
import com.example.ui.theme.MastermindColors
import com.example.util.PrintAndShare
import com.example.util.QrCodeUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

// Colors for native Canvas drawing (shared between Compose live view & PDF print export)
private object BpPaintColors {
    val amber = android.graphics.Color.parseColor("#E8A33D")
    val amberSoft = android.graphics.Color.argb(46, 232, 163, 61)
    val amberGrid = android.graphics.Color.argb(102, 232, 163, 61)
    val green = android.graphics.Color.parseColor("#4CAF7D")
    val greenSoft = android.graphics.Color.argb(46, 76, 175, 125)
    val greenLawn = android.graphics.Color.argb(26, 76, 175, 125)
    val blue = android.graphics.Color.parseColor("#7EC8E3")
    val blueSoft = android.graphics.Color.argb(64, 126, 200, 227)
    val brown = android.graphics.Color.parseColor("#8A6844")
    val brownBed = android.graphics.Color.argb(140, 138, 104, 68)
    val ink = android.graphics.Color.parseColor("#F2F0EB")
    val muted = android.graphics.Color.parseColor("#A8A49A")
    val mutedSoft = android.graphics.Color.argb(90, 168, 164, 154)
    val bg = android.graphics.Color.parseColor("#14161A")
}

private fun strokePaint(color: Int, width: Float = 3f, dashed: Boolean = false): Paint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        style = Paint.Style.STROKE
        strokeWidth = width
        if (dashed) pathEffect = DashPathEffect(floatArrayOf(10f, 7f), 0f)
    }

private fun fillPaint(color: Int): Paint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        style = Paint.Style.FILL
    }

private fun textPaint(color: Int, size: Float, bold: Boolean = true, align: Paint.Align = Paint.Align.CENTER): Paint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        textSize = size
        typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        textAlign = align
    }

@Composable
private fun NativeBlueprintCanvas(
    aspectRatio: Float,
    zoomTitle: String? = null,
    drawBlock: (Canvas) -> Unit
) {
    val pro = LocalProAccess.current
    var showZoom by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        BlueprintCanvasBox(
            aspectRatio = aspectRatio,
            modifier = if (zoomTitle != null) {
                Modifier.clickable {
                    if (pro.isProUnlocked) showZoom = true else pro.onRequirePro()
                }
            } else {
                Modifier
            }
        ) {
            val sc = size.width / 760f
            withTransform({ scale(sc, sc, Offset.Zero) }) {
                drawBlock(drawContext.canvas.nativeCanvas)
            }
        }
        if (zoomTitle != null) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MastermindColors.Card.copy(alpha = 0.9f),
                border = BorderStroke(
                    1.dp,
                    if (pro.isProUnlocked) MastermindColors.Accent2 else MastermindColors.Accent
                ),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .defaultMinSize(minHeight = 36.dp)
                    .clickable {
                        if (pro.isProUnlocked) showZoom = true else pro.onRequirePro()
                    }
                    .testTag("blueprint_zoom_badge")
            ) {
                Text(
                    text = if (pro.isProUnlocked) "🔍 Zoom 1–6×" else "🔍 Zoom · PRO",
                    color = if (pro.isProUnlocked) MastermindColors.Accent2 else MastermindColors.Accent,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                )
            }
        }
    }

    if (showZoom && zoomTitle != null) {
        BlueprintZoomDialog(
            title = zoomTitle,
            aspectRatio = aspectRatio,
            drawBlock = drawBlock,
            onDismiss = { showZoom = false }
        )
    }
}

@Composable
private fun PacketSurface(
    title: String,
    subtitle: String,
    rows: List<Pair<String, String>>,
    footnote: String,
    printButtonText: String,
    onPrint: (qrBase64: String?) -> Unit,
    crewSheet: CrewCutSheet? = null,
    drawings: List<Pair<String, Pair<Float, (Canvas) -> Unit>>>
) {
    val pro = LocalProAccess.current
    val sendCutSheet = LocalSendCutSheetToCrewQr.current
    var zoomedSpec by remember { mutableStateOf<Pair<String, Pair<Float, (Canvas) -> Unit>>?>(null) }
    val qrBmp = remember(crewSheet) {
        crewSheet?.let { QrCodeUtils.generateQrBitmap(CrewQrCodec.encode(it), 440) }
    }
    val qrB64 = remember(qrBmp) {
        qrBmp?.let { PrintAndShare.qrBitmapToBase64Png(it) }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp),
        shape = RoundedCornerShape(12.dp),
        color = MastermindColors.PaperBg
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            if (pro.isProUnlocked && pro.companyProfile.hasAnyInfo()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, MastermindColors.PaperInk),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            pro.companyProfile.businessName.ifBlank { "Licensed Contractor" },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MastermindColors.PaperInk
                        )
                        val meta = listOfNotNull(
                            pro.companyProfile.phone.takeIf { it.isNotBlank() },
                            pro.companyProfile.emailOrWeb.takeIf { it.isNotBlank() },
                            pro.companyProfile.licenseNumber.takeIf { it.isNotBlank() }?.let { "Lic #$it" }
                        ).joinToString(" · ")
                        if (meta.isNotBlank()) {
                            Text(meta, fontSize = 11.5.sp, color = MastermindColors.PaperMuted)
                        }
                    }
                }
            } else if (!pro.isProUnlocked) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, MastermindColors.Accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clickable { pro.onRequirePro() }
                ) {
                    Text(
                        "🏢 Add your Company Letterhead to this PDF + Pinch-to-Zoom Blueprints · ⭐ Unlock in Pro",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MastermindColors.PaperInk,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Text(title, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = MastermindColors.PaperInk)
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtitle, fontSize = 13.sp, color = MastermindColors.PaperMuted)
            Spacer(modifier = Modifier.height(12.dp))

            drawings.forEach { (label, spec) ->
                Text(label, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MastermindColors.PaperInk)
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(spec.first)
                        .clip(RoundedCornerShape(6.dp))
                        .background(MastermindColors.Bg)
                        .border(1.dp, MastermindColors.PaperMuted.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                        .clickable {
                            if (pro.isProUnlocked) zoomedSpec = label to spec else pro.onRequirePro()
                        }
                ) {
                    androidx.compose.foundation.Canvas(modifier = Modifier.matchParentSize()) {
                        val sc = size.width / 760f
                        withTransform({ scale(sc, sc, Offset.Zero) }) {
                            spec.second(drawContext.canvas.nativeCanvas)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MastermindColors.Card.copy(alpha = 0.88f),
                        border = BorderStroke(
                            1.dp,
                            if (pro.isProUnlocked) MastermindColors.Accent2 else MastermindColors.Accent
                        ),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                    ) {
                        Text(
                            text = if (pro.isProUnlocked) "🔍 Zoom" else "🔍 PRO",
                            color = if (pro.isProUnlocked) MastermindColors.Accent2 else MastermindColors.Accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            zoomedSpec?.let { (zLabel, zSpec) ->
                BlueprintZoomDialog(
                    title = zLabel,
                    aspectRatio = zSpec.first,
                    drawBlock = zSpec.second,
                    onDismiss = { zoomedSpec = null }
                )
            }

            Text("Complete Materials List", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MastermindColors.PaperInk)
            Spacer(modifier = Modifier.height(6.dp))
            rows.forEach { (k, v) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Text(k, modifier = Modifier.weight(1f), fontSize = 14.sp, color = MastermindColors.PaperInk)
                    Text(v, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MastermindColors.PaperInk)
                }
                HorizontalDivider(color = MastermindColors.PaperMuted.copy(alpha = 0.3f))
            }

            if (qrBmp != null && crewSheet != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, MastermindColors.PaperMuted.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            bitmap = qrBmp.asImageBitmap(),
                            contentDescription = "Foreman Crew QR for $title",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(108.dp)
                        )
                        Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                            Text(
                                "📲 FOREMAN CREW QR",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MastermindColors.PaperInk
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                "Have your saw crew snap this QR (on screen or printed paper) with My Mastermind to receive cuts & instructions instantly.",
                                fontSize = 12.sp,
                                color = MastermindColors.PaperMuted,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(footnote, fontSize = 12.sp, color = MastermindColors.PaperMuted)
            Spacer(modifier = Modifier.height(12.dp))
            if (crewSheet != null && sendCutSheet != null) {
                OutlinedButton(
                    onClick = { sendCutSheet(crewSheet) },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.5.dp, MastermindColors.PaperInk)
                ) {
                    Text("📲 Open / Edit Cuts in Crew QR", fontWeight = FontWeight.ExtraBold, color = MastermindColors.PaperInk, fontSize = 15.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            Button(
                onClick = {
                    if (pro.isProUnlocked) onPrint(qrB64) else pro.onRequirePro()
                },
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MastermindColors.PaperInk,
                    contentColor = MastermindColors.PaperBg
                )
            ) {
                Text(
                    text = if (pro.isProUnlocked) printButtonText else "🖨️ Save Blueprint Packet PDF · PRO",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp
                )
            }
        }
    }
}

/* ==================== 1. POLE BUILDING BLUEPRINT STUDIO ==================== */

private data class PoleBpData(
    val L: Double, val W: Double, val H: Double, val SP: Double, val pitch: Double, val door: Double,
    val slopeLen: Double, val rise: Double, val ridge: Double, val baysL: Int, val baysW: Int,
    val posts: Int, val postLen: Int, val trusses: Int, val girtRows: Int, val girtLF: Double,
    val girtBoards: Int, val purlinLF: Double, val purlinBoards: Int, val roofArea: Double,
    val roofPanels: Int, val sidingSheets: Int, val screws: Int, val postConc: Double, val slabYards: Double
)

private fun drawPolePlan(c: Canvas, d: PoleBpData) {
    if (d.L <= 0 || d.W <= 0) return
    val s = min(620f / d.L.toFloat(), 300f / d.W.toFloat())
    val w = d.L.toFloat() * s
    val h = d.W.toFloat() * s
    val x = (760f - w) / 2f
    val y = 46f
    c.drawRect(x, y, x + w, y + h, strokePaint(BpPaintColors.amber, 3f))
    val pBrown = fillPaint(BpPaintColors.brown)
    for (i in 0..d.baysL) {
        val px = x + i * (w / d.baysL)
        c.drawRect(px - 4f, y - 4f, px + 4f, y + 4f, pBrown)
        c.drawRect(px - 4f, y + h - 4f, px + 4f, y + h + 4f, pBrown)
    }
    for (j in 1 until d.baysW) {
        val py = y + j * (h / d.baysW)
        c.drawRect(x - 4f, py - 4f, x + 4f, py + 4f, pBrown)
        c.drawRect(x + w - 4f, py - 4f, x + w + 4f, py + 4f, pBrown)
    }
    if (d.door > 0) {
        val dw = d.door.toFloat() * s
        val dx = x + w / 2f - dw / 2f
        c.drawLine(dx, y + h, dx + dw, y + h, strokePaint(BpPaintColors.bg, 5f))
        c.drawRect(dx, y + h - 6f, dx + dw, y + h, strokePaint(BpPaintColors.green, 2f))
        c.drawText("${d.door.toInt()} ft door", x + w / 2f, y + h + 34f, textPaint(BpPaintColors.green, 16f))
    }
    val pInk = textPaint(BpPaintColors.ink, 18f)
    c.drawText("${d.L.toInt()} ft", x + w / 2f, y - 16f, pInk)
    c.save()
    c.translate(x - 18f, y + h / 2f)
    c.rotate(-90f)
    c.drawText("${d.W.toInt()} ft", 0f, 0f, pInk)
    c.restore()
    c.drawText("posts shown as squares · front (door) side at bottom", 380f, 416f, textPaint(BpPaintColors.muted, 15f, false))
}

private fun drawPoleFront(c: Canvas, d: PoleBpData) {
    if (d.W <= 0 || d.H <= 0) return
    val s = min(560f / d.W.toFloat(), 190f / d.H.toFloat())
    val w = d.W.toFloat() * s
    val hh = d.H.toFloat() * s
    val rr = d.rise.toFloat() * s
    val gx = (760f - w) / 2f
    val gy = 290f - hh
    c.drawLine(30f, 290f, 730f, 290f, strokePaint(BpPaintColors.muted, 2f))
    val pAmber = strokePaint(BpPaintColors.amber, 3f)
    c.drawRect(gx, gy, gx + w, gy + hh, pAmber)
    val roof = Path().apply {
        moveTo(gx - 14f, gy)
        lineTo(380f, gy - rr)
        lineTo(gx + w + 14f, gy)
    }
    c.drawPath(roof, pAmber)
    val pBrown = fillPaint(BpPaintColors.brown)
    for (i in 0..d.baysW) {
        val px = gx + i * (w / d.baysW)
        c.drawRect(px - 4f, gy, px + 4f, gy + hh, pBrown)
    }
    if (d.door > 0) {
        val dw = d.door.toFloat() * s
        val dx = 380f - dw / 2f
        val dh = min(hh * 0.8f, d.door.toFloat() * 0.75f * s + 40f)
        c.drawRect(dx, 290f - dh, dx + dw, 290f, fillPaint(BpPaintColors.greenSoft))
        val pGreen = strokePaint(BpPaintColors.green, 2f)
        c.drawRect(dx, 290f - dh, dx + dw, 290f, pGreen)
        c.drawLine(380f, 290f - dh, 380f, 290f, pGreen)
    }
    c.drawText(
        "eave ${d.H.toInt()} ft · ridge ${formatNumber(d.ridge, 1)} ft · ${d.pitch.toInt()}/12 pitch",
        380f, 326f, textPaint(BpPaintColors.ink, 17f)
    )
}

private fun drawPoleSide(c: Canvas, d: PoleBpData) {
    if (d.L <= 0 || d.H <= 0) return
    val s = min(620f / d.L.toFloat(), 190f / d.H.toFloat())
    val w = d.L.toFloat() * s
    val sh2 = d.H.toFloat() * s
    val gy2 = 270f - sh2
    val sx = (760f - w) / 2f
    c.drawLine(30f, 270f, 730f, 270f, strokePaint(BpPaintColors.muted, 2f))
    val pAmber = strokePaint(BpPaintColors.amber, 3f)
    c.drawRect(sx, gy2, sx + w, gy2 + sh2, pAmber)
    c.drawLine(sx - 14f, gy2, sx + w + 14f, gy2, pAmber)
    val pBrown = fillPaint(BpPaintColors.brown)
    for (i in 0..d.baysL) {
        val px = sx + i * (w / d.baysL)
        c.drawRect(px - 4f, gy2, px + 4f, gy2 + sh2, pBrown)
    }
    c.drawText("${d.L.toInt()} ft long · posts every ${d.SP.toInt()} ft", 380f, 306f, textPaint(BpPaintColors.ink, 17f))
}

private fun drawPoleRoof(c: Canvas, d: PoleBpData) {
    if (d.L <= 0 || d.W <= 0) return
    val s = min(620f / d.L.toFloat(), 230f / d.W.toFloat())
    val w = d.L.toFloat() * s
    val h = d.W.toFloat() * s
    val x = (760f - w) / 2f
    val y = 36f
    c.drawRect(x, y, x + w, y + h, strokePaint(BpPaintColors.amber, 3f))
    c.drawLine(x, y + h / 2f, x + w, y + h / 2f, strokePaint(BpPaintColors.amber, 2f))
    val pGrid = strokePaint(BpPaintColors.amberGrid, 1f)
    var px = x + 3f * s
    while (px < x + w - 2f) {
        c.drawLine(px, y, px, y + h, pGrid)
        px += 3f * s
    }
    c.drawText(
        "ridge down the middle · panel seams every 3 ft · slope length ${formatNumber(d.slopeLen, 1)} ft",
        380f, y + h + 30f, textPaint(BpPaintColors.ink, 17f)
    )
}

@Composable
fun BlueprintPoleBuildingTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean
) {
    val context = LocalContext.current
    val pro = LocalProAccess.current
    var lTxt by rememberSaveable { mutableStateOf("40") }
    var wTxt by rememberSaveable { mutableStateOf("30") }
    var hTxt by rememberSaveable { mutableStateOf("12") }
    var spIdx by rememberSaveable { mutableIntStateOf(0) }
    var pitchTxt by rememberSaveable { mutableStateOf("4") }
    var doorTxt by rememberSaveable { mutableStateOf("12") }
    var showPacket by rememberSaveable { mutableStateOf(false) }

    val spOpts = listOf("8 ft", "10 ft", "12 ft")
    val spVals = listOf(8.0, 10.0, 12.0)

    val l = TapeMeasureParser.parseOrZero(lTxt, true)
    val w = TapeMeasureParser.parseOrZero(wTxt, true)
    val h = TapeMeasureParser.parseOrZero(hTxt, true)
    val sp = spVals[spIdx]
    val pitch = TapeMeasureParser.parseOrZero(pitchTxt, false)
    val door = TapeMeasureParser.parseOrZero(doorTxt, true)

    val valid = l > 0 && w > 0 && h > 0
    val slopeF = sqrt(1.0 + (pitch / 12.0) * (pitch / 12.0))
    val slopeLen = (w / 2.0) * slopeF
    val rise = (w / 2.0) * (pitch / 12.0)
    val ridge = h + rise
    val baysL = if (valid) max(1, ceilDiv(l, sp)) else 1
    val baysW = if (valid) max(1, ceilDiv(w, sp)) else 1
    val posts = 2 * (baysL + 1) + 2 * (baysW - 1)
    val postLen = ceilDiv(h + 4.0, 2.0) * 2
    val trusses = baysL + 1
    val girtRows = max(2, (h / 2.0).roundToInt())
    val girtLF = 2.0 * (l + w) * girtRows
    val girtBoards = ceilDiv(girtLF, sp)
    val purlinRows = ceilDiv(slopeLen, 2.0) + 1
    val purlinLF = purlinRows * l * 2.0
    val purlinBoards = ceilDiv(purlinLF, sp)
    val roofArea = 2.0 * l * slopeLen
    val roofPanels = ceilDiv(l, 3.0) * 2
    val wallArea = 2.0 * (l + w) * h + w * rise
    val sidingSheets = ceilDiv(2.0 * (l + w), 3.0)
    val screws = ((roofArea + wallArea) * 1.05).roundToInt()
    val postConc = posts * 0.10
    val slabYards = (l * w * (4.0 / 12.0)) / 27.0 * 1.10

    val data = PoleBpData(
        l, w, h, sp, pitch, door, slopeLen, rise, ridge, baysL, baysW,
        posts, postLen, trusses, girtRows, girtLF, girtBoards, purlinLF, purlinBoards,
        roofArea, roofPanels, sidingSheets, screws, postConc, slabYards
    )

    val ans = if (valid) {
        styledAnswer {
            bold("Materials list — $lTxt×$wTxt ft, $hTxt ft eaves, $pitchTxt/12 pitch (ridge at ${formatNumber(ridge, 1)} ft):")
            newline().text("• ").bold("$posts").text(" 6×6 posts, $postLen ft (set 4 ft deep) · ")
                .alt("$trusses engineered trusses").text(" at ${sp.toInt()} ft spacing")
            newline().text("• Girts: ").alt("${formatNumber(girtLF, 0)} linear ft").text(" of 2×6 ($girtRows rows) · Purlins: ")
                .alt("${formatNumber(purlinLF, 0)} linear ft").text(" of 2×4")
            newline().text("• Roof metal: ").alt("$roofPanels panels").text(", ${formatNumber(slopeLen, 1)} ft long (${formatNumber(roofArea, 0)} sq ft) · Siding: ")
                .alt("$sidingSheets sheets").text(", $hTxt ft long")
            newline().text("• Screws: about ").alt(formatInt(screws)).text(" · Post concrete: about ")
                .alt("${formatNumber(postConc, 1)} cu yd").text(" · Optional slab: ")
                .alt("${formatNumber(slabYards, 1)} cu yd").text(" at 4 in")
        }
    } else styledAnswer { text("Enter the building size.") }

    val packetRows = listOf(
        "6×6 posts, $postLen ft" to "$posts posts",
        "Engineered trusses (${sp.toInt()} ft spacing)" to "$trusses trusses",
        "2×6 girts ($girtRows rows)" to "${formatNumber(girtLF, 0)} lin ft ≈ $girtBoards boards at ${sp.toInt()} ft",
        "2×4 purlins" to "${formatNumber(purlinLF, 0)} lin ft ≈ $purlinBoards boards at ${sp.toInt()} ft",
        "Roof metal panels, ${formatNumber(slopeLen, 1)} ft long" to "$roofPanels panels (${formatNumber(roofArea, 0)} sq ft)",
        "Siding sheets, $hTxt ft long" to "$sidingSheets sheets",
        "Metal screws" to "≈ ${formatInt(screws)}",
        "Post concrete" to "≈ ${formatNumber(postConc, 1)} cu yd",
        "Floor slab (optional, 4 in)" to "≈ ${formatNumber(slabYards, 1)} cu yd"
    )

    ToolCard(
        tool = ToolId.BLUEPRINT_POLE_BARN,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        noteText = "Materials are a planning list: posts set 4 ft deep, girts every 2 ft, purlins every 2 ft up the slope, metal in 3-ft coverage.",
        onAddToBasket = null
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Length (ft)", lTxt, { lTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Width (ft)", wTxt, { wTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Eave height (ft)", hTxt, { hTxt = it }, isFeetField = true) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { SelectField("Post spacing (ft)", spOpts, spIdx, { spIdx = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Roof pitch (x/12)", pitchTxt, { pitchTxt = it }) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Front door (ft wide)", doorTxt, { doorTxt = it }, isFeetField = true) }
        }

        if (valid) {
            Text("Floor Plan (top view)", style = MaterialTheme.typography.titleMedium, color = MastermindColors.Ink, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
            NativeBlueprintCanvas(760f / 430f, zoomTitle = "Pole Building — Floor Plan") { drawPolePlan(it, data) }

            Text("Front Elevation (gable end)", style = MaterialTheme.typography.titleMedium, color = MastermindColors.Ink, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
            NativeBlueprintCanvas(760f / 360f, zoomTitle = "Pole Building — Front Elevation") { drawPoleFront(it, data) }

            Text("Side Elevation", style = MaterialTheme.typography.titleMedium, color = MastermindColors.Ink, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
            NativeBlueprintCanvas(760f / 330f, zoomTitle = "Pole Building — Side Elevation") { drawPoleSide(it, data) }

            Text("Roof Plan", style = MaterialTheme.typography.titleMedium, color = MastermindColors.Ink, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
            NativeBlueprintCanvas(760f / 330f, zoomTitle = "Pole Building — Roof Plan") { drawPoleRoof(it, data) }
        }

        AnswerDisplay(ans)

        Spacer(modifier = Modifier.height(14.dp))
        Button(
            onClick = { if (valid) showPacket = !showPacket },
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MastermindColors.Accent2,
                contentColor = MastermindColors.Accent2DarkInk
            )
        ) {
            Text(Localization.btn("📋 GENERATE FULL BLUEPRINT PACKET", isSpanish), fontWeight = FontWeight.ExtraBold, fontSize = 15.5.sp)
        }

        AnimatedVisibility(visible = showPacket && valid) {
            val today = SimpleDateFormat("MMMM d, yyyy", Locale.US).format(Date())
            val sub = "Eaves $hTxt ft · Ridge ${formatNumber(ridge, 1)} ft · Roof $pitchTxt/12 · Posts at ${sp.toInt()} ft" +
                (if (door > 0) " · Front door $doorTxt ft" else "") +
                " · Generated $today with My Mastermind"
            val poleSheet = androidx.compose.runtime.remember(data, sub) {
                val now = System.currentTimeMillis()
                CrewCutSheet(
                    id = now,
                    title = "${l.toInt()}×${w.toInt()} Pole Building",
                    sourceTool = "Blueprint Studio — Pole Building",
                    material = "Posts ${data.postLen}' · ${data.trusses} trusses · ${data.roofPanels} roof panels",
                    instructions = "Bay spacing ${sp.toInt()} ft OC. Set posts plumb, level girts at 24\" OC, purlins 24\" OC. Front door ${doorTxt} ft centered.",
                    cuts = listOf(
                        CutItem(now + 1, "6×6 Pressure-Treated Posts", "${data.postLen} ft (set 4' deep)", data.posts, "90° Square", "Check frost depth"),
                        CutItem(now + 2, "Wall Girts (2×6×12')", "12 ft bays", data.girtBoards, "90° Square", "24 in OC rows"),
                        CutItem(now + 3, "Roof Purlins (2×4×12')", "12 ft", data.purlinBoards, "90° Square", "24 in OC"),
                        CutItem(now + 4, "Roof Metal Panels", "${formatNumber(slopeLen, 1)} ft slope", data.roofPanels, "Check Spec", "Overlap 1 rib")
                    )
                )
            }
            PacketSurface(
                title = "BLUEPRINT PACKET — ${l.toInt()}×${w.toInt()} Pole Building",
                subtitle = sub,
                rows = packetRows,
                footnote = "Openings not deducted from siding. Trusses are engineered — order, don't site-build. My Mastermind · a Mark Richard Sessions project.",
                printButtonText = "🖨️ Print / Save Packet as PDF",
                crewSheet = poleSheet,
                onPrint = { qrB64 ->
                    val img1 = PrintAndShare.bitmapToBase64Png(760, 430) { drawPolePlan(it, data) }
                    val img2 = PrintAndShare.bitmapToBase64Png(760, 360) { drawPoleFront(it, data) }
                    val img3 = PrintAndShare.bitmapToBase64Png(760, 330) { drawPoleSide(it, data) }
                    val img4 = PrintAndShare.bitmapToBase64Png(760, 330) { drawPoleRoof(it, data) }
                    val qrHtml = if (qrB64 != null) "<div style='text-align:center;margin:12px 0;'><img style='width:160px;height:160px;background:#fff;padding:6px;border:1px solid #333;' src='data:image/png;base64,$qrB64' /><div style='font-size:11px;color:#555;'>Snap with My Mastermind Crew QR to load cuts &amp; instructions</div></div>" else ""
                    val escSub = PrintAndShare.escapeHtml(sub)
                    val letterhead = PrintAndShare.letterheadHtml(pro.companyProfile, pro.isProUnlocked)
                    val html = """
                        $letterhead
                        <h2>BLUEPRINT PACKET — ${l.toInt()}×${w.toInt()} Pole Building</h2>
                        <div class="meta">$escSub</div>
                        <h3>Floor Plan</h3><img src="data:image/png;base64,$img1" />
                        <h3>Front Elevation</h3><img src="data:image/png;base64,$img2" />
                        <h3>Side Elevation</h3><img src="data:image/png;base64,$img3" />
                        <h3>Roof Plan</h3><img src="data:image/png;base64,$img4" />
                        <h3>Complete Materials List</h3>
                        <table>${packetRows.joinToString("") { "<tr><td>${PrintAndShare.escapeHtml(it.first)}</td><td class='val'>${PrintAndShare.escapeHtml(it.second)}</td></tr>" }}</table>
                        $qrHtml
                        <div class="foot">My Mastermind · a Mark Richard Sessions project.</div>
                    """.trimIndent()
                    PrintAndShare.printHtml(context, "Pole_Building_Blueprint", html)
                },
                drawings = listOf(
                    "Floor Plan" to ((760f / 430f) to { c -> drawPolePlan(c, data) }),
                    "Front Elevation" to ((760f / 360f) to { c -> drawPoleFront(c, data) }),
                    "Side Elevation" to ((760f / 330f) to { c -> drawPoleSide(c, data) }),
                    "Roof Plan" to ((760f / 330f) to { c -> drawPoleRoof(c, data) })
                )
            )
        }
    }
}

/* ==================== 2. HOUSE BLUEPRINT STUDIO ==================== */

private data class HouseBpData(
    val L: Double, val W: Double, val stories: Int, val ceilH: Double, val wallH: Double,
    val pitch: Double, val roof: String, val win: Int, val door: Int,
    val rise: Double, val slopeLen: Double, val roofArea: Double,
    val lotL: Double, val lotW: Double, val setF: Double,
    val rows: List<Pair<String, String>>
)

private fun drawHousePlan(c: Canvas, d: HouseBpData) {
    val s = min(620f / d.L.toFloat(), 290f / d.W.toFloat())
    val w = d.L.toFloat() * s
    val h = d.W.toFloat() * s
    val x = (760f - w) / 2f
    val y = 44f
    c.drawRect(x, y, x + w, y + h, strokePaint(BpPaintColors.amber, 3f))
    val pWall = strokePaint(BpPaintColors.muted, 2f)
    c.drawLine(x + w * 0.55f, y, x + w * 0.55f, y + h * 0.52f, pWall)
    c.drawLine(x + w * 0.55f, y + h * 0.52f, x + w, y + h * 0.52f, pWall)
    c.drawLine(x + w * 0.55f, y + h * 0.52f, x + w * 0.55f, y + h, pWall)
    c.drawLine(x + w * 0.78f, y + h * 0.52f, x + w * 0.78f, y + h, pWall)
    val pRoom = textPaint(BpPaintColors.ink, 15f)
    c.drawText("LIVING", x + w * 0.27f, y + h * 0.30f, pRoom)
    c.drawText("KITCHEN", x + w * 0.27f, y + h * 0.72f, pRoom)
    c.drawText("BED 1", x + w * 0.77f, y + h * 0.28f, pRoom)
    c.drawText("BED 2", x + w * 0.66f, y + h * 0.78f, pRoom)
    c.drawText("BATH", x + w * 0.89f, y + h * 0.78f, pRoom)
    c.drawLine(x + w * 0.22f, y + h, x + w * 0.34f, y + h, strokePaint(BpPaintColors.green, 4f))
    c.drawText("entry", x + w * 0.28f, y + h + 30f, textPaint(BpPaintColors.green, 14f))
    val nw = max(1, ceilDiv(d.win.toDouble(), 2.0))
    val pBlue = strokePaint(BpPaintColors.blue, 4f)
    for (i in 0 until nw) {
        val px = (i + 1) * (w / (nw + 1))
        c.drawLine(x + px - 9f, y, x + px + 9f, y, pBlue)
    }
    val pDim = textPaint(BpPaintColors.ink, 17f)
    c.drawText("${d.L.toInt()} ft", x + w / 2f, y - 16f, pDim)
    c.save()
    c.translate(x - 18f, y + h / 2f)
    c.rotate(-90f)
    c.drawText("${d.W.toInt()} ft", 0f, 0f, pDim)
    c.restore()
    c.drawText("schematic layout for scale — blue ticks are windows, green is the entry", 380f, 416f, textPaint(BpPaintColors.muted, 14f, false))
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
        380f, y + h + 30f, textPaint(BpPaintColors.ink, 16f)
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
    val hw = d.L.toFloat() * s
    val hh = d.W.toFloat() * s
    val hx = x + (w - hw) / 2f
    val hy = y + h - sf2 - hh
    c.drawRect(hx, hy, hx + hw, hy + hh, fillPaint(BpPaintColors.amberSoft))
    c.drawRect(hx, hy, hx + hw, hy + hh, strokePaint(BpPaintColors.amber, 3f))
    c.drawText("HOUSE ${d.L.toInt()}×${d.W.toInt()}", hx + hw / 2f, hy + hh / 2f + 5f, textPaint(BpPaintColors.ink, 16f))
    c.drawText("dashed = buildable area inside setbacks (front ${d.setF.toInt()} ft · sides 10 ft · rear 25 ft)", 380f, y + h + 26f, textPaint(BpPaintColors.muted, 13.5f, false))
    c.drawText("— STREET —", 380f, y + h + 52f, textPaint(BpPaintColors.ink, 17f))
    c.drawText("N ↑", x + w - 16f, y - 10f, textPaint(BpPaintColors.ink, 16f))
}

private fun drawHouseFound(c: Canvas, d: HouseBpData) {
    val s = min(620f / d.L.toFloat(), 270f / d.W.toFloat())
    val w = d.L.toFloat() * s
    val h = d.W.toFloat() * s
    val x = (760f - w) / 2f
    val y = 36f
    c.drawRect(x, y, x + w, y + h, strokePaint(BpPaintColors.amber, 3f))
    c.drawRect(x + 9f, y + 9f, x + w - 9f, y + h - 9f, strokePaint(BpPaintColors.amberGrid, 2f))
    val pHatch = strokePaint(BpPaintColors.mutedSoft, 1f)
    var px = x + 14f
    while (px < x + w - 10f) {
        c.drawLine(px, y + h - 9f, px + 10f, y + 9f, pHatch)
        px += 18f
    }
    val pInk = textPaint(BpPaintColors.ink, 15.5f)
    c.drawText("outer line = footing edge (16 in) · inner line = 8 in wall · slab inside", 380f, y + h + 28f, pInk)
    c.drawText("${d.L.toInt()} ft", x + w / 2f, y - 14f, pInk)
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
    c.drawText("slab 4 in on grade", x0 + wPx + 18f, gy - 2f, pLeft)
    c.drawText("footing — below frost", x0 + wPx + 18f, gy + 22f, pLeft)
    c.drawText("cut through the ${d.W.toInt()} ft width", 380f, 386f, textPaint(BpPaintColors.ink, 15f))
}

@Composable
fun BlueprintHouseTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean
) {
    val context = LocalContext.current
    val pro = LocalProAccess.current
    var lTxt by rememberSaveable { mutableStateOf("40") }
    var wTxt by rememberSaveable { mutableStateOf("28") }
    var storiesIdx by rememberSaveable { mutableIntStateOf(0) }
    var ceilTxt by rememberSaveable { mutableStateOf("9") }
    var pitchTxt by rememberSaveable { mutableStateOf("6") }
    var roofIdx by rememberSaveable { mutableIntStateOf(0) }
    var winTxt by rememberSaveable { mutableStateOf("12") }
    var doorTxt by rememberSaveable { mutableStateOf("2") }
    var lotLTxt by rememberSaveable { mutableStateOf("120") }
    var lotWTxt by rememberSaveable { mutableStateOf("80") }
    var setFTxt by rememberSaveable { mutableStateOf("25") }
    var showPacket by rememberSaveable { mutableStateOf(false) }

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
    val gross = p * wallH + gableArea
    val open = win * 15.0 + door * 21.0
    val net = max(0.0, gross - open)
    val studsPerStory = ceilDiv(p, 16.0 / 12.0) + 8
    val studs = studsPerStory * stories + (win + door) * 2
    val plates = p * 3.0 * stories
    val partLF = (l + w) * 2.2 * stories
    val partStuds = ceilDiv(partLF, 16.0 / 12.0) * stories
    val sheath = ceilDiv(gross * 1.08, 32.0)
    val wrap = max(1, ceilDiv(gross, 850.0))
    val slopeLen = (w / 2.0 + 1.0) * sf
    val roofArea = (l + 2.0) * slopeLen * 2.0
    val squares = roofArea / 100.0
    val bundles = ceilDiv(squares * 1.10 * 3.0, 1.0)
    val under = max(1, ceilDiv(roofArea, 900.0))
    val pairs = ceilDiv(l, 16.0 / 12.0) + 1
    val rafterStock = ceilDiv(slopeLen, 2.0) * 2
    val floorsUp = stories - 1
    val joistsF = if (floorsUp > 0) (ceilDiv(l, 16.0 / 12.0) + 1) * floorsUp else 0
    val subSheets = if (floorsUp > 0) ceilDiv(l * w * 1.05, 32.0) * floorsUp else 0
    val slab = (l * w * (4.0 / 12.0)) / 27.0 * 1.10
    val footing = p * 0.033 * 1.10
    val sidingSq = net / 100.0
    val battRolls = ceilDiv(net, 40.0)
    val atticBags = ceilDiv(l * w, 23.0)
    val dryArea = p * wallH + partLF * wallH * 2.0 + l * w * stories
    val drySheets = ceilDiv(dryArea * 1.10, 32.0)
    val floorSq = l * w * stories * 1.10
    val paintGal = ceilDiv((p * wallH + partLF * wallH * 2.0) * 2.0, 350.0)

    val rows = listOf(
        "Foundation — slab 4 in" to "${formatNumber(slab, 1)} cu yd concrete",
        "Foundation — perimeter footing" to "${formatNumber(footing, 1)} cu yd concrete",
        "Wall studs 2×4/2×6, 16 in o.c." to "$studs studs + $partStuds partition studs",
        "Plates (top + bottom)" to "${formatNumber(plates, 0)} lin ft",
        "Wall sheathing 4×8" to "$sheath sheets",
        "House wrap 9×100" to "$wrap rolls",
        "Rafters" to "${pairs * 2} at $rafterStock ft · ridge ${l.toInt()} lin ft",
        "Roofing" to "${formatNumber(squares, 1)} squares · $bundles bundles · $under underlayment rolls",
        "Siding" to "${formatNumber(sidingSq, 1)} squares (net of openings)",
        "Insulation — wall batts" to "$battRolls rolls · attic blown-in $atticBags bags (R-38)",
        "Floor systems (upper floors)" to (if (floorsUp > 0) "$joistsF joists · $subSheets subfloor sheets" else "none — slab on grade"),
        "Drywall 4×8" to "$drySheets sheets",
        "Flooring" to "${formatNumber(floorSq, 0)} sq ft with waste",
        "Paint (2 coats, walls)" to "$paintGal gallons",
        "Windows / exterior doors" to "$win windows · $door doors (order counts)"
    )

    val d = HouseBpData(l, w, stories, ceilH, wallH, pitch, roof, win, door, rise, slopeLen, roofArea, lotL, lotW, setF, rows)

    val ans = if (valid) {
        styledAnswer {
            bold("Whole-house rollup — $lTxt×$wTxt ft, $stories stor${if (stories > 1) "ies" else "y"}, $pitchTxt/12 $roof roof:")
            rows.forEach { (k, v) ->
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
        noteText = "Rollup assumptions: slab-on-grade with perimeter footing, studs at 16 in o.c., openings at 15 sq ft/window and 21/door.",
        onAddToBasket = null
    ) {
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
            val headings = listOf(
                "Floor Plan (top view — schematic room layout)" to ((760f / 430f) to { c: Canvas -> drawHousePlan(c, d) }),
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

            Text("Site Plan (house on the lot)", style = MaterialTheme.typography.titleMedium, color = MastermindColors.Ink, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
            NativeBlueprintCanvas(760f / 430f, zoomTitle = "House — Site Plan") { drawHouseSite(it, d) }

            Text("Foundation Plan", style = MaterialTheme.typography.titleMedium, color = MastermindColors.Ink, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
            NativeBlueprintCanvas(760f / 380f, zoomTitle = "House — Foundation Plan") { drawHouseFound(it, d) }

            Text("Building Section (cut through the house)", style = MaterialTheme.typography.titleMedium, color = MastermindColors.Ink, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
            NativeBlueprintCanvas(760f / 400f, zoomTitle = "House — Building Section") { drawHouseSection(it, d) }
        }

        AnswerDisplay(ans)

        Spacer(modifier = Modifier.height(14.dp))
        Button(
            onClick = { if (valid) showPacket = !showPacket },
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MastermindColors.Accent2,
                contentColor = MastermindColors.Accent2DarkInk
            )
        ) {
            Text(Localization.btn("📋 GENERATE HOUSE BLUEPRINT PACKET", isSpanish), fontWeight = FontWeight.ExtraBold, fontSize = 15.5.sp)
        }

        AnimatedVisibility(visible = showPacket && valid) {
            val today = SimpleDateFormat("MMMM d, yyyy", Locale.US).format(Date())
            val sub = "$stories stor${if (stories > 1) "ies" else "y"} · Walls ${wallH.toInt()} ft · Roof $pitchTxt/12 $roof · Ridge ≈ ${formatNumber(wallH + rise, 1)} ft · Generated $today"
            val houseSheet = androidx.compose.runtime.remember(d, sub) {
                val now = System.currentTimeMillis()
                CrewCutSheet(
                    id = now,
                    title = "${l.toInt()}×${w.toInt()} House Framing",
                    sourceTool = "Blueprint Studio — House",
                    material = "$stories story · ${ceilH.toInt()} ft ceilings · $roof roof ($pitchTxt/12)",
                    instructions = "Walls ${wallH.toInt()} ft (${stories}×${ceilH.toInt()} ft). Check window/door rough openings on floor plan before cutting cripples & headers.",
                    cuts = listOf(
                        CutItem(now + 1, "Wall Studs (16\" OC)", "${ceilH.toInt()} ft (less plates)", ceilDiv(2 * (l + w) * 12.0 / 16.0 * stories, 1.0), "90° Square", "Crown studs same way"),
                        CutItem(now + 2, "Floor Joists (${w.toInt()}' span)", "${w.toInt()} ft", ceilDiv(l * 12.0 / 16.0 * stories, 1.0), "90° Square", "16 in OC"),
                        CutItem(now + 3, "Rafters / Slope ($pitchTxt/12)", "${formatNumber(d.slopeLen, 1)} ft", ceilDiv(l * 12.0 / 24.0 * 2, 1.0), "Plumb + Seat", "Match overhang tail")
                    )
                )
            }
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

/* ==================== 3. LANDSCAPING BLUEPRINT STUDIO ==================== */

private data class LsBpData(
    val lotL: Double, val lotW: Double, val HL: Double, val HW: Double,
    val driveW: Double, val pL: Double, val pW: Double, val bedW: Double,
    val fence: Boolean, val sodA: Double, val rows: List<Pair<String, String>>
)

private fun drawLsPlan(c: Canvas, d: LsBpData) {
    if (d.lotL <= 0 || d.lotW <= 0) return
    val s = min(680f / d.lotL.toFloat(), 370f / d.lotW.toFloat())
    val w = d.lotL.toFloat() * s
    val h = d.lotW.toFloat() * s
    val x = (760f - w) / 2f
    val y = 26f
    c.drawRect(x, y, x + w, y + h, fillPaint(BpPaintColors.greenLawn))
    c.drawRect(x, y, x + w, y + h, strokePaint(BpPaintColors.muted, 2f))

    val hw = d.HL.toFloat() * s
    val hh = d.HW.toFloat() * s
    val hx = x + (w - hw) / 2f
    val hbot = y + h - 25f * s
    val hy = hbot - hh
    val bw = d.bedW.toFloat() * s
    val pBed = fillPaint(BpPaintColors.brownBed)
    c.drawRect(hx, hy - bw, hx + hw, hy, pBed)
    c.drawRect(hx, hbot, hx + hw, hbot + bw, pBed)

    val pw = d.pL.toFloat() * s
    val ph = d.pW.toFloat() * s
    val px = hx + (hw - pw) / 2f
    c.drawRect(px, hy - ph, px + pw, hy, fillPaint(BpPaintColors.amberSoft))
    c.drawRect(px, hy - ph, px + pw, hy, strokePaint(BpPaintColors.amber, 2f))

    val dw = d.driveW.toFloat() * s
    val dx = x + 5f * s
    c.drawRect(dx, hy + hh, dx + dw, y + h, fillPaint(BpPaintColors.mutedSoft))

    c.drawRect(hx, hy, hx + hw, hy + hh, fillPaint(BpPaintColors.amberSoft))
    c.drawRect(hx, hy, hx + hw, hy + hh, strokePaint(BpPaintColors.amber, 3f))

    if (d.fence) {
        c.drawRect(x + 3f, y + 3f, x + w - 3f, y + h - 3f, strokePaint(BpPaintColors.ink, 2f, dashed = true))
    }

    c.drawText("HOUSE", hx + hw / 2f, hy + hh / 2f + 5f, textPaint(BpPaintColors.ink, 15f))
    c.drawText("PATIO", hx + hw / 2f, hy - ph / 2f + 4f, textPaint(BpPaintColors.ink, 13f))
    c.save()
    c.translate(dx + dw / 2f, (hy + hh + y + h) / 2f)
    c.rotate(-90f)
    c.drawText("DRIVEWAY", 0f, 4f, textPaint(BpPaintColors.ink, 12.5f))
    c.restore()
    c.drawText(
        "brown = beds · grey = driveway · dashed = fence · green = lawn (${formatInt(d.sodA.roundToInt())} sq ft of sod)",
        380f, y + h + 24f, textPaint(BpPaintColors.muted, 13f, false)
    )
    c.drawText("— STREET —", 380f, y + h + 46f, textPaint(BpPaintColors.ink, 16f))
}

@Composable
fun BlueprintLandscapingTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean
) {
    val context = LocalContext.current
    val pro = LocalProAccess.current
    var lotLTxt by rememberSaveable { mutableStateOf("120") }
    var lotWTxt by rememberSaveable { mutableStateOf("80") }
    var hLTxt by rememberSaveable { mutableStateOf("40") }
    var hWTxt by rememberSaveable { mutableStateOf("28") }
    var driveWTxt by rememberSaveable { mutableStateOf("12") }
    var patioLTxt by rememberSaveable { mutableStateOf("16") }
    var patioWTxt by rememberSaveable { mutableStateOf("12") }
    var bedWTxt by rememberSaveable { mutableStateOf("4") }
    var fenceIdx by rememberSaveable { mutableIntStateOf(0) }
    var showPacket by rememberSaveable { mutableStateOf(false) }

    val fenceOpts = listOf("Yes — include it", "No fence")

    val lotL = TapeMeasureParser.parseOrZero(lotLTxt, true)
    val lotW = TapeMeasureParser.parseOrZero(lotWTxt, true)
    val hl = TapeMeasureParser.parseOrZero(hLTxt, true)
    val hw = TapeMeasureParser.parseOrZero(hWTxt, true)
    val driveW = TapeMeasureParser.parseOrZero(driveWTxt, true)
    val pL = TapeMeasureParser.parseOrZero(patioLTxt, true)
    val pW = TapeMeasureParser.parseOrZero(patioWTxt, true)
    val bedW = TapeMeasureParser.parseOrZero(bedWTxt, true)
    val includeFence = fenceIdx == 0

    val valid = lotL > 0 && lotW > 0
    val lotA = lotL * lotW
    val houseA = hl * hw
    val driveA = driveW * 25.0
    val patioA = pL * pW
    val bedA = hl * bedW * 2.0
    val sodA = max(0.0, lotA - houseA - driveA - patioA - bedA)
    val mulchYd = bedA * (3.0 / 12.0) / 27.0
    val gravYd = driveA * (4.0 / 12.0) / 27.0 * 1.10
    val gravTons = gravYd * 1.35
    val baseYd = patioA * (4.0 / 12.0) / 27.0 * 1.05
    val sandYd = patioA * (1.0 / 12.0) / 27.0
    val rearDepth = max(0.0, lotW - 25.0 - hw)
    val fenceLF = lotL + 2.0 * rearDepth + max(0.0, lotL - hl)
    val sections = ceilDiv(fenceLF, 8.0)
    val posts = sections + 1

    val rows = buildList {
        add("Sod / seed area" to "${formatInt(kotlin.math.ceil(sodA * 1.08).toInt())} sq ft")
        add("Mulch for beds (3 in deep)" to "${formatNumber(mulchYd, 1)} cu yd")
        add("Driveway gravel (4 in)" to "${formatNumber(gravYd, 1)} cu yd ≈ ${formatNumber(gravTons, 1)} tons")
        add("Patio pavers" to "${formatInt(kotlin.math.ceil(patioA * 1.05).toInt())} sq ft")
        add("Patio base gravel + sand bed" to "${formatNumber(baseYd, 1)} cu yd base · ${formatNumber(sandYd, 1)} cu yd sand")
        add("Bed edging" to "${formatNumber(2.0 * (hl + 2.0 * bedW), 0)} lin ft")
        if (includeFence) {
            add("Backyard fence (${fenceLF.roundToInt()} lin ft)" to "$posts posts · $sections panels · ${posts * 2} bags post concrete + gate")
        }
    }

    val d = LsBpData(lotL, lotW, hl, hw, driveW, pL, pW, bedW, includeFence, sodA, rows)

    val ans = if (valid) {
        styledAnswer {
            bold("Lot plan — $lotLTxt×$lotWTxt ft lot, $hLTxt×$hWTxt house:")
            rows.forEach { (k, v) -> newline().text("• $k: ").alt(v) }
        }
    } else styledAnswer { text("Enter the lot size.") }

    ToolCard(
        tool = ToolId.BLUEPRINT_LANDSCAPING,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        noteText = "House sits centered side-to-side with a 25 ft front setback; driveway runs up the left side; patio sits behind; beds hug front and back walls.",
        onAddToBasket = null
    ) {
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Lot length (ft)", lotLTxt, { lotLTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Lot width (ft)", lotWTxt, { lotWTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("House length (ft)", hLTxt, { hLTxt = it }, isFeetField = true) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("House width (ft)", hWTxt, { hWTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Driveway width (ft)", driveWTxt, { driveWTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Patio length (ft)", patioLTxt, { patioLTxt = it }, isFeetField = true) }
        }
        InputRow {
            Box(Modifier.weight(1f)) { TapeMeasureField("Patio width (ft)", patioWTxt, { patioWTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1f)) { TapeMeasureField("Bed width (ft)", bedWTxt, { bedWTxt = it }, isFeetField = true) }
            Box(Modifier.weight(1.2f)) { SelectField("Perimeter fence", fenceOpts, fenceIdx, { fenceIdx = it }) }
        }

        if (valid) {
            Text("Lot Plan (top view)", style = MaterialTheme.typography.titleMedium, color = MastermindColors.Ink, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
            NativeBlueprintCanvas(760f / 460f, zoomTitle = "Landscaping — Lot Plan") { drawLsPlan(it, d) }
        }

        AnswerDisplay(ans)

        Spacer(modifier = Modifier.height(14.dp))
        Button(
            onClick = { if (valid) showPacket = !showPacket },
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MastermindColors.Accent2,
                contentColor = MastermindColors.Accent2DarkInk
            )
        ) {
            Text(Localization.btn("📋 GENERATE LANDSCAPING PACKET", isSpanish), fontWeight = FontWeight.ExtraBold, fontSize = 15.5.sp)
        }

        AnimatedVisibility(visible = showPacket && valid) {
            val today = SimpleDateFormat("MMMM d, yyyy", Locale.US).format(Date())
            val sub = "House $hLTxt×$hWTxt · Driveway $driveWTxt ft wide · Patio $patioLTxt×$patioWTxt · Generated $today"
            val lsSheet = androidx.compose.runtime.remember(d, sub) {
                val now = System.currentTimeMillis()
                CrewCutSheet(
                    id = now,
                    title = "Lot & Fence — $lotLTxt×$lotWTxt",
                    sourceTool = "Blueprint Studio — Landscaping",
                    material = "Patio $patioLTxt×$patioWTxt · Driveway $driveWTxt ft wide",
                    instructions = "Call 811 before digging. 25 ft front setback. Beds ${bedWTxt} ft wide front & back. Set perimeter posts at 8 ft OC.",
                    cuts = listOfNotNull(
                        if (includeFence) CutItem(now + 1, "Fence Posts (4×4×8')", "8 ft", posts, "90° Square", "Set 24-30\" deep in concrete") else null,
                        if (includeFence) CutItem(now + 2, "Fence Panels / Rails", "8 ft bay", sections, "90° Square", "Step or slope to grade") else null,
                        CutItem(now + 3, "Patio Border / Edging", "${formatNumber(2 * (d.pL + d.pW), 0)} lin ft", 1, "45° Miter", "Stake tight to compacted base")
                    )
                )
            }
            PacketSurface(
                title = "LANDSCAPING PACKET — $lotLTxt×$lotWTxt Lot",
                subtitle = sub,
                rows = rows,
                footnote = "Planning takeoff — call before you dig (811), and check local fence and setback rules. My Mastermind · a Mark Richard Sessions project.",
                printButtonText = "🖨️ Print / Save Packet as PDF",
                crewSheet = lsSheet,
                onPrint = { qrB64 ->
                    val img = PrintAndShare.bitmapToBase64Png(760, 460) { drawLsPlan(it, d) }
                    val qrHtml = if (qrB64 != null) "<div style='text-align:center;margin:12px 0;'><img style='width:160px;height:160px;background:#fff;padding:6px;border:1px solid #333;' src='data:image/png;base64,$qrB64' /><div style='font-size:11px;color:#555;'>Snap with My Mastermind Crew QR to load cuts &amp; instructions</div></div>" else ""
                    val escDim = PrintAndShare.escapeHtml("$lotLTxt×$lotWTxt")
                    val escSub = PrintAndShare.escapeHtml(sub)
                    val letterhead = PrintAndShare.letterheadHtml(pro.companyProfile, pro.isProUnlocked)
                    val html = """
                        $letterhead
                        <h2>LANDSCAPING PACKET — $escDim Lot</h2>
                        <div class="meta">$escSub</div>
                        <h3>Lot Plan</h3><img src="data:image/png;base64,$img" />
                        <h3>Materials List</h3>
                        <table>${rows.joinToString("") { "<tr><td>${PrintAndShare.escapeHtml(it.first)}</td><td class='val'>${PrintAndShare.escapeHtml(it.second)}</td></tr>" }}</table>
                        $qrHtml
                        <div class="foot">Planning takeoff — call 811 before you dig. My Mastermind · a Mark Richard Sessions project.</div>
                    """.trimIndent()
                    PrintAndShare.printHtml(context, "Landscaping_Packet", html)
                },
                drawings = listOf("Lot Plan" to ((760f / 460f) to { c -> drawLsPlan(c, d) }))
            )
        }
    }
}
