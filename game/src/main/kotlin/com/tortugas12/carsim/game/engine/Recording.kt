package com.tortugas12.carsim.game.engine

import com.tortugas12.carsim.sim.clamp
import com.tortugas12.carsim.sim.engine.EnginePoint
import kotlin.math.floor
import kotlin.random.Random

/** The engine at one moment of a recorded run. [degrees] counts crank rotation from the start. */
data class Frame(
    val seconds: Double,
    val degrees: Double,
    val rpm: Double,
    val load: Double,
    val throttle: Double,
    val spool: Double,
    val coolant: Double,
    val exhaustHeat: Double,
    val misfire: Double,
    val point: EnginePoint,
)

/** A full-speed run, kept exactly so that it can be played back slowly. */
class Recording {
    private val frames = mutableListOf<Frame>()
    private val misses = List(FIRING_ANGLES.size) { mutableListOf<Boolean>() }
    private var seconds = 0.0
    private var degrees = 0.0
    var isFinished = false
        private set

    val length get() = frames.lastOrNull()?.seconds ?: 0.0
    val frameCount get() = frames.size

    /** True when there is enough to play back. */
    val isPlayable get() = isFinished && frames.size > FEWEST_FRAMES

    fun finish() {
        isFinished = true
    }

    /**
     * Adds a moment, and decides which firings in it fail. Returns what each cylinder did: true if it missed,
     * false if it fired, or null if it was not its turn.
     */
    fun add(engine: EngineState, elapsed: Double, random: Random): List<Boolean?> {
        seconds += elapsed
        degrees += engine.rpm * DEGREES_PER_RPM_SECOND * elapsed
        val fired = FIRING_ANGLES.indices.map { fireUpTo(it, engine.misfire, random) }
        frames += with(engine) {
            Frame(seconds, degrees, rpm, load, throttle, spool, coolant, exhaustHeat, misfire, point)
        }
        return fired
    }

    private fun fireUpTo(cylinder: Int, misfire: Double, random: Random): Boolean? {
        var result: Boolean? = null
        while (FIRING_ANGLES[cylinder] + CYCLE_DEGREES * misses[cylinder].size <= degrees) {
            val didMiss = random.nextDouble() < misfire
            misses[cylinder] += didMiss
            result = result == true || didMiss
        }
        return result
    }

    /** The moment at [time], blended between the two nearest frames where that matters. */
    fun at(time: Double): Frame {
        val next = frames.indexOfFirst { it.seconds > time }.let { if (it < 0) frames.lastIndex else maxOf(1, it) }
        val before = frames[next - 1]
        val after = frames[next]
        val gap = (after.seconds - before.seconds).takeIf { it > 0 } ?: 1.0
        val share = clamp((time - before.seconds) / gap, 0.0, 1.0)
        return before.copy(
            degrees = before.degrees + (after.degrees - before.degrees) * share,
            rpm = before.rpm + (after.rpm - before.rpm) * share,
        )
    }

    /** Which firing of [cylinder] was the last one at [degrees]. Below zero means it has not fired yet. */
    fun firing(cylinder: Int, degrees: Double) = floor((degrees - FIRING_ANGLES[cylinder]) / CYCLE_DEGREES).toInt()

    fun didMiss(cylinder: Int, firing: Int) = misses[cylinder].getOrElse(firing) { false }

    /** When the run first reached [rpm]. */
    fun timeAt(rpm: Double) = (frames.find { it.rpm >= rpm } ?: frames.last()).seconds

    companion object {
        /** One rpm turns the crank six degrees a second. */
        const val DEGREES_PER_RPM_SECOND = 6
        private const val FEWEST_FRAMES = 5
    }
}
