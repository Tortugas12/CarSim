package com.tortugas12.carsim.game.engine

import com.tortugas12.carsim.game.decimals
import com.tortugas12.carsim.game.roundHalfUp
import com.tortugas12.carsim.game.roundToTens

private const val COLD_ENGINE = 50
private const val WARMING_UP = 70

/** 4.6 becomes "5°C", with a proper minus sign below zero. */
fun celsius(value: Double) = "${roundHalfUp(value)}°C".replace('-', '−')

/** One line under the engine that says what the key and engine are doing. Empty when there is nothing to say. */
fun statusLine(room: EngineRoom, isMenuOpen: Boolean = false): String {
    val engine = room.engine
    val ignition = room.ignition
    val replay = room.replay
    return when {
        engine.isBroken || room.demonstration != null -> ""
        replay != null -> "Replay, ${decimals(replay.seconds, 2)} of ${decimals(replay.recording.length, 2)} seconds"
        ignition.isCranking ->
            "Cranking at ${roundToTens(engine.rpm)} rpm${if (ignition.isFuelOff) ", fuel off" else ""}"
        engine.warnings.isColdAbuse -> "Cold oil. Revving it hard now adds wear."
        room.fullRun != null -> "Running at full speed"
        ignition.note.isNotEmpty() -> ignition.note
        else -> restingLine(room, isMenuOpen)
    }
}

private fun restingLine(room: EngineRoom, isMenuOpen: Boolean): String {
    val engine = room.engine
    return when {
        engine.isRunning && engine.coolant < WARMING_UP ->
            "Warming up, ${celsius(engine.coolant)}. High idle until it is ready."
        !engine.isRunning && room.ignition.key == Key.On -> "Ignition on. Hold IGN."
        !engine.isRunning && room.ignition.key == Key.Acc -> "Accessories on. Hold IGN to start."
        room.heldRpm != null -> "Drag the graph to change the rpm"
        room.currentGraph?.playable != null && !isMenuOpen -> "Run recorded. Drag the graph to look back."
        engine.isRunning -> ""
        engine.coolant < COLD_ENGINE -> "Engine off and cold, ${celsius(engine.coolant)}"
        else -> "Engine off"
    }
}
