package com.tortugas12.carsim.game.save

import com.tortugas12.carsim.game.GameState
import com.tortugas12.carsim.game.Mode
import com.tortugas12.carsim.game.Morning
import com.tortugas12.carsim.game.Preferences
import com.tortugas12.carsim.game.career.Story
import com.tortugas12.carsim.game.garage.CarSlot
import com.tortugas12.carsim.game.garage.PartChoice
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Setting
import com.tortugas12.carsim.sim.catalog.Catalog
import com.tortugas12.carsim.sim.catalog.ChassisParts
import com.tortugas12.carsim.sim.catalog.Rivals
import com.tortugas12.carsim.sim.catalog.Tracks
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull

private const val ALMOST_DESTROYED = 90.0
private const val LOWEST_MENU = 0.3
private const val HIGHEST_MENU = 0.85
private const val FASTEST = 100

/**
 * Reads a saved game. It accepts saves from older versions and damaged ones: anything missing or impossible is
 * replaced, and everything else is kept. Returns null when the text isn't a save at all.
 */
fun readSave(text: String): GameState? {
    val root = runCatching { Json.parseToJsonElement(text) }.getOrNull() as? JsonObject ?: return null
    val career = root.child("career") ?: return null
    val start = GameState()
    return GameState(
        mode = Mode.entries.find { it.id == root.text("mode") } ?: start.mode,
        career = readSlot(career),
        sandbox = root.child("sandbox")?.let(::readSlot) ?: start.sandbox,
        rivalId = root.text("rival")?.takeIf { Rivals.find(it) != null } ?: start.rivalId,
        morning = Morning.entries.find { it.id == root.text("air") } ?: start.morning,
        preferences = readPreferences(root),
    )
}

private fun readPreferences(root: JsonObject): Preferences {
    val usual = Preferences()
    return Preferences(
        page = root.text("view") ?: usual.page,
        engineSide = root.text("eng") ?: usual.engineSide,
        tabs = root.child("tab").orEmpty().mapNotNull { (page, tab) -> tab.asText()?.let { page to it } }.toMap(),
        menuHeight = root.number("sheet")?.takeIf { it > LOWEST_MENU && it < HIGHEST_MENU } ?: usual.menuHeight,
        timeSpeed = root.whole("ts")?.takeIf { it in 1..FASTEST } ?: usual.timeSpeed,
        comparesRuns = root.text("cmp") == COMPARE_RUNS,
        followCamera = (root["follow"] as? JsonPrimitive)?.booleanOrNull ?: usual.followCamera,
        jobSeen = root.whole("seen") ?: usual.jobSeen,
    )
}

private fun readSlot(slot: JsonObject): CarSlot {
    val build = slot.child("b")?.let(::readBuild) ?: Build()
    val wins = slot.child("wins").orEmpty().filterValues { (it as? JsonPrimitive)?.booleanOrNull == true }.keys
    val wear = (slot.number("wear") ?: 0.0).coerceIn(0.0, CarSlot.DESTROYED)
    return CarSlot(
        build = build,
        wear = if (wear >= CarSlot.DESTROYED) ALMOST_DESTROYED else wear,
        money = slot.whole("money") ?: CarSlot.STARTING_MONEY,
        owned = readOwned(slot, build),
        savingFor = readChoice(slot["want"]),
        job = (slot.whole("job") ?: 0).coerceIn(Story.jobs.indices),
        beaten = Rivals.all.map { it.id }.filter { it in wins }.toSet(),
        races = slot.whole("races") ?: 0,
        bestTimes = readTimes(slot),
        bonusesPaid = maxOf(0, slot.whole("paid") ?: 0),
    )
}

private fun readBuild(saved: JsonObject): Build {
    val parts = saved.child("parts").orEmpty()
    val fitted = Catalog.categories.fold(Build()) { build, category ->
        val option = parts[category.id].asWhole() ?: 0
        if (option in category.options.indices) build.withPart(category, option) else build
    }
    val tune = saved.child("tune").orEmpty()
    val tuned = Setting.entries.mapNotNull { setting -> tune[setting.id].asNumber()?.let { setting to it } }
    return addPartsFromBeforeSwayBars(fitted, parts).let { it.copy(tune = it.tune.with(tuned)) }
}

/** Cars saved before sway bars and alignment parts existed could adjust both, so they get parts that still do. */
private fun addPartsFromBeforeSwayBars(build: Build, parts: Map<String, JsonElement>): Build {
    val isOld = parts.isNotEmpty() && ChassisParts.swayBars.id !in parts
    if (!isOld || build.optionIn(ChassisParts.dampers) !in ADJUSTABLE_DAMPERS) return build
    return build.withParts(ChassisParts.swayBars to 2, ChassisParts.alignment to 2)
}

private val ADJUSTABLE_DAMPERS = setOf(1, 3)

private fun readOwned(slot: JsonObject, build: Build): Map<String, Set<Int>> {
    val saved = slot.child("owned").orEmpty()
    return Catalog.categories.associate { category ->
        val bought = (saved[category.id] as? JsonArray).orEmpty().mapNotNull { it.asWhole() }
        category.id to (bought + build.optionIn(category)).filter { it > 0 && it in category.options.indices }.toSet()
    }.filterValues { it.isNotEmpty() }
}

private fun readChoice(saved: JsonElement?): PartChoice? {
    val pair = saved as? JsonArray ?: return null
    val category = pair.getOrNull(0).asText()?.let(Catalog::find) ?: return null
    val option = pair.getOrNull(1).asWhole() ?: return null
    return PartChoice(category, option).takeIf { option in category.options.indices }
}

private fun readTimes(slot: JsonObject): Map<String, Double> {
    val saved = slot.child("best").orEmpty()
    return Tracks.all.mapNotNull { track -> saved[track.id].asNumber()?.takeIf { it > 0 }?.let { track.id to it } }
        .toMap()
}
