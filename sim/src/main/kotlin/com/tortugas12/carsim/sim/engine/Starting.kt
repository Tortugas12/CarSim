package com.tortugas12.carsim.sim.engine

import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.catalog.TopEndParts
import com.tortugas12.carsim.sim.clamp
import kotlin.math.pow

/** What happens when the key is turned. [extraIdle] is added rpm while cold. [roughness] is how unevenly it runs. */
data class StartUp(
    val crankingRpm: Double,
    val secondsToCatch: Double,
    val extraIdle: Double,
    val roughness: Double,
)

object Starting {
    private const val WARM_ENGINE = 75
    private const val COLD_RANGE = 85
    private const val FREEZING = 5
    private const val FREEZING_RANGE = 15
    private const val ETHANOL_STOICH = 12
    private const val ETHANOL_COLD = 15
    private const val ETHANOL_RANGE = 25
    private const val STOCK_COMPRESSION = 9.5
    private const val WEAK_SPARK = 1.0
    private const val DRAG_CAMS = 3

    private const val WARM_CRANKING_RPM = 250
    private const val COLD_CRANKING_LOSS = 130
    private const val COLD_CRANKING_CURVE = 1.5
    private const val COMPRESSION_CRANKING_LOSS = 0.04

    private const val WARM_SECONDS = 0.6
    private const val COLD_SECONDS = 0.4
    private const val FREEZING_SECONDS = 1.6
    private const val ETHANOL_SECONDS = 4
    private const val WEAK_SPARK_DELAY = 1.3
    private const val DRAG_CAM_DELAY = 1.25

    private const val COLD_IDLE_RPM = 650
    private const val COLD_IDLE_CURVE = 1.2
    private const val BASE_ROUGHNESS = 0.14
    private const val WEAK_SPARK_ROUGHNESS = 0.1
    private const val ETHANOL_ROUGHNESS = 0.12

    /** The worn stock plugs, each tired in its own way. */
    private val WORN_PLUGS = listOf(0.85, 0.5, 0.75, 0.6)
    private const val CYLINDERS = 4

    /** Turns the key with the engine at [celsius]. */
    fun startUp(build: Build, celsius: Double): StartUp {
        val cold = clamp((WARM_ENGINE - celsius) / COLD_RANGE, 0.0, 1.0)
        val ethanol = build[FuelParts.fuel].stoich < ETHANOL_STOICH
        val weakSpark = build[FuelParts.ignition].strength < WEAK_SPARK
        val compression = build[BlockParts.pistons].compression - STOCK_COMPRESSION
        return StartUp(
            crankingRpm = (WARM_CRANKING_RPM - COLD_CRANKING_LOSS * cold.pow(COLD_CRANKING_CURVE)) *
                (1 - compression * COMPRESSION_CRANKING_LOSS),
            secondsToCatch = baseSeconds(cold, celsius, ethanol) * (if (weakSpark) WEAK_SPARK_DELAY else 1.0) *
                if (build.optionIn(TopEndParts.cams) == DRAG_CAMS) DRAG_CAM_DELAY else 1.0,
            extraIdle = COLD_IDLE_RPM * cold.pow(COLD_IDLE_CURVE),
            roughness = BASE_ROUGHNESS + (if (weakSpark) WEAK_SPARK_ROUGHNESS else 0.0) +
                if (ethanol) ETHANOL_ROUGHNESS else 0.0,
        )
    }

    private fun baseSeconds(cold: Double, celsius: Double, ethanol: Boolean): Double {
        val freezing = maxOf(0.0, (FREEZING - celsius) / FREEZING_RANGE) * FREEZING_SECONDS
        val ethanolDelay = maxOf(0.0, (ETHANOL_COLD - celsius) / ETHANOL_RANGE) * ETHANOL_SECONDS
        return WARM_SECONDS + COLD_SECONDS * cold + freezing + if (ethanol) ethanolDelay else 0.0
    }

    /** The spark at each plug while cranking. 1 or more is a strong blue spark. */
    fun spark(build: Build): List<Double> {
        val strength = build[FuelParts.ignition].strength
        return if (strength < WEAK_SPARK) WORN_PLUGS else List(CYLINDERS) { strength }
    }
}
