package com.tortugas12.carsim.app.engine

import com.tortugas12.carsim.render.engine.EngineSide
import com.tortugas12.carsim.sim.Category

/** What is drawn around and about the engine. A [side] overrides the player's own choice of view. */
internal data class Around(
    val showsGauges: Boolean,
    val showsLamps: Boolean = showsGauges,
    val side: EngineSide? = null,
    val focus: Set<Category<*>> = emptySet(),
    val showsCar: Boolean = false,
)
