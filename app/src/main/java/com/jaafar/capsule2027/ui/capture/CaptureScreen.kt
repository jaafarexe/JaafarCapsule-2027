package com.jaafar.capsule2027.ui.capture

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.media.MediaCodecList
import android.media.MediaFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jaafar.capsule2027.R
import com.jaafar.capsule2027.core.designsystem.components.AmbientMeshBackground
import com.jaafar.capsule2027.core.designsystem.components.LiquidGlassButton
import com.jaafar.capsule2027.core.designsystem.components.LiquidGlassCard
import com.jaafar.capsule2027.core.designsystem.components.LiquidGlassChip
import com.jaafar.capsule2027.core.designsystem.components.MagneticSealAnimation
import com.jaafar.capsule2027.core.designsystem.haptics.CapsuleHaptics
import com.jaafar.capsule2027.core.designsystem.theme.CapsuleTheme
import com.jaafar.capsule2027.domain.model.Mood
import com.jaafar.capsule2027.notifications.OemBatteryHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@SuppressLint("MissingPermission")
@Composable
fun CaptureScreen(
    onFinished: () -> Unit,
    viewModel: CaptureViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val colors = CapsuleTheme.colors
    val scope = rememberCoroutineScope()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var hasPermissions by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { res ->
        hasPermissions = res[Manifest.permission.CAMERA] == true && res[Manifest.permission.RECORD_AUDIO] == true
    }

    LaunchedEffect(Unit) {
        if (!hasPermissions) {
            permLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
        }
    }

    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var activeCamera by remember { mutableStateOf<Camera?>(null) }
    var videoCapture by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }
    var activeRecording by remember { mutableStateOf<Recording?>(null) }
    val previewView = remember { PreviewView(context).apply { implementationMode = PreviewView.ImplementationMode.PERFORMANCE } }
    val sweepProgress = remember { Animatable(0f) }

    // Bind camera ONLY during VIEWFINDER / RECORDING; IMMEDIATELY unbind on finalize (ZERO preview invariant!)
    DisposableEffect(hasPermissions, state.isFrontCamera, state.phase) {
        if (!hasPermissions || (state.phase != CapturePhase.VIEWFINDER && state.phase != CapturePhase.RECORDING)) {
            cameraProvider?.unbindAll()
            activeCamera = null
            return@DisposableEffect onDispose { }
        }

        val future = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        future.addListener({
            try {
                val provider = future.get()
                cameraProvider = provider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val qualitySelector = QualitySelector.fromOrderedList(
                    listOf(Quality.FHD, Quality.HD, Quality.SD),
                    FallbackStrategy.lowerQualityOrHigherThan(Quality.SD)
                )
                val recorder = Recorder.Builder()
                    .setQualitySelector(qualitySelector)
                    .build()
                val vc = VideoCapture.withOutput(recorder)
                val selector = if (state.isFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                provider.unbindAll()
                val cam = provider.bindToLifecycle(lifecycleOwner, selector, preview, vc)
                activeCamera = cam
                videoCapture = vc
            } catch (_: Throwable) {
            }
        }, executor)

        onDispose {
            activeRecording?.stop()
        }
    }

    LaunchedEffect(state.torchEnabled, activeCamera) {
        try {
            if (activeCamera?.cameraInfo?.hasFlashUnit() == true) {
                activeCamera?.cameraControl?.enableTorch(state.torchEnabled)
            }
        } catch (_: Throwable) {
        }
    }

    fun startOneSecondCapture() {
        val vc = videoCapture ?: return
        if (state.phase != CapturePhase.VIEWFINDER) return
        if (!viewModel.hasEnoughStorage()) {
            viewModel.onRecordingFinalized(false, context.getString(R.string.capture_storage_low))
            return
        }

        val outputFile = viewModel.pendingOutputFile()
        if (outputFile.exists()) outputFile.delete()
        val codecName = if (state.preferHevc && isHevcHardwareSupported()) "HEVC" else "H264"
        val outputOptions = FileOutputOptions.Builder(outputFile).build()

        CapsuleHaptics.shutterStart(context)
        activeRecording = vc.output
            .prepareRecording(context, outputOptions)
            .withAudioEnabled()
            .start(ContextCompat.getMainExecutor(context)) { event ->
                when (event) {
                    is VideoRecordEvent.Start -> {
                        viewModel.onRecordingStarted(codecName)
                        scope.launch {
                            sweepProgress.snapTo(0f)
                            sweepProgress.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(
                                    durationMillis = CaptureViewModel.CAPTURE_DURATION_MS.toInt(),
                                    easing = LinearEasing
                                )
                            )
                        }
                        scope.launch {
                            delay(500L)
                            CapsuleHaptics.halfSecondTick(context)
                            delay(500L)
                            // HARD INVARIANT #2: Strict 1000ms auto-stop!
                            activeRecording?.stop()
                        }
                    }
                    is VideoRecordEvent.Finalize -> {
                        // Immediately unbind camera so zero captured frame can ever flash!
                        cameraProvider?.unbindAll()
                        activeCamera = null
                        activeRecording = null
                        if (!event.hasError()) {
                            CapsuleHaptics.autoStopDoublePulse(context)
                            viewModel.onRecordingFinalized(true)
                        } else {
                            viewModel.onRecordingFinalized(
                                false,
                                context.getString(R.string.capture_error_generic)
                            )
                        }
                    }
                }
            }
    }

    // Auto-dismiss after 2200ms on SEALED confirmation
    LaunchedEffect(state.phase) {
        if (state.phase == CapturePhase.SEALED) {
            delay(2200L)
            onFinished()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = state.phase,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(200)) },
            label = "capturePhase"
        ) { phase ->
            when (phase) {
                CapturePhase.VIEWFINDER, CapturePhase.RECORDING -> {
                    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                        if (hasPermissions) {
                            AndroidView(
                                factory = { previewView },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            AmbientMeshBackground {
                                Box(
                                    modifier = Modifier.fillMaxSize().padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    LiquidGlassCard(shape = RoundedCornerShape(28.dp)) {
                                        Column(
                                            modifier = Modifier.padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.capture_perm_title),
                                                style = MaterialTheme.typography.titleLarge,
                                                color = colors.textPrimary,
                                                textAlign = TextAlign.Center
                                            )
                                            Text(
                                                text = stringResource(R.string.capture_perm_body),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = colors.textSecondary,
                                                textAlign = TextAlign.Center
                                            )
                                            LiquidGlassButton(
                                                onClick = {
                                                    permLauncher.launch(
                                                        arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                                                    )
                                                },
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.capture_grant_permission),
                                                    color = colors.onPrimaryAccent
                                                )
                                            }
                                            LiquidGlassButton(
                                                onClick = { OemBatteryHelper.openAppDetails(context) },
                                                isPrimary = false,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.capture_open_settings),
                                                    color = colors.textPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Floating Glass Top Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlassIconCircle(
                                onClick = {
                                    if (phase != CapturePhase.RECORDING) {
                                        viewModel.discardPending()
                                        onFinished()
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.capture_close),
                                    tint = Color.White
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (!state.isFrontCamera) {
                                    GlassIconCircle(onClick = viewModel::toggleTorch) {
                                        Icon(
                                            imageVector = if (state.torchEnabled) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                                            contentDescription = null,
                                            tint = if (state.torchEnabled) Color(0xFFFBBF24) else Color.White
                                        )
                                    }
                                }
                                GlassIconCircle(
                                    onClick = { if (phase != CapturePhase.RECORDING) viewModel.toggleCameraLens() }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Cameraswitch,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }
                            }
                        }

                        // Bottom Instruction Pill + 1000ms Sweep Shutter
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(bottom = 28.dp, start = 20.dp, end = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            if (state.errorMessage != null) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(Color(0xCCDC2626))
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = state.errorMessage!!,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color(0x880B0B0C))
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = stringResource(
                                        if (phase == CapturePhase.RECORDING) R.string.capture_recording_label
                                        else R.string.capture_instruction
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }

                            // Tactile Shutter Button with Precision 1000ms Sweep Ring
                            Box(
                                modifier = Modifier
                                    .size(92.dp)
                                    .clickable(
                                        enabled = hasPermissions && phase == CapturePhase.VIEWFINDER,
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = ::startOneSecondCapture
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.matchParentSize()) {
                                    val stroke = 5.dp.toPx()
                                    val arcSize = Size(size.width - stroke, size.height - stroke)
                                    val tl = Offset(stroke / 2f, stroke / 2f)
                                    drawArc(
                                        color = Color.White.copy(alpha = 0.35f),
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        topLeft = tl,
                                        size = arcSize,
                                        style = Stroke(width = stroke)
                                    )
                                    if (phase == CapturePhase.RECORDING) {
                                        drawArc(
                                            color = colors.primaryAccent,
                                            startAngle = -90f,
                                            sweepAngle = sweepProgress.value * 360f,
                                            useCenter = false,
                                            topLeft = tl,
                                            size = arcSize,
                                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(if (phase == CapturePhase.RECORDING) 36.dp else 66.dp)
                                        .clip(if (phase == CapturePhase.RECORDING) RoundedCornerShape(10.dp) else CircleShape)
                                        .background(if (phase == CapturePhase.RECORDING) Color(0xFFEF4444) else Color.White)
                                )
                            }
                        }
                    }
                }

                // Abstract Glass Mood & Note Sheet (ZERO captured video frame or preview!)
                CapturePhase.MOOD_SHEET, CapturePhase.SAVING -> {
                    AmbientMeshBackground {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .navigationBarsPadding()
                                .imePadding()
                                .padding(horizontal = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(28.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(22.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(colors.lockedBadgeFill),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = colors.primaryAccent
                                        )
                                    }
                                    Text(
                                        text = stringResource(R.string.capture_mood_header),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = colors.textPrimary
                                    )

                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        maxItemsInEachRow = 4,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Mood.entries.forEach { mood ->
                                            val moodAccent = Color(mood.accentHex)
                                            LiquidGlassChip(
                                                selected = state.selectedMood == mood,
                                                accentColor = moodAccent,
                                                onClick = { viewModel.selectMood(mood) }
                                            ) {
                                                Text(text = mood.emoji, fontSize = 15.sp)
                                                Text(
                                                    text = mood.arabicLabel,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = colors.textPrimary
                                                )
                                            }
                                        }
                                    }

                                    // Single-line frosted reflection input (max 140 chars)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(colors.glassTintFallback)
                                            .padding(horizontal = 16.dp, vertical = 14.dp)
                                    ) {
                                        if (state.note.isEmpty()) {
                                            Text(
                                                text = stringResource(R.string.capture_note_placeholder),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = colors.textSecondary
                                            )
                                        }
                                        BasicTextField(
                                            value = state.note,
                                            onValueChange = viewModel::updateNote,
                                            singleLine = true,
                                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                                            cursorBrush = SolidColor(colors.primaryAccent),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    Text(
                                        text = "${state.note.length} / 140",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textSecondary,
                                        modifier = Modifier.align(Alignment.End)
                                    )

                                    LiquidGlassButton(
                                        onClick = viewModel::sealCapture,
                                        enabled = phase != CapturePhase.SAVING,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        if (phase == CapturePhase.SAVING) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                color = colors.onPrimaryAccent,
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Text(
                                                text = stringResource(R.string.capture_save_cta),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = colors.onPrimaryAccent
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // HARD INVARIANT #5: Display ONLY the exact required message!
                CapturePhase.SEALED -> {
                    AmbientMeshBackground {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = onFinished
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(24.dp),
                                modifier = Modifier.padding(24.dp)
                            ) {
                                MagneticSealAnimation()
                                Text(
                                    text = stringResource(R.string.capture_saved_exact),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassIconCircle(
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color(0x660B0B0C)),
        contentAlignment = Alignment.Center
    ) {
        IconButton(onClick = onClick) {
            content()
        }
    }
}

private fun isHevcHardwareSupported(): Boolean {
    return try {
        val list = MediaCodecList(MediaCodecList.REGULAR_CODECS)
        list.codecInfos.any { info ->
            info.isEncoder && info.supportedTypes.any { it.equals(MediaFormat.MIMETYPE_VIDEO_HEVC, ignoreCase = true) }
        }
    } catch (_: Throwable) {
        false
    }
}
