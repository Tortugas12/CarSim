package com.tortugas12.carsim.app.dyno

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tortugas12.carsim.sim.catalog.Preset
import com.tortugas12.carsim.sim.catalog.Presets
import com.tortugas12.carsim.sim.engine.Dyno
import com.tortugas12.carsim.sim.engine.DynoPull
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class DynoState(val preset: Preset = Presets.stock, val pull: DynoPull? = null)

/** Runs the physics for the dyno page, away from the thread that draws the screen. */
class DynoViewModel(private val worker: CoroutineDispatcher = Dispatchers.Default) : ViewModel() {
    private val current = MutableStateFlow(DynoState())
    val state: StateFlow<DynoState> = current.asStateFlow()

    fun choose(preset: Preset) {
        current.value = DynoState(preset)
    }

    fun run() {
        val preset = current.value.preset
        viewModelScope.launch {
            val pull = withContext(worker) { Dyno.pull(preset.build) }
            // The player may have picked another car while this one was running.
            if (current.value.preset == preset) current.value = DynoState(preset, pull)
        }
    }
}
