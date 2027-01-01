package com.tortugas12.carsim.game.engine

import kotlin.math.exp

/** Degrees in one full engine cycle, which is two turns of the crank. */
const val CYCLE_DEGREES = 720.0

/** Crank angle where each cylinder fires, in the order 1, 3, 4, 2. */
val FIRING_ANGLES = listOf(0.0, 540.0, 180.0, 360.0)

/** The light of each cylinder firing, and the mark left by one that did not. */
class Cylinders {
    /** Flash of each cylinder, 1 fading to 0. */
    val fire = DoubleArray(FIRING_ANGLES.size)

    /** Mark of a missed firing in each cylinder, 1 fading to 0. */
    val missed = DoubleArray(FIRING_ANGLES.size)

    /** Spark seen at each plug while cranking. Zero means not tested yet. */
    val plugTest = DoubleArray(FIRING_ANGLES.size)

    /** The cylinder that missed most recently, and how long to keep pointing at it. */
    var lastMissed = 0
        private set
    var pointFor = 0.0
        private set

    fun mark(cylinder: Int, didMiss: Boolean) {
        fire[cylinder] = if (didMiss) 0.0 else 1.0
        missed[cylinder] = if (didMiss) 1.0 else 0.0
        if (!didMiss) return
        if (pointFor < SWITCH_BELOW) lastMissed = cylinder
        pointFor = POINT_SECONDS
    }

    fun showSpark(cylinder: Int, strength: Double) {
        fire[cylinder] = minOf(1.0, strength) * SPARK_BRIGHTNESS
        plugTest[cylinder] = strength
    }

    fun fade(cylinder: Int, degrees: Double) {
        fire[cylinder] *= exp(-degrees / FIRE_FADE_DEGREES)
        missed[cylinder] *= exp(-degrees / MISS_FADE_DEGREES)
    }

    fun age(seconds: Double) {
        pointFor = if (missed[lastMissed] > STILL_VISIBLE) {
            maxOf(pointFor, LEAST_POINTING)
        } else {
            maxOf(0.0, pointFor - seconds)
        }
    }

    /** Sets a cylinder from a recording, [degrees] after it should have fired. */
    fun replay(cylinder: Int, degrees: Double, didMiss: Boolean, hasFired: Boolean) {
        fire[cylinder] = if (didMiss || !hasFired) 0.0 else exp(-degrees / FIRE_FADE_DEGREES)
        missed[cylinder] = if (didMiss) exp(-degrees / MISS_FADE_DEGREES) else 0.0
        if (missed[cylinder] > REPLAY_VISIBLE) {
            lastMissed = cylinder
            pointFor = REPLAY_POINTING
        }
    }

    fun stopPointing() {
        pointFor = 0.0
    }

    fun clear() {
        fire.fill(0.0)
        missed.fill(0.0)
        pointFor = 0.0
    }

    private companion object {
        const val SWITCH_BELOW = 0.5
        const val POINT_SECONDS = 1.3
        const val SPARK_BRIGHTNESS = 0.8
        const val FIRE_FADE_DEGREES = 110
        const val MISS_FADE_DEGREES = 620
        const val STILL_VISIBLE = 0.2
        const val LEAST_POINTING = 0.1
        const val REPLAY_VISIBLE = 0.3
        const val REPLAY_POINTING = 0.2
    }
}
