package com.tortugas12.carsim.app.garage

import com.tortugas12.carsim.app.GameStore
import com.tortugas12.carsim.game.garage.UndoHistory
import com.tortugas12.carsim.sim.catalog.Preset

/** Starting over: a new career, or a sandbox car from a ready-made build. */
class Restarts(private val game: GameStore, private val history: UndoHistory, private val onChange: () -> Unit) {
    /** Erases the career. There is no taking it back, so the screen asks twice. */
    fun career() {
        history.clear()
        game.change { it.restartCareer() }
        onChange()
    }

    /** Puts a ready-made build in the sandbox garage, parts and tune. */
    fun from(preset: Preset) {
        val state = game.state.value
        if (state.isCareer || state.car.build == preset.build) return
        history.remember(state.car.build)
        game.change { current -> current.withCar { it.copy(build = preset.build) } }
        onChange()
    }
}
