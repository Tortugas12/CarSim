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
import com.tortugas12.carsim.app.ui.HoldButton
import com.tortugas12.carsim.app.ui.Look
import com.tortugas12.carsim.app.ui.RoundButton
import com.tortugas12.carsim.app.ui.chosenIf
import com.tortugas12.carsim.game.engine.Key
import com.tortugas12.carsim.render.Palette

internal val RowGap = Arrangement.spacedBy(4.dp)

/** What the key and engine are doing now. */
@Composable
fun StatusLine(screen: EngineScreen, modifier: Modifier = Modifier) {
    if (screen.status.isNotEmpty()) Text(screen.status, modifier.padding(horizontal = 8.dp), fontSize = 14.sp)
}

/** The ignition, the one big Run button and the speed of time. */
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
        IgnitionKey(screen, station)
        val look = if (screen.run == RunButton.Stop) Look.Chosen else Look.Primary
        RoundButton(screen.run.title, look, runSize, { station.use { toggleRun() } })
        val name = Modifier.semantics { contentDescription = "Time controls" }
        GameButton("${screen.timeSpeed}%", chosenIf(isTimeOpen), onTime, name, isCompact = true)
    }
}

@Composable
fun IgnitionKey(screen: EngineScreen, station: EngineStation, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(1.dp)) {
        GameButton("Off", chosenIf(screen.key == Key.Off), { station.use { turnKey(Key.Off) } }, isCompact = true)
        GameButton("On", chosenIf(screen.key == Key.On), { station.turnKeyOn(screen) }, isCompact = true)
        HoldButton(
            "Start", if (screen.key == Key.Start) Look.Active else Look.Plain,
            onHold = { station.use { turnKey(Key.Start) } },
            onRelease = { station.use { releaseStart() } },
            outline = Palette.Good.takeIf { screen.isRunning },
        )
    }
}

/** Turning the key to On does nothing to an engine that already runs. */
private fun EngineStation.turnKeyOn(screen: EngineScreen) {
    if (!screen.isRunning || room.ignition.isAutomatic) use { turnKey(Key.On) }
}

/** The ways to rev the engine by hand. */
@Composable
fun HandControls(screen: EngineScreen, station: EngineStation) {
    GameButton("Hold rpm", chosenIf(screen.isHolding), { station.use { toggleHold() } }, isCompact = true)
    GameButton("Free rev", chosenIf(!screen.isLoaded), { station.use { toggleLoad() } }, isCompact = true)
}
