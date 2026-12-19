package mx.musicalesdoris.soniq.platform.media

import android.content.Context
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.AudioRouting
import android.media.AudioTrack
import android.media.MediaRouter
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.annotation.OptIn
import androidx.annotation.StringRes
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import mx.musicalesdoris.soniq.R
import java.security.MessageDigest
import java.util.Locale

internal data class AudioOutput(
    @StringRes val label: Int,
    val deviceName: String? = null,
    val lyricsKey: String? = null
)

internal const val BUILT_IN_LYRICS_ROUTE = "built-in"

private val publicBluetoothAddress = Regex("[0-9A-F]{2}(:[0-9A-F]{2}){5}")

internal fun bluetoothLyricsKey(address: String?): String? {
    val canonical = address?.trim()?.uppercase(Locale.ROOT) ?: return null
    if (!publicBluetoothAddress.matches(canonical) || canonical == "00:00:00:00:00:00" ||
        (canonical.substring(0, 2).toInt(16) and 0x03) != 0) return null
    val digest = MessageDigest.getInstance("SHA-256").digest(canonical.toByteArray(Charsets.US_ASCII))
    return "bluetooth-" + digest.joinToString("") { "%02x".format(it.toInt() and 255) }
}

internal fun audioOutput(type: Int?, productName: CharSequence?): AudioOutput {
    val name = productName?.toString()?.trim()?.takeIf(String::isNotEmpty)
    return when (type) {
        AudioDeviceInfo.TYPE_BUILTIN_SPEAKER, AudioDeviceInfo.TYPE_BUILTIN_SPEAKER_SAFE,
        AudioDeviceInfo.TYPE_BUILTIN_EARPIECE -> AudioOutput(R.string.on_device)
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES, AudioDeviceInfo.TYPE_WIRED_HEADSET ->
            AudioOutput(R.string.audio_output_headphones)
        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
        AudioDeviceInfo.TYPE_BLE_HEADSET, AudioDeviceInfo.TYPE_BLE_SPEAKER,
        AudioDeviceInfo.TYPE_BLE_BROADCAST, AudioDeviceInfo.TYPE_HEARING_AID ->
            AudioOutput(R.string.audio_output_bluetooth, name)
        AudioDeviceInfo.TYPE_USB_DEVICE, AudioDeviceInfo.TYPE_USB_ACCESSORY, AudioDeviceInfo.TYPE_USB_HEADSET ->
            AudioOutput(R.string.audio_output_usb, name)
        null -> AudioOutput(R.string.audio_output_generic)
        else -> AudioOutput(R.string.audio_output_generic, name)
    }
}

internal data class AudioOutputDevice(
    val id: Int, val type: Int, val productName: CharSequence? = null, val address: String? = null
) {
    val output: AudioOutput get() = audioOutput(type, productName)
    val lyricsKey: String? get() = when (output.label) {
        R.string.on_device -> BUILT_IN_LYRICS_ROUTE
        R.string.audio_output_bluetooth -> bluetoothLyricsKey(address)
        else -> null
    }
}

private fun List<AudioOutputDevice>.resolvedOutput(): AudioOutput? {
    val output = map(AudioOutputDevice::output).distinct().singleOrNull() ?: return null
    return output.copy(lyricsKey = map(AudioOutputDevice::lyricsKey).distinct().singleOrNull())
}

internal fun resolveAudioOutput(
    connected: List<AudioOutputDevice>,
    routedDeviceID: Int?,
    selectedDeviceIDs: Set<Int>,
    defaultRouteSelected: Boolean,
    selectedBluetoothName: String?
): AudioOutput? {
    connected.firstOrNull { it.id == routedDeviceID }?.let { return it.output.copy(lyricsKey = it.lyricsKey) }

    val selected = connected.filter { it.id in selectedDeviceIDs }
    if (selected.isNotEmpty()) return selected.resolvedOutput()

    // The legacy router names Bluetooth, but groups wired, USB and built-in devices in its default route.
    if (selectedBluetoothName != null) {
        val matching = connected.filter {
            it.output.label == R.string.audio_output_bluetooth &&
                selectedBluetoothName.equals(it.output.deviceName, ignoreCase = true)
        }
        val display = matching.firstOrNull()?.output ?: return null
        return display.copy(lyricsKey = matching.singleOrNull()?.lyricsKey)
    }
    val mediaOutputs = connected.filterNot { it.type == AudioDeviceInfo.TYPE_TELEPHONY }
    return if (defaultRouteSelected && mediaOutputs.isNotEmpty() &&
        mediaOutputs.all { it.output.label == R.string.on_device }
    ) AudioOutput(R.string.on_device, lyricsKey = BUILT_IN_LYRICS_ROUTE) else null
}

