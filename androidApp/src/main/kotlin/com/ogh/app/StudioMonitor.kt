package org.aossie.ogh

import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
internal fun StudioMonitor(studio: StudioAudio?, mic: Boolean, live: Boolean, rate: Long, target: Int) {
    val context = LocalContext.current
    var battery by remember { mutableStateOf("") }
    LaunchedEffect(context) {
        while (true) {
            val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            val temp = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
            battery = if (level >= 0 && scale > 0) "Bat. ${100 * level / scale}%" else ""
            if (temp > 0) battery += "  ${temp / 10f} °C"
            delay(15000)
        }
    }
    val link = when {
        !live -> ""
        rate <= 0 -> " · Aguardando sinal"
        rate < target * .55 -> " · Taxa baixa"
        else -> " · Enviando"
    }
    Text(battery + link, color = Color.White, fontSize = 11.sp, lineHeight = 14.sp)
    if (studio == null) return
    val db = studio.db
    val label = if (!mic) "Microfone desligado" else studio.warning.ifEmpty { studio.preferred.ifEmpty { "Automática" } }
    Text(label, color = if (mic && studio.warning.isNotEmpty()) Color.Yellow else Color.White,
        fontSize = 11.sp, lineHeight = 14.sp, maxLines = 1)
    if (mic && live) Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            repeat(20) { i ->
                val color = when {
                    db <= -60 + i * 3 -> Color.DarkGray
                    i >= 18 -> Color.Red
                    i >= 15 -> Color.Yellow
                    else -> Color.Green
                }
                Box(Modifier.size(5.dp, 9.dp).background(color))
            }
        }
        Text(if (db >= 0) "  CLIP" else "  $db dBFS", color = if (db >= 0) Color.Red else Color.White, fontSize = 11.sp)
    }
}

@Composable
internal fun LensControls() {
    val camera = ScreenCaptureService.instance?.cameraInput
    val context = LocalContext.current
    var menu by remember(camera) { mutableStateOf(false) }
    var distance by remember(camera) { mutableStateOf(0f) }
    fun applyControl(action: () -> Boolean) {
        if (!runCatching(action).getOrDefault(false)) Toast.makeText(context, "Controle indisponível nesta câmera", Toast.LENGTH_SHORT).show()
    }
    Box(Modifier.background(Color.Black.copy(alpha = .65f))) {
        TextButton(onClick = { menu = true }) { Text("Foco · WB", color = Color.White, fontSize = 12.sp) }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            DropdownMenuItem(text = { Text("Foco automático") }, onClick = { applyControl { ScreenCaptureService.instance?.cameraInput?.focus(-1f) == true }; menu = false })
            Text("Foco manual · ${distance.toInt()} D", Modifier.padding(horizontal = 16.dp))
            Slider(value = distance, valueRange = 0f..10f, onValueChange = {
                distance = it
                applyControl { ScreenCaptureService.instance?.cameraInput?.focus(it) == true }
            }, modifier = Modifier.width(210.dp).padding(horizontal = 16.dp))
            listOf(1 to "Automático", 2 to "Incandescente", 3 to "Fluorescente", 5 to "Luz do dia", 6 to "Nublado").forEach { (mode, name) ->
                DropdownMenuItem(text = { Text("WB · $name") }, onClick = {
                    applyControl { ScreenCaptureService.instance?.cameraInput?.whiteBalance(mode) == true }
                    menu = false
                })
            }
        }
    }
}
