package com.tortugas12.carsim.app.engine

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import com.tortugas12.carsim.app.GameStore
import com.tortugas12.carsim.game.Morning
import com.tortugas12.carsim.game.engine.EngineChores
import com.tortugas12.carsim.game.engine.EngineControls
import com.tortugas12.carsim.game.engine.EngineLoop
import com.tortugas12.carsim.game.engine.EngineRoom
import com.tortugas12.carsim.game.garage.CarSlot
import com.tortugas12.carsim.game.garage.Failure
import com.tortugas12.carsim.game.garage.Repairs
import com.tortugas12.carsim.sim.Build
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Runs the engine on the engine page, and passes what happens to it on to the saved game. */
class EngineStation(
    private val game: GameStore,
    random: Random = Random.Default,
    /** A car to show in place of the player's own, while a part is being tried on. */
    private val preview: () -> Build? = { null },
) {
    val room = EngineRoom().apply {
        morning = game.state.value.morning
        timeSpeed = game.state.value.preferences.timeSpeed
    }
    private val controls = EngineControls(room)
    private val chores = EngineChores(room)
    private val loop = EngineLoop(room, random)
    private var failure: Failure? = null
    private var isMenuOpen = false

    private val seconds = mutableFloatStateOf(0f)

    /** Real seconds since the page opened. A change means that there is a new frame to draw. */
    val time: State<Float> = seconds

    private val currentScreen = MutableStateFlow(room.readScreen(null, isMenuOpen = false))
    val screen: StateFlow<EngineScreen> = currentScreen.asStateFlow()

    private val currentStarting = MutableStateFlow(room.readStarting())
    val starting: StateFlow<StartingInfo> = currentStarting.asStateFlow()

    /** Moves the engine on by one frame. */
    fun frame(elapsed: Double) {
        val car = game.state.value.car
        val trying = preview()
        room.show(trying ?: car.build, isPreview = trying != null)
        room.wear = car.wear
        matchDamage(car.wear)
        val tick = loop.tick(minOf(LONGEST_FRAME, elapsed))
        room.cues.clear()
        if (tick.wear > 0) wearEngine(tick.wear)
        tick.brokeAt?.let { failure = Failure.at(it) }
        seconds.floatValue += elapsed.toFloat()
        refresh()
    }

    /** The engine can also be destroyed or repaired on another page, or before the app was last closed. */
    private fun matchDamage(wear: Double) {
        val isDestroyed = wear >= MOST_WEAR
        if (isDestroyed == room.engine.isBroken) return
        if (isDestroyed) controls.breakDown() else chores.makeFresh()
        failure = if (isDestroyed) Failure.Bearings else null
    }

    private fun wearEngine(amount: Double) {
        game.update { it.withWear(minOf(MOST_WEAR, it.car.wear + amount)) }
        if (room.engine.isBroken) game.saveSoon()
    }

    /** Does something with the engine's controls, and shows the result at once. */
    fun use(action: EngineControls.() -> Unit) {
        controls.action()
        refresh()
    }

    fun doChore(action: EngineChores.() -> Unit) {
        chores.action()
        refresh()
    }

    fun setTimeSpeed(percent: Int) {
        room.timeSpeed = percent
        refresh()
        game.prefer { it.copy(timeSpeed = room.timeSpeedToSave) }
    }

    fun openMenu(isOpen: Boolean) {
        isMenuOpen = isOpen
        if (isOpen) {
            controls.stopReplay()
            room.letGo()
        }
        refresh()
    }

    /** The player went to another page. */
    fun leave() {
        isMenuOpen = false
        doChore { leavePage() }
    }

    /** Nothing can be held down any more, because another app or window came to the front. */
    fun releaseAll() {
        press(0f)
        chores.endSparkTest()
        use { releaseStart() }
    }

    /** Leaves the car outside until [morning]. */
    fun waitFor(morning: Morning) {
        game.change { it.copy(morning = morning) }
        doChore { leaveOvernight(morning) }
    }

    fun rebuild() {
        game.change { state -> state.withCar { Repairs.rebuild(it, state.isCareer) } }
        matchDamage(game.state.value.car.wear)
        refresh()
    }

    /** The pedal, from a gamepad trigger. Runs, held revs and replays work the pedal themselves. */
    fun press(pedal: Float) {
        if (!room.isBusy && room.replay == null && room.demonstration == null) room.engine.pedal = pedal.toDouble()
    }

    private fun refresh() {
        currentScreen.value = room.readScreen(failure, isMenuOpen)
        if (isMenuOpen) currentStarting.value = room.readStarting()
    }

    private companion object {
        const val LONGEST_FRAME = 0.05
        const val MOST_WEAR = CarSlot.DESTROYED
    }
}
