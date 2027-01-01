package com.tortugas12.carsim.sim.engine

import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Setting
import com.tortugas12.carsim.sim.Tune
import com.tortugas12.carsim.sim.catalog.FuelParts

/** A four-stroke engine needs two turns for each cycle, so rpm divided by this is cycles a second. */
internal const val RPM_PER_CYCLE_A_SECOND = 120.0

private const val INJECTOR_COUNT = 4
private const val SECONDS_PER_MINUTE = 60
private const val MAX_DUTY = 0.9
private const val MAX_DUTY_PERCENT = 90
private const val FULL_DUTY = 100.0
private const val PERCENT = 100

internal class Mixture(val lambda: Double, val injectorDuty: Double, val pumpLoad: Double)

/** Works out whether the injectors and pump can feed the engine. When they can't, the mixture goes lean. */
internal class FuelSystem(build: Build, tune: Tune) {
    private val fuel = build[FuelParts.fuel]
    private val pump = build[FuelParts.pump].gramsPerSecond
    private val injectors =
        build[FuelParts.injectors].ccPerMinute * INJECTOR_COUNT / SECONDS_PER_MINUTE * fuel.density * MAX_DUTY
    private val wanted = tune[Setting.Mixture] / EnginePoint.GASOLINE_RATIO

    fun feed(airGrams: Double): Mixture {
        val supply = minOf(injectors, pump)
        val need = airGrams / (wanted * fuel.stoich)
        return Mixture(
            lambda = if (need > supply) airGrams / (supply * fuel.stoich) else wanted,
            injectorDuty = minOf(FULL_DUTY, need / injectors * MAX_DUTY_PERCENT),
            pumpLoad = need / pump * PERCENT,
        )
    }
}
