package com.tortugas12.carsim.sim.engine

import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.NM_RPM_PER_HP
import com.tortugas12.carsim.sim.Setting
import com.tortugas12.carsim.sim.Tune
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.catalog.TopEndParts
import com.tortugas12.carsim.sim.clamp
import com.tortugas12.carsim.sim.square
import kotlin.math.PI

private const val STOCK_COMPRESSION = 9.5

// Timing maps: a mid zone and a high zone, blended by rpm.
private const val ZONE_START_RPM = 2800
private const val ZONE_MIDDLE_RPM = 4500
private const val ZONE_RISE_RPM = 1700
private const val ZONE_BLEND_RPM = 2000

// Knock: each line is how much one thing brings it on or holds it off.
private const val KNOCK_PER_COMPRESSION = 2.2
private const val KNOCK_PER_PSI = 0.9
private const val KNOCK_HOT_AIR_KELVIN = 320
private const val KNOCK_PER_KELVIN = 0.12
private const val KNOCK_RICH_HELP = 28
private const val BEST_POWER_LAMBDA = 0.87
private const val KNOCK_NITROUS_HP = 30
private const val KNOCK_HOT_COOLANT = 102
private const val KNOCK_PER_COOLANT_DEGREE = 0.3
private const val KNOCK_MIDDLE_RPM = 4000
private const val KNOCK_RPM_RANGE = 1800
private const val KNOCK_CONTROL_LEFT = 0.2
private const val KNOCK_CONTROL_MARGIN = 0.3

// Misfire: what the spark has to overcome.
private const val SPARK_RPM = 9000
private const val SPARK_RPM_NEED = 0.45
private const val SPARK_NITROUS_HP = 500
private const val SPARK_LEAN_LAMBDA = 0.98
private const val SPARK_LEAN_NEED = 5
private const val SPARK_RICH_LAMBDA = 0.78
private const val SPARK_RICH_NEED = 4
private const val MISFIRE_PER_SHORTFALL = 0.4
private const val MISFIRE_LEAN_LAMBDA = 1.12
private const val MISFIRE_PER_LEAN = 1.5
private const val MOST_MISFIRE = 0.6

// Power.
private const val FUEL_ENERGY = 2.9e6
private const val THERMAL_EFFICIENCY = 0.455
private const val EFFICIENCY_PER_COMPRESSION = 0.03
private const val BEST_TIMING = 5
private const val BEST_TIMING_PER_PSI = 0.12
private const val LOSS_PER_TIMING_ERROR = 0.0011
private const val MIXTURE_LOSS = 2.6
private const val LEAN_LAMBDA = 1.05
private const val LEAN_LOSS = 1.2
private const val LEAST_MIXTURE = 0.2
private const val KNOCK_LOSS = 0.02
private const val MOST_KNOCK_LOSS = 0.25
private const val HEAT_LOSS_COOLANT = 108
private const val HEAT_LOSS = 0.01

// Friction.
private const val BASE_FRICTION_BAR = 0.95
private const val FRICTION_RPM = 6000
private const val PASCAL_PER_BAR = 1e5
private const val SUPERCHARGER_NM_PER_PSI = 1.9

/** One turn of the crank in radians, twice over: a full four-stroke cycle. */
private const val CYCLE_RADIANS = 4 * PI

internal class Knock(val heard: Double, val felt: Double)
internal class Torque(val crank: Double, val friction: Double)

/** Burns the charge: knock, misfires and torque. */
internal class Combustion(build: Build, private val tune: Tune, private val displacement: Double) {
    private val compression = build[BlockParts.pistons].compression
    private val fuel = build[FuelParts.fuel]
    private val sparkStrength = build[FuelParts.ignition].strength
    private val knockControl = build[FuelParts.ecu].knockControl
    private val springFriction = build[TopEndParts.springs].friction
    private val supercharged = build[AirParts.induction].isSupercharger

    private fun timingAt(rpm: Double): Double {
        val middle = tune[Setting.TimingMid]
        val zone = if (rpm < ZONE_MIDDLE_RPM) {
            middle * clamp((rpm - ZONE_START_RPM) / ZONE_RISE_RPM, 0.0, 1.0)
        } else {
            middle + (tune[Setting.TimingHigh] - middle) * clamp((rpm - ZONE_MIDDLE_RPM) / ZONE_BLEND_RPM, 0.0, 1.0)
        }
        return tune[Setting.Timing] + zone
    }

