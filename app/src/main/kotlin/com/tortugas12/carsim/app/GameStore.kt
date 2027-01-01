package com.tortugas12.carsim.app

import com.tortugas12.carsim.game.GameState
import com.tortugas12.carsim.game.Preferences
import kotlinx.coroutines.flow.StateFlow

/** The one place that holds the game. Pages read [state] and change it only through these functions. */
interface GameStore {
    val state: StateFlow<GameState>

    /** Changes the game without saving it. For things that change in every frame. */
    fun update(action: (GameState) -> GameState)

    /** Writes the save in the background. */
    fun saveSoon()

    /** Changes the game and saves it. */
    fun change(action: (GameState) -> GameState) {
        update(action)
        saveSoon()
    }

    fun prefer(action: (Preferences) -> Preferences) = change { it.copy(preferences = action(it.preferences)) }
}
