package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.PhotoScanMode
import com.example.data.SnapScanUiState
import com.example.model.BasketItem
import com.example.ui.theme.MastermindColors
import kotlin.math.max
import com.example.ui.components.tr

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SnapMaterialCheckoffDialog(
    basketItems: List<BasketItem>,
    scanState: SnapScanUiState,
    autoCheckHighConfidence: Boolean,
    lastAutoCheckedIds: List<Long>,
    onToggleAutoCheck: () -> Unit,
    onAnalyzePhoto: (Bitmap, PhotoScanMode) -> Unit,
    onToggleHitSelection: (Long) -> Unit,
    onApplySelectedMatches: () -> Unit,
    onUndoLastAutoCheck: () -> Unit,
    onResetScan: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var scanMode by remember { mutableStateOf(PhotoScanMode.SINGLE_ITEM) }
    var hasCameraPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var torchOn by remember { mutableStateOf(false) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    val loadedCount = basketItems.count { it.checked }
    val uncheckedItems = remember(basketItems) { basketItems.filter { !it.checked } }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPerm = granted
        if (!granted) {
            cameraError = "Camera permission denied — tap Pick Photo below to load a shot from your gallery instead."
        } else {
            cameraError = null
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val bmp = decodeSampledBitmap(context, uri, 1280)
            if (bmp != null) {
                cameraError = null
                previewBitmap = bmp
                onAnalyzePhoto(bmp, scanMode)
            } else {
                cameraError = "Could not load that image. Try another photo."
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPerm) {
            cameraLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(MastermindColors.Bg),
            color = MastermindColors.Bg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr("📸 Snap-to-Checkoff"),
                            color = MastermindColors.Accent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "Cart progress: $loadedCount / ${basketItems.size} loaded · ${uncheckedItems.size} left",
                            color = MastermindColors.Muted,
                            fontSize = 13.sp
                        )
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("snap_scanner_close"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MastermindColors.Line)
                    ) {
                        Text(tr("Done ✕"), color = MastermindColors.Ink, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Mode Switcher: Single Item vs Full Spread
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isSingle = scanMode == PhotoScanMode.SINGLE_ITEM
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 52.dp)
                            .clickable { scanMode = PhotoScanMode.SINGLE_ITEM }
                            .testTag("snap_mode_single"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSingle) MastermindColors.Accent else MastermindColors.Card,
                        border = BorderStroke(1.dp, if (isSingle) MastermindColors.Accent else MastermindColors.Line)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = tr("📦 Single Item"),
                                color = if (isSingle) MastermindColors.AccentDarkInk else MastermindColors.Ink,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = tr("Snap each item as you grab it"),
                                color = if (isSingle) MastermindColors.AccentDarkInk.copy(alpha = 0.85f) else MastermindColors.Muted,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    val isSpread = scanMode == PhotoScanMode.FULL_SPREAD
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 52.dp)
                            .clickable { scanMode = PhotoScanMode.FULL_SPREAD }
                            .testTag("snap_mode_spread"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSpread) MastermindColors.Accent2 else MastermindColors.Card,
                        border = BorderStroke(1.dp, if (isSpread) MastermindColors.Accent2 else MastermindColors.Line)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = tr("🚚 Full Spread"),
                                color = if (isSpread) MastermindColors.Accent2DarkInk else MastermindColors.Ink,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = tr("Mark whole pile/cart at once"),
                                color = if (isSpread) MastermindColors.Accent2DarkInk.copy(alpha = 0.85f) else MastermindColors.Muted,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Auto-Check High Confidence Toggle
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .clickable { onToggleAutoCheck() }
                        .testTag("snap_auto_check_toggle"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (autoCheckHighConfidence) MastermindColors.Accent2.copy(alpha = 0.14f) else MastermindColors.Card,
                    border = BorderStroke(
                        1.dp,
                        if (autoCheckHighConfidence) MastermindColors.Accent2 else MastermindColors.Line
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            checked = autoCheckHighConfidence,
                            onCheckedChange = { onToggleAutoCheck() },
                            colors = CheckboxDefaults.colors(
                                checkedColor = MastermindColors.Accent2,
                                uncheckedColor = MastermindColors.Muted,
                                checkmarkColor = MastermindColors.Accent2DarkInk
                            )
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr("⚡ Auto-Check High-Confidence Matches"),
                                color = MastermindColors.Ink,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = if (autoCheckHighConfidence) {
                                    "Marks clear matches off your cart immediately (with 1-tap Undo)."
                                } else {
                                    "Lets you review and confirm every match before checking off."
                                },
                                color = MastermindColors.Muted,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (uncheckedItems.isEmpty() && scanState is SnapScanUiState.Idle) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MastermindColors.Accent2.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, MastermindColors.Accent2)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = tr("✅ Cart 100% Loaded!"),
                                color = MastermindColors.Accent2,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = tr("Every material on this project is already checked off."),
                                color = MastermindColors.Ink,
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    val showingCapturedResult = scanState !is SnapScanUiState.Idle && previewBitmap != null

                    if (!showingCapturedResult) {
                        if (hasCameraPerm) {
                            val cameraController = remember {
                                LifecycleCameraController(context).apply {
                                    cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                                    setEnabledUseCases(CameraController.IMAGE_CAPTURE)
                                }
                            }

                            DisposableEffect(lifecycleOwner, cameraController) {
                                runCatching {
                                    cameraController.bindToLifecycle(lifecycleOwner)
                                }.onFailure {
                                    cameraError = "Live camera preview unavailable here — use Pick Photo below to scan an image."
                                }
                                onDispose {
                                    runCatching { cameraController.unbind() }
                                }
                            }

                            LaunchedEffect(torchOn) {
                                runCatching { cameraController.enableTorch(torchOn) }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 520.dp)
                                    .aspectRatio(4f / 3f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(
                                        2.dp,
                                        if (scanMode == PhotoScanMode.FULL_SPREAD) MastermindColors.Accent2 else MastermindColors.Accent,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .background(Color.Black),
                                contentAlignment = Alignment.Center
                            ) {
                                AndroidView(
                                    factory = { ctx ->
                                        PreviewView(ctx).apply {
                                            scaleType = PreviewView.ScaleType.FILL_CENTER
                                            controller = cameraController
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .background(Color.Black.copy(alpha = 0.55f))
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = if (scanMode == PhotoScanMode.SINGLE_ITEM) {
                                            "Frame the material, bundle, or label clearly and tap Snap Item"
                                        } else {
                                            "Pull back to fit the full cart, pallet, or tailgate spread in view"
                                        },
                                        color = Color.White,
                                        fontSize = 12.5.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            FlowRow(
                                modifier = Modifier.widthIn(max = 520.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val executor = ContextCompat.getMainExecutor(context)
                                        cameraController.takePicture(
                                            executor,
                                            object : ImageCapture.OnImageCapturedCallback() {
                                                override fun onCaptureSuccess(image: ImageProxy) {
                                                    val bmp = imageProxyToOrientedBitmap(image)
                                                    image.close()
                                                    if (bmp != null) {
                                                        cameraError = null
                                                        previewBitmap = bmp
                                                        onAnalyzePhoto(bmp, scanMode)
                                                    } else {
                                                        cameraError = "Could not process camera snapshot."
                                                    }
                                                }

                                                override fun onError(exception: ImageCaptureException) {
                                                    cameraError = "Camera snap failed — try Pick Photo if testing on an emulator."
                                                }
                                            }
                                        )
                                    },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 52.dp)
                                        .testTag("snap_capture_btn"),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (scanMode == PhotoScanMode.FULL_SPREAD) MastermindColors.Accent2 else MastermindColors.Accent,
                                        contentColor = if (scanMode == PhotoScanMode.FULL_SPREAD) MastermindColors.Accent2DarkInk else MastermindColors.AccentDarkInk
                                    )
                                ) {
                                    Text(
                                        text = if (scanMode == PhotoScanMode.SINGLE_ITEM) "📸 Snap & Check Item" else "📸 Snap Full Spread",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp
                                    )
                                }

                                OutlinedButton(
                                    onClick = { torchOn = !torchOn },
                                    modifier = Modifier.defaultMinSize(minHeight = 52.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (torchOn) MastermindColors.Accent else MastermindColors.Line)
                                ) {
                                    Text(
                                        text = if (torchOn) "🔦 On" else "🔦 Light",
                                        color = if (torchOn) MastermindColors.Accent else MastermindColors.Ink,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 52.dp)
                                        .testTag("snap_pick_photo_btn"),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, MastermindColors.Accent2)
                                ) {
                                    Text(tr("🖼️ Pick Photo"), color = MastermindColors.Accent2, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 520.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = MastermindColors.Card,
                                border = BorderStroke(1.dp, MastermindColors.Accent)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = tr("Camera access lets you snap lumber, bags, and full carts right in the aisle."),
                                        color = MastermindColors.Ink,
                                        fontSize = 14.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = { cameraLauncher.launch(Manifest.permission.CAMERA) },
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MastermindColors.Accent,
                                                contentColor = MastermindColors.AccentDarkInk
                                            )
                                        ) {
                                            Text(tr("Enable Camera"), fontWeight = FontWeight.ExtraBold)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                photoPickerLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, MastermindColors.Accent2)
                                        ) {
                                            Text(tr("🖼️ Pick Photo"), color = MastermindColors.Accent2, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Show captured thumbnail + scan state results
                        previewBitmap?.let { bmp ->
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = tr("Captured supply photo for cart checkoff"),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 520.dp)
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.5.dp, MastermindColors.Line, RoundedCornerShape(14.dp))
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }

                    if (!cameraError.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 520.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = MastermindColors.CoralError.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, MastermindColors.CoralError)
                        ) {
                            Text(
                                text = cameraError!!,
                                color = MastermindColors.CoralError,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // AI State Panels
                    when (scanState) {
                        is SnapScanUiState.Idle -> Unit
                        is SnapScanUiState.Analyzing -> {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 520.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = MastermindColors.Card,
                                border = BorderStroke(1.dp, MastermindColors.Accent)
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(
                                        color = MastermindColors.Accent,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = if (scanState.mode == PhotoScanMode.SINGLE_ITEM) {
                                            "Matching item against your cart list…"
                                        } else {
                                            "Scanning whole spread against ${uncheckedItems.size} remaining items…"
                                        },
                                        color = MastermindColors.Ink,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        is SnapScanUiState.Error -> {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 520.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = MastermindColors.CoralError.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, MastermindColors.CoralError)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = tr("Could Not Read Materials"),
                                        color = MastermindColors.CoralError,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = scanState.message,
                                        color = MastermindColors.Ink,
                                        fontSize = 13.5.sp
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                val bmp = previewBitmap
                                                if (bmp != null) onAnalyzePhoto(bmp, scanMode) else onResetScan()
                                            },
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                            shape = RoundedCornerShape(9.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MastermindColors.Accent,
                                                contentColor = MastermindColors.AccentDarkInk
                                            )
                                        ) {
                                            Text(tr("↻ Retry Scan"), fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                previewBitmap = null
                                                onResetScan()
                                            },
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                            shape = RoundedCornerShape(9.dp),
                                            border = BorderStroke(1.dp, MastermindColors.Line)
                                        ) {
                                            Text(tr("📷 New Shot"), color = MastermindColors.Ink, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }

                        is SnapScanUiState.Success -> {
                            val analysis = scanState.analysis
                            val selectedToMark = analysis.matches.count { it.selectedForCheckoff }

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 520.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = MastermindColors.Card,
                                border = BorderStroke(1.2.dp, MastermindColors.Accent2)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = if (analysis.mode == PhotoScanMode.FULL_SPREAD) {
                                            "🚚 Spread Scan Complete"
                                        } else {
                                            "📦 Item Scan Complete"
                                        },
                                        color = MastermindColors.Accent2,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = analysis.summary,
                                        color = MastermindColors.Ink,
                                        fontSize = 13.5.sp
                                    )

                                    if (lastAutoCheckedIds.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp),
                                            color = MastermindColors.Accent2.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, MastermindColors.Accent2)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "✓ Checked off ${lastAutoCheckedIds.size} item${if (lastAutoCheckedIds.size == 1) "" else "s"}!",
                                                    color = MastermindColors.Accent2,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 14.sp,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                OutlinedButton(
                                                    onClick = onUndoLastAutoCheck,
                                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                                    shape = RoundedCornerShape(8.dp),
                                                    border = BorderStroke(1.dp, MastermindColors.Accent2)
                                                ) {
                                                    Text(tr("↺ Undo"), color = MastermindColors.Ink, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }

                                    if (analysis.matches.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        analysis.matches.forEach { hit ->
                                            val alreadyMarked = hit.basketItemId in lastAutoCheckedIds
                                            Surface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 3.dp)
                                                    .clickable(enabled = !alreadyMarked) {
                                                        onToggleHitSelection(hit.basketItemId)
                                                    },
                                                shape = RoundedCornerShape(9.dp),
                                                color = MastermindColors.InputBg,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (alreadyMarked || hit.selectedForCheckoff) MastermindColors.Accent2 else MastermindColors.Line
                                                )
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Checkbox(
                                                        checked = alreadyMarked || hit.selectedForCheckoff,
                                                        enabled = !alreadyMarked,
                                                        onCheckedChange = { onToggleHitSelection(hit.basketItemId) },
                                                        colors = CheckboxDefaults.colors(
                                                            checkedColor = MastermindColors.Accent2,
                                                            uncheckedColor = MastermindColors.Muted,
                                                            checkmarkColor = MastermindColors.Accent2DarkInk
                                                        )
                                                    )
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = hit.title,
                                                            color = if (alreadyMarked) MastermindColors.Accent2 else MastermindColors.Ink,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 13.5.sp
                                                        )
                                                        Text(
                                                            text = "${hit.confidence} · ${hit.reason}" + if (alreadyMarked) " · Checked Off ✓" else "",
                                                            color = MastermindColors.Muted,
                                                            fontSize = 12.sp
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        if (selectedToMark > 0) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Button(
                                                onClick = onApplySelectedMatches,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .defaultMinSize(minHeight = 50.dp)
                                                    .testTag("snap_apply_matches_btn"),
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MastermindColors.Accent2,
                                                    contentColor = MastermindColors.Accent2DarkInk
                                                )
                                            ) {
                                                Text(
                                                    "✓ Check Off $selectedToMark Matched Item${if (selectedToMark == 1) "" else "s"}",
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 14.5.sp
                                                )
                                            }
                                        }
                                    }

                                    if (analysis.unlistedSpotted.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "Also spotted (not on cart list): ${analysis.unlistedSpotted.joinToString(", ")}",
                                            color = MastermindColors.Muted,
                                            fontSize = 12.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                previewBitmap = null
                                                onResetScan()
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("snap_next_btn"),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MastermindColors.Accent,
                                                contentColor = MastermindColors.AccentDarkInk
                                            )
                                        ) {
                                            Text(tr("📸 Snap Next"), fontWeight = FontWeight.ExtraBold)
                                        }
                                        OutlinedButton(
                                            onClick = onDismiss,
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 48.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, MastermindColors.Line)
                                        ) {
                                            Text(tr("Back to Cart"), color = MastermindColors.Ink, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun imageProxyToOrientedBitmap(image: ImageProxy): Bitmap? {
    val raw = runCatching { image.toBitmap() }.getOrNull() ?: return null
    val rotation = image.imageInfo.rotationDegrees
    if (rotation == 0) return raw
    val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
    val rotated = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
    if (rotated !== raw) raw.recycle()
    return rotated
}

private fun decodeSampledBitmap(context: Context, uri: Uri, maxDim: Int): Bitmap? {
    return runCatching {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val longest = max(boundsOpts.outWidth, boundsOpts.outHeight)
        var sample = 1
        if (longest > maxDim) {
            while (longest / (sample * 2) >= maxDim) {
                sample *= 2
            }
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    }.getOrNull()
}
