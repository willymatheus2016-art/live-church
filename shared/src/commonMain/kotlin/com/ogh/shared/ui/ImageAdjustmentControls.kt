package com.ogh.shared.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ogh.shared.domain.ImageAdjustments
import com.ogh.shared.ui.theme.OghColors
import kotlin.math.roundToInt

private enum class ImageControl(
    val label: String,
    val read: (ImageAdjustments) -> Int,
    val change: (ImageAdjustments, Int) -> ImageAdjustments,
) {
    ZOOM("Zoom digital", ImageAdjustments::zoomPercent, { settings, value -> settings.copy(zoomPercent = value) }),
    BRIGHTNESS("Brilho", ImageAdjustments::brightness, { settings, value -> settings.copy(brightness = value) }),
    CONTRAST("Contraste", ImageAdjustments::contrast, { settings, value -> settings.copy(contrast = value) }),
    SATURATION("Saturação", ImageAdjustments::saturation, { settings, value -> settings.copy(saturation = value) }),
    TEMPERATURE("Temperatura", ImageAdjustments::temperature, { settings, value -> settings.copy(temperature = value) }),
    EXPOSURE("Exposição", ImageAdjustments::exposure, { settings, value -> settings.copy(exposure = value) }),
    SHARPNESS("Nitidez", ImageAdjustments::sharpness, { settings, value -> settings.copy(sharpness = value) }),
}

@Composable
internal fun ImageAdjustmentControls(image: ImageAdjustments, onChange: (ImageAdjustments) -> Unit, onEditing: (Boolean) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var selected by rememberSaveable { mutableStateOf<ImageControl?>(null) }
    LaunchedEffect(selected, expanded) { onEditing(selected != null || expanded) }
    DisposableEffect(Unit) { onDispose { onEditing(false) } }
    Column(
        modifier = Modifier.widthIn(max = 260.dp)
            .background(Color.Black.copy(alpha = 0.78f), MaterialTheme.shapes.medium)
            .padding(horizontal = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box {
                TextButton(onClick = { expanded = true }) {
                    Text(selected?.label ?: "Imagem  ·  ${image.zoomPercent / 100f}×", color = Color.White)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    ImageControl.entries.forEach { control ->
                        DropdownMenuItem(text = { Text(control.label) }, onClick = {
                            selected = control
                            expanded = false
                        })
                    }
                    DropdownMenuItem(text = { Text("Restaurar ajustes") }, onClick = {
                        onChange(ImageAdjustments())
                        expanded = false
                    })
                }
            }
            selected?.let { control ->
                Text("${control.read(image)}%", color = Color.White)
                TextButton(onClick = { selected = null }) { Text("Fechar", color = Color.White) }
            }
        }
        selected?.let { control ->
            Slider(
                value = control.read(image).toFloat(),
                onValueChange = { onChange(control.change(image, it.roundToInt())) },
                valueRange = when (control) {
                    ImageControl.ZOOM -> 100f..400f
                    ImageControl.SHARPNESS -> 0f..100f
                    else -> -100f..100f
                },
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = control.label },
                colors = SliderDefaults.colors(thumbColor = OghColors.BlueLight, activeTrackColor = OghColors.Blue),
            )
        }
    }
}
