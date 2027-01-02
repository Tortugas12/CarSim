package com.tortugas12.carsim.app.engine

import com.tortugas12.carsim.game.decimals
import com.tortugas12.carsim.game.engine.EngineRoom
import com.tortugas12.carsim.game.engine.Key
import com.tortugas12.carsim.game.engine.celsius
import com.tortugas12.carsim.game.engine.statusLine
import com.tortugas12.carsim.game.garage.Failure
import com.tortugas12.carsim.game.roundHalfUp
import com.tortugas12.carsim.game.roundToTens
import com.tortugas12.carsim.sim.catalog.FuelParts

/** What is going on that Run and Stop act on: nothing, the engine working, or a replay. */
enum class RunButton { Run, Stop, Close }

/** Whether there is a run to play back, and what the playback is doing. */
enum class ReplayButton { Hidden, Replay, Pause, Play }

/** What the buttons and words on the engine page show. The drawing reads the engine itself. */
data class EngineScreen(
    val status: String,
    val key: Key,
    val isRunning: Boolean,
    val isHolding: Boolean,
    val isLoaded: Boolean,
    val run: RunButton,
    val replay: ReplayButton,
    val timeSpeed: Int,
    val isFullSpeed: Boolean,
    val failure: Failure?,
    val isMenuOpen: Boolean,
    /** The name of the fault being demonstrated, if one is. */
    val showing: String?,
)

internal fun EngineRoom.readScreen(failure: Failure?, isMenuOpen: Boolean) = EngineScreen(
    status = statusLine(this, isMenuOpen),
    key = keyPosition(),
    isRunning = engine.isRunning,
    isHolding = heldRpm != null,
    isLoaded = engine.isLoaded,
    run = when {
        replay != null -> RunButton.Close
        isBusy -> RunButton.Stop
        else -> RunButton.Run
    },
    replay = replayButton(),
    timeSpeed = timeSpeed,
    isFullSpeed = fullRun != null,
    failure = failure,
    isMenuOpen = isMenuOpen,
    showing = demonstration?.fault?.title,
)

/** The key as the player should see it, also when Run turned it for them. */
private fun EngineRoom.keyPosition() = when {
    ignition.key == Key.Start && !engine.isRunning -> Key.Start
    engine.isRunning || ignition.key != Key.Off && ignition.key != Key.Acc || ignition.isAutomatic -> Key.On
    else -> ignition.key
}

private fun EngineRoom.replayButton(): ReplayButton {
    val open = replay
    return when {
        open != null -> if (open.isPlaying) ReplayButton.Pause else ReplayButton.Play
        currentGraph?.playable != null -> ReplayButton.Replay
        else -> ReplayButton.Hidden
    }
}

/** The cold-start menu. */
data class StartingInfo(val engine: String, val lastStart: String, val isWarm: Boolean, val plugs: List<PlugSpark>)

enum class PlugSpark(val title: String) {
    Untested("Not tested"),
    Strong("Strong, blue"),
    Fair("Yellow, fair"),
    Weak("Weak, orange"),
    ;

    companion object {
        private const val FAIR_FROM = 0.7

        fun of(strength: Double) = when {
            strength == 0.0 -> Untested
            strength >= 1 -> Strong
            strength >= FAIR_FROM -> Fair
            else -> Weak
        }
    }
}

private const val WARM_ENOUGH = 80
private const val LONG_CRANK = 4
private const val ALCOHOL = 12

internal fun EngineRoom.readStarting(): StartingInfo {
    val doing = when {
        engine.isRunning -> "${roundToTens(engine.rpm)} rpm"
        ignition.isCranking -> "cranking"
        else -> "off"
    }
    return StartingInfo(
        "Engine ${celsius(engine.coolant)}, $doing",
        lastStartLine(),
        isWarm = engine.coolant > WARM_ENOUGH,
        plugs = cylinders.plugTest.map(PlugSpark::of),
    )
}

private fun EngineRoom.lastStartLine(): String {
    val start = ignition.lastStart ?: return ""
    val isSlowAlcohol = start.seconds > LONG_CRANK && car.build[FuelParts.fuel].stoich < ALCOHOL
    val why = if (isSlowAlcohol) " E85 barely evaporates in the cold, so it needs a lot of cranking." else ""
    return "Last start: caught after ${decimals(start.seconds, 1)} seconds of cranking at " +
        "${roundHalfUp(start.crankingRpm)} rpm, engine at ${celsius(start.coolant)}.$why"
}
