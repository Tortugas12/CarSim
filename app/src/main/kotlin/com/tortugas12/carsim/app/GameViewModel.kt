package com.tortugas12.carsim.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tortugas12.carsim.game.GameState
import com.tortugas12.carsim.game.Preferences
import com.tortugas12.carsim.game.save.SaveFile
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Holds the game while the app is open. Every screen reads [state], and every change goes through here. */
class GameViewModel(app: Application) : AndroidViewModel(app) {
    private val file = SaveFile(app.filesDir)
    private val writer: CoroutineDispatcher = Dispatchers.IO.limitedParallelism(1)

    // The save is a few kilobytes, so reading it here is quicker than showing a loading screen.
    private val current = MutableStateFlow(file.load())
    val state: StateFlow<GameState> = current.asStateFlow()

    /** Changes the game and saves it. */
    fun change(action: (GameState) -> GameState) {
        current.update(action)
        viewModelScope.launch(writer) { file.save(current.value) }
    }

    fun prefer(action: (Preferences) -> Preferences) = change { it.copy(preferences = action(it.preferences)) }

    /** Saves before returning. Android may close the app right after it leaves the screen. */
    fun saveNow() {
        file.save(current.value)
    }
}
