package com.tortugas12.carsim.game.engine

import com.tortugas12.carsim.game.Morning
import com.tortugas12.carsim.game.faults.Fault
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.clamp

/** A full-throttle run in progress. */
class FullRun {
    var seconds = 0.0
}

/** Shows one fault on the running engine without wearing it. It remembers what to put back afterwards. */
class Demonstration(
    val fault: Fault,
    val rpm: Double,
    val coolantBefore: Double,
    val wasRunning: Boolean,
    val keyBefore: Key,
    val wasLoaded: Boolean,
    val timeSpeedBefore: Int,
) {
    var secondsLeft = SHOW_SECONDS

    private companion object {
        const val SHOW_SECONDS = 9.0
    }
}

/** Everything on the engine screen. [EngineControls] is what the player can do, and [EngineLoop] moves time on. */
class EngineRoom {
    val engine = EngineState()
    val ignition = Ignition()
    val cylinders = Cylinders()
    val smoke = Smoke()

    /** Sounds asked for since they were last collected. */
    val cues = mutableListOf<SoundCue>()

    var car = EngineCar(Build())
        private set
    var morning = Morning.Mild

    /** Engine wear in percent, kept up to date by whoever owns the car. */
    var wear = 0.0

    /** Speed of time in percent. */
    var timeSpeed = REAL_TIME
        set(value) {
            field = value.coerceIn(SLOWEST, REAL_TIME)
        }

    var fullRun: FullRun? = null
    var heldRpm: Double? = null
    var graph: RunGraph? = null

    /** The graph before this one, drawn as a dashed line. */
    var olderGraph: RunGraph? = null
    var replay: Replay? = null
    var demonstration: Demonstration? = null

    val isBusy get() = fullRun != null || heldRpm != null

    /** Nothing done now can wear the player's engine. */
    val isHarmless get() = demonstration != null || car.isPreview || heldRpm != null

    /** The speed to save, ignoring any slow motion that the game chose by itself. */
    val timeSpeedToSave get() = demonstration?.timeSpeedBefore ?: replay?.timeSpeedBefore ?: timeSpeed

    /** The graph of the car on screen, or null when it has not been run. */
    val currentGraph get() = graph?.takeIf { it.build == car.build }

    fun show(build: Build, isPreview: Boolean = false) {
        if (build != car.build || isPreview != car.isPreview) car = EngineCar(build, isPreview)
    }

    fun letGo() {
        fullRun = null
        heldRpm = null
        engine.pedal = 0.0
    }

    /** The rpm the player may hold, kept clear of idle and the limiter. */
    fun holdable(rpm: Double) = clamp(rpm, LOWEST_HOLD, car.revLimit - LIMITER_MARGIN)

    companion object {
        const val REAL_TIME = 100
        private const val SLOWEST = 1
        private const val LOWEST_HOLD = 1100.0
        private const val LIMITER_MARGIN = 80
    }
}
