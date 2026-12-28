package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.model.CrewCutSheet
import com.example.model.CrewQrCodec
import com.example.ui.theme.MastermindColors
import com.example.util.PrintAndShare
import com.example.util.QrCodeUtils
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.example.ui.components.tr

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QrScannerDialog(
    onDismiss: () -> Unit,
    onQrDecoded: (String) -> Boolean
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var torchOn by remember { mutableStateOf(false) }
    var showPasteBox by remember { mutableStateOf(false) }
    var pasteTxt by remember { mutableStateOf("") }
    var statusError by remember { mutableStateOf<String?>(null) }
    var scanHandled by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPerm = granted
        if (!granted) {
            statusError = "Camera permission denied — you can still scan from a photo or paste a cut code below."
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val image = InputImage.fromFilePath(context, uri)
                val opts = BarcodeScannerOptions.Builder()
                    .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                    .build()
                BarcodeScanning.getClient(opts).process(image)
                    .addOnSuccessListener { barcodes ->
                        val raw = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue
                        if (raw != null) {
                            if (!onQrDecoded(raw)) {
                                statusError = "Could not read cut sheet from that QR."
                            }
                        } else {
                            statusError = "No QR code found in that photo. Try a clearer shot."
                        }
                    }
                    .addOnFailureListener {
                        statusError = "Could not scan that photo."
                    }
            }.onFailure {
                statusError = "Could not open selected photo."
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
                            tr("📲 Scan Foreman QR"),
                            color = MastermindColors.Accent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                        Text(
                            tr("Point at the foreman's phone or printed blueprint QR"),
                            color = MastermindColors.Muted,
                            fontSize = 13.sp
                        )
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("qr_scanner_close"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MastermindColors.Line)
                    ) {
                        Text(tr("Close ✕"), color = MastermindColors.Ink, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (hasCameraPerm) {
                    val cameraController = remember {
                        LifecycleCameraController(context).apply {
                            cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                            setEnabledUseCases(CameraController.IMAGE_ANALYSIS)
                        }
                    }

                    DisposableEffect(lifecycleOwner, cameraController) {
                        val opts = BarcodeScannerOptions.Builder()
                            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                            .build()
                        val scanner = BarcodeScanning.getClient(opts)
                        val executor = ContextCompat.getMainExecutor(context)
                        cameraController.setImageAnalysisAnalyzer(
                            executor,
                            MlKitAnalyzer(
                                listOf(scanner),
                                CameraController.COORDINATE_SYSTEM_VIEW_REFERENCED,
                                executor
                            ) { result ->
                                if (scanHandled) return@MlKitAnalyzer
                                val barcodes = result?.getValue(scanner) ?: return@MlKitAnalyzer
                                val hit = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue
                                if (hit != null) {
                                    scanHandled = true
                                    if (!onQrDecoded(hit)) {
                                        scanHandled = false
                                        statusError = "Scanned QR was empty or invalid."
                                    }
                                }
                            }
                        )
                        runCatching {
                            cameraController.bindToLifecycle(lifecycleOwner)
                        }.onFailure {
                            statusError = "Camera preview unavailable on this device. Use Scan from Photo or Paste Code below."
                        }
                        onDispose {
                            runCatching {
                                cameraController.clearImageAnalysisAnalyzer()
                                cameraController.unbind()
                                scanner.close()
                            }
                        }
                    }

                    LaunchedEffect(torchOn) {
                        runCatching { cameraController.enableTorch(torchOn) }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 520.dp)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .border(2.dp, MastermindColors.Accent, RoundedCornerShape(16.dp))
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
                        // Viewfinder framing corners
                        Box(
                            modifier = Modifier
                                .size(220.dp)
                                .border(2.5.dp, MastermindColors.Accent, RoundedCornerShape(14.dp))
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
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
                                tr("Camera access lets you snap the foreman's QR code live on the jobsite."),
                                color = MastermindColors.Ink,
                                fontSize = 14.5.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { cameraLauncher.launch(Manifest.permission.CAMERA) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MastermindColors.Accent,
                                    contentColor = MastermindColors.AccentDarkInk
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(tr("Enable Camera"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (!statusError.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 520.dp)
                            .padding(bottom = 10.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = MastermindColors.CoralError.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, MastermindColors.CoralError)
                    ) {
                        Text(
                            text = statusError!!,
                            color = MastermindColors.CoralError,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                FlowRow(
                    modifier = Modifier.widthIn(max = 520.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (hasCameraPerm) {
                        OutlinedButton(
                            onClick = { torchOn = !torchOn },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (torchOn) MastermindColors.Accent else MastermindColors.Line)
                        ) {
                            Text(
                                text = if (torchOn) "🔦 Light ON" else "🔦 Light",
                                color = if (torchOn) MastermindColors.Accent else MastermindColors.Ink,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("qr_pick_photo_btn"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MastermindColors.Accent2)
                    ) {
                        Text(
                            tr("🖼️ Scan from Photo"),
                            color = MastermindColors.Accent2,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = { showPasteBox = !showPasteBox },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("qr_toggle_paste_btn"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MastermindColors.Line)
                    ) {
                        Text(
                            tr("📋 Paste Cut Code"),
                            color = MastermindColors.Ink,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (showPasteBox) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 520.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = MastermindColors.Card,
                        border = BorderStroke(1.dp, MastermindColors.Line)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                tr("Paste a texted MMCUT1 code or cut instructions:"),
                                color = MastermindColors.Muted,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = pasteTxt,
                                onValueChange = { pasteTxt = it },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2,
                                maxLines = 4,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MastermindColors.Accent,
                                    unfocusedBorderColor = MastermindColors.Line,
                                    focusedTextColor = MastermindColors.Ink,
                                    unfocusedTextColor = MastermindColors.Ink,
                                    focusedContainerColor = MastermindColors.InputBg,
                                    unfocusedContainerColor = MastermindColors.InputBg
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    if (!onQrDecoded(pasteTxt)) {
                                        statusError = "Nothing valid to load — paste the MMCUT1 code or instructions."
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp),
                                shape = RoundedCornerShape(9.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MastermindColors.Accent2,
                                    contentColor = MastermindColors.Accent2DarkInk
                                )
                            ) {
                                Text(tr("Load Cuts & Instructions"), fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QrZoomDialog(
    sheet: CrewCutSheet,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val payload = remember(sheet) { CrewQrCodec.encode(sheet) }
    val qrBitmap: Bitmap? = remember(payload) { QrCodeUtils.generateQrBitmap(payload, 720) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
                .widthIn(max = 520.dp),
            shape = RoundedCornerShape(18.dp),
            color = MastermindColors.Card,
            border = BorderStroke(1.5.dp, MastermindColors.Accent)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = sheet.title,
                    color = MastermindColors.Accent,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 19.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "${sheet.cuts.size} cut item${if (sheet.cuts.size == 1) "" else "s"} · Have your cut guy scan this QR",
                    color = MastermindColors.Muted,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                if (qrBitmap != null) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .aspectRatio(1f)
                    ) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "QR code for ${sheet.title}",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp)
                        )
                    }
                }
                if (sheet.instructions.isNotBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = sheet.instructions,
                        color = MastermindColors.Ink,
                        fontSize = 13.sp,
                        maxLines = 4
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            PrintAndShare.copyToClipboard(
                                context,
                                sheet.title,
                                payload,
                                "Cut code copied"
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MastermindColors.Line)
                    ) {
                        Text(tr("Copy Code"), color = MastermindColors.Ink, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MastermindColors.Accent,
                            contentColor = MastermindColors.AccentDarkInk
                        )
                    ) {
                        Text(tr("Done"), fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
