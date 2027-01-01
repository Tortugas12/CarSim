package com.tortugas12.carsim.game

import com.tortugas12.carsim.game.career.Ladder
import com.tortugas12.carsim.game.career.Story
import com.tortugas12.carsim.game.garage.CarSlot

enum class Mode(val id: String) { Career("career"), Sandbox("sandbox") }

/** The air outside, which is where a cold start begins. */
enum class Morning(val id: String, val title: String, val celsius: Double) {
    Hot("hot", "Hot, 35°", 35.0),
    Mild("mild", "Mild, 18°", 18.0),
    Cold("cold", "Freezing, −10°", -10.0),
}

/** How the player left the screens. None of it affects the car. */
data class Preferences(
    val page: String = "engine",
    val engineSide: String = "front",
    /** The tab left open on each page, by page id. */
    val tabs: Map<String, String> = emptyMap(),
    /** Share of the screen height used by a menu. */
    val menuHeight: Double = 0.58,
    /** Speed of time in percent. 100 is real time. */
    val timeSpeed: Int = 100,
    val comparesRuns: Boolean = false,
    val followCamera: Boolean = true,
    /** The last story job the player read and closed. */
    val jobSeen: Int = -1,
)

/** The whole game at one moment, and everything that is saved. It never changes: copy it. */
data class GameState(
    val mode: Mode = Mode.Career,
    val career: CarSlot = CarSlot(),
    val sandbox: CarSlot = CarSlot(),
    val rivalId: String = "dave",
    val morning: Morning = Morning.Mild,
    val preferences: Preferences = Preferences(),
) {
    val isCareer get() = mode == Mode.Career

    /** The car in use. */
    val car get() = if (isCareer) career else sandbox

    val rival get() = Ladder.chosen(car, rivalId, isCareer)

    /** Changes the car in use, then moves the story on if a job is now done. */
    fun withCar(change: (CarSlot) -> CarSlot) =
        if (isCareer) copy(career = Story.advance(change(career))) else copy(sandbox = change(sandbox))

    /** Sets engine wear. This happens many times a second, so it leaves the story alone. */
    fun withWear(wear: Double): GameState {
        val worn = car.copy(wear = wear)
        return if (isCareer) copy(career = worn) else copy(sandbox = worn)
    }

    /** Swaps to the other garage. A destroyed sandbox engine is repaired for free. */
    fun switchMode(): GameState {
        val next = copy(mode = if (isCareer) Mode.Sandbox else Mode.Career)
        return next.withCar { if (it.wear >= CarSlot.DESTROYED) it.copy(wear = 0.0) else it }
    }

    fun restartCareer() = copy(career = CarSlot(), preferences = preferences.copy(jobSeen = -1))
}
