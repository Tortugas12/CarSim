package com.tortugas12.carsim.sim

import com.tortugas12.carsim.sim.catalog.Catalog
import com.tortugas12.carsim.sim.race.RaceState
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.double
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import kotlin.math.abs

/** Answers recorded from the original game by tools/reference/export-physics.js. */
object Reference {
    private const val TOLERANCE = 1e-9

    val data: JsonObject by lazy {
        val text = checkNotNull(javaClass.getResource("/physics-reference.json")).readText()
        Json.parseToJsonElement(text).jsonObject
    }

    /** Every recorded build: presets, rivals, each single part and 300 random cars. */
    val builds: List<JsonObject> by lazy {
        listOf("named", "singles", "random").flatMap { data.list(it) }.map { it.jsonObject }
    }

    /** Numbers must match to about nine digits. Only rounding in the last digits may differ. */
    fun same(what: String, expected: List<Double>, actual: List<Double>) {
        assertEquals("$what: how many", expected.size, actual.size)
        expected.zip(actual).forEachIndexed { index, (want, got) ->
            if (!(abs(want - got) <= TOLERANCE * maxOf(1.0, abs(want)))) fail("$what [$index]: $want became $got")
        }
    }
}

fun JsonObject.list(key: String): JsonArray = getValue(key).jsonArray
fun JsonObject.obj(key: String): JsonObject = getValue(key).jsonObject
fun JsonObject.text(key: String) = getValue(key).jsonPrimitive.content
fun JsonObject.number(key: String) = getValue(key).jsonPrimitive.double
fun JsonObject.whole(key: String) = getValue(key).jsonPrimitive.int
fun JsonObject.flag(key: String) = getValue(key).jsonPrimitive.boolean
fun JsonElement.numbers() = jsonArray.map { it.jsonPrimitive.double }
fun JsonElement.numbersOrNull() = jsonArray.map { it.jsonPrimitive.doubleOrNull }

fun JsonObject.toTune() = Tune.Standard.with(
    map { (id, value) -> checkNotNull(Setting.find(id)) { id } to value.jsonPrimitive.double },
)

fun JsonObject.toBuild() = Build(tune = obj("tune").toTune()).withParts(
    *obj("parts").map { (id, option) -> checkNotNull(Catalog.find(id)) { id } to option.jsonPrimitive.int }
        .toTypedArray(),
)

/** The same order as STATE in the exporter. */
fun RaceState.numbers() = listOf(
    time, speed, distance, gear.toDouble(), shifts.toDouble(), spool, coolant, damage, spinTime, slipTime, limiterTime,
    oilStarvedTime, gearboxOverloadTime, axleOverloadTime, shaftOverloadTime, brakeHeat, nitrousLeft,
)
