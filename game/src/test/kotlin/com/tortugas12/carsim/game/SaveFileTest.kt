package com.tortugas12.carsim.game

import com.tortugas12.carsim.game.save.SaveFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class SaveFileTest {
    @get:Rule val folder = TemporaryFolder()

    private val rich = GameState().withCar { it.copy(money = 777) }

    @Test
    fun `a saved game comes back`() {
        assertEquals(GameState(), SaveFile(folder.root).load())
        assertTrue(SaveFile(folder.root).save(rich))
        assertEquals(777, SaveFile(folder.root).load().career.money)
    }

    @Test
    fun `a half-written save does not replace the old one`() {
        SaveFile(folder.root).save(rich)
        File(folder.root, "career.new").writeText("{\"care")
        assertEquals(777, SaveFile(folder.root).load().career.money)
    }

    @Test
    fun `a damaged save is set aside and the game still starts`() {
        File(folder.root, "career.json").writeText("not a save")
        assertEquals(GameState(), SaveFile(folder.root).load())
        SaveFile(folder.root).save(rich)
        assertEquals("not a save", File(folder.root, "career.unreadable.json").readText())
    }

    @Test
    fun `a device that can't save says so`() {
        val blocked = File(folder.newFile("taken"), "saves")
        assertFalse(SaveFile(blocked).save(rich))
    }
}
