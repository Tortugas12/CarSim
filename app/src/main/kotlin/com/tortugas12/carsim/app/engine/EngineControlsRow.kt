package com.tortugas12.carsim.app.engine

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tortugas12.carsim.app.ui.GameButton
import com.tortugas12.carsim.app.ui.HoldButton
import com.tortugas12.carsim.app.ui.Look
import com.tortugas12.carsim.app.ui.chosenIf
import com.tortugas12.carsim.game.engine.Key
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.engine.EngineSide

internal val RowGap = Arrangement.spacedBy(4.dp)

/** What the key and engine are doing now. */
@Composable
fun StatusLine(screen: EngineScreen, modifier: Modifier = Modifier) {
    if (screen.status.isNotEmpty()) Text(screen.status, modifier.padding(horizontal = 4.dp), fontSize = 15.sp)
}

/** The ignition key, and the ways to rev the engine by hand. */
@Composable
fun KeyRow(screen: EngineScreen, station: EngineStation, modifier: Modifier = Modifier) {
    FlowRow(modifier, horizontalArrangement = RowGap, verticalArrangement = RowGap) {
        IgnitionKey(screen, station)
        GameButton("Hold rpm", chosenIf(screen.isHolding), { station.use { toggleHold() } }, isCompact = true)
        GameButton("Free rev", chosenIf(!screen.isLoaded), { station.use { toggleLoad() } }, isCompact = true)
        if (screen.replay != ReplayButton.Hidden) {
            GameButton(screen.replay.title, Look.Amber, { station.use { toggleReplay() } }, isCompact = true)
        }
    }
}

@Composable
private fun IgnitionKey(screen: EngineScreen, station: EngineStation) {
    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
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

/** Which side of the engine to look at. */
@Composable
fun SideButtons(chosen: EngineSide, onChoose: (EngineSide) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = RowGap) {
        EngineSide.entries.forEach {
            GameButton(it.title, chosenIf(it == chosen), { onChoose(it) }, isCompact = true)
        }
    }
}
