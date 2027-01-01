package com.tortugas12.carsim.app.dyno

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tortugas12.carsim.app.ui.GameButton
import com.tortugas12.carsim.app.ui.Look
import com.tortugas12.carsim.render.LineChart
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.sim.catalog.Preset
import com.tortugas12.carsim.sim.catalog.Presets
import com.tortugas12.carsim.sim.engine.DynoPull
import kotlin.math.roundToInt

/** A simple dyno for the ready-made cars. Stage 6 replaces it with the full one. */
@Composable
fun DynoPage(model: DynoViewModel = viewModel { DynoViewModel() }) {
    val state by model.state.collectAsStateWithLifecycle()
    DynoContent(state, onChoose = model::choose, onRun = model::run)
}

@Composable
fun DynoContent(state: DynoState, onChoose: (Preset) -> Unit, onRun: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Presets.all.forEach {
                GameButton(it.name, if (it == state.preset) Look.Chosen else Look.Plain, onClick = { onChoose(it) })
            }
        }
        Text(state.preset.description, color = Palette.Dim)
        LineChart(
            powerChart(state.pull),
            description = state.pull?.summary() ?: "Empty dyno graph",
            modifier = Modifier.fillMaxWidth().height(300.dp),
        )
        if (state.pull == null) Text("No runs yet", color = Palette.Dim) else Peaks(state.pull)
        GameButton("Run the dyno", Look.Primary, onClick = onRun, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun Peaks(pull: DynoPull) {
    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        Peak("${pull.peakPower.horsepower.roundToInt()} whp", pull.peakPower.rpm)
        Peak("${pull.peakTorque.poundFeet.roundToInt()} lb-ft", pull.peakTorque.rpm)
    }
}

@Composable
private fun Peak(value: String, rpm: Double) {
    Column {
        Text(value, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("at %,d rpm".format(rpm.roundToInt()), color = Palette.Dim, fontSize = 14.sp)
    }
}

private fun DynoPull.summary() =
    "Dyno graph. ${peakPower.horsepower.roundToInt()} wheel horsepower at ${peakPower.rpm.roundToInt()} rpm"
