package com.tortugas12.carsim.game

import com.tortugas12.carsim.game.garage.CarSlot
import com.tortugas12.carsim.game.garage.PartChoice
import com.tortugas12.carsim.game.save.readSave
import com.tortugas12.carsim.game.save.writeSave
import com.tortugas12.carsim.sim.Setting
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.ChassisParts
import com.tortugas12.carsim.sim.catalog.Presets
import com.tortugas12.carsim.sim.catalog.TopEndParts
import com.tortugas12.carsim.sim.reference.obj
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SaveTest {
    private val original = GameReference.data.obj("saved")

    @Test
    fun `everything survives saving and loading`() {
        val turbo = PartChoice(AirParts.induction, 3)
        val state = GameState(
            mode = Mode.Sandbox,
            career = CarSlot(
                Presets.big.build.tuned(Setting.Boost to 21.5, Setting.ToeFront to -0.15),
                wear = 41.25, money = -350, owned = mapOf("cams" to setOf(1, 3)), savingFor = turbo, job = 6,
                beaten = setOf("dave", "carl", "linda"), races = 17, bestTimes = mapOf("strip" to 12.34),
                bonusesPaid = 4,
            ),
            rivalId = "deb",
            morning = Morning.Cold,
            preferences = Preferences(
                "dyno", "side", mapOf("dyno" to "Tune"), 0.7, 25, comparesRuns = true, followCamera = false,
                jobSeen = 5,
            ),
        )
        val loaded = checkNotNull(readSave(writeSave(state)))
        // Fitted parts are always owned, so loading adds them to the list.
        assertEquals(state.copy(career = state.career.copy(owned = loaded.career.owned)), loaded)
        assertEquals(setOf(1, 3, state.career.build.optionIn(TopEndParts.cams)) - 0, loaded.career.owned["cams"])
        assertEquals(loaded, readSave(writeSave(loaded)))
    }

    @Test
    fun `a save from the original game loads`() {
        val career = checkNotNull(readSave(original.toString())).career
        assertEquals(Presets.street.build, career.build)
        assertEquals(1234, career.money)
        assertEquals(setOf("dave", "carl"), career.beaten)
        assertEquals(PartChoice(AirParts.induction, 2), career.savingFor)
        assertEquals(mapOf("strip" to 13.37), career.bestTimes)
        assertEquals(listOf(5, 2, 9), listOf(career.job, career.bonusesPaid, career.races))
        assertEquals(12.5, career.wear, 0.0)
    }

    @Test
    fun `the save has the same names as the original`() {
        val ours = Json.parseToJsonElement(writeSave(checkNotNull(readSave(original.toString())))).jsonObject
        assertEquals(original.keys, ours.keys)
        assertEquals(original.obj("career").keys, ours.obj("career").keys)
        assertEquals(original.obj("career").obj("b").keys, ours.obj("career").obj("b").keys)
        listOf("parts", "tune").forEach {
            assertEquals(original.obj("career").obj("b").obj(it).keys, ours.obj("career").obj("b").obj(it).keys)
        }
    }

    @Test
    fun `impossible values are replaced and the rest is kept`() {
        val text = """{"career":{"b":{"parts":{"cams":2,"induction":99,"mystery":1},"tune":{"boost":"lots","afr":12}},
            "wear":900,"money":"rich","job":-4,"wins":{"dave":true,"nobody":true,"carl":"yes"},"races":3,
            "owned":{"cams":[1,2,77],"pistons":"all"},"want":["pistons",50],"best":{"strip":-1,"moon":3}},
            "ts":5000,"mode":7}"""
        val loaded = checkNotNull(readSave(text))
        val car = loaded.career
        assertEquals(2, car.build.optionIn(TopEndParts.cams))
        assertEquals(0, car.build.optionIn(AirParts.induction))
        assertEquals(Setting.Boost.standard, car.build.tune[Setting.Boost], 0.0)
        assertEquals(12.0, car.build.tune[Setting.Mixture], 0.0)
        assertEquals(90.0, car.wear, 0.0)
        assertEquals(CarSlot.STARTING_MONEY, car.money)
        assertEquals(setOf("dave"), car.beaten)
        assertEquals(mapOf("cams" to setOf(1, 2)), car.owned)
        assertNull(car.savingFor)
        assertEquals(emptyMap<String, Double>(), car.bestTimes)
        assertEquals(3, car.races)
        assertEquals(Mode.Career, loaded.mode)
        assertEquals(100, loaded.preferences.timeSpeed)
    }

    @Test
    fun `cars from before sway bars existed can still adjust them`() {
        val old = """{"career":{"b":{"parts":{"dampers":3},"tune":{"bR":20}}}}"""
        val build = checkNotNull(readSave(old)).career.build
        assertEquals(2, build.optionIn(ChassisParts.swayBars))
        assertEquals(2, build.optionIn(ChassisParts.alignment))
    }

    @Test
    fun `text that is not a save is refused`() {
        listOf("", "{", "[]", "null", "{}", """{"career":5}""").forEach { assertNull(it, readSave(it)) }
    }
}
