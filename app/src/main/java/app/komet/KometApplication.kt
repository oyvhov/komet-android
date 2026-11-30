package app.komet

import android.app.Application
import android.util.Log
import androidx.annotation.MainThread
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.komet.data.StateStore
import app.komet.domain.AppState
import java.io.File
import java.util.concurrent.Executor
import java.util.concurrent.Executors

class KometApplication : Application() {
    internal val game by lazy { GameStorage(StateStore(File(filesDir, "komet.json"))) }
}

/** Activity windows share live profiles and persist snapshots in main-thread commit order. */
internal class GameStorage(
    private val store: StateStore,
    private val saver: Executor = Executors.newSingleThreadExecutor(),
) {
    var state by mutableStateOf(store.load())
        private set

    @MainThread
    fun commit(next: AppState) {
        state = next
        saver.execute {
            try {
                store.save(next)
            } catch (error: Exception) {
                Log.e("Komet", "Could not save game progress", error)
            }
        }
    }
}
