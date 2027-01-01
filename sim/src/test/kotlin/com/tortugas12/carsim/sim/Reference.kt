package com.tortugas12.carsim.sim

import com.tortugas12.carsim.sim.race.RaceState
import com.tortugas12.carsim.sim.reference.list
import com.tortugas12.carsim.sim.reference.openRecording
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject

/** Answers recorded from the original game by tools/reference/export-physics.js. */
object Reference {
    val data: JsonObject by lazy { openRecording("/physics-reference.json") }

    /** Every recorded build: presets, rivals, each single part and 300 random cars. */
    val builds: List<JsonObject> by lazy {
        listOf("named", "singles", "random").flatMap { data.list(it) }.map { it.jsonObject }
    }
}

/** The same order as STATE in the exporter. */
fun RaceState.numbers() = listOf(
    time, speed, distance, gear.toDouble(), shifts.toDouble(), spool, coolant, damage, spinTime, slipTime, limiterTime,
    oilStarvedTime, gearboxOverloadTime, axleOverloadTime, shaftOverloadTime, brakeHeat, nitrousLeft,
)
