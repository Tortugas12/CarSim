package com.tortugas12.carsim.app.engine

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.garage.DemonstrationBar
import com.tortugas12.carsim.app.garage.ProblemsButton
import com.tortugas12.carsim.app.ui.GameButton
import com.tortugas12.carsim.app.ui.Look
import com.tortugas12.carsim.app.ui.chosenIf

/** The extra controls that open above the key row. */
private enum class Tray { None, Drive, Time }

/** Everything under the engine. A destroyed engine has nothing to control, so it shows the damage. */
@Composable
internal fun Controls(game: GameViewModel, screen: EngineScreen, runSize: Dp, modifier: Modifier = Modifier) =
    Replaceable(game, screen, modifier) {
        var tray by rememberSaveable { mutableStateOf(Tray.None) }
        fun toggle(other: Tray) {
            tray = if (tray == other) Tray.None else other
        }
        TrayRow(tray == Tray.Drive) { DriveTray(game, screen) }
        TrayRow(tray == Tray.Time) { TimeBar(screen, game.engine) }
        KeyRow(screen, game.engine, runSize, tray == Tray.Time, { toggle(Tray.Time) })
        Dock(game, isDriving = tray == Tray.Drive, onDrive = { toggle(Tray.Drive) })
    }

/** Beside an open menu there is room for the key and no more. */
@Composable
internal fun KeyControls(game: GameViewModel, screen: EngineScreen) =
    Replaceable(game, screen, Modifier) {
        DriveTray(game, screen, isFull = false)
    }

@Composable
private fun Replaceable(
    game: GameViewModel,
    screen: EngineScreen,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    Column(modifier.padding(horizontal = 10.dp, vertical = 4.dp), Arrangement.spacedBy(4.dp)) {
        if (screen.showing != null) {
            DemonstrationBar(screen.showing, onDone = { game.engine.doChore { endDemonstration() } })
        } else if (screen.failure == null) {
            content()
        } else {
            val state by game.state.collectAsStateWithLifecycle()
            BrokenEngine(screen.failure, state, onRebuild = game.engine::rebuild)
        }
    }
}

@Composable
private fun TrayRow(isOpen: Boolean, content: @Composable () -> Unit) = AnimatedVisibility(
    isOpen,
    enter = expandVertically() + fadeIn(),
    exit = shrinkVertically() + fadeOut(),
) { content() }

/** The key again beside an open menu, or the other ways to drive. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DriveTray(game: GameViewModel, screen: EngineScreen, isFull: Boolean = true) {
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = RowGap, verticalArrangement = RowGap) {
        if (!isFull) KeySwitch(screen, game.engine, hasBarrel = false)
        HandControls(screen, game.engine)
        if (isFull) {
            GameButton("Starting", Look.Plain, onClick = { game.engine.openMenu(true) }, isCompact = true)
        }
    }
}

@Composable
private fun Dock(game: GameViewModel, isDriving: Boolean, onDrive: () -> Unit) {
    val state by game.state.collectAsStateWithLifecycle()
    Row(Modifier.fillMaxWidth(), horizontalArrangement = RowGap) {
        GameButton("Drive", chosenIf(isDriving), onDrive, Modifier.weight(1f), isCompact = true)
        GameButton("Parts", Look.Plain, game::openShop, Modifier.weight(1f), isCompact = true)
        GameButton("Tune", Look.Plain, game::openTuning, Modifier.weight(1f), isCompact = true)
        ProblemsButton(state.car.build, game::openProblems, Modifier.weight(PROBLEMS_SHARE))
    }
}

private const val PROBLEMS_SHARE = 1.5f
