package mx.musicalesdoris.soniq.platform.media

import android.media.AudioDeviceInfo
import mx.musicalesdoris.soniq.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AudioOutputMonitorTest {
    @Test fun differentiatesBuiltInAndWiredPlayback() {
        assertEquals(AudioOutput(R.string.on_device), audioOutput(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER, "Teléfono"))
        assertEquals(AudioOutput(R.string.audio_output_headphones),
            audioOutput(AudioDeviceInfo.TYPE_WIRED_HEADPHONES, "Referencia del sistema"))
    }

    @Test fun usesSystemNamesForBluetoothUsbAndOtherOutputs() {
        assertEquals(AudioOutput(R.string.audio_output_bluetooth, "Bocina de prueba"),
            audioOutput(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, " Bocina de prueba "))
        assertEquals(AudioOutput(R.string.audio_output_usb, "DAC de prueba"),
            audioOutput(AudioDeviceInfo.TYPE_USB_DEVICE, "DAC de prueba"))
        assertEquals(AudioOutput(R.string.audio_output_generic, "Monitor"),
            audioOutput(AudioDeviceInfo.TYPE_HDMI, "Monitor"))
    }

    @Test fun usesReliableLabelsWithNoNameOrActiveRoute() {
        assertEquals(AudioOutput(R.string.audio_output_generic), audioOutput(null, null))
        assertEquals(AudioOutput(R.string.audio_output_bluetooth), audioOutput(AudioDeviceInfo.TYPE_BLE_HEADSET, "  "))
        assertEquals(AudioOutput(R.string.audio_output_usb), audioOutput(AudioDeviceInfo.TYPE_USB_ACCESSORY, null))
    }

    private val speaker = AudioOutputDevice(1, AudioDeviceInfo.TYPE_BUILTIN_SPEAKER)
    private val bluetooth = AudioOutputDevice(2, AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, "Bocina")
    private val wired = AudioOutputDevice(3, AudioDeviceInfo.TYPE_WIRED_HEADPHONES)
    private val usb = AudioOutputDevice(4, AudioDeviceInfo.TYPE_USB_DEVICE, "DAC")

    @Test fun effectiveTrackRouteTakesPriorityOverSystemSelection() {
        assertEquals(AudioOutput(R.string.audio_output_bluetooth, "Bocina"),
            resolveAudioOutput(listOf(speaker, bluetooth), bluetooth.id, setOf(speaker.id), true, null))
    }

    @Test fun pausedBluetoothDisconnectReturnsToSpeakerWithoutATrack() {
        assertEquals(AudioOutput(R.string.audio_output_bluetooth, "Bocina"),
            resolveAudioOutput(listOf(speaker, bluetooth), null, setOf(bluetooth.id), false, "Bocina"))
        assertEquals(AudioOutput(R.string.on_device, lyricsKey = BUILT_IN_LYRICS_ROUTE),
            resolveAudioOutput(listOf(speaker), null, setOf(speaker.id), false, "Bocina"))
    }

    @Test fun disconnectedOrStaleTrackDoesNotOverrideNewSelection() {
        assertEquals(AudioOutput(R.string.audio_output_usb, "DAC"),
            resolveAudioOutput(listOf(speaker, usb), bluetooth.id, setOf(usb.id), true, "Bocina"))
    }

    @Test fun pausedWiredAndUsbUseSystemSelectionRatherThanConnectedBluetooth() {
        val connected = listOf(speaker, wired, usb, bluetooth)
        assertEquals(AudioOutput(R.string.audio_output_headphones),
            resolveAudioOutput(connected, null, setOf(wired.id), true, null))
        assertEquals(AudioOutput(R.string.audio_output_usb, "DAC"),
            resolveAudioOutput(connected, null, setOf(usb.id), true, null))
    }

    @Test fun legacyMayResolveDefaultWhenOnlyBuiltInMediaOutputsRemain() {
        val earpiece = AudioOutputDevice(5, AudioDeviceInfo.TYPE_BUILTIN_EARPIECE)
        val telephony = AudioOutputDevice(6, AudioDeviceInfo.TYPE_TELEPHONY)
        assertEquals(AudioOutput(R.string.on_device, lyricsKey = BUILT_IN_LYRICS_ROUTE),
            resolveAudioOutput(listOf(speaker, earpiece, telephony), bluetooth.id, emptySet(), true, null))
        assertNull(resolveAudioOutput(listOf(speaker, usb), null, emptySet(), true, null))
        assertNull(resolveAudioOutput(listOf(speaker, bluetooth), null, emptySet(), true, null))
        assertNull(resolveAudioOutput(listOf(speaker), null, emptySet(), false, null))
    }

    @Test fun legacyBluetoothRequiresMatchingSelectedConnectedDevice() {
        assertEquals(AudioOutput(R.string.audio_output_bluetooth, "Bocina"),
            resolveAudioOutput(listOf(speaker, bluetooth), null, emptySet(), false, "BOCINA"))
        assertNull(resolveAudioOutput(listOf(speaker, bluetooth), null, emptySet(), false, "Bocina anterior"))
        assertNull(resolveAudioOutput(listOf(speaker), null, emptySet(), false, "Bocina"))
    }

    @Test fun calibrationKeysAreIndependentOfNamesAndEphemeralPorts() {
        val a = bluetooth.copy(address = "10:21:32:43:54:65")
        val reconnected = a.copy(id = 30, productName = "Nuevo nombre")
        val b = bluetooth.copy(id = 48, address = "20:21:32:43:54:65")
        val first = resolveAudioOutput(listOf(a), a.id, emptySet(), false, null)?.lyricsKey
        org.junit.Assert.assertNotNull(first)
        assertEquals(first, resolveAudioOutput(listOf(reconnected), reconnected.id, emptySet(), false, null)?.lyricsKey)
        org.junit.Assert.assertNotEquals(first, resolveAudioOutput(listOf(b), b.id, emptySet(), false, null)?.lyricsKey)
        assertNull(resolveAudioOutput(listOf(a, b), null, setOf(a.id, b.id), false, null)?.lyricsKey)
        assertNull(resolveAudioOutput(listOf(usb.copy(address = "card=1;device=0")), usb.id, emptySet(), false, null)?.lyricsKey)
        assertNull(resolveAudioOutput(listOf(wired), wired.id, emptySet(), false, null)?.lyricsKey)
        assertNull(bluetoothLyricsKey("02:00:00:00:00:00"))
    }

    @Test fun conflictingSystemSelectionsStayUnresolved() {
        val connected = listOf(speaker, bluetooth, wired, usb)
        assertNull(resolveAudioOutput(connected, null, setOf(bluetooth.id, usb.id), false, "Bocina"))
        assertNull(resolveAudioOutput(emptyList(), null, emptySet(), true, null))
    }
}
