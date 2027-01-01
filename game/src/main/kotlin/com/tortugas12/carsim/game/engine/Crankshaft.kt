package com.tortugas12.carsim.game.engine

import com.tortugas12.carsim.sim.engine.StartUp
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/** One slice of time. [real] is seconds for the player, and [engine] is seconds for the engine in slow motion. */
internal data class Slice(val real: Double, val pace: Double) {
    val engine = real * pace
}

/** Works out how fast the engine turns: running, cranking or winding down. */
internal class Crankshaft(private val room: EngineRoom, private val random: Random) {
    private val engine = room.engine
    private val ignition = room.ignition
    private var limiterCut = 0.0
    private var coastedFor = 0.0

    val isOnLimiter get() = limiterCut > 0

    /** Torque divided by this turns into rpm. */
    private fun inertia(isPulling: Boolean) = when {
        !isPulling -> COASTING_INERTIA
        engine.isLoaded -> DYNO_INERTIA
        else -> FREE_INERTIA
    } * room.car.spinningMass

    /** Moves a running engine on. Returns how much throttle it really got, after the limiter. */
    fun run(slice: Slice, start: StartUp, isReady: Boolean): Double {
        ignition.sinceCaught += slice.engine
        touchLimiter(slice.engine)
        val throttle = if (isOnLimiter) 0.0 else engine.throttle.pow(THROTTLE_CURVE)
        val point = engine.point
        val pull = (point.torque + point.friction) * throttle * (1 - COLD_LOSS * engine.chill) - point.friction -
            if (engine.isLoaded) DYNO_DRAG else 0.0
        engine.rpm += pull / inertia(pull > 0) * RPM_PER_RADIAN_A_SECOND * slice.engine
        if (isReady) room.heldRpm?.let { hold(it, slice.real) }
        idle(slice.engine, room.car.idleRpm + start.extraIdle)
        coast(slice.real, start.extraIdle)
        return throttle
    }

    private fun touchLimiter(seconds: Double) {
        limiterCut = maxOf(0.0, limiterCut - seconds)
        if (engine.rpm < room.car.revLimit) return
        if (!isOnLimiter) room.cues += SoundCue.Pop(LIMITER_POP)
        limiterCut = LIMITER_SECONDS
        room.smoke.flame(LIMITER_FLAME)
    }

    private fun hold(rpm: Double, seconds: Double) {
        engine.rpm += (rpm - engine.rpm) * minOf(1.0, seconds * HOLD_SPEED)
        engine.spool += (1 - engine.spool) * minOf(1.0, seconds * HOLD_SPOOL_SPEED)
    }

    private fun idle(seconds: Double, idleRpm: Double) {
        if (engine.rpm >= idleRpm) return
        val wobble = (random.nextDouble() - 0.5) * room.car.idleWobble * (1 + engine.chill) * WOBBLE_SIZE
        engine.rpm += (idleRpm + wobble - engine.rpm) * minOf(1.0, seconds * IDLE_SPEED)
    }

    private fun coast(seconds: Double, extraIdle: Double) {
        coastedFor = if (ignition.isCoasting) coastedFor + seconds else 0.0
        if (!ignition.isCoasting) return
        val isSlow = engine.rpm < COASTED_RPM + extraIdle
        if (ignition.isAutomatic && (coastedFor > COAST_SECONDS || isSlow)) {
            engine.isRunning = false
            ignition.turnOff()
        } else if (engine.rpm < room.car.idleRpm + extraIdle + NEAR_IDLE_RPM) {
            ignition.isCoasting = false
        }
    }

    /** Turns the engine on the starter. Each squeeze slows it a little. */
    fun crank(slice: Slice, start: StartUp) {
        val squeeze = 1 + SQUEEZE * sin(engine.crankAngle / HALF_TURN * PI * 2)
        engine.rpm += (start.crankingRpm * squeeze - engine.rpm) * minOf(1.0, slice.engine * STARTER_SPEED)
        if (ignition.crank(slice.engine, start, engine.coolant)) {
            engine.isRunning = true
            engine.rpm = CATCH_RPM
            room.cues += SoundCue.Caught
        }
    }

