package com.tortugas12.carsim.game.engine

import com.tortugas12.carsim.sim.clamp
import kotlin.math.abs
import kotlin.random.Random

/** How the engine was before the replay took over the screen. */
class EngineSnapshot(engine: EngineState, private val ignition: Ignition) {
    private val rpm = engine.rpm
    private val throttle = engine.throttle
    private val coolant = engine.coolant
    private val spool = engine.spool
    private val load = engine.load
    private val exhaustHeat = engine.exhaustHeat
    private val isRunning = engine.isRunning
    private val key = ignition.key
    private val isAutomatic = ignition.isAutomatic

    fun restore(engine: EngineState) {
        engine.rpm = rpm
        engine.throttle = throttle
        engine.coolant = coolant
        engine.spool = spool
        engine.load = load
        engine.exhaustHeat = exhaustHeat
        engine.isRunning = isRunning
        ignition.key = key
        ignition.isAutomatic = isAutomatic
    }
}

/** A recorded run being played back or looked through. */
class Replay(val recording: Recording, val before: EngineSnapshot, val timeSpeedBefore: Int) {
    var seconds = 0.0
        private set
    var isPlaying = false

    val isAtEnd get() = seconds >= recording.length - END_MARGIN

    fun moveTo(time: Double) {
        seconds = clamp(time, 0.0, recording.length)
    }

    fun play(elapsed: Double) {
        seconds += elapsed
        if (seconds >= recording.length) {
            seconds = recording.length
            isPlaying = false
        }
    }

    private companion object {
        const val END_MARGIN = 0.01
    }
}

/** Puts a replay on the engine screen, one frame at a time. */
internal class ReplayLoop(private val room: EngineRoom, private val random: Random) {
    private val engine = room.engine

    fun tick(replay: Replay, realSeconds: Double) {
        val pace = room.timeSpeed / PERCENT
        val from = replay.seconds
        if (replay.isPlaying) replay.play(realSeconds * pace)
        val now = replay.recording.at(replay.seconds)
        val before = replay.recording.at(from)
        show(now)
        engine.clock += realSeconds * pace
        if (replay.isPlaying) engine.wobble(random) else engine.holdStill()
        engine.warnings.update(engine, room.car.clutchLimit)
        turn(now.degrees, now.degrees - before.degrees, replay.isPlaying)
        light(replay, now.degrees, before.degrees, pace)
        if (replay.isPlaying) {
            val isOily = now.point.headLift > 1 && engine.isWorkingHard()
            room.smoke.update(realSeconds * pace, engine.load, isOily, isRunning = true)
        }
    }

    private fun show(now: Frame) {
        engine.point = now.point
        engine.rpm = now.rpm
        engine.load = now.load
        engine.throttle = now.throttle
        engine.spool = now.spool
        engine.coolant = now.coolant
        engine.exhaustHeat = now.exhaustHeat
        engine.misfire = now.misfire
        engine.isRunning = true
    }

    /** Past this turn per frame the eye only sees a blur, so the drawing tops out there. Below it, it is exact. */
    private fun turn(degrees: Double, step: Double, isPlaying: Boolean) {
        val isBlur = isPlaying && step > Crankshaft.MOST_DEGREES_A_FRAME
        engine.crankAngle =
            (if (isBlur) engine.crankAngle + Crankshaft.MOST_DEGREES_A_FRAME else degrees) % CYCLE_DEGREES
        Crankshaft.moveAir(engine, abs(step), minOf(Crankshaft.MOST_DEGREES_A_FRAME, abs(step)))
    }

    private fun light(replay: Replay, degrees: Double, before: Double, pace: Double) {
        val canHearEach = engine.rpm * pace / Crankshaft.BLUR_RPM <= Crankshaft.SEPARATE_BEATS
        room.cylinders.stopPointing()
        FIRING_ANGLES.forEachIndexed { cylinder, angle ->
            val firing = replay.recording.firing(cylinder, degrees)
            val didMiss = replay.recording.didMiss(cylinder, firing)
            val age = degrees - angle - CYCLE_DEGREES * firing
            room.cylinders.replay(cylinder, age, didMiss, hasFired = firing >= 0)
            if (replay.isPlaying && canHearEach && replay.recording.firing(cylinder, before) < firing) {
                room.cues += firingCues(engine, didMiss)
            }
        }
    }

    private companion object {
        const val PERCENT = 100.0
    }
}

private fun EngineState.holdStill() {
    jitterX = 0.0
    jitterY = 0.0
}

internal fun firingCues(engine: EngineState, didMiss: Boolean): List<SoundCue> = listOfNotNull(
    SoundCue.Firing(engine.load, didMiss),
    SoundCue.Ping.takeIf { !didMiss && engine.warnings.knock > AUDIBLE_KNOCK },
)

internal const val AUDIBLE_KNOCK = 0.7
