package mx.musicalesdoris.soniq.platform.media

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.media.MediaRouter2
import android.os.Build
import android.provider.Settings
import androidx.annotation.RequiresApi

internal object AudioOutputAction {
    fun open(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= 34 && showOutputSwitcher(context)) return true
        // Older Android versions do not expose a public in-app output switcher.
        val settings = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(settings)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    @RequiresApi(34)
    private fun showOutputSwitcher(context: Context): Boolean =
        runCatching { MediaRouter2.getInstance(context).showSystemOutputSwitcher() }.getOrDefault(false)
}
