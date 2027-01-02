package com.tortugas12.carsim.app.garage

import com.tortugas12.carsim.app.GameStore
import com.tortugas12.carsim.game.garage.TuneGroup
import com.tortugas12.carsim.game.garage.UndoHistory
import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.sim.PartSpec
import com.tortugas12.carsim.sim.Setting
import kotlinx.coroutines.flow.MutableStateFlow

/** Changes settings. A whole drag of a slider counts as one change to undo, and is saved when it ends. */
class Tuner(private val game: GameStore, private val history: UndoHistory, private val onChange: () -> Unit) {
    private var isHeld = false

    /** What the tune menu shows, and the part behind the setting last touched. The drawing follows both. */
    val group = MutableStateFlow(TuneGroup.Engine)
    val touched = MutableStateFlow<Category<PartSpec>?>(null)

    fun look(at: TuneGroup) {
        group.value = at
        touched.value = null
    }

    fun set(setting: Setting, value: Double) {
        val build = game.state.value.car.build
        if (build.tune[setting] == value) return
        if (!isHeld) history.remember(build)
        isHeld = true
        game.update { state -> state.withCar { it.copy(build = it.build.tuned(setting to value)) } }
        onChange()
    }

    fun letGo() {
        if (!isHeld) return
        isHeld = false
        game.saveSoon()
    }
}
