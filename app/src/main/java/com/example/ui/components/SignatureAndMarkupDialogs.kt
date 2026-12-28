package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.Localization
import com.example.ui.theme.MastermindColors
import java.io.ByteArrayOutputStream
import kotlin.math.max
import com.example.ui.components.tr

private data class NormalizedStroke(
    val points: List<Offset>, // normalized 0f..1f coordinates
    val colorArgb: Int,
    val widthFactor: Float
)

@Composable
fun ClientSignatureDialog(
    existingBase64: String,
    onSaveBase64: (String) -> Unit,
    onClearSignature: () -> Unit,
    onDismiss: () -> Unit
) {
    val langCode = LocalLanguageCode.current
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var activeStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var canvasSize by remember { mutableStateOf(IntSize(600, 200)) }
    var clearedExisting by remember { mutableStateOf(false) }

    val existingBitmap = remember(existingBase64, clearedExisting) {
        if (clearedExisting || existingBase64.isBlank()) null
        else runCatching {
            val bytes = Base64.decode(existingBase64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }.getOrNull()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            color = MastermindColors.Card,
            border = BorderStroke(1.5.dp, MastermindColors.Accent)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = Localization.ui("SIGNATURE_DIALOG_TITLE", langCode),
                    color = MastermindColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tr("Have the homeowner or GC sign with their finger below. Automatically embeds into Quotes, Change Orders, Invoices & Closeout PDFs."),
                    color = MastermindColors.Muted,
                    fontSize = 12.5.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .border(1.5.dp, MastermindColors.Line, RoundedCornerShape(10.dp))
                        .onSizeChanged { if (it.width > 0 && it.height > 0) canvasSize = it }
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    clearedExisting = true
                                    val w = max(1, canvasSize.width).toFloat()
                                    val h = max(1, canvasSize.height).toFloat()
                                    val nx = (offset.x / w).coerceIn(0f, 1f)
                                    val ny = (offset.y / h).coerceIn(0f, 1f)
                                    activeStroke = listOf(Offset(nx, ny))
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val w = max(1, canvasSize.width).toFloat()
                                    val h = max(1, canvasSize.height).toFloat()
                                    val nx = (change.position.x / w).coerceIn(0f, 1f)
                                    val ny = (change.position.y / h).coerceIn(0f, 1f)
                                    activeStroke = activeStroke + Offset(nx, ny)
                                },
                                onDragEnd = {
                                    if (activeStroke.isNotEmpty()) {
                                        strokes.add(activeStroke)
                                        activeStroke = emptyList()
                                    }
                                },
                                onDragCancel = {
                                    activeStroke = emptyList()
                                }
                            )
                        }
                        .testTag("client_signature_pad")
                ) {
                    if (existingBitmap != null && strokes.isEmpty() && activeStroke.isEmpty()) {
                        Image(
                            bitmap = existingBitmap.asImageBitmap(),
                            contentDescription = tr("Saved client signature"),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp)
                        )
                    } else {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val baselineY = size.height * 0.78f
                            drawLine(
                                color = Color(0xFFD1D5DB),
                                start = Offset(size.width * 0.06f, baselineY),
                                end = Offset(size.width * 0.94f, baselineY),
                                strokeWidth = 2f
                            )
                            val allStrokes = strokes + listOfNotNull(activeStroke.takeIf { it.isNotEmpty() })
                            allStrokes.forEach { pts ->
                                if (pts.size == 1) {
                                    drawCircle(
                                        color = Color(0xFF0F172A),
                                        radius = 4f,
                                        center = Offset(pts[0].x * size.width, pts[0].y * size.height)
                                    )
                                } else {
                                    val path = Path().apply {
                                        moveTo(pts[0].x * size.width, pts[0].y * size.height)
                                        for (i in 1 until pts.size) {
                                            lineTo(pts[i].x * size.width, pts[i].y * size.height)
                                        }
                                    }
                                    drawPath(
                                        path = path,
                                        color = Color(0xFF0F172A),
                                        style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                    )
                                }
                            }
                        }
                        if (strokes.isEmpty() && activeStroke.isEmpty()) {
                            Text(
                                text = tr("Sign here with finger"),
                                color = Color(0xFF9CA3AF),
                                fontSize = 13.sp,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 10.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            strokes.clear()
                            activeStroke = emptyList()
                            clearedExisting = true
                            onClearSignature()
                        },
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, MastermindColors.Line),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(tr("Clear"), color = MastermindColors.Ink, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, MastermindColors.Line),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(tr("Close"), color = MastermindColors.Muted)
                    }
                    Button(
                        onClick = {
                            if (strokes.isNotEmpty()) {
                                val outBmp = Bitmap.createBitmap(640, 220, Bitmap.Config.ARGB_8888)
                                val canvas = AndroidCanvas(outBmp)
                                canvas.drawColor(AndroidColor.WHITE)
                                val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                                    color = AndroidColor.parseColor("#0F172A")
                                    style = AndroidPaint.Style.STROKE
                                    strokeWidth = 6f
                                    strokeCap = AndroidPaint.Cap.ROUND
                                    strokeJoin = AndroidPaint.Join.ROUND
                                }
                                strokes.forEach { pts ->
                                    if (pts.size == 1) {
                                        canvas.drawCircle(pts[0].x * 640f, pts[0].y * 220f, 3f, paint)
                                    } else {
                                        val p = AndroidPath().apply {
                                            moveTo(pts[0].x * 640f, pts[0].y * 220f)
                                            for (i in 1 until pts.size) {
                                                lineTo(pts[i].x * 640f, pts[i].y * 220f)
                                            }
                                        }
                                        canvas.drawPath(p, paint)
                                    }
                                }
                                val baos = ByteArrayOutputStream()
                                outBmp.compress(Bitmap.CompressFormat.PNG, 95, baos)
                                outBmp.recycle()
                                val b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
                                onSaveBase64(b64)
                            }
                            onDismiss()
                        },
                        enabled = strokes.isNotEmpty(),
                        shape = RoundedCornerShape(9.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MastermindColors.Accent2,
                            contentColor = MastermindColors.Accent2DarkInk
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("client_signature_save_btn")
                    ) {
                        Text(Localization.ui("SAVE_SIGNATURE_BTN", langCode), fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

private val MARKUP_PALETTE = listOf(
    Color(0xFFEF4444) to "Red",
    Color(0xFFF59E0B) to "Amber",
    Color(0xFF22C55E) to "Green",
    Color(0xFF38BDF8) to "Blue",
    Color(0xFFFFFFFF) to "White"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhotoMarkupDialog(
    sourceBitmap: Bitmap,
    initialCaption: String,
    onSaveAnnotatedBitmap: (Bitmap, String) -> Unit,
    onDismiss: () -> Unit
) {
    val strokes = remember { mutableStateListOf<NormalizedStroke>() }
    var activePoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var colorIdx by remember { mutableIntStateOf(0) }
    var stampText by remember { mutableStateOf(initialCaption) }
    var canvasSize by remember { mutableStateOf(IntSize(400, 300)) }

    val langCode = LocalLanguageCode.current
    val selectedColor = MARKUP_PALETTE[colorIdx].first
    val aspect = (sourceBitmap.width.toFloat() / max(1, sourceBitmap.height).toFloat()).coerceIn(0.6f, 1.8f)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            shape = RoundedCornerShape(16.dp),
            color = MastermindColors.Card,
            border = BorderStroke(1.5.dp, MastermindColors.Accent)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = Localization.ui("MARKUP_DIALOG_TITLE", langCode),
                    color = MastermindColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tr("Circle issues, trace wiring/pipes, or add a stamp label before saving to the Proof Log."),
                    color = MastermindColors.Muted,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(aspect)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, MastermindColors.Line, RoundedCornerShape(10.dp))
                        .onSizeChanged { if (it.width > 0 && it.height > 0) canvasSize = it }
                        .pointerInput(colorIdx) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    val w = max(1, canvasSize.width).toFloat()
                                    val h = max(1, canvasSize.height).toFloat()
                                    activePoints = listOf(Offset((offset.x / w).coerceIn(0f, 1f), (offset.y / h).coerceIn(0f, 1f)))
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val w = max(1, canvasSize.width).toFloat()
                                    val h = max(1, canvasSize.height).toFloat()
                                    activePoints = activePoints + Offset(
                                        (change.position.x / w).coerceIn(0f, 1f),
                                        (change.position.y / h).coerceIn(0f, 1f)
                                    )
                                },
                                onDragEnd = {
                                    if (activePoints.isNotEmpty()) {
                                        strokes.add(NormalizedStroke(activePoints, selectedColor.toArgb(), 0.01f))
                                        activePoints = emptyList()
                                    }
                                },
                                onDragCancel = {
                                    activePoints = emptyList()
                                }
                            )
                        }
                ) {
                    Image(
                        bitmap = sourceBitmap.asImageBitmap(),
                        contentDescription = tr("Photo to redline"),
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val allStrokes = strokes + listOfNotNull(
                            activePoints.takeIf { it.isNotEmpty() }?.let {
                                NormalizedStroke(it, selectedColor.toArgb(), 0.01f)
                            }
                        )
                        allStrokes.forEach { st ->
                            val strokeW = max(5f, size.minDimension * st.widthFactor)
                            val c = Color(st.colorArgb)
                            if (st.points.size == 1) {
                                drawCircle(
                                    color = c,
                                    radius = strokeW * 0.6f,
                                    center = Offset(st.points[0].x * size.width, st.points[0].y * size.height)
                                )
                            } else {
                                val path = Path().apply {
                                    moveTo(st.points[0].x * size.width, st.points[0].y * size.height)
                                    for (i in 1 until st.points.size) {
                                        lineTo(st.points[i].x * size.width, st.points[i].y * size.height)
                                    }
                                }
                                drawPath(
                                    path = path,
                                    color = c,
                                    style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                        }
                    }
                    if (stampText.isNotBlank()) {
                        Surface(
                            color = Color(0xCC0F172A),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, selectedColor),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp)
                        ) {
                            Text(
                                text = stampText.trim(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    MARKUP_PALETTE.forEachIndexed { idx, (col, name) ->
                        val active = idx == colorIdx
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { colorIdx = idx }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(col)
                                    .border(
                                        width = if (active) 3.dp else 1.dp,
                                        color = if (active) MastermindColors.Accent else MastermindColors.Line,
                                        shape = CircleShape
                                    )
                            ) {
                                if (active) {
                                    Text(
                                        "✓",
                                        color = if (name == "White" || name == "Amber") Color.Black else Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = stampText,
                    onValueChange = { stampText = it },
                    label = { Text(tr("Stamp / Callout Label (optional)")) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MastermindColors.Accent,
                        unfocusedBorderColor = MastermindColors.Line,
                        focusedTextColor = MastermindColors.Ink,
                        unfocusedTextColor = MastermindColors.Ink,
                        focusedContainerColor = MastermindColors.InputBg,
                        unfocusedContainerColor = MastermindColors.InputBg
                    ),
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                        enabled = strokes.isNotEmpty(),
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, MastermindColors.Line),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(tr("Undo"), color = MastermindColors.Ink)
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, MastermindColors.Line),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(tr("Cancel"), color = MastermindColors.Muted)
                    }
                    Button(
                        onClick = {
                            val resultBmp = flattenAnnotatedBitmap(sourceBitmap, strokes.toList(), stampText.trim(), selectedColor.toArgb())
                            onSaveAnnotatedBitmap(resultBmp, stampText.trim())
                        },
                        shape = RoundedCornerShape(9.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MastermindColors.Accent,
                            contentColor = MastermindColors.AccentDarkInk
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("photo_markup_save_btn")
                    ) {
                        Text(Localization.ui("SAVE_MARKUP_BTN", langCode), fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

private fun flattenAnnotatedBitmap(
    base: Bitmap,
    strokes: List<NormalizedStroke>,
    stampLabel: String,
    stampColorArgb: Int
): Bitmap {
    val out = base.copy(Bitmap.Config.ARGB_8888, true)
    val canvas = AndroidCanvas(out)
    val w = out.width.toFloat()
    val h = out.height.toFloat()
    val minDim = minOf(w, h)
    val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
        style = AndroidPaint.Style.STROKE
        strokeCap = AndroidPaint.Cap.ROUND
        strokeJoin = AndroidPaint.Join.ROUND
    }
    strokes.forEach { st ->
        paint.color = st.colorArgb
        paint.strokeWidth = max(6f, minDim * st.widthFactor)
        if (st.points.size == 1) {
            canvas.drawCircle(st.points[0].x * w, st.points[0].y * h, paint.strokeWidth * 0.6f, paint)
        } else {
            val p = AndroidPath().apply {
                moveTo(st.points[0].x * w, st.points[0].y * h)
                for (i in 1 until st.points.size) {
                    lineTo(st.points[i].x * w, st.points[i].y * h)
                }
            }
            canvas.drawPath(p, paint)
        }
    }
    if (stampLabel.isNotBlank()) {
        val textSize = max(24f, minDim * 0.036f)
        val txtPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            this.textSize = textSize
            isFakeBoldText = true
        }
        val pad = textSize * 0.45f
        val textW = txtPaint.measureText(stampLabel)
        val left = minDim * 0.03f
        val bottom = h - minDim * 0.03f
        val top = bottom - textSize - pad * 1.4f
        val rect = RectF(left, top, left + textW + pad * 2f, bottom)
        val bgPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.argb(210, 15, 23, 42)
            style = AndroidPaint.Style.FILL
        }
        val borderPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            color = stampColorArgb
            style = AndroidPaint.Style.STROKE
            strokeWidth = max(2f, minDim * 0.004f)
        }
        canvas.drawRoundRect(rect, 10f, 10f, bgPaint)
        canvas.drawRoundRect(rect, 10f, 10f, borderPaint)
        canvas.drawText(stampLabel, left + pad, bottom - pad * 0.55f, txtPaint)
    }
    return out
}
