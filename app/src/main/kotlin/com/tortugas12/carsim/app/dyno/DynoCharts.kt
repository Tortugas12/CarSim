package com.tortugas12.carsim.app.dyno

import com.tortugas12.carsim.render.ChartAxis
import com.tortugas12.carsim.render.ChartKey
import com.tortugas12.carsim.render.ChartLine
import com.tortugas12.carsim.render.ChartModel
import com.tortugas12.carsim.render.ChartPoint
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.sim.engine.DynoPull
import com.tortugas12.carsim.sim.engine.WheelPoint
import kotlin.math.ceil
import kotlin.math.roundToInt

private const val LB_FT_PER_NM = 0.7376
private const val SMALLEST_SCALE = 200.0
private const val FINE_STEP = 50.0
private const val COARSE_STEP = 100.0
private const val COARSE_ABOVE = 300.0
private const val EMPTY_CHART_RPM = 7000.0
private const val THOUSAND = 1000.0

val WheelPoint.poundFeet get() = torque * LB_FT_PER_NM

/** Power and torque at the wheels, with a scale that fits the car. */
fun powerChart(pull: DynoPull?): ChartModel {
    val points = pull?.points.orEmpty()
    val highest = maxOf(SMALLEST_SCALE, points.maxOfOrNull { maxOf(it.horsepower, it.poundFeet) } ?: 0.0)
    val step = if (highest > COARSE_ABOVE) COARSE_STEP else FINE_STEP
    val lastRpm = points.lastOrNull()?.rpm ?: EMPTY_CHART_RPM
    return ChartModel(
        title = "Wheel power and torque",
        x = ChartAxis(THOUSAND, ceil(lastRpm / THOUSAND) * THOUSAND, THOUSAND) { "${(it / THOUSAND).roundToInt()}k" },
        y = ChartAxis(0.0, ceil(highest / step) * step, step) { "${it.roundToInt()}" },
        lines = listOf(
            ChartLine(points.map { ChartPoint(it.rpm, it.poundFeet) }, Palette.Cool),
            ChartLine(points.map { ChartPoint(it.rpm, it.horsepower) }, Palette.Red),
        ),
        keys = listOf(ChartKey("whp", Palette.Red), ChartKey("lb-ft", Palette.Cool)),
    )
}
