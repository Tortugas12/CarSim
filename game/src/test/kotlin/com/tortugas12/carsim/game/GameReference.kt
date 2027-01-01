package com.tortugas12.carsim.game

import com.tortugas12.carsim.sim.catalog.Presets
import com.tortugas12.carsim.sim.reference.openRecording
import kotlinx.serialization.json.JsonObject
import kotlin.random.Random

/** Answers recorded from the original game by tools/reference/export-game.js. */
object GameReference {
    val data: JsonObject by lazy { openRecording("/game-reference.json") }

    fun preset(id: String) = Presets.all.first { it.id == id }.build
}

/** Always draws the same number, as the recordings did, so the order of drawing cannot matter. */
class FixedLuck(private val value: Double) : Random() {
    override fun nextBits(bitCount: Int) = error("Only nextDouble is expected")
    override fun nextDouble() = value
}
