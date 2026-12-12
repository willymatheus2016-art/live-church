package org.aossie.ogh

import android.content.Context
import android.media.*
import android.os.*
import android.widget.Toast
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pedro.encoder.input.audio.CustomAudioEffect
import com.pedro.encoder.input.sources.audio.*
import kotlin.math.*

internal fun AudioDeviceInfo.inputLabel(): String? = when (type) {
    AudioDeviceInfo.TYPE_BUILTIN_MIC -> "Interno"
    AudioDeviceInfo.TYPE_WIRED_HEADSET, AudioDeviceInfo.TYPE_LINE_ANALOG -> "P2"
    AudioDeviceInfo.TYPE_USB_DEVICE, AudioDeviceInfo.TYPE_USB_ACCESSORY,
    AudioDeviceInfo.TYPE_USB_HEADSET -> "USB"
    AudioDeviceInfo.TYPE_BLUETOOTH_SCO, AudioDeviceInfo.TYPE_BLE_HEADSET -> "Bluetooth"
    else -> null
}?.let { if (it == "Interno") it else "$it · $productName" }

internal class StudioAudio(private val context: Context) : CustomAudioEffect() {
    private val manager = context.getSystemService(AudioManager::class.java)!!
    private val prefs = context.getSharedPreferences("studio_audio", Context.MODE_PRIVATE)
    private fun inputs() = manager.getDevices(AudioManager.GET_DEVICES_INPUTS)
        .filter { it.inputLabel() != null }.distinctBy { it.inputLabel() }
    var devices by mutableStateOf(inputs())
    var preferred by mutableStateOf(prefs.getString("input", "") ?: "")
    var fallback by mutableStateOf(prefs.getBoolean("fallback", true))
    var mixer by mutableStateOf(prefs.getBoolean("mixer", false))
    var noise by mutableStateOf(prefs.getBoolean("noise", false))
    var gain by mutableStateOf(prefs.getInt("gain", 0))
    @Volatile private var scale = 10.0.pow(gain / 20.0)
    @Volatile private var blocked = false
    private var source: AudioSource? = null
    var offer by mutableStateOf<String?>(null)
    var warning by mutableStateOf("")
    var db by mutableStateOf(-60)
    private var last = 0L
    private var peak = 0
    val preset: Int get() = if (mixer && manager.getProperty(AudioManager.PROPERTY_SUPPORT_AUDIO_SOURCE_UNPROCESSED) == "true")
        MediaRecorder.AudioSource.UNPROCESSED else if (mixer) MediaRecorder.AudioSource.VOICE_RECOGNITION else MediaRecorder.AudioSource.MIC

    private val callback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(added: Array<out AudioDeviceInfo>) {
            val known = devices.map { it.id }
            devices = inputs()
            devices.firstOrNull { it.id !in known && it.type != AudioDeviceInfo.TYPE_BUILTIN_MIC }
                ?.let { offer = it.inputLabel() }
            route()
        }
        override fun onAudioDevicesRemoved(removed: Array<out AudioDeviceInfo>) {
            devices = inputs()
            if (devices.none { it.inputLabel() == offer }) offer = null
            if (removed.any { it.isSource && it.inputLabel() == preferred }) {
                Toast.makeText(context, "Microfone desconectado", Toast.LENGTH_LONG).show()
            }
            route()
        }
    }
    init { manager.registerAudioDeviceCallback(callback, Handler(Looper.getMainLooper())) }
    fun close() { manager.unregisterAudioDeviceCallback(callback); source = null }

    fun save() {
        scale = 10.0.pow(gain / 20.0)
        prefs.edit().putString("input", preferred).putBoolean("fallback", fallback)
            .putBoolean("mixer", mixer).putBoolean("noise", noise).putInt("gain", gain).apply()
        route()
    }
    fun bind(input: AudioSource) {
        source = input
        db = -60
        when (input) {
            is MicrophoneSource -> input.setAudioEffect(this)
            is MixAudioSource -> if (Build.VERSION.SDK_INT >= 29) input.setAudioEffect(this)
        }
        route()
    }
    fun route() {
        val requested = devices.firstOrNull { it.inputLabel() == preferred }
        val missing = preferred.isNotEmpty() && requested == null
        val device = requested ?: if (missing && fallback) devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_MIC } else null
        blocked = missing && device == null
        warning = when {
            blocked -> "Entrada indisponível · áudio silenciado"
            missing -> "Entrada desconectada · usando interno"
            else -> ""
        }
        val input = source ?: return
        val accepted = runCatching {
            when (input) {
                is MicrophoneSource -> input.setPreferredDevice(device)
                is MixAudioSource -> Build.VERSION.SDK_INT >= 29 && input.setPreferredDevice(device)
                else -> true
            }
        }.getOrDefault(false)
        if (!accepted && input.isRunning() && device != null) {
            warning = "Android recusou a entrada · áudio silenciado"
            blocked = true
        }
    }
    override fun process(pcmBuffer: ByteArray): ByteArray {
        if (blocked) pcmBuffer.fill(0)
        peak = max(peak, applyGain(pcmBuffer, scale))
        val now = SystemClock.elapsedRealtime()
        if (now - last >= 90) {
            db = (20 * log10(peak.coerceAtLeast(1) / 32768.0)).roundToInt().coerceIn(-60, 0)
            last = now
            peak = 0
        }
        return pcmBuffer
    }
}