/** Resolves the output of the service's AudioTrack and Android's media routing on the main looper. */
@OptIn(UnstableApi::class)
internal class AudioOutputMonitor(context: Context) : Player.Listener, AnalyticsListener {
    private val audioManager by lazy { context.getSystemService(AudioManager::class.java) }
    private val mediaRouter by lazy { context.getSystemService(MediaRouter::class.java) }
    private val handler = Handler(Looper.getMainLooper())
    private val mutableOutput = MutableStateFlow(audioOutput(null, null))
    val output = mutableOutput.asStateFlow()
    private var player: ExoPlayer? = null
    private var track: AudioTrack? = null
    private var generation = 0
    private val reconcileRoute = Runnable { updateOutput(allowUnknown = false) }
    private val settleRoute = Runnable { updateOutput(allowUnknown = true) }
    private val routingListener = AudioRouting.OnRoutingChangedListener { router ->
        if (router === track) requestUpdate()
    }
    private val deviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<AudioDeviceInfo>) {
            if (addedDevices.any(AudioDeviceInfo::isSink)) requestUpdate()
        }

        override fun onAudioDevicesRemoved(removedDevices: Array<AudioDeviceInfo>) {
            if (removedDevices.any(AudioDeviceInfo::isSink)) requestUpdate()
        }
    }
    private val mediaRouteCallback = object : MediaRouter.SimpleCallback() {
        override fun onRouteSelected(router: MediaRouter, type: Int, info: MediaRouter.RouteInfo) = requestUpdate()
        override fun onRouteUnselected(router: MediaRouter, type: Int, info: MediaRouter.RouteInfo) = requestUpdate()
        override fun onRouteChanged(router: MediaRouter, info: MediaRouter.RouteInfo) = requestUpdate()
        override fun onRouteRemoved(router: MediaRouter, info: MediaRouter.RouteInfo) = requestUpdate()
    }

    fun renderersFactory(context: Context): DefaultRenderersFactory {
        val revision = ++generation
        return object : DefaultRenderersFactory(context) {
            override fun buildAudioSink(
                context: Context, enableFloatOutput: Boolean, enableAudioTrackPlaybackParams: Boolean
            ): AudioSink = DefaultAudioSink.Builder(context)
                .setEnableFloatOutput(enableFloatOutput)
                .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
                .setAudioTrackProvider { config, attributes, sessionID ->
                    DefaultAudioSink.AudioTrackProvider.DEFAULT.getAudioTrack(config, attributes, sessionID).also { created ->
                        handler.post {
                            if (generation == revision && created.state == AudioTrack.STATE_INITIALIZED) observe(created)
                        }
                    }
                }
                .build()
        }
    }

    fun attach(player: ExoPlayer) {
        this.player = player
        player.addListener(this)
        player.addAnalyticsListener(this)
        audioManager?.registerAudioDeviceCallback(deviceCallback, handler)
        mediaRouter?.addCallback(MediaRouter.ROUTE_TYPE_LIVE_AUDIO, mediaRouteCallback, 0)
        requestUpdate()
    }

    fun detach() {
        generation++
        player?.removeListener(this)
        player?.removeAnalyticsListener(this)
        player = null
        audioManager?.unregisterAudioDeviceCallback(deviceCallback)
        mediaRouter?.removeCallback(mediaRouteCallback)
        observe(null)
        handler.removeCallbacks(reconcileRoute)
        handler.removeCallbacks(settleRoute)
        mutableOutput.value = audioOutput(null, null)
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) = requestUpdate()

    override fun onAudioPositionAdvancing(eventTime: AnalyticsListener.EventTime, playoutStartSystemTimeMs: Long) =
        requestUpdate()

    private fun observe(newTrack: AudioTrack?) {
        track?.removeOnRoutingChangedListener(routingListener)
        track = newTrack
        newTrack?.addOnRoutingChangedListener(routingListener, handler)
        requestUpdate()
    }

    private fun requestUpdate() {
        if (player == null) return
        // Disconnect, route selection and playback callbacks can arrive in different orders.
        handler.removeCallbacks(reconcileRoute)
        handler.post(reconcileRoute)
        handler.removeCallbacks(settleRoute)
        handler.postDelayed(settleRoute, 300L)
    }

    private fun updateOutput(allowUnknown: Boolean) {
        val player = player ?: return
        val manager = audioManager ?: return
        val actualRoute = track?.takeIf {
            it.state == AudioTrack.STATE_INITIALIZED && it.playState == AudioTrack.PLAYSTATE_PLAYING
        }?.routedDevice
        val devices = manager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        val policyRoutes = if (Build.VERSION.SDK_INT >= 33 && devices.none { it.id == actualRoute?.id }) {
            manager.getAudioDevicesForAttributes(player.audioAttributes.audioAttributesV21.audioAttributes)
                .map(AudioDeviceInfo::getId).toSet()
        } else emptySet()
        val legacyRoute = mediaRouter?.getSelectedRoute(MediaRouter.ROUTE_TYPE_LIVE_AUDIO)
        val output = resolveAudioOutput(
            connected = devices.map {
                AudioOutputDevice(it.id, it.type, it.productName,
                    address = if (Build.VERSION.SDK_INT >= 28) it.address else null)
            },
            routedDeviceID = actualRoute?.id,
            selectedDeviceIDs = policyRoutes,
            defaultRouteSelected = legacyRoute != null && legacyRoute == mediaRouter?.defaultRoute,
            selectedBluetoothName = legacyRoute?.takeIf { it.deviceType == MediaRouter.RouteInfo.DEVICE_TYPE_BLUETOOTH }
                ?.name?.toString()?.trim()?.takeIf(String::isNotEmpty)
        )
        if (output != null || allowUnknown) mutableOutput.value = output ?: audioOutput(null, null)
        else mutableOutput.value = mutableOutput.value.copy(lyricsKey = null)
    }
}
