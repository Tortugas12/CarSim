package com.tortugas12.carsim.game.save

import com.tortugas12.carsim.game.GameState
import com.tortugas12.carsim.game.garage.CarSlot
import com.tortugas12.carsim.game.garage.PartChoice
import com.tortugas12.carsim.sim.Setting
import com.tortugas12.carsim.sim.catalog.Catalog
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

internal const val COMPARE_RUNS = "Last run"
private const val COMPARE_CRANK = "Crank and wheel"

/** The saved game as text. Names and part numbers are those of the original game, so its saves can be read too. */
fun writeSave(state: GameState): String = buildJsonObject {
    val preferences = state.preferences
    put("view", preferences.page)
    put("sheet", preferences.menuHeight)
    put("ts", preferences.timeSpeed)
    put("air", state.morning.id)
    put("cmp", if (preferences.comparesRuns) COMPARE_RUNS else COMPARE_CRANK)
    put("seen", preferences.jobSeen)
    put("tab", JsonObject(preferences.tabs.mapValues { JsonPrimitive(it.value) }))
    put("eng", preferences.engineSide)
    put("rival", state.rivalId)
    put("mode", state.mode.id)
    put("follow", preferences.followCamera)
    put("career", slot(state.career))
    put("sandbox", slot(state.sandbox))
}.toString()

private fun slot(car: CarSlot) = buildJsonObject {
    put("b", build(car))
    put("wear", car.wear)
    put("job", car.job)
    put("wins", JsonObject(car.beaten.associateWith { JsonPrimitive(true) }))
    put("money", car.money)
    put("owned", owned(car))
    put("want", car.savingFor?.let(::choice) ?: JsonNull)
    put("paid", car.bonusesPaid)
    put("races", car.races)
    put("best", JsonObject(car.bestTimes.mapValues { JsonPrimitive(it.value) }))
}

private fun choice(wanted: PartChoice) =
    JsonArray(listOf(JsonPrimitive(wanted.category.id), JsonPrimitive(wanted.option)))

private fun build(car: CarSlot) = buildJsonObject {
    val parts = Catalog.categories.associate { it.id to JsonPrimitive(car.build.optionIn(it)) }
    put("parts", JsonObject(parts))
    put("tune", JsonObject(Setting.entries.associate { it.id to JsonPrimitive(car.build.tune[it]) }))
}

/** The original lists the stock part too, so every list starts with zero. */
private fun owned(car: CarSlot) = JsonObject(
    Catalog.categories.associate { category ->
        category.id to buildJsonArray {
            (setOf(0) + car.owned[category.id].orEmpty()).forEach { add(JsonPrimitive(it)) }
        }
    },
)
