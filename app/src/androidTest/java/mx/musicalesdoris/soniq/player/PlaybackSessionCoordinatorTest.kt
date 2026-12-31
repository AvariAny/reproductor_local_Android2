package mx.musicalesdoris.soniq.player

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.util.UUID
import kotlinx.coroutines.*
import mx.musicalesdoris.soniq.player.session.PlaybackSession
import mx.musicalesdoris.soniq.player.session.PlaybackSessionCoordinator
import org.junit.Assert.*
import org.junit.Test

class PlaybackSessionCoordinatorTest {
    @Test
    fun restoreLegacySessionAndSerializeCheckpoints() = runBlocking {
        val directory = InstrumentationRegistry.getInstrumentation().targetContext.cacheDir
        val file = File(directory, UUID.randomUUID().toString() + ".preferences_pb")
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val store = PreferenceDataStoreFactory.create(scope = scope) { file }
            store.edit {
                it[stringPreferencesKey("selectedSongID")] = "a"
                it[stringPreferencesKey("playbackContextTitle")] = "Favoritos"
                it[longPreferencesKey("playbackPositionMs")] = 3456L
                it[stringPreferencesKey("playbackQueue")] =
                    """{"order":["a","b"],"sequential":["b","a"],"shuffle":true,"repeat":true}"""
            }
            withContext(Dispatchers.Main) {
                val coordinator = PlaybackSessionCoordinator(store)
                val previous = coordinator.restorePlaybackSelection()
                assertEquals("a", previous.songID)
                assertEquals("Favoritos", previous.contextTitle)
                assertEquals(3456L, previous.positionMs)
                val snapshot = requireNotNull(previous.queue)
                assertTrue(snapshot.shuffled && snapshot.repeating)
                assertEquals(listOf("a", "b"), snapshot.ids)
                coordinator.savePlaybackSelection("a", "Favoritos", 4000L, snapshot)
                coordinator.savePlaybackSelection("b", "Favoritos", 125L, snapshot)
                assertEquals(PlaybackSession("b", "Favoritos", 125L, snapshot),
                    coordinator.restorePlaybackSelection())
            }
        } finally {
            scope.coroutineContext.job.cancelAndJoin()
            file.delete()
        }
    }
}
