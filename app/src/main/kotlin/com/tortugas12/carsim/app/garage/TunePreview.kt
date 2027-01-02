package com.tortugas12.carsim.app.garage

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.render.ChartAxis
import com.tortugas12.carsim.render.ChartKey
import com.tortugas12.carsim.render.ChartLine
import com.tortugas12.carsim.render.ChartModel
import com.tortugas12.carsim.render.ChartPoint
import com.tortugas12.carsim.render.LineChart
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.sim.engine.Dyno
import com.tortugas12.carsim.sim.engine.DynoPull
import kotlin.math.ceil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Wheel power now, over a faint line for the power when the menu was opened. */
@Composable
internal fun TunePreview(game: GameViewModel, modifier: Modifier = Modifier) {
    val state by game.state.collectAsStateWithLifecycle()
    val build = state.car.build
    val opened = remember { build }
    val pulls by produceState<Pair<DynoPull, DynoPull>?>(null, build) {
        value = withContext(Dispatchers.Default) { Dyno.pull(opened) to Dyno.pull(build) }
    }
    Box(modifier.fillMaxWidth().animateContentSize()) {
        pulls?.let { (before, now) ->
            val peak = now.peakPower.horsepower.toInt()
            val description = "Wheel power now, $peak at most. Before: ${before.peakPower.horsepower.toInt()}."
            LineChart(chartOf(before, now), description, Modifier.fillMaxWidth().height(CHART))
        }
    }
}

private val CHART = 130.dp
private const val STEP = 100.0
private const val RPM = 1000.0

private fun chartOf(before: DynoPull, now: DynoPull): ChartModel {
    val top = ceil(maxOf(before.peakPower.horsepower, now.peakPower.horsepower) / STEP) * STEP
    val last = ceil(maxOf(before.points.last().rpm, now.points.last().rpm) / RPM) * RPM
    fun line(pull: DynoPull) = pull.points.map { ChartPoint(it.rpm, it.horsepower) }
    return ChartModel(
        "Wheel power",
        ChartAxis(RPM, last, RPM) { "${(it / RPM).toInt()}k" },
        ChartAxis(0.0, top, top / 2) { "${it.toInt()}" },
        listOf(ChartLine(line(before), Palette.Dim, 2f, dashed = true), ChartLine(line(now), Palette.Red)),
        listOf(ChartKey("now", Palette.Red)),
    )
}
