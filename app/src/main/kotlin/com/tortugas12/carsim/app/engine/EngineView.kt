package com.tortugas12.carsim.app.engine

import com.tortugas12.carsim.game.engine.Key
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tortugas12.carsim.app.GameStore
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.garage.ResultsCard
import com.tortugas12.carsim.app.ui.GameButton
import com.tortugas12.carsim.app.ui.Look
import com.tortugas12.carsim.app.ui.Segmented
import com.tortugas12.carsim.app.ui.Settling
import com.tortugas12.carsim.game.garage.PartGroups
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.engine.EngineSide
import com.tortugas12.carsim.render.engine.EngineStage
import com.tortugas12.carsim.render.engine.StageView
import com.tortugas12.carsim.sim.Category

/** The engine itself, with what floats over it. */
@Composable
internal fun Engine(game: GameViewModel, around: Around, modifier: Modifier) = Box(modifier) {
    val state by game.state.collectAsStateWithLifecycle()
    val screen by game.engine.screen.collectAsStateWithLifecycle()
    val side = around.side ?: EngineSide.withId(state.preferences.engineSide)
    val view = StageView(
        side, around.showsGauges, isCalm(), around.showsLamps, around.focus, around.showsCar,
        isPowered = screen.key != Key.Off,
    )
    Settling(side to around.showsCar, Modifier.fillMaxSize()) {
        EngineStage(game.engine.room, view, game.engine.time, Modifier.fillMaxSize()) { game.openPart(it) }
    }
    if (screen.failure == null && screen.showing == null) {
        Row(Modifier.align(Alignment.BottomStart).fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Box(Modifier.weight(1f)) { StatusLine(screen, Modifier.background(Palette.Background.copy(alpha = 0.7f))) }
            ReplayButtons(game.engine, screen.replay)
        }
    }
    // Last, so that it covers the words under it.
    ResultsCard(game, Modifier.align(Alignment.TopCenter))
}

/** Plays a finished run back, as often as wanted. It is only there when there is something to play. */
@Composable
private fun ReplayButtons(station: EngineStation, replay: ReplayButton, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        replay != ReplayButton.Hidden,
        modifier.padding(8.dp),
        enter = scaleIn() + fadeIn(),
        exit = scaleOut() + fadeOut(),
    ) {
        val toggle = { station.use { toggleReplay() } }
        val isPlaying = replay == ReplayButton.Pause
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            GameButton("Play", Look.Amber, toggle, isCompact = true, enabled = !isPlaying)
            GameButton("Pause", Look.Amber, toggle, isCompact = true, enabled = isPlaying)
            // Only while the replay has the engine, as there is nothing to leave before that.
            AnimatedVisibility(replay != ReplayButton.Replay) {
                GameButton("Exit replay", Look.Plain, { station.use { stopReplay() } }, isCompact = true)
            }
        }
    }
}

/** Which side of the engine to look at. */
@Composable
fun ViewSwitch(game: GameViewModel, modifier: Modifier = Modifier) {
    val state by game.state.collectAsStateWithLifecycle()
    Segmented(
        EngineSide.entries, EngineSide.withId(state.preferences.engineSide),
        title = { it.title }, onChoose = game::lookFrom, modifier.width(240.dp),
    )
}

/** A tap on a part of the engine opens its shelf. */
private fun GameViewModel.openPart(part: Category<*>) {
    PartGroups.engine.flatMap { it.categories }.find { it == part }?.let(::openShelf)
}

private fun GameStore.lookFrom(side: EngineSide) = prefer { it.copy(engineSide = side.id) }

/** Says that the engine is showing a part that is not on the car. */
@Composable
internal fun PreviewTag(isShown: Boolean, modifier: Modifier) =
    AnimatedVisibility(isShown, modifier, enter = fadeIn(), exit = fadeOut()) {
        Text("Preview", Modifier.padding(12.dp), Palette.Gold, fontWeight = FontWeight.Bold)
    }

/** True when the player turned animations off in Android's settings. */
@Composable
private fun isCalm(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember { Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
}
