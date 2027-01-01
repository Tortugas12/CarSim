package com.tortugas12.carsim.game.engine

import com.tortugas12.carsim.game.faults.FoundFault

/** "Show me": holds the engine where a fault happens, in slow motion and without wearing it. */
class Demonstrations(private val room: EngineRoom) {
    private val engine = room.engine
    private val ignition = room.ignition

    fun start(found: FoundFault) {
        if (engine.isBroken) return
        EngineControls(room).stopReplay()
        room.fullRun = null
        val rpm = found.fromRpm?.let { minOf(it + PAST_THE_START, room.car.revLimit - LIMITER_MARGIN) } ?: USUAL_RPM
        room.demonstration = Demonstration(
            found.fault, rpm,
            coolantBefore = engine.coolant,
            wasRunning = engine.isRunning,
            keyBefore = ignition.key,
            wasLoaded = engine.isLoaded,
            timeSpeedBefore = room.timeSpeed,
        )
        room.timeSpeed = minOf(room.timeSpeed, SLOW_MOTION)
        ignition.isAutomatic = false
        ignition.isCoasting = false
        ignition.sinceCaught = LONG_AGO
        engine.isLoaded = true
        engine.isRunning = true
        engine.coolant = maxOf(EngineState.WARM, engine.coolant)
        engine.rpm = maxOf(LOWEST_RPM, rpm - RUN_UP_RPM)
        engine.spool = 1.0
        room.heldRpm = rpm
    }

    fun end() {
        val demo = room.demonstration ?: return
        room.demonstration = null
        room.letGo()
        engine.coolant = demo.coolantBefore
        engine.isLoaded = demo.wasLoaded
        engine.isRunning = demo.wasRunning
        ignition.key = demo.keyBefore
        room.timeSpeed = demo.timeSpeedBefore
    }

    private companion object {
        const val PAST_THE_START = 350
        const val LIMITER_MARGIN = 150
        const val USUAL_RPM = 5200.0
        const val SLOW_MOTION = 3
        const val LONG_AGO = 9.0
        const val LOWEST_RPM = 1500.0
        const val RUN_UP_RPM = 700
    }
}
