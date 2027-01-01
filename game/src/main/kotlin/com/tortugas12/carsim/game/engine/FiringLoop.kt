package com.tortugas12.carsim.game.engine

import kotlin.random.Random

/** Lights the cylinders as the crank passes them, and asks for the sounds that go with it. */
internal class FiringLoop(private val room: EngineRoom, private val random: Random) {
    private val engine = room.engine
    private val cylinders = room.cylinders
    private var untilNextNoise = 0.0
    private var boostHeld = 0.0

    /** [fired] is what the recording decided, if a run is being recorded. */
    fun turn(crankshaft: Crankshaft, slice: Slice, fired: List<Boolean?>?) {
        val before = engine.crankAngle
        val degrees = crankshaft.turn(slice.engine)
        val canHearEach = engine.rpm * slice.pace / Crankshaft.BLUR_RPM <= Crankshaft.SEPARATE_BEATS
        FIRING_ANGLES.forEachIndexed { cylinder, angle ->
            if (fired != null) {
                fired[cylinder]?.let { cylinders.mark(cylinder, it) }
            } else if (passes(angle, before)) {
                pass(cylinder, canHearEach)
            }
            cylinders.fade(cylinder, degrees)
        }
        cylinders.age(slice.real)
        blurredNoise(slice.real, canHearEach)
        blowOff(slice.real)
    }

    private fun passes(angle: Double, before: Double) =
        (engine.crankAngle + CYCLE_DEGREES - angle) % CYCLE_DEGREES < (before + CYCLE_DEGREES - angle) % CYCLE_DEGREES

    private fun pass(cylinder: Int, canHearEach: Boolean) {
        if (engine.isRunning) {
            val didMiss = random.nextDouble() < engine.misfire
            cylinders.mark(cylinder, didMiss)
            if (canHearEach) room.cues += firingCues(engine, didMiss)
        } else if (engine.rpm > STOPPED_RPM) {
            room.cues += SoundCue.Compression(room.ignition.isCranking)
            if (room.ignition.isCranking) cylinders.showSpark(cylinder, room.car.plugSpark[cylinder])
        }
    }

    /** When firings run together, pops and pings are played at a steady rate instead. */
    private fun blurredNoise(seconds: Double, canHearEach: Boolean) {
        untilNextNoise -= seconds
        if (!engine.isRunning || canHearEach || untilNextNoise >= 0) return
        untilNextNoise = NOISE_SECONDS
        if (random.nextDouble() < engine.misfire * MISFIRE_POPS) {
            room.cues += SoundCue.Pop(MISFIRE_POP)
            room.smoke.flame(MISFIRE_FLAME)
        }
        if (engine.warnings.knock > AUDIBLE_KNOCK && random.nextDouble() < PING_CHANCE) room.cues += SoundCue.Ping
        if (engine.warnings.isOverloaded) room.cues += SoundCue.RodKnock
    }

    /** Closing the throttle with boost in the pipes lets it out. */
    private fun blowOff(seconds: Double) {
        if (boostHeld > BLOW_OFF_PSI && engine.pedal < PEDAL_UP && engine.throttle < 0.5) {
            room.cues += SoundCue.BlowOff
            boostHeld = 0.0
        }
        val isPressed = engine.pedal > PEDAL_DOWN
        boostHeld = if (isPressed) engine.point.boostPsi else maxOf(0.0, boostHeld - seconds * BOOST_LEAK)
    }

    private companion object {
        const val STOPPED_RPM = 20
        const val NOISE_SECONDS = 0.05
        const val MISFIRE_POPS = 1.3
        const val MISFIRE_POP = 0.3
        const val MISFIRE_FLAME = 7.0
        const val PING_CHANCE = 0.7
        const val BLOW_OFF_PSI = 4
        const val PEDAL_UP = 0.2
        const val PEDAL_DOWN = 0.3
        const val BOOST_LEAK = 9
    }
}
