package com.tortugas12.carsim.game.engine

import com.tortugas12.carsim.game.faults.FoundFault
import com.tortugas12.carsim.game.Morning
import com.tortugas12.carsim.game.garage.CarSlot

/** Everything the player can do on the engine screen. */
class EngineControls(private val room: EngineRoom) {
    private val engine = room.engine
    private val ignition = room.ignition
    private val isLocked get() = engine.isBroken || room.demonstration != null

    fun turnKey(to: Key) {
        if (isLocked) return
        stopReplay()
        ignition.note = ""
        if (to == Key.Start) return holdStart()
        if (ignition.key == Key.Start && to == Key.On && !engine.isRunning && !ignition.isFuelOff) {
            ignition.letGoOfStart()
        }
        ignition.key = to
        ignition.isAutomatic = false
        // Turning back to the accessories stops the engine, as it does in a car.
        if (to == Key.Off || to == Key.Acc) {
            room.letGo()
            engine.isRunning = false
            ignition.isFuelOff = false
        }
    }

    private fun holdStart() {
        ignition.isAutomatic = false
        if (engine.isRunning) {
            room.cues += SoundCue.StarterGrind
            ignition.note = "It is already running."
            ignition.key = Key.On
        } else {
            ignition.key = Key.Start
            ignition.holdBack()
        }
    }

    fun releaseStart() {
        if (ignition.key == Key.Start && !ignition.isFuelOff) turnKey(Key.On)
    }

    /** Runs to the rev limit, or stops whatever is happening. */
    fun toggleRun() {
        when {
            isLocked -> Unit
            room.replay != null -> stopReplay()
            room.fullRun != null -> endRun(reachedLimit = false)
            room.heldRpm != null -> stopHolding()
            else -> startRun()
        }
    }

    private fun startRun() {
        ignition.note = ""
        if (engine.isLoaded) {
            val car = room.car
            if (room.graph?.build != car.build) {
                room.olderGraph = if (car.isPreview) null else room.graph?.takeIf { !it.isPreview } ?: room.olderGraph
                room.graph = RunGraph(car.build, car.isPreview)
            }
            room.graph?.restart()
        }
        room.fullRun = FullRun()
    }

    fun endRun(reachedLimit: Boolean) {
        room.fullRun = null
        engine.pedal = 0.0
        ignition.isCoasting = true
        if (engine.isLoaded) room.graph?.finish(reachedLimit)
    }

    fun toggleHold() {
        if (isLocked) return
        stopReplay()
        if (room.fullRun != null) endRun(reachedLimit = false)
        ignition.note = ""
        if (room.heldRpm != null) stopHolding() else room.heldRpm = FIRST_HOLD
    }

    private fun stopHolding() {
        room.heldRpm = null
        engine.pedal = 0.0
        ignition.isCoasting = true
    }

    /** Dragging the graph sets the held rpm, or looks back through the last run. */
    fun dragTo(rpm: Double) {
        if (room.fullRun != null || isLocked) return
        if (room.heldRpm != null) {
            room.heldRpm = room.holdable(rpm)
            return
        }
        val recording = room.currentGraph?.playable
        if (recording == null) {
            ignition.note = "Press Run first, or turn on Hold rpm."
        } else {
            openReplay(recording, recording.timeAt(rpm), isPlaying = false)
        }
    }

    /** Plays, pauses or restarts the recorded run. */
    fun toggleReplay() {
        val recording = room.currentGraph?.playable ?: return
        val replay = room.replay
        when {
            replay == null || replay.isAtEnd && !replay.isPlaying -> openReplay(recording, 0.0, isPlaying = true)
            else -> replay.isPlaying = !replay.isPlaying
        }
    }

    private fun openReplay(recording: Recording, at: Double, isPlaying: Boolean) {
        val replay = room.replay ?: Replay(recording, EngineSnapshot(engine, ignition), room.timeSpeed).also {
            room.replay = it
            room.letGo()
            room.smoke.clear()
            if (room.timeSpeed > FASTEST_REPLAY) room.timeSpeed = REPLAY_SPEED
        }
        replay.moveTo(at)
        replay.isPlaying = isPlaying
    }

    fun stopReplay() {
        val replay = room.replay ?: return
        room.replay = null
        replay.before.restore(engine)
        room.cylinders.clear()
        room.smoke.clear()
        room.timeSpeed = replay.timeSpeedBefore
    }

    /** Leaves the engine with or without the dyno's load. */
    fun toggleLoad() {
        stopReplay()
        engine.isLoaded = !engine.isLoaded
        if (room.fullRun != null) endRun(reachedLimit = false)
        room.letGo()
    }

    /** The engine has just destroyed itself. */
    fun breakDown() {
        room.letGo()
        room.wear = CarSlot.DESTROYED
        engine.isBroken = true
        engine.isRunning = false
        ignition.turnOff()
        room.cues += SoundCue.Explosion
    }

    private companion object {
        const val FIRST_HOLD = 3000.0
        const val FASTEST_REPLAY = 30
        const val REPLAY_SPEED = 10
    }
}

/** Leaving the car outside, testing the spark, and changing cars. */
class EngineChores(private val room: EngineRoom) {
    private val controls = EngineControls(room)
    private val demonstrations = Demonstrations(room)
    private val engine = room.engine
    private val ignition = room.ignition

    /** The engine is as cold as the [morning] air. */
    fun leaveOvernight(morning: Morning) {
        room.morning = morning
        if (engine.isBroken) return
        controls.stopReplay()
        room.letGo()
        ignition.forget()
        engine.isRunning = false
        engine.rpm = 0.0
        engine.coolant = morning.celsius
        engine.exhaustHeat = 0.0
        room.cylinders.plugTest.fill(0.0)
    }

    fun skipWarmUp() {
        engine.coolant = EngineState.WARM
    }

    /** Cranks without fuel, so the spark at each plug can be watched. */
    fun startSparkTest() {
        if (engine.isBroken) return
        controls.turnKey(Key.Off)
        room.cylinders.plugTest.fill(0.0)
        ignition.isFuelOff = true
        ignition.key = Key.Start
    }

    fun endSparkTest() {
        if (!ignition.isFuelOff) return
        ignition.isFuelOff = false
        ignition.key = Key.Off
    }

    /** "Show me": holds the engine where the fault happens. */
    fun showFault(found: FoundFault) = demonstrations.start(found)

    fun endDemonstration() = demonstrations.end()

    /** The player is going to another page. */
    fun leavePage() {
        demonstrations.end()
        controls.stopReplay()
        room.letGo()
        if (ignition.key == Key.Start) ignition.key = if (engine.isRunning) Key.On else Key.Off
    }

    /** A rebuilt engine, or another car. */
    fun makeFresh() {
        engine.isBroken = false
        engine.rpm = 0.0
        engine.coolant = EngineState.WARM
        engine.exhaustHeat = 0.0
    }
}
