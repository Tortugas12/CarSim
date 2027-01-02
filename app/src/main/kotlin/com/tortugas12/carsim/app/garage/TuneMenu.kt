package com.tortugas12.carsim.app.garage

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.ui.GameButton
import com.tortugas12.carsim.app.ui.GameSlider
import com.tortugas12.carsim.app.ui.Look
import com.tortugas12.carsim.app.ui.Note
import com.tortugas12.carsim.app.ui.Panel
import com.tortugas12.carsim.app.ui.Settling
import com.tortugas12.carsim.app.ui.givesWhenPressed
import com.tortugas12.carsim.game.garage.Dial
import com.tortugas12.carsim.game.garage.TuneGroup
import com.tortugas12.carsim.game.garage.dialsFor
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.sim.Setting

/** The settings of the engine, the gearbox and the suspension. A locked one leads to the part that opens it. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TuneMenu(game: GameViewModel, modifier: Modifier = Modifier) {
    var group by rememberSaveable { mutableStateOf(TuneGroup.Engine) }
    Panel("Tune", game::closeMenu, modifier) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TuneGroup.entries.forEach {
                val look = if (it == group) Look.Chosen else Look.Plain
                GameButton(it.title, look, onClick = { group = it }, isCompact = true)
            }
        }
        Settling(group) { Dials(game, it) }
    }
}

@Composable
private fun Dials(game: GameViewModel, group: TuneGroup) {
    val state by game.state.collectAsStateWithLifecycle()
    val dials = dialsFor(group, state.car.build)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (group == TuneGroup.Engine && dials.none { it.setting == Setting.Boost }) {
            Note("Fit a turbo or supercharger to unlock boost control.")
        }
        dials.forEach { if (it.isLocked) Locked(game, it) else Adjustable(game.garage.tuner, it) }
    }
}

private val Card = RoundedCornerShape(6.dp)

@Composable
private fun Locked(game: GameViewModel, dial: Dial) {
    val source = remember { MutableInteractionSource() }
    val lock = dial.lock ?: return
    Column(
        Modifier.givesWhenPressed(source).fillMaxWidth().clip(Card).background(Palette.Raised)
            .clickable(source, LocalIndication.current) { game.openShelf(lock.category) }
            .padding(10.dp),
    ) {
        Title(dial, Palette.Dim)
        Note("Locked. Needs ${lock.needs}")
    }
}

@Composable
private fun Title(dial: Dial, color: Color) = Row {
    Text(dial.name, Modifier.weight(1f), color, fontWeight = FontWeight.Bold)
    Text(dial.reading, color = color, fontWeight = FontWeight.Bold)
}

@Composable
private fun Adjustable(tuner: Tuner, dial: Dial) {
    Column(Modifier.fillMaxWidth().clip(Card).background(Palette.Raised).padding(10.dp)) {
        Title(dial, Palette.Ink)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Nudge(tuner, dial, "−", "Lower ${dial.name}", -dial.step)
            GameSlider(
                dial.name,
                dial.value.toFloat(),
                onChange = { tuner.set(dial.setting, dial.snap(it.toDouble())) },
                modifier = Modifier.weight(1f),
                range = dial.low.toFloat()..dial.high.toFloat(),
                onDone = tuner::letGo,
            )
            Nudge(tuner, dial, "+", "Raise ${dial.name}", dial.step)
        }
        dial.tip?.let { Note(it) }
    }
}

/** One step down or up, for keys, gamepads and careful fingers. */
@Composable
private fun Nudge(tuner: Tuner, dial: Dial, sign: String, name: String, change: Double) {
    val nudge = {
        tuner.set(dial.setting, dial.snap(dial.value + change))
        tuner.letGo()
    }
    val place = Modifier.width(48.dp).semantics { contentDescription = name }
    GameButton(sign, Look.Plain, nudge, place, isCompact = true)
}
