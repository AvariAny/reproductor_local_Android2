package mx.musicalesdoris.soniq

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import mx.musicalesdoris.soniq.library.LibraryViewModel
import mx.musicalesdoris.soniq.platform.AppContainer
import mx.musicalesdoris.soniq.platform.media.MediaSessionConnection
import mx.musicalesdoris.soniq.player.PlayerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = AppContainer.from(this)
        val models = ViewModelProvider(this, viewModelFactory {
            initializer { LibraryViewModel(app.library, app.folders, app.deviceMusic, app.preferences) }
            initializer { PlayerViewModel(MediaSessionConnection(applicationContext), app.library, app.preferences, app.audioOutput) }
        })
        val library = models[LibraryViewModel::class]
        val player = models[PlayerViewModel::class]
        setContent { ContentView(library, player, app.themes, app.profile) }
    }
}
