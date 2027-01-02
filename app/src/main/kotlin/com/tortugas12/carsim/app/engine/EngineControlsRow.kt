package com.tortugas12.carsim.app.engine

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tortugas12.carsim.app.ui.GameButton
import com.tortugas12.carsim.app.ui.Look
import com.tortugas12.carsim.app.ui.RoundButton
import com.tortugas12.carsim.app.ui.chosenIf

internal val RowGap = Arrangement.spacedBy(4.dp)

/** What the key and engine are doing now. */
@Composable
fun StatusLine(screen: EngineScreen, modifier: Modifier = Modifier) {
    if (screen.status.isNotEmpty()) Text(screen.status, modifier.padding(horizontal = 8.dp), fontSize = 14.sp)
}

/** The key, Run and Stop, and the speed of time. */
@Composable
fun KeyRow(
    screen: EngineScreen,
    station: EngineStation,
    runSize: Dp,
    isTimeOpen: Boolean,
    onTime: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        KeySwitch(screen, station, hasBarrel = runSize >= FULL_RUN_SIZE)
        RunAndStop(screen.run, station, runSize)
        val name = Modifier.semantics { contentDescription = "Time controls" }
        GameButton("${screen.timeSpeed}%", chosenIf(isTimeOpen), onTime, name, isCompact = true)
    }
}

/** Below this the screen is short, and the key loses its barrel to save height. */
private val FULL_RUN_SIZE = 72.dp

@Composable
private fun RunAndStop(state: RunButton, station: EngineStation, runSize: Dp) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        RoundButton("Run", Look.Primary, runSize, { station.startNewRun() }, enabled = state != RunButton.Stop)
        val look = if (state == RunButton.Run) Look.Plain else Look.Chosen
        RoundButton("Stop", look, STOP_SIZE, { station.use { toggleRun() } }, enabled = state != RunButton.Run)
    }
}

private val STOP_SIZE = 52.dp

/** Run from a replay leaves it first, so that the button always does the same thing. */
private fun EngineStation.startNewRun() = use {
    stopReplay()
    toggleRun()
}

/** The ways to rev the engine by hand. */
@Composable
fun HandControls(screen: EngineScreen, station: EngineStation) {
    GameButton("Hold rpm", chosenIf(screen.isHolding), { station.use { toggleHold() } }, isCompact = true)
    GameButton("Free rev", chosenIf(!screen.isLoaded), { station.use { toggleLoad() } }, isCompact = true)
}
