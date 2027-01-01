package com.tortugas12.carsim.sim.chassis

import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.GRAVITY
import com.tortugas12.carsim.sim.Setting
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.catalog.ChassisParts
import com.tortugas12.carsim.sim.effectiveTune
import com.tortugas12.carsim.sim.square
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sqrt

private const val MM_BOTH_ENDS = 2000
private const val DEGREES_PER_RADIAN = 57.3

private const val SPRING_TO_WHEEL_FRONT = 0.92
private const val SPRING_TO_WHEEL_REAR = 0.64
private const val STOCK_CENTER_OF_GRAVITY = 0.50
private const val STOCK_ROLL_CENTER_FRONT = 0.07
private const val STOCK_ROLL_CENTER_REAR = 0.11
private const val ROLL_CENTER_PER_MM_FRONT = 0.0019
private const val ROLL_CENTER_PER_MM_REAR = 0.0013
private const val CAMBER_GAIN_FRONT = 0.32
private const val CAMBER_GAIN_REAR = 0.55
private const val CAMBER_PER_CASTER = 0.14

private const val TIRE_GRIP = 1.12
private const val LOAD_LOSS = 0.13
private const val NORMAL_LOAD = 3140
private const val CAMBER_LOSS = 0.006
private const val TOE_LOSS = 0.12
private const val FREE_TOE = 0.1
private const val LEAST_SETUP_GRIP = 0.5

private const val BEST_DAMPING = 0.68
private const val DAMPING_RANGE = 0.4
private const val DAMPING_LOSS = 0.05
private const val STIFF_FREQUENCY = 2.4
private const val STIFF_LOSS = 0.03
private const val TOO_LOW_MM = -45
private const val TOO_SOFT_FREQUENCY = 2
private const val BOTTOMING_GRIP = 0.95
private const val PERCENT = 100

internal class CornerState(val roll: Double, val front: AxleState, val rear: AxleState)

/** One end of the car. */
private class Axle(
    val mass: Double,
    val rollShare: Double,
    val rollCenter: Double,
    val camber: Double,
    val camberGain: Double,
    val casterCamber: Double,
    val setupGrip: Double,
)

/** The car as a body leaning on four tires. Grip falls as load moves to the outside. */
internal class CorneringBody(build: Build) {
    private val tune = effectiveTune(build)
    private val tires = build[ChassisParts.tires]
    private val bodyGrip = build[ChassisParts.dampers].bumpGrip * build[ChassisParts.weight].stiffness

    val mass = build.mass
    private val massFront = mass * FRONT_WEIGHT
    private val massRear = mass - massFront

    val centerOfGravity = STOCK_CENTER_OF_GRAVITY + build[BlockParts.oiling].centerOfGravity +
        (tune[Setting.HeightFront] + tune[Setting.HeightRear]) / MM_BOTH_ENDS
    val rollCenterFront = STOCK_ROLL_CENTER_FRONT + tune[Setting.HeightFront] * ROLL_CENTER_PER_MM_FRONT
    val rollCenterRear = STOCK_ROLL_CENTER_REAR + tune[Setting.HeightRear] * ROLL_CENTER_PER_MM_REAR
    private val rollArm = centerOfGravity - (rollCenterFront * FRONT_WEIGHT + rollCenterRear * (1 - FRONT_WEIGHT))

    private val wheelRateFront = tune[Setting.SpringFront] * SPRING_TO_WHEEL_FRONT
    private val wheelRateRear = tune[Setting.SpringRear] * SPRING_TO_WHEEL_REAR
    private val stiffnessFront = rollStiffness(wheelRateFront + tune[Setting.BarFront])
    private val stiffnessRear = rollStiffness(wheelRateRear + tune[Setting.BarRear])
    val frontRollShare = stiffnessFront / (stiffnessFront + stiffnessRear)

    val frontFrequency = frequency(wheelRateFront, massFront)
    val rearFrequency = frequency(wheelRateRear, massRear)

    private val front = Axle(
        mass = massFront,
        rollShare = frontRollShare,
        rollCenter = rollCenterFront,
        camber = tune[Setting.CamberFront],
        camberGain = CAMBER_GAIN_FRONT,
        casterCamber = tune[Setting.Caster] * CAMBER_PER_CASTER,
        setupGrip = setupGrip(Setting.PressureFront, Setting.DampingFront, Setting.HeightFront, frontFrequency) *
            toeGrip(Setting.ToeFront),
    )
    private val rear = Axle(
        mass = massRear,
        rollShare = stiffnessRear / (stiffnessFront + stiffnessRear),
        rollCenter = rollCenterRear,
        camber = tune[Setting.CamberRear],
        camberGain = CAMBER_GAIN_REAR,
        casterCamber = 0.0,
        setupGrip = setupGrip(Setting.PressureRear, Setting.DampingRear, Setting.HeightRear, rearFrequency) *
            toeGrip(Setting.ToeRear),
    )

    /** The car held in a corner at [g]. */
    fun at(g: Double): CornerState {
        val moment = mass * g * GRAVITY * rollArm
        val roll = moment / (stiffnessFront + stiffnessRear) * DEGREES_PER_RADIAN
        return CornerState(roll, load(front, g, moment, roll), load(rear, g, moment, roll))
    }

    private fun load(axle: Axle, g: Double, moment: Double, roll: Double): AxleState {
        val perTire = axle.mass * GRAVITY / 2
        val moved = (moment * axle.rollShare + axle.mass * g * GRAVITY * axle.rollCenter) / TRACK_WIDTH
        val outside = perTire + minOf(moved, perTire)
        val inside = perTire - minOf(moved, perTire)
        val camber = axle.camber + roll * (1 - axle.camberGain) - axle.casterCamber
        val grip = (1 - CAMBER_LOSS * square(camber - tires.bestCamber)) * axle.setupGrip
        val force = outside * tireGrip(outside) + inside * tireGrip(inside)
        return AxleState(outside, inside, camber, force * maxOf(LEAST_SETUP_GRIP, grip) / (axle.mass * GRAVITY))
    }

    private fun tireGrip(load: Double) = tires.grip * TIRE_GRIP * (1 - LOAD_LOSS * (load / NORMAL_LOAD))

    private fun toeGrip(toe: Setting) = 1 - TOE_LOSS * maxOf(0.0, abs(tune[toe]) - FREE_TOE)

    private fun setupGrip(pressure: Setting, damping: Setting, height: Setting, frequency: Double): Double {
        val dampingError = (tune[damping] / PERCENT - BEST_DAMPING) / DAMPING_RANGE
        val bottoming = tune[height] < TOO_LOW_MM && frequency < TOO_SOFT_FREQUENCY
        return pressureGrip(tune[pressure]) * bodyGrip * (1 - DAMPING_LOSS * square(dampingError)) *
            (1 - STIFF_LOSS * square(maxOf(0.0, frequency - STIFF_FREQUENCY))) * if (bottoming) BOTTOMING_GRIP else 1.0
    }

    companion object {
        const val TRACK_WIDTH = 1.47
        const val FRONT_WEIGHT = 0.55

        private fun rollStiffness(rate: Double) = 0.5 * rate * 1000 * TRACK_WIDTH * TRACK_WIDTH
        private fun frequency(rate: Double, mass: Double) = sqrt(rate * 1000 / (mass / 2)) / (2 * PI)
    }
}
