package com.tortugas12.carsim.sim.engine

import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Setting
import com.tortugas12.carsim.sim.Tune
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.catalog.TopEndParts
import com.tortugas12.carsim.sim.clamp
import com.tortugas12.carsim.sim.square
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow

private const val STOCK_DISPLACEMENT_M3 = 2.389e-3
private const val KPA_PER_PSI = 6.895
private const val ATMOSPHERE_KPA = 101.3
private const val AIR_DENSITY = 1.184
private const val OUTSIDE_KELVIN = 298.0
private const val COLDEST_CHARGE_KELVIN = 303.0
private const val COMPRESSION_EXPONENT = 0.283
private const val COMPRESSOR_EFFICIENCY = 0.72
private const val LEAST_CHARGE_COOLING = 0.3
private const val BOOST_NEEDING_COOLING = 0.1

private const val BASE_FILLING = 0.87
private const val TURBO_FILLING = 0.03
private const val LEAST_FILLING = 0.2
private const val LOSS_BELOW_PEAK = 0.32
private const val LOSS_ABOVE_PEAK = 0.42
private const val CAM_TIMING_RPM_PER_DEGREE = 55
private const val CAM_TIMING_LOSS = 0.0012
private const val LOW_RPM = 4000

private const val FLOAT_RPM_PER_PSI = 12
private const val FLOAT_RANGE_RPM = 700
private const val FLOAT_LOSS = 0.9
private const val MOST_FLOAT_LOSS_LEFT = 0.25

private const val STROKER_SPOOL_RPM = 1500
private const val INTERCOOLER_SPOOL_RPM = 700
private const val LOW_COMPRESSION = 9
private const val LOW_COMPRESSION_SPOOL_RPM = 80.0
private const val SPOOL_SHARPNESS_RPM = 260
private const val FULL_SUPERCHARGER_RPM = 6500.0

private const val CHOKE_BOOST_LOSS = 1.6
private const val LEAST_CHOKED_BOOST = 0.25
private const val CHOKED_OVERFLOW = 1.06
private const val EXHAUST_RESTRICTION = 0.25
private const val THROTTLE_RESTRICTION = 0.12
private const val OPEN_FLOW = 1.02

/** Air on its way into the cylinders. [filling] is volumetric efficiency and [freeFlow] what the pipes let through. */
internal class Charge(
    val grams: Double,
    val boostPsi: Double,
    val kelvin: Double,
    val valveFloat: Double,
    val outOfAir: Boolean,
    filling: Double,
    densityRatio: Double,
    freeFlow: Double,
) {
    /** How tightly the cylinder is packed. A denser charge is harder to light. */
    val density = filling * densityRatio * freeFlow
}

/** Works out how much air the engine breathes at each rpm. */
internal class AirPath(build: Build, private val tune: Tune) {
    private val induction = build[AirParts.induction]
    private val manifold = build[AirParts.manifold]
    private val exhaust = build[AirParts.exhaust]
    private val exhaustManifold = build[AirParts.exhaustManifold]
    private val intercooler = build[AirParts.intercooler]
    private val throttle = build[AirParts.throttle]
    private val boostControl = build[AirParts.boostControl]
    private val cams = build[TopEndParts.cams]
    private val head = build[TopEndParts.head]
    private val springs = build[TopEndParts.springs]
    private val crank = build[BlockParts.crank]
    private val pistons = build[BlockParts.pistons]

    /** Engine size in cubic metres. */
    val displacement = STOCK_DISPLACEMENT_M3 * crank.displacement

    private val spoolRpm = induction.spoolRpm - (crank.displacement - 1) * STROKER_SPOOL_RPM +
        exhaust.spoolShift + exhaustManifold.spoolShift + boostControl.spoolShift +
        intercooler.lag * INTERCOOLER_SPOOL_RPM +
        if (pistons.compression < LOW_COMPRESSION) LOW_COMPRESSION_SPOOL_RPM else 0.0

