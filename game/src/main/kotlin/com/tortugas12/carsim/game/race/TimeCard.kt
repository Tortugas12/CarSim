package com.tortugas12.carsim.game.race

import com.tortugas12.carsim.sim.race.Launch
import com.tortugas12.carsim.sim.race.RaceState
import com.tortugas12.carsim.sim.race.Shift

/** The slip handed out after a drag race. Times are from leaving the line, except [reaction]. */
class TimeCard {
    /** Seconds from the green light to leaving the line. Null until then. */
    var reaction: Double? = null
    var launch: Launch? = null
    val shifts = mutableListOf<Shift>()
    var sixtyFeet: Double? = null
        private set
    var eighthMile: Double? = null
        private set

    /** The best time this car could do. */
    var best = 0.0

    internal fun follow(state: RaceState) {
        val left = reaction ?: return
        if (sixtyFeet == null && state.distance >= SIXTY_FEET) sixtyFeet = state.time - left
        if (eighthMile == null && state.distance >= EIGHTH_MILE) eighthMile = state.time - left
    }

    private companion object {
        const val SIXTY_FEET = 18.29
        const val EIGHTH_MILE = 201.2
    }
}
