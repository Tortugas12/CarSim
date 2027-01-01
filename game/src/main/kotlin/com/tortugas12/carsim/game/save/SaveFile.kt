package com.tortugas12.carsim.game.save

import com.tortugas12.carsim.game.GameState
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING

/**
 * The saved game on disk. It writes a new file first and then swaps it in, so losing power halfway leaves the old
 * save whole. A save that can't be read is set aside instead of being written over.
 */
class SaveFile(private val folder: File) {
    private val file = File(folder, "career.json")
    private val next = File(folder, "career.new")
    private val unreadable = File(folder, "career.unreadable.json")

    /** The saved game, or a new one when there is nothing to load. */
    @Synchronized
    fun load(): GameState {
        if (!file.exists()) return GameState()
        val text = try {
            file.readText()
        } catch (_: IOException) {
            return GameState()
        }
        readSave(text)?.let { return it }
        file.copyTo(unreadable, overwrite = true)
        return GameState()
    }

    /** Returns false if the device refused, for example because storage is full. The old save is then still there. */
    @Synchronized
    fun save(state: GameState): Boolean = try {
        folder.mkdirs()
        next.writeText(writeSave(state))
        Files.move(next.toPath(), file.toPath(), ATOMIC_MOVE, REPLACE_EXISTING)
        true
    } catch (_: IOException) {
        false
    }
}