    fun windDown(slice: Slice) {
        val lost = (engine.rpm * SPIN_LOSS + STOP_RPM_PER_SECOND) * minOf(LONGEST_STEP, slice.real)
        engine.rpm = maxOf(0.0, engine.rpm - lost)
        ignition.rest(slice.engine, room.isBusy)
    }

    /** The short rise in rpm just after the engine catches. */
    fun flare(seconds: Double, extraIdle: Double) {
        if (ignition.flare <= 0 || !engine.isRunning) return
        ignition.flare -= seconds * FLARE_FADE
        if (room.isBusy) return
        val target = room.car.idleRpm + extraIdle + FLARE_RPM * maxOf(0.0, ignition.flare)
        engine.rpm += (target - engine.rpm) * minOf(1.0, seconds * FLARE_SPEED)
    }

    /**
     * Turns the crank in the drawing and returns how many degrees it moved. Past a point the eye only sees a blur,
     * so the drawing tops out there. Below it, it is exact.
     */
    fun turn(seconds: Double): Double {
        val degrees = minOf(MOST_DEGREES_A_FRAME, engine.rpm * Recording.DEGREES_PER_RPM_SECOND * seconds)
        engine.crankAngle = (engine.crankAngle + degrees) % CYCLE_DEGREES
        moveAir(engine, degrees, degrees)
        return degrees
    }

    companion object {
        const val MOST_DEGREES_A_FRAME = 47.0

        /** At this rpm in real time the firings run together. [SEPARATE_BEATS] is the share of it that does not. */
        const val BLUR_RPM = 3000
        const val SEPARATE_BEATS = 0.2

        private const val THROTTLE_CURVE = 0.75
        private const val COLD_LOSS = 0.12
        private const val DYNO_DRAG = 6.0
        private const val DYNO_INERTIA = 1.35
        private const val FREE_INERTIA = 0.2
        private const val COASTING_INERTIA = 0.3
        private const val RPM_PER_RADIAN_A_SECOND = 9.549
        private const val LIMITER_POP = 0.25
        private const val LIMITER_SECONDS = 0.07
        private const val LIMITER_FLAME = 9.0
        private const val HOLD_SPEED = 9
        private const val HOLD_SPOOL_SPEED = 6
        private const val WOBBLE_SIZE = 4
        private const val IDLE_SPEED = 9
        private const val COAST_SECONDS = 0.7
        private const val COASTED_RPM = 1500
        private const val NEAR_IDLE_RPM = 150
        private const val SQUEEZE = 0.22
        private const val HALF_TURN = 180
        private const val STARTER_SPEED = 12
        private const val CATCH_RPM = 750.0
        private const val SPIN_LOSS = 2.4
        private const val STOP_RPM_PER_SECOND = 160
        private const val LONGEST_STEP = 0.05
        private const val FLARE_FADE = 1.6
        private const val FLARE_RPM = 650
        private const val FLARE_SPEED = 7
        private const val IDLE_AIR = 0.25
        private const val AIR_SPEED = 0.7
        private const val TURBO_SPEED = 0.006
        private const val TURBO_IDLE = 0.3
        private const val TURBO_WRAP = PI * 2 * 100

        /** Moves the air and the turbo along with the crank. */
        fun moveAir(engine: EngineState, airDegrees: Double, turboDegrees: Double) {
            engine.airFlow =
                (engine.airFlow + airDegrees / CYCLE_DEGREES * (IDLE_AIR + engine.load) * AIR_SPEED) % 1
            engine.turboAngle =
                (engine.turboAngle + turboDegrees * TURBO_SPEED * (TURBO_IDLE + engine.spool)) % TURBO_WRAP
        }
    }
}
