package com.tortugas12.carsim.sim.chassis

import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Setting
import com.tortugas12.carsim.sim.catalog.ChassisParts
import com.tortugas12.carsim.sim.catalog.DriveParts
import com.tortugas12.carsim.sim.clamp
import com.tortugas12.carsim.sim.effectiveTune
import com.tortugas12.carsim.sim.square
import kotlin.math.abs
import kotlin.math.pow

/** One axle in a corner. Loads are in newtons, [camber] is degrees to the road, and [grip] is in g. */
data class AxleState(val outsideLoad: Double, val insideLoad: Double, val camber: Double, val grip: Double)

/** How the car corners and puts power down. */
data class ChassisState(
    /** Steady cornering grip in g. */
    val corneringG: Double,
    /** Zero is neutral. Below zero the front lets go first, above zero the rear does. */
    val balance: Double,
    /** Grip for launching and braking, in g. */
    val launchG: Double,
    /** How fast each end bounces, in cycles a second. */
    val frequencyFront: Double,
    val frequencyRear: Double,
    val centerOfGravity: Double,
    val rollCenterFront: Double,
    val rollCenterRear: Double,
    val mass: Double,
    /** Body roll in degrees at [shownG]. */
    val roll: Double,
    val front: AxleState,
    val rear: AxleState,
    val shownG: Double,
    /** Share of roll held by the front. */
    val frontRollShare: Double,
    val bestCamber: Double,
)

object Chassis {
    const val WHEELBASE = 2.475
    private const val START_G = 0.85
    private const val STEPS = 25
    private const val STEP_SIZE = 0.5
    private const val WEAK_AXLE_SHARE = 0.65
    private const val BOTH_AXLES_SHARE = 0.35
    private const val PUSH_PER_TOE = 0.03
    private const val LOSS_PER_IMBALANCE = 0.35
    private const val MOST_IMBALANCE_LOSS = 0.06
    private const val LAUNCH_CAMBER_LOSS = 0.012
    private const val LAUNCH_CAMBER_CURVE = 1.5
    private const val SOFT_REAR_FREQUENCY = 1.9
    private const val SOFT_REAR_HELP = 0.025
    private const val MOST_STIFF_LOSS = -0.05
    private const val MOST_SOFT_HELP = 0.02

    /** Settles the car into a steady corner. [share] shows it at part of its limit, where 1 is the limit itself. */
    fun of(build: Build, share: Double = 1.0): ChassisState {
        val body = CorneringBody(build)
        var g = START_G
        repeat(STEPS) {
            val now = body.at(g)
            g += (minOf(now.front.grip, now.rear.grip) - g) * STEP_SIZE
        }
        val limit = body.at(g)
        val shown = if (share == 1.0) limit else body.at(g * share)
        val balance = balance(build, limit)
        return ChassisState(
            corneringG = corneringG(g, limit, balance),
            balance = balance,
            launchG = launchG(build, body.rearFrequency),
            frequencyFront = body.frontFrequency,
            frequencyRear = body.rearFrequency,
            centerOfGravity = body.centerOfGravity,
            rollCenterFront = body.rollCenterFront,
            rollCenterRear = body.rollCenterRear,
            mass = body.mass,
            roll = shown.roll,
            front = shown.front,
            rear = shown.rear,
            shownG = g * share,
            frontRollShare = body.frontRollShare,
            bestCamber = build[ChassisParts.tires].bestCamber,
        )
    }

    private fun balance(build: Build, limit: CornerState): Double {
        val tune = effectiveTune(build)
        return limit.front.grip / limit.rear.grip - 1 - build[DriveParts.differential].push -
            maxOf(0.0, tune[Setting.ToeRear]) * PUSH_PER_TOE + maxOf(0.0, -tune[Setting.ToeFront]) * PUSH_PER_TOE
    }

    private fun corneringG(g: Double, limit: CornerState, balance: Double): Double {
        val bothAxles = limit.front.grip * CorneringBody.FRONT_WEIGHT +
            limit.rear.grip * (1 - CorneringBody.FRONT_WEIGHT)
        return (g * WEAK_AXLE_SHARE + bothAxles * BOTH_AXLES_SHARE) *
            (1 - minOf(MOST_IMBALANCE_LOSS, abs(balance) * LOSS_PER_IMBALANCE))
    }

    private fun launchG(build: Build, rearFrequency: Double): Double {
        val tune = effectiveTune(build)
        val tires = build[ChassisParts.tires]
        val camber = maxOf(0.0, -tune[Setting.CamberRear] - 1).pow(LAUNCH_CAMBER_CURVE)
        val softness = clamp((SOFT_REAR_FREQUENCY - rearFrequency) * SOFT_REAR_HELP, MOST_STIFF_LOSS, MOST_SOFT_HELP)
        return tires.grip * tires.launchGrip * pressureGrip(tune[Setting.PressureRear]) *
            (1 - LAUNCH_CAMBER_LOSS * camber) * (1 + softness)
    }
}

private const val BEST_PRESSURE = 32
private const val PRESSURE_LOSS = 0.0016

internal fun pressureGrip(psi: Double) = 1 - PRESSURE_LOSS * square(psi - BEST_PRESSURE)
