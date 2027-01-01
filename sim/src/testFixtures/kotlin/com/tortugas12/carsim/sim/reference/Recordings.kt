package com.tortugas12.carsim.sim.reference

import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Setting
import com.tortugas12.carsim.sim.Tune
import com.tortugas12.carsim.sim.catalog.Catalog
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

private const val TOLERANCE = 1e-9

/** Opens answers recorded from the original game. [name] is a file in the test resources. */
fun openRecording(name: String): JsonObject {
    val text = checkNotNull(Build::class.java.getResource(name)) { "$name is missing" }.readText()
    return Json.parseToJsonElement(text).jsonObject
}

/** Numbers must match to about nine digits. Only rounding in the last digits may differ. */
fun assertSame(what: String, expected: List<Double>, actual: List<Double>, tolerance: Double = TOLERANCE) {
    assertEquals("$what: how many", expected.size, actual.size)
    expected.zip(actual).forEachIndexed { index, (want, got) ->
        if (!(abs(want - got) <= tolerance * maxOf(1.0, abs(want)))) fail("$what [$index]: $want became $got")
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

fun JsonObject.toBuild() = obj("parts").entries.fold(Build(tune = obj("tune").toTune())) { build, (id, option) ->
    build.withPart(checkNotNull(Catalog.find(id)) { id }, option.jsonPrimitive.int)
}
