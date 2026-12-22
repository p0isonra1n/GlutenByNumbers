package com.glutenbynumbers.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.glutenbynumbers.app.model.Additive
import com.glutenbynumbers.app.model.GlutenRisk
import com.glutenbynumbers.app.ocr.IngredientImageAnalyzer
import com.glutenbynumbers.app.ocr.PhotoOcrProcessor
import com.glutenbynumbers.app.ui.GlutenByNumbersUiState
import com.glutenbynumbers.app.ui.components.AdditiveCard
import com.glutenbynumbers.app.ui.components.icon
import com.glutenbynumbers.app.ui.theme.LocalExtendedColors
import java.util.concurrent.Executors

@Composable
fun ScanScreen(
    state: GlutenByNumbersUiState,
    onLiveOcrText: (String) -> Unit,
    onPhotoOcrStarted: () -> Unit,
    onPhotoOcrComplete: (String) -> Unit,
    onScanError: (String) -> Unit,
    onTogglePaused: () -> Unit,
    onToggleTorch: () -> Unit,
    onClearScan: () -> Unit,
    onAdditiveClick: (Additive) -> Unit,
    onToggleBookmark: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val extended = LocalExtendedColors.current
    var showRawText by remember { mutableStateOf(false) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            onScanError("Camera permission was declined. You can still scan ingredient photos from your gallery below.")
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPhotoOcrStarted()
            PhotoOcrProcessor.recognizeFromUri(
                context = context,
                uri = uri,
                onSuccess = onPhotoOcrComplete,
                onError = onScanError
            )
        }
    }

    val openPhotoPicker = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val result = state.scanResult

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Camera Viewport or Permission Card
        item(key = "camera_section") {
            if (hasCameraPermission) {
                CameraOcrPreview(
                    isPaused = state.isScanPaused,
                    isTorchEnabled = state.isTorchEnabled,
                    onTextRecognized = onLiveOcrText,
                    onError = onScanError,
                    onTogglePaused = onTogglePaused,
                    onToggleTorch = onToggleTorch,
                    onPickPhoto = openPhotoPicker
                )
            } else {
                CameraPermissionCard(
                    onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    onPickPhoto = openPhotoPicker
                )
            }
        }

        // Photo OCR loading banner
        if (state.isProcessingPhoto) {
            item(key = "photo_loading") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.5.dp
                        )
                        Text(
                            text = "Reading ingredient numbers from photo…",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // Error banner
        state.scanError?.let { errorMsg ->
            item(key = "scan_error") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = extended.checkLabel.background,
                    border = BorderStroke(1.dp, extended.checkLabel.border)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = extended.checkLabel.foreground,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = errorMsg,
                            style = MaterialTheme.typography.bodySmall,
                            color = extended.checkLabel.foreground
                        )
                    }
                }
            }
        }

        // Verdict banner or live scanning prompt
        if (result.overallRisk != null) {
            item(key = "scan_verdict") {
                val risk = result.overallRisk
                val colors = extended.forRisk(risk)
                val highCount = result.matchedAdditives.count { it.risk == GlutenRisk.HIGH_RISK }
                val checkCount = result.matchedAdditives.count { it.risk == GlutenRisk.CHECK_LABEL }
                val safeCount = result.matchedAdditives.count { it.risk == GlutenRisk.GLUTEN_FREE }

                val title = when {
                    result.explicitGrainMentions.isNotEmpty() ->
                        "Gluten Grain Detected on Label"
                    risk == GlutenRisk.HIGH_RISK ->
                        "$highCount High-Risk Number${if (highCount == 1) "" else "s"} Scanned"
                    risk == GlutenRisk.CHECK_LABEL ->
                        "Source Verification Recommended"
                    else ->
                        "All ${result.matchedAdditives.size} Scanned Numbers Are Gluten-Free"
                }

                val subtitle = when {
                    result.explicitGrainMentions.isNotEmpty() ->
                        "Spotted gluten grain word(s): ${result.explicitGrainMentions.joinToString(", ") { it.replaceFirstChar(Char::uppercase) }}."
                    risk == GlutenRisk.HIGH_RISK ->
                        "Check the pack's 'Contains:' statement and avoid if wheat or barley is declared."
                    risk == GlutenRisk.CHECK_LABEL ->
                        "No high-risk modified starches or barley additives spotted; check imported labels."
                    else ->
                        "No gluten-risk additive numbers spotted. Always verify whole ingredients too."
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.background,
                    border = BorderStroke(1.5.dp, colors.border)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = risk.icon(),
                                contentDescription = null,
                                tint = colors.foreground,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.foreground
                            )
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.foreground.copy(alpha = 0.92f)
                        )
                        Text(
                            text = "$highCount High Risk  •  $checkCount Check Label  •  $safeCount Gluten-Free",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.foreground
                        )

                        OutlinedButton(
                            onClick = onClearScan,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Clear & Scan Again")
                        }
                    }
                }
            }
        } else if (hasCameraPermission && !state.isProcessingPhoto) {
            item(key = "scan_prompt") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Point camera at the ingredient list",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "All OCR runs 100% on-device. Hold steady 10–20 cm from the printed numbers (e.g. 1422, 234, 621, E150d), or tap the gallery icon to scan a saved photo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Detected additives
        if (result.matchedAdditives.isNotEmpty()) {
            item(key = "scan_detected_header") {
                Text(
                    text = "Scanned Additive Numbers (${result.matchedAdditives.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(
                items = result.matchedAdditives,
                key = { "scan_${it.code}" }
            ) { additive ->
                AdditiveCard(
                    additive = additive,
                    isBookmarked = additive.code in state.savedCodes,
                    onClick = { onAdditiveClick(additive) },
                    onToggleBookmark = { onToggleBookmark(additive.code) }
                )
            }
        }

        // Unlisted numbers warning
        if (result.unknownCodes.isNotEmpty()) {
            item(key = "scan_unknown") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "Unlisted numbers detected: ${result.unknownCodes.joinToString(", ")}. Try rescanning closer if a digit was misread, or check the pack's allergen statement.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Collapsible raw OCR text preview
        if (state.scannedText.isNotBlank()) {
            item(key = "raw_ocr_text") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                        TextButton(
                            onClick = { showRawText = !showRawText },
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "View Scanned Text",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Icon(
                                    imageVector = if (showRawText) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = null
                                )
                            }
                        }
                        if (showRawText) {
                            Text(
                                text = state.scannedText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun CameraOcrPreview(
    isPaused: Boolean,
    isTorchEnabled: Boolean,
    onTextRecognized: (String) -> Unit,
    onError: (String) -> Unit,
    onTogglePaused: () -> Unit,
    onToggleTorch: () -> Unit,
    onPickPhoto: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val currentPaused by rememberUpdatedState(isPaused)
    val currentOnText by rememberUpdatedState(onTextRecognized)
    val currentOnError by rememberUpdatedState(onError)

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    var boundCamera by remember { mutableStateOf<Camera?>(null) }

    LaunchedEffect(boundCamera, isTorchEnabled) {
        boundCamera?.let { camera ->
            if (camera.cameraInfo.hasFlashUnit()) {
                camera.cameraControl.enableTorch(isTorchEnabled)
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val analysisExecutor = Executors.newSingleThreadExecutor()
        val analyzer = IngredientImageAnalyzer(
            isPaused = { currentPaused },
            onTextRecognized = { cleaned ->
                ContextCompat.getMainExecutor(context).execute {
                    currentOnText(cleaned)
                }
            },
            onError = { err ->
                ContextCompat.getMainExecutor(context).execute {
                    currentOnError(err)
                }
            }
        )

        var cameraProvider: ProcessCameraProvider? = null
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener(
            {
                try {
                    val provider = cameraProviderFuture.get()
                    cameraProvider = provider

                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }

                    val imageAnalysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                        .also { it.setAnalyzer(analysisExecutor, analyzer) }

                    provider.unbindAll()
                    boundCamera = provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalysis
                    )
                } catch (exc: Exception) {
                    currentOnError(
                        exc.localizedMessage ?: "Camera unavailable on this device. Use gallery photo scan instead."
                    )
                }
            },
            ContextCompat.getMainExecutor(context)
        )

        onDispose {
            boundCamera?.cameraControl?.enableTorch(false)
            boundCamera = null
            cameraProvider?.unbindAll()
            analyzer.close()
            analysisExecutor.shutdown()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(270.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        // Subtle framing reticle
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 48.dp)
                .border(
                    width = 2.dp,
                    color = if (isPaused) Color(0xFFFFD180) else Color.White.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(14.dp)
                )
        )

        // Top-left status pill
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
            shape = RoundedCornerShape(999.dp),
            color = Color.Black.copy(alpha = 0.62f),
            contentColor = Color.White
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isPaused) Color(0xFFFFD180) else Color(0xFF4ADE80))
                )
                Text(
                    text = if (isPaused) "Scan Paused" else "Live OCR Active",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        // Bottom control bar (Torch, Pause/Resume, Gallery Photo)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.45f))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Align ingredients inside box",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.9f)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalIconButton(
                    onClick = onToggleTorch,
                    modifier = Modifier.size(38.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = if (isTorchEnabled) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.22f),
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = if (isTorchEnabled) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                        contentDescription = if (isTorchEnabled) "Turn off flashlight" else "Turn on flashlight",
                        modifier = Modifier.size(19.dp)
                    )
                }

                FilledTonalIconButton(
                    onClick = onTogglePaused,
                    modifier = Modifier.size(38.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = Color.White.copy(alpha = 0.22f),
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = if (isPaused) "Resume live scanning" else "Pause live scanning",
                        modifier = Modifier.size(20.dp)
                    )
                }

                FilledTonalIconButton(
                    onClick = onPickPhoto,
                    modifier = Modifier.size(38.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = Color.White.copy(alpha = 0.22f),
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = "Scan from photo library",
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraPermissionCard(
    onRequestPermission: () -> Unit,
    onPickPhoto: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Text(
                text = "Scan Ingredient Labels",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Point your camera at a product's ingredient panel to automatically detect food additive numbers (100–1521) and gluten grains. Text recognition runs 100% offline on your device.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = onRequestPermission,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text("Enable Camera Scanner")
            }

            OutlinedButton(
                onClick = onPickPhoto,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhotoLibrary,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text("Scan from Photo Library")
            }
        }
    }
}