    fun at(rpm: Double, spool: Double?): Charge {
        val float = valveFloat(rpm)
        val filling = filling(rpm) * maxOf(MOST_FLOAT_LOSS_LEFT, 1 - float * FLOAT_LOSS)
        var psi = boost(rpm, spool)
        var grams = grams(filling, densityRatio(psi), rpm)
        val outOfAir = induction.makesBoost && grams > induction.airLimit
        if (outOfAir) {
            psi *= maxOf(LEAST_CHOKED_BOOST, 1 - (grams / induction.airLimit - 1) * CHOKE_BOOST_LOSS)
            grams = minOf(grams(filling, densityRatio(psi), rpm), induction.airLimit * CHOKED_OVERFLOW)
        }
        val freeFlow = 1 / (1 + EXHAUST_RESTRICTION * square(grams / exhaust.airLimit)) /
            (1 + THROTTLE_RESTRICTION * square(grams / throttle.airLimit)) * OPEN_FLOW
        return Charge(
            grams = grams * freeFlow,
            boostPsi = psi,
            kelvin = kelvin(psi),
            valveFloat = float,
            outOfAir = outOfAir,
            filling = filling,
            densityRatio = densityRatio(psi),
            freeFlow = freeFlow,
        )
    }

    private fun valveFloat(rpm: Double): Double {
        val boostPressure = if (induction.makesBoost) tune[Setting.Boost] * FLOAT_RPM_PER_PSI else 0.0
        return maxOf(0.0, rpm - (springs.floatRpm - boostPressure)) / FLOAT_RANGE_RPM
    }

    private fun filling(rpm: Double): Double {
        val camTiming = tune[Setting.CamTiming]
        val peak = cams.peakRpm + manifold.peakShift + head.peakShift - camTiming * CAM_TIMING_RPM_PER_DEGREE
        val offPeak = (rpm - peak) / cams.width
        val best = BASE_FILLING + cams.flow + head.flow + induction.flow + manifold.flow + exhaustManifold.flow +
            (if (induction.makesBoost) cams.boostFlow else 0.0) +
            (if (induction.isTurbo) TURBO_FILLING else 0.0) - abs(camTiming) * CAM_TIMING_LOSS
        val loss = if (offPeak < 0) LOSS_BELOW_PEAK else LOSS_ABOVE_PEAK
        val lowRpmLoss = if (!induction.isTurbo && rpm < LOW_RPM) exhaust.lowRpmLoss else 0.0
        return maxOf(LEAST_FILLING, best * (1 - loss * square(offPeak)) - lowRpmLoss)
    }

    private fun boost(rpm: Double, spool: Double?): Double {
        val target = tune[Setting.Boost]
        return when {
            induction.isTurbo -> target / (1 + exp(-(rpm - spoolRpm) / SPOOL_SHARPNESS_RPM)) * (spool ?: 1.0)
            induction.isSupercharger ->
                target * clamp(rpm / maxOf(FULL_SUPERCHARGER_RPM, tune[Setting.RevLimit]), 0.0, 1.0)
            else -> 0.0
        }
    }

    private fun grams(filling: Double, densityRatio: Double, rpm: Double) =
        displacement * filling * densityRatio * AIR_DENSITY * rpm / RPM_PER_CYCLE_A_SECOND * 1000

    private fun pressureRatio(psi: Double) = 1 + psi * KPA_PER_PSI / ATMOSPHERE_KPA

    /** Squeezing air heats it, and the intercooler takes some of that heat back out. */
    private fun kelvin(psi: Double): Double {
        val squeezed = (pressureRatio(psi).pow(COMPRESSION_EXPONENT) - 1) / COMPRESSOR_EFFICIENCY
        val hot = OUTSIDE_KELVIN * (1 + squeezed)
        val cooling = if (psi > BOOST_NEEDING_COOLING) maxOf(LEAST_CHARGE_COOLING, intercooler.efficiency) else 0.0
        return maxOf(OUTSIDE_KELVIN, hot - (hot - COLDEST_CHARGE_KELVIN) * cooling)
    }

    private fun densityRatio(psi: Double) = pressureRatio(psi) * OUTSIDE_KELVIN / kelvin(psi)
}