@Composable
internal fun AudioPanel(audio: StudioAudio, active: Boolean, enabled: Boolean, stereo: Boolean,
    toggle: () -> Unit, changeStereo: () -> Unit, dismiss: () -> Unit) {
    AlertDialog(onDismissRequest = dismiss, title = { Text("Entrada de áudio") },
        confirmButton = { TextButton(onClick = dismiss) { Text("Fechar") } },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                TextButton(onClick = toggle) { Text(if (enabled) "Silenciar microfone" else "Ativar microfone") }
                (listOf("") + audio.devices.mapNotNull { it.inputLabel() }).forEach { key ->
                    TextButton(onClick = { audio.preferred = key; audio.save() }) {
                        Text((if (audio.preferred == key) "✓  " else "") + key.ifEmpty { "Automática" })
                    }
                }
                if (audio.warning.isNotEmpty()) Text(audio.warning)
                Text("Ganho digital  ${audio.gain} dB")
                Slider(value = audio.gain.toFloat(), onValueChange = { audio.gain = it.roundToInt(); audio.save() }, valueRange = -24f..12f)
                TextButton(onClick = { audio.fallback = !audio.fallback; audio.save() }) {
                    Text(if (audio.fallback) "Ao desconectar • usar interno" else "Ao desconectar • silenciar")
                }
                if (active) Text("Canais e processamento só podem mudar antes da live.")
                TextButton(enabled = !active, onClick = changeStereo) { Text(if (stereo) "Estéreo" else "Mono") }
                TextButton(enabled = !active, onClick = { audio.mixer = !audio.mixer; audio.save() }) {
                    Text(if (audio.mixer) "Mesa de som • ligada" else "Mesa de som • desligada")
                }
                TextButton(enabled = !active && !audio.mixer, onClick = { audio.noise = !audio.noise; audio.save() }) {
                    Text("Redução de ruído • " + if (audio.noise && !audio.mixer) "ligada" else "desligada")
                }
            }
        })
}

/** Signed little-endian PCM16. Return the post-gain peak for the dBFS meter. */
internal fun applyGain(pcmBuffer: ByteArray, multiplier: Double): Int {
    var peak = 0
    for (i in 0 until pcmBuffer.size - 1 step 2) {
        val raw = (pcmBuffer[i].toInt() and 255) or (pcmBuffer[i + 1].toInt() shl 8)
        val value = (raw * multiplier).roundToInt().coerceIn(-32768, 32767)
        peak = max(peak, abs(value))
        pcmBuffer[i] = value.toByte()
        pcmBuffer[i + 1] = (value shr 8).toByte()
    }
    return peak
}
