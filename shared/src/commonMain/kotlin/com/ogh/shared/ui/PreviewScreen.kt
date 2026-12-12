package com.ogh.shared.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import com.ogh.shared.domain.*
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** Platform-neutral state for the focused stream preview and its live controls. */
data class PreviewUiState(
    val streamState: StreamState,
    val statusMessage: String,
    val stats: StreamingStats,
    val destinations: List<Destination>,
    val videoSettings: VideoSettings,
    val audioSettings: AudioSettings,
    val availableVideoSources: List<VideoSource>,
    val isSourceSwitching: Boolean = false,
)
@Composable
fun PreviewScreen(
    state: PreviewUiState,
    onImageChanged: (ImageAdjustments) -> Unit,
    previewContent: @Composable (Modifier) -> Unit,
    onSelectScreen: () -> Unit,
    onSelectCamera: () -> Unit,
    onToggleMicrophone: () -> Unit,
    onToggleSystemAudio: () -> Unit,
    onStartStream: () -> Unit,
    onStopStream: () -> Unit,
    onPauseVideo: () -> Unit,
    onResumeVideo: () -> Unit,
    onOpenDestinations: () -> Unit,
    onOpenSettings: () -> Unit,
    onFocus: (Float, Float, Int, Int) -> Unit,
    onVisibility: (Boolean) -> Unit,
    monitor: @Composable () -> Unit,
    cameraControls: @Composable () -> Unit,
) {
    val active = state.streamState.locksConfiguration
    val preparing = state.streamState == StreamState.PREPARING
    val paused = state.streamState == StreamState.PAUSED
    val live = paused || state.streamState == StreamState.STREAMING
    var visible by remember { mutableStateOf(true) }
    var editing by remember { mutableStateOf(false) }
    var stop by remember { mutableStateOf(false) }
    var touch by remember { mutableStateOf(0) }
    val video = state.videoSettings
    val camera = video.source.usesCamera
    val targets = state.destinations.filter { it.enabled }
    val latest by rememberUpdatedState(video.image)
    val change by rememberUpdatedState(onImageChanged)
    val focus by rememberUpdatedState(onFocus)
    val blue = Color(0xff51acff)
    val shade = Color.Black.copy(alpha = .68f)
    LaunchedEffect(visible) { onVisibility(visible) }
    LaunchedEffect(live) { visible = true; stop = false }
    LaunchedEffect(live, touch, visible, stop, editing) {
        if (live && visible && !stop && !editing) { delay(5000); visible = false }
    }
    if (stop && live) StopConfirmation(targets.size, { stop = false; onStopStream() }, { stop = false })
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black).pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = androidx.compose.ui.input.pointer.PointerEventPass.Initial)
            touch++
        }
    }) {
        val wide = maxWidth > maxHeight
        previewContent(Modifier.fillMaxSize())
        Box(Modifier.matchParentSize().pointerInput(camera, paused) {
            detectTapGestures(
                onDoubleTap = { visible = !visible },
                onTap = {
                    if (!visible) visible = true
                    else if (camera && !paused) focus(it.x, it.y, size.width, size.height)
                }
            )
        }.pointerInput(camera, paused, preparing) {
            if (camera && !paused && !preparing) detectTransformGestures { _, pan, zoom, _ ->
                val image = latest
                if (zoom != 1f) change(image.copy(zoomPercent = (image.zoomPercent * zoom).roundToInt().coerceIn(100,400)))
                else if (pan.y != 0f) change(image.copy(exposure = (image.exposure - pan.y * 200 / size.height).roundToInt().coerceIn(-100,100)))
            }
        })
        val safe = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.displayCutout).padding(6.dp)
        Box(safe) {
            val side = if (wide && visible) 62.dp else 0.dp
            Column(Modifier.fillMaxWidth().padding(end = side)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (active) (if (paused) "PAUSA" else if (preparing) "CONECTANDO" else "AO VIVO") + "  " + state.stats.formattedTime
                         else video.resolution.label + "   " + (if (video.outputFormat == OutputFormat.PORTRAIT) "9:16" else "16:9") + "   " + video.fps + " FPS",
                         color = Color.White, fontSize = 12.sp, modifier = Modifier.background(if (live) Color(0xffb71925) else shade)
                             .clickable(enabled = !active, onClick = onOpenSettings).padding(8.dp))
                    if (visible || active) Text(if (active) state.stats.formattedBitrate else "Configurações",
                        color = Color.White, fontSize = 12.sp, modifier = Modifier.background(shade)
                            .clickable(enabled = !active, onClick = onOpenSettings).padding(8.dp))
                }
                if (state.statusMessage.isNotBlank() && state.streamState != StreamState.IDLE)
                    Text(state.statusMessage, color = Color.White, fontSize = 12.sp, maxLines = 2, modifier = Modifier.background(shade))
                if (visible && camera && !paused && !preparing) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ImageAdjustmentControls(video.image, onImageChanged) { editing = it }
                        if (!editing) cameraControls()
                    }
                }
            }
            if (visible) {
                Column(Modifier.align(Alignment.BottomStart).padding(end = side, bottom = if (wide) 0.dp else 68.dp)
                    .background(shade, MaterialTheme.shapes.small).padding(horizontal = 8.dp, vertical = 4.dp)) {
                    Text(targets.joinToString(" + ") { it.name }.ifEmpty { "Escolher destino" },
                        color = blue, fontSize = 12.sp, maxLines = 1, modifier = Modifier.clickable(enabled = !active, onClick = onOpenDestinations))
                    monitor()
                }
                val buttons: @Composable () -> Unit = {
                    Tool(OghIcon.SCREEN, "Tela", !camera, !preparing && !state.isSourceSwitching, onSelectScreen)
                    Tool(if (camera) OghIcon.FLIP_CAMERA else OghIcon.CAMERA, "Alternar câmera", camera,
                        !preparing && !state.isSourceSwitching, onSelectCamera)
                    Tool(OghIcon.MICROPHONE, "Microfone", state.audioSettings.enableMicrophone, !preparing, onToggleMicrophone)
                    Box(Modifier.size(56.dp).border(2.dp, Color.White, CircleShape)
                        .semantics { contentDescription = if (live) "Encerrar live" else "Iniciar live" }
                        .clickable(enabled = !preparing && !state.isSourceSwitching) {
                            if (live) stop = true else if (targets.isEmpty()) onOpenDestinations() else onStartStream()
                        }, contentAlignment = Alignment.Center) {
                        if (preparing) CircularProgressIndicator(Modifier.size(32.dp))
                        else Box(Modifier.size(if (live) 24.dp else 42.dp).background(Color(0xffff363e),
                            if (live) MaterialTheme.shapes.extraSmall else CircleShape))
                    }
                    Tool(OghIcon.SPEAKER, "Áudio do sistema", state.audioSettings.enableSystemAudio, !preparing, onToggleSystemAudio)
                    if (live) Tool(if (paused) OghIcon.EYE else OghIcon.EYE_OFF, if (paused) "Mostrar vídeo" else "Ocultar vídeo",
                        paused, true, if (paused) onResumeVideo else onPauseVideo)
                    Tool(OghIcon.CHEVRON_DOWN, "Ocultar controles", false, true) { visible = false }
                }
                if (wide) Column(Modifier.align(Alignment.CenterEnd).fillMaxHeight().background(shade)
                    .verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly) { buttons() }
                else Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(64.dp).background(shade)
                    .horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly) { buttons() }
            }
        }
    }
}

@Composable
private fun Tool(icon: OghIcon, label: String, active: Boolean, enabled: Boolean, click: () -> Unit) {
    IconButton(onClick = click, enabled = enabled, modifier = Modifier.size(44.dp).semantics {
        contentDescription = label
        selected = active
    }) {
        OghIconImage(icon, if (active) Color(0xff51acff) else Color.White, size = 23.dp)
    }
}

@Composable
private fun StopConfirmation(
    destinationCount: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Encerrar transmissão?") },
        text = {
            Text(
                if (destinationCount == 1) {
                    "A transmissão será encerrada no destino."
                } else {
                    "A transmissão será encerrada nos $destinationCount destinos."
                },
            )
        },
        confirmButton = {
            TextButton(onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                onConfirm()
            }) {
                Text("Encerrar live", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Continuar live") }
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    )
}
