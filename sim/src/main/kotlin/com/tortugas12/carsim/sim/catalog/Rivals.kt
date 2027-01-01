package com.tortugas12.carsim.sim.catalog

import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.race.Track

/** Someone to race. They drive a real build through the same physics as the player. */
class Rival(
    val id: String,
    val name: String,
    val car: String,
    val track: Track,
    /** How close to the limit they drive. 1 is perfect. */
    val driver: Double,
    /** Paid for the first win, in dollars. */
    val purse: Int,
    val lines: RivalLines,
    val build: Build,
)

class RivalLines(val before: String, val whenTheyLose: String, val whenTheyWin: String)

/** The ladder, from first to last. Saves store the ids, so never change them. */
object Rivals {
    val all = with(StreetRivals) { listOf(dave, carl, linda, deb) } +
        with(SeriousRivals) { listOf(vinnie, nates, prof, mother) }

    fun find(id: String) = all.find { it.id == id }
}
