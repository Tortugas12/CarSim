package com.tortugas12.carsim.sim

import com.tortugas12.carsim.sim.catalog.Catalog
import com.tortugas12.carsim.sim.catalog.Presets
import com.tortugas12.carsim.sim.catalog.Rivals
import com.tortugas12.carsim.sim.catalog.Tracks
import com.tortugas12.carsim.sim.race.Track
import com.tortugas12.carsim.sim.reference.assertSame
import com.tortugas12.carsim.sim.reference.flag
import com.tortugas12.carsim.sim.reference.list
import com.tortugas12.carsim.sim.reference.numbers
import com.tortugas12.carsim.sim.reference.obj
import com.tortugas12.carsim.sim.reference.text
import com.tortugas12.carsim.sim.reference.toBuild
import com.tortugas12.carsim.sim.reference.whole
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogMatchesOriginalTest {
    @Test
    fun `categories and options keep their order, names, prices and words`() {
        val original = Reference.data.obj("catalog")
        assertEquals(original.keys.toList(), Catalog.categories.map { it.id })
        Catalog.categories.forEach { category ->
            val want = original.obj(category.id)
            assertEquals(want.text("name"), category.name)
            val options = want.list("opts").map { row -> row.jsonArray.map { it.jsonPrimitive.content } }
            assertEquals(options, category.options.map { listOf(it.name, "${it.price}", it.helps, it.strains) })
        }
    }

    @Test
    fun `tracks follow the same road`() {
        val original = Reference.data.obj("tracks")
        assertEquals(original.keys.toList(), Tracks.all.map { it.id })
        Tracks.all.forEach { track -> sameTrack(track, original.obj(track.id)) }
    }

    private fun sameTrack(track: Track, want: JsonObject) {
        assertEquals(want.text("name") to want.text("sub"), track.name to track.description)
        assertEquals(want.whole("N"), track.size)
        assertEquals(want.flag("closed") to want.flag("map"), track.isLoop to track.hasCorners)
        val every40th = track.points.filterIndexed { i, _ -> i % 40 == 0 }
        val road = every40th.flatMap { listOf(it.x, it.y) }
        assertSame("${track.id} road", want.list("xy").flatMap { it.numbers() }, road)
        val bends = track.curvature.filterIndexed { i, _ -> i % 40 == 0 }
        assertSame("${track.id} bends", want.getValue("k").numbers(), bends)
    }

    @Test
    fun `rivals keep their cars, money and lines`() {
        val want = Reference.data.list("rivals").map { it.jsonObject }.map { r ->
            listOf("id", "n", "car", "track", "drv", "purse", "pre", "win", "lose").map { r.text(it) }
        }
        val got = Rivals.all.map {
            val numbers = listOf("${it.driver}", "${it.purse}")
            val lines = it.lines.run { listOf(before, whenTheyLose, whenTheyWin) }
            listOf(it.id, it.name, it.car, it.track.id) + numbers + lines
        }
        assertEquals(want, got)
        sameBuilds(Rivals.all.map { it.id to it.build })
    }

    @Test
    fun `presets keep their cars`() {
        val want = Reference.data.list("presets").map { it.jsonObject }
            .map { listOf(it.text("id"), it.text("n"), it.text("d")) }
        assertEquals(want, Presets.all.map { listOf(it.id, it.name, it.description) })
        sameBuilds(Presets.all.map { it.id to it.build })
    }

    private fun sameBuilds(builds: List<Pair<String, Build>>) {
        val original = Reference.data.list("named").map { it.jsonObject }.associateBy { it.text("id") }
        builds.forEach { (id, build) -> assertEquals(id, original.getValue(id).toBuild(), build) }
    }
}