    fun knock(at: Conditions, charge: Charge, lambda: Double): Knock {
        val margin = fuel.octane - KNOCK_PER_COMPRESSION * (compression - STOCK_COMPRESSION) -
            KNOCK_PER_PSI * charge.boostPsi -
            maxOf(0.0, charge.kelvin - KNOCK_HOT_AIR_KELVIN) * KNOCK_PER_KELVIN +
            KNOCK_RICH_HELP * (BEST_POWER_LAMBDA - lambda) - timingAt(at.rpm) - at.nitrous / KNOCK_NITROUS_HP -
            maxOf(0.0, at.coolant - KNOCK_HOT_COOLANT) * KNOCK_PER_COOLANT_DEGREE +
            (at.rpm - KNOCK_MIDDLE_RPM) / KNOCK_RPM_RANGE
        val heard = maxOf(0.0, -margin)
        val felt = if (knockControl) maxOf(0.0, heard * KNOCK_CONTROL_LEFT - KNOCK_CONTROL_MARGIN) else heard
        return Knock(heard, felt)
    }

    fun misfire(at: Conditions, charge: Charge, lambda: Double): Double {
        val needed = charge.density * (1 + at.rpm / SPARK_RPM * SPARK_RPM_NEED) + at.nitrous / SPARK_NITROUS_HP +
            maxOf(0.0, lambda - SPARK_LEAN_LAMBDA) * SPARK_LEAN_NEED +
            maxOf(0.0, SPARK_RICH_LAMBDA - lambda) * SPARK_RICH_NEED
        val shortfall = (needed - sparkStrength) * MISFIRE_PER_SHORTFALL
        return clamp(shortfall + maxOf(0.0, lambda - MISFIRE_LEAN_LAMBDA) * MISFIRE_PER_LEAN, 0.0, MOST_MISFIRE)
    }

    fun torque(at: Conditions, charge: Charge, lambda: Double, knock: Knock, misfire: Double): Torque {
        val energy = charge.grams / 1000 / (at.rpm / RPM_PER_CYCLE_A_SECOND) * FUEL_ENERGY
        val burned = energy * efficiency(at.rpm, charge.boostPsi, lambda, knock) / CYCLE_RADIANS
        val friction = friction(at.rpm, charge.boostPsi)
        val fromFuel = burned * (1 - misfire) * (1 - minOf(MOST_KNOCK_LOSS, knock.felt * KNOCK_LOSS)) *
            (1 - maxOf(0.0, at.coolant - HEAT_LOSS_COOLANT) * HEAT_LOSS)
        val fromNitrous = at.nitrous * NM_RPM_PER_HP / at.rpm * (1 - misfire)
        return Torque(fromFuel - friction + fromNitrous, friction)
    }

    private fun efficiency(rpm: Double, psi: Double, lambda: Double, knock: Knock): Double {
        val timingError = BEST_TIMING - BEST_TIMING_PER_PSI * psi - timingAt(rpm) + (knock.heard - knock.felt)
        val mixture = 1 - MIXTURE_LOSS * square(lambda - BEST_POWER_LAMBDA) -
            maxOf(0.0, lambda - LEAN_LAMBDA) * LEAN_LOSS
        return THERMAL_EFFICIENCY * (1 + EFFICIENCY_PER_COMPRESSION * (compression - STOCK_COMPRESSION)) *
            (1 - LOSS_PER_TIMING_ERROR * square(timingError)) * maxOf(LEAST_MIXTURE, mixture) * (1 + fuel.powerBonus)
    }

    private fun friction(rpm: Double, psi: Double): Double {
        val bar = BASE_FRICTION_BAR + springFriction + 0.5 * square(rpm / FRICTION_RPM)
        val belt = if (supercharged) psi * SUPERCHARGER_NM_PER_PSI else 0.0
        return bar * PASCAL_PER_BAR * displacement / CYCLE_RADIANS + belt
    }
}
