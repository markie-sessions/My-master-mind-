package com.example.ui.calculators

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.FieldInspectUiState
import com.example.model.JobPhotoEntry
import com.example.model.Localization
import com.example.model.ProLimits
import com.example.model.SavedProject
import com.example.model.ToolId
import com.example.ui.components.LocalLanguageCode
import com.example.ui.components.LocalProAccess
import com.example.ui.components.PhotoMarkupDialog
import com.example.ui.components.TapeMeasureField
import com.example.ui.components.ToolCard
import com.example.ui.theme.MastermindColors
import com.example.util.PrintAndShare
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt
import com.example.ui.components.tr

private val PHOTO_PHASE_TAGS = listOf(
    "🧱 Pre-Pour / Rebar",
    "🔨 Framing & Straps",
    "⚡ Rough-In Electrical",
    "🚿 Rough-In Plumbing",
    "🔍 Existing Condition",
    "✅ Final Walkthrough"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhotoProofLogTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    activeProject: SavedProject,
    onSavePhoto: (Bitmap, String, String, String?) -> Unit,
    onDeletePhoto: (Long) -> Unit,
    fieldInspectState: FieldInspectUiState = FieldInspectUiState.Idle,
    onRunAiPreInspect: (Bitmap, String) -> Unit = { _, _ -> },
    onClearAiPreInspect: () -> Unit = {}
) {
    val context = LocalContext.current
    val pro = LocalProAccess.current
    val photos = activeProject.photoLog

    var phaseIdx by rememberSaveable { mutableIntStateOf(0) }
    var captionTxt by rememberSaveable { mutableStateOf("") }
    var openRedlineOnCapture by rememberSaveable { mutableStateOf(true) }
    var pendingCameraAction by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var markupTarget by remember { mutableStateOf<Triple<Bitmap, String, String?>?>(null) }

    val atFreePhotoCap = !pro.isProUnlocked && photos.size >= ProLimits.FREE_MAX_JOB_PHOTOS

    fun handleCapturedBitmap(bmp: Bitmap, exifCaptureLabel: String?) {
        if (openRedlineOnCapture) {
            markupTarget = Triple(bmp, captionTxt.trim(), exifCaptureLabel)
        } else {
            val tag = PHOTO_PHASE_TAGS[phaseIdx]
            val cap = captionTxt.trim().ifBlank { "$tag inspection proof" }
            onSavePhoto(bmp, tag, cap, exifCaptureLabel)
            captionTxt = ""
        }
        errorMsg = null
    }

    val takePreviewLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp: Bitmap? ->
        if (bmp != null) {
            handleCapturedBitmap(bmp, exifCaptureLabel = null)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && pendingCameraAction) {
            pendingCameraAction = false
            runCatching { takePreviewLauncher.launch(null) }
                .onFailure { errorMsg = "Camera unavailable — tap Pick Photo to attach from gallery." }
        } else {
            pendingCameraAction = false
            if (!granted) {
                errorMsg = "Camera permission denied — tap Pick Photo to attach an image instead."
            }
        }
    }

    val pickPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val exifTs = readExifCaptureTimestampLabel(context, uri)
            val bmp = decodeProofBitmap(context, uri, 1080)
            if (bmp != null) {
                handleCapturedBitmap(bmp, exifCaptureLabel = exifTs)
            } else {
                errorMsg = "Could not load selected image."
            }
        }
    }

    markupTarget?.let { (srcBmp, initialCap, exifTs) ->
        PhotoMarkupDialog(
            sourceBitmap = srcBmp,
            initialCaption = initialCap,
            onSaveAnnotatedBitmap = { annotated, stampCaption ->
                val tag = PHOTO_PHASE_TAGS[phaseIdx]
                val finalCap = stampCaption.ifBlank { captionTxt.trim().ifBlank { "$tag inspection proof" } }
                onSavePhoto(annotated, tag, finalCap, exifTs)
                captionTxt = ""
                markupTarget = null
            },
            onDismiss = { markupTarget = null }
        )
    }

    val langCode = LocalLanguageCode.current
    ToolCard(
        tool = ToolId.JOB_PHOTO_LOG,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = null,
        noteText = "Proof before walls get closed up or concrete pours. Redline callouts with your finger or run an AI Pre-Inspect check before calling the city inspector.",
        onAddToBasket = null
    ) {
        Text(
            text = "Active Job: ${activeProject.name.ifBlank { "My project" }} · ${photos.size} photo${if (photos.size == 1) "" else "s"} logged",
            color = MastermindColors.Accent,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text(tr("Phase / Inspection Tag:"), color = MastermindColors.Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PHOTO_PHASE_TAGS.forEachIndexed { idx, tag ->
                val sel = idx == phaseIdx
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (sel) MastermindColors.Accent else MastermindColors.InputBg,
                    border = BorderStroke(1.dp, if (sel) MastermindColors.Accent else MastermindColors.Line),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 42.dp)
                        .clickable { phaseIdx = idx }
                ) {
                    Text(
                        text = tag,
                        color = if (sel) MastermindColors.AccentDarkInk else MastermindColors.Ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        TapeMeasureField(
            label = "Caption / Wall or Location Note (optional)",
            value = captionTxt,
            onValueChange = { captionTxt = it },
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { openRedlineOnCapture = !openRedlineOnCapture }
                .padding(vertical = 4.dp)
        ) {
            Checkbox(
                checked = openRedlineOnCapture,
                onCheckedChange = { openRedlineOnCapture = it },
                colors = CheckboxDefaults.colors(
                    checkedColor = MastermindColors.Accent,
                    checkmarkColor = MastermindColors.AccentDarkInk
                )
            )
            Text(
                text = Localization.ui("REDLINE_AUTO_TOGGLE", langCode),
                color = MastermindColors.Ink,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(modifier = Modifier.height(6.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    if (atFreePhotoCap) {
                        pro.onRequirePro()
                    } else {
                        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                            PackageManager.PERMISSION_GRANTED
                        if (hasPerm) {
                            runCatching { takePreviewLauncher.launch(null) }
                                .onFailure { errorMsg = "Camera unavailable — tap Pick Photo to attach from gallery." }
                        } else {
                            pendingCameraAction = true
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    }
                },
                shape = RoundedCornerShape(9.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MastermindColors.Accent,
                    contentColor = MastermindColors.AccentDarkInk
                ),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("photo_log_take_btn")
            ) {
                Text(
                    if (atFreePhotoCap) "📸 Snap Proof · PRO (${photos.size}/${ProLimits.FREE_MAX_JOB_PHOTOS})" else "📸 Snap Proof Photo",
                    fontWeight = FontWeight.ExtraBold
                )
            }

            OutlinedButton(
                onClick = {
                    if (atFreePhotoCap) {
                        pro.onRequirePro()
                    } else {
                        pickPhotoLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                },
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, MastermindColors.Accent2),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("photo_log_pick_btn")
            ) {
                Text(
                    if (atFreePhotoCap) "🖼️ Pick Photo · PRO" else "🖼️ Pick Photo",
                    color = MastermindColors.Accent2,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (!errorMsg.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(errorMsg!!, color = MastermindColors.CoralError, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }

        // AI Pre-Inspection Verdict Card
        when (fieldInspectState) {
            FieldInspectUiState.Idle -> Unit
            FieldInspectUiState.Inspecting -> {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = MastermindColors.InputBg,
                    border = BorderStroke(1.dp, MastermindColors.Accent)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.defaultMinSize(minWidth = 22.dp, minHeight = 22.dp), color = MastermindColors.Accent, strokeWidth = 2.5.dp)
                        Text(tr("🤖 Running IRC/NEC pre-inspection review on your photo…"), color = MastermindColors.Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            is FieldInspectUiState.Error -> {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = MastermindColors.InputBg,
                    border = BorderStroke(1.dp, MastermindColors.CoralError)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(fieldInspectState.message, color = MastermindColors.CoralError, fontSize = 12.5.sp, modifier = Modifier.weight(1f))
                        OutlinedButton(onClick = onClearAiPreInspect, modifier = Modifier.defaultMinSize(minHeight = 40.dp)) {
                            Text(tr("Dismiss"), fontSize = 11.5.sp)
                        }
                    }
                }
            }
            is FieldInspectUiState.Success -> {
                val res = fieldInspectState.result
                val badgeColor = when (res.overallStatus) {
                    "PASS_LOOKS_GOOD" -> MastermindColors.Accent2
                    "RED_FLAG_FIX_FIRST" -> MastermindColors.CoralError
                    else -> MastermindColors.Accent
                }
                val badgeText = when (res.overallStatus) {
                    "PASS_LOOKS_GOOD" -> "✅ LOOKS READY FOR INSPECTION"
                    "RED_FLAG_FIX_FIRST" -> "🚩 RED FLAGS — FIX BEFORE INSPECTOR"
                    else -> "⚠️ DOUBLE-CHECK ITEMS BEFORE CALLING"
                }
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("photo_ai_inspect_result"),
                    shape = RoundedCornerShape(11.dp),
                    color = MastermindColors.InputBg,
                    border = BorderStroke(1.5.dp, badgeColor)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(badgeText, color = badgeColor, fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, modifier = Modifier.weight(1f))
                            OutlinedButton(onClick = onClearAiPreInspect, modifier = Modifier.defaultMinSize(minHeight = 36.dp)) {
                                Text("✕", fontSize = 12.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(res.summary, color = MastermindColors.Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        if (res.flags.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(tr("Verify / Watch For:"), color = MastermindColors.Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            res.flags.forEach { flag ->
                                Text("• $flag", color = MastermindColors.Ink, fontSize = 12.5.sp, lineHeight = 17.sp)
                            }
                        }
                        if (res.passedItems.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(tr("Looks Good:"), color = MastermindColors.Accent2, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            res.passedItems.forEach { ok ->
                                Text("✓ $ok", color = MastermindColors.Muted, fontSize = 12.sp, lineHeight = 17.sp)
                            }
                        }
                    }
                }
            }
        }

        if (photos.isEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = tr("No proof photos saved on this job yet. Snap rebar, nail plates, waterproofing, or pre-existing conditions before closing up."),
                color = MastermindColors.Muted,
                fontSize = 13.5.sp
            )
        } else {
            Spacer(modifier = Modifier.height(12.dp))
            photos.forEach { entry ->
                val bmp = remember(entry.filePath) {
                    runCatching {
                        val file = File(entry.filePath)
                        if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
                    }.getOrNull()
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    shape = RoundedCornerShape(11.dp),
                    color = MastermindColors.InputBg,
                    border = BorderStroke(1.dp, MastermindColors.Line)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.phaseTag, color = MastermindColors.Accent2, fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp)
                                Text(entry.timestampLabel, color = MastermindColors.Muted, fontSize = 11.5.sp)
                            }
                            OutlinedButton(
                                onClick = { onDeletePhoto(entry.id) },
                                shape = RoundedCornerShape(7.dp),
                                border = BorderStroke(1.dp, MastermindColors.Line),
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text(tr("✕ Delete"), color = MastermindColors.CoralError, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (bmp != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = entry.caption,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .border(1.dp, MastermindColors.Line, RoundedCornerShape(9.dp))
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onRunAiPreInspect(bmp, entry.phaseTag) },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, MastermindColors.Accent),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("photo_ai_inspect_btn")
                                ) {
                                    Text(Localization.ui("AI_PRE_INSPECT", langCode), color = MastermindColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val existingExif = if (entry.timestampSource == "exif_capture") {
                                            entry.timestampLabel.removePrefix("Captured (EXIF): ").trim()
                                        } else null
                                        markupTarget = Triple(bmp, entry.caption, existingExif)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, MastermindColors.Accent2),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("photo_redline_copy_btn")
                                ) {
                                    Text(Localization.ui("REDLINE_COPY", langCode), color = MastermindColors.Accent2, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(entry.caption, color = MastermindColors.Ink, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    if (!pro.isProUnlocked) {
                        pro.onRequirePro()
                    } else {
                        val letterhead = PrintAndShare.letterheadHtml(pro.companyProfile, pro.isProUnlocked)
                        val escJob = PrintAndShare.escapeHtml(activeProject.name.ifBlank { "My project" })
                        val cardsHtml = photos.joinToString("") { p ->
                            val imgTag = encodeFileToBase64ImgHtml(p.filePath)
                            """
                            <div style='border:1px solid #ccc;border-radius:8px;padding:10px;margin-bottom:14px;page-break-inside:avoid;'>
                              <div style='font-size:12px;font-weight:700;color:#111;'>${PrintAndShare.escapeHtml(p.phaseTag)} &nbsp;·&nbsp; <span style='color:#555;'>${PrintAndShare.escapeHtml(p.timestampLabel)}</span></div>
                              <div style='margin:6px 0 8px;font-size:13.5px;'>${PrintAndShare.escapeHtml(p.caption)}</div>
                              $imgTag
                            </div>
                            """.trimIndent()
                        }
                        val html = "$letterhead<h2>$escJob — Pre-Cover Photo Log</h2><div class='meta'>${photos.size} saved jobsite record(s). EXIF capture dates appear only when embedded by the source camera; imported/snapped previews without EXIF show save time.</div>$cardsHtml<div class='foot'>My Mastermind · Jobsite Photo Log</div>"
                        PrintAndShare.printHtml(context, "$escJob Photo Proof", html)
                    }
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (pro.isProUnlocked) MastermindColors.Accent2 else MastermindColors.Card,
                    contentColor = if (pro.isProUnlocked) MastermindColors.Accent2DarkInk else MastermindColors.Accent
                ),
                border = if (pro.isProUnlocked) null else BorderStroke(1.dp, MastermindColors.Accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("photo_log_print_pdf_btn")
            ) {
                Text(
                    if (pro.isProUnlocked) "🖨️ Print Photo Proof PDF" else "🖨️ Print Photo Proof PDF · PRO",
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

object JobPhotoStorage {
    fun saveBitmap(context: Context, raw: Bitmap, photoId: Long): String? {
        return runCatching {
            val dir = File(context.filesDir, "job_photos").apply { mkdirs() }
            val outFile = File(dir, "proof_$photoId.jpg")
            val longest = max(raw.width, raw.height)
            val scaled = if (longest > 1080) {
                val r = 1080f / longest.toFloat()
                Bitmap.createScaledBitmap(raw, max(1, (raw.width * r).roundToInt()), max(1, (raw.height * r).roundToInt()), true)
            } else raw
            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 84, fos)
            }
            if (scaled !== raw) scaled.recycle()
            outFile.absolutePath
        }.getOrNull()
    }

    fun deleteFile(path: String) {
        runCatching {
            val f = File(path)
            if (f.exists()) f.delete()
        }
    }
}

internal fun readExifCaptureTimestampLabel(context: Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val exif = ExifInterface(stream)
            val raw = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
                ?.takeIf { it.isNotBlank() }
                ?: exif.getAttribute(ExifInterface.TAG_DATETIME_DIGITIZED)
                    ?.takeIf { it.isNotBlank() }
                ?: return@use null
            val parser = SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US)
            val parsedDate = parser.parse(raw) ?: return@use raw
            SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.US).format(parsedDate)
        }
    }.getOrNull()
}

internal fun decodeProofBitmap(context: Context, uri: Uri, maxDim: Int): Bitmap? {
    return runCatching {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, boundsOpts) }
        val longest = max(boundsOpts.outWidth, boundsOpts.outHeight)
        var sample = 1
        while (longest > maxDim && longest / (sample * 2) >= maxDim) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
    }.getOrNull()
}

private fun encodeFileToBase64ImgHtml(filePath: String): String {
    val file = File(filePath)
    if (!file.exists()) return ""
    val bmp = runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull() ?: return ""
    val out = ByteArrayOutputStream()
    bmp.compress(Bitmap.CompressFormat.JPEG, 78, out)
    bmp.recycle()
    val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    return "<img src='data:image/jpeg;base64,$b64' style='width:100%;max-height:360px;object-fit:contain;background:#fff;border:1px solid #ddd;' />"
}
