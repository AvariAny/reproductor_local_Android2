package mx.musicalesdoris.soniq.library

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.platform.media.MediaStoreAudioAccess

/** The user decision and native Android permission stay separate from catalog UI state. */
@Composable
internal fun rememberDeviceMusicPermission(library: LibraryViewModel): (() -> Unit)? {
    val context = LocalContext.current
    val permission = MediaStoreAudioAccess.permission
    val alreadyAsked by library.deviceMusicPrompted.collectAsStateWithLifecycle()
    fun granted() = context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
    var allowed by remember { mutableStateOf(granted()) }
    var explains by rememberSaveable { mutableStateOf(false) }
    var requestedNow by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { accepted ->
        allowed = accepted
        library.watchDeviceMusic()
        if (!accepted && requestedNow) {
            showSettings = (context as? Activity)?.shouldShowRequestPermissionRationale(permission) == false
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        allowed = granted()
        library.watchDeviceMusic()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { library.stopDeviceMusicWatch() }
    LaunchedEffect(alreadyAsked, allowed) {
        if (alreadyAsked == false && !allowed) explains = true
    }
    fun openSettings() {
        context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)))
    }
    fun dismiss() {
        explains = false
        library.deviceMusicPromptSeen()
    }
    if (explains && !allowed) {
        AlertDialog(
            onDismissRequest = ::dismiss,
            title = { Text(stringResource(R.string.device_music_title)) },
            text = { Text(stringResource(R.string.device_music_explanation)) },
            confirmButton = {
                TextButton(onClick = {
                    dismiss()
                    val activity = context as? Activity
                    if (showSettings || requestedNow && activity?.shouldShowRequestPermissionRationale(permission) == false) {
                        openSettings()
                    } else {
                        requestedNow = true
                        request.launch(permission)
                    }
                }) { Text(stringResource(if (showSettings) R.string.device_music_settings else R.string.device_music_allow)) }
            },
            dismissButton = {
                Row {
                    if (alreadyAsked == true && !showSettings) {
                        TextButton(onClick = {
                            dismiss()
                            openSettings()
                        }) {
                            Text(stringResource(R.string.device_music_settings))
                        }
                    }
                    TextButton(onClick = ::dismiss) { Text(stringResource(R.string.device_music_later)) }
                }
            }
        )
    }
    return if (allowed) null else {
        {
            if (alreadyAsked == true && requestedNow &&
                (context as? Activity)?.shouldShowRequestPermissionRationale(permission) == false
            ) showSettings = true
            explains = true
        }
    }
}
