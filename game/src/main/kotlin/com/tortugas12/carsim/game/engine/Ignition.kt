package com.tortugas12.carsim.game.engine

import com.tortugas12.carsim.sim.engine.StartUp

/**
 * The positions of the key. [Start] only lasts while it is held there. [Acc] is last because the recorded games of
 * the original number the others.
 */
enum class Key { Off, On, Start, Acc }

/** How the last start went. */
data class LastStart(val seconds: Double, val crankingRpm: Double, val coolant: Double)

/** The key and the starter motor. */
class Ignition {
    var key = Key.Off

    /** True when Run turned the key for the player. The engine then stops by itself after the run. */
    var isAutomatic = false
    var isCranking = false

    /** True while the engine is turned over without fuel, to test the spark. */
    var isFuelOff = false

    /** How close the engine is to catching, 0 to 1. */
    var caught = 0.0

    /** Seconds since it caught. */
    var sinceCaught = 0.0

    /** The short rise in rpm after it catches, 1 falling to 0. */
    var flare = 0.0

    /** True while the revs fall after a run. */
    var isCoasting = false
    var lastStart: LastStart? = null
        private set

    /** A remark about the last thing the player did with the key. */
    var note = ""
    private var crankedFor = 0.0

    /** True once a started engine will take full throttle. */
    fun isReady(isRunning: Boolean) = isRunning && sinceCaught > SETTLE_SECONDS

    /** Goes from off to cranking again with a little of the last attempt left. */
    fun holdBack() {
        caught = minOf(caught, MOST_LEFT_OVER)
    }

    fun letGoOfStart() {
        note = if (caught > NEARLY) {
            "So close. Hold IGN a little longer."
        } else {
            "Let go too early. Hold IGN until it catches."
        }
    }

    /** Cranks for a moment. Returns true when the engine catches. */
    fun crank(seconds: Double, start: StartUp, coolant: Double): Boolean {
        if (!isFuelOff) {
            caught += seconds / start.secondsToCatch
            crankedFor += seconds
        }
        if (caught < 1) return false
        lastStart = LastStart(crankedFor, start.crankingRpm, coolant)
        caught = 0.0
        crankedFor = 0.0
        sinceCaught = 0.0
        flare = 1.0
        note = ""
        if (isAutomatic || key == Key.Start) key = Key.On
        return true
    }

    /** The engine is stopped and nobody is cranking it. */
    fun rest(seconds: Double, isBusy: Boolean) {
        caught = maxOf(0.0, caught - seconds * FORGET_PER_SECOND)
        if (caught == 0.0) crankedFor = 0.0
        if (isAutomatic && !isBusy) turnOff()
    }

    fun turnOff() {
        isAutomatic = false
        isCoasting = false
        key = Key.Off
    }

    fun forget() {
        turnOff()
        caught = 0.0
        note = ""
        lastStart = null
    }

    private companion object {
        const val SETTLE_SECONDS = 0.6
        const val MOST_LEFT_OVER = 0.9
        const val NEARLY = 0.55
        const val FORGET_PER_SECOND = 0.12
    }
}
