package com.tortugas12.carsim.sim

/** The physics numbers of one part. [kg] is the weight compared with the stock part. */
sealed interface PartSpec {
    val kg: Double get() = 0.0
}

data class Pistons(val compression: Double, val torqueLimit: Double, val brittleness: Double = 1.0) : PartSpec
data class Rods(val torqueLimit: Double, val rpmLimit: Double, val inertia: Double = 0.0) : PartSpec

/** [displacement] is compared with the stock engine, which is 1. */
data class Crank(
    val displacement: Double,
    val torqueLimit: Double,
    val rpmLimit: Double,
    val inertia: Double = 0.0,
) : PartSpec

/** [corneringG] is how hard the car can corner before the oil pickup runs dry. */
data class OilSystem(
    val corneringG: Double,
    override val kg: Double = 0.0,
    val centerOfGravity: Double = 0.0,
) : PartSpec

data class HeadGasket(val maxPsi: Double) : PartSpec

/** Power is centered on [peakRpm] and spreads by [width]. [flow] and [boostFlow] add to cylinder filling. */
data class Cams(
    val peakRpm: Double,
    val width: Double,
    val flow: Double,
    val lift: Double,
    val boostFlow: Double = 0.0,
) : PartSpec

data class CamGears(val adjustable: Boolean = false) : PartSpec
data class ValveSprings(val floatRpm: Double, val friction: Double = 0.0) : PartSpec
data class CylinderHead(val flow: Double, val peakShift: Double = 0.0) : PartSpec

enum class Aspiration { Natural, Turbo, Supercharger }

/** [tier] is the size class, from 1. [lag] is in seconds. [airLimit] is the most air it can move, in grams a second. */
data class Induction(
    val aspiration: Aspiration = Aspiration.Natural,
    val tier: Int = 0,
    val size: Double = 0.0,
    val spoolRpm: Double = 0.0,
    val lag: Double = NO_LAG,
    val airLimit: Double = Double.MAX_VALUE,
    val flow: Double = 0.0,
    val ballBearing: Boolean = false,
    val throttlePerCylinder: Boolean = false,
    override val kg: Double = 0.0,
) : PartSpec {
    val isTurbo get() = aspiration == Aspiration.Turbo
    val isSupercharger get() = aspiration == Aspiration.Supercharger
    val makesBoost get() = aspiration != Aspiration.Natural

    private companion object {
        const val NO_LAG = 0.01
    }
}

data class IntakeManifold(val flow: Double = 0.0, val peakShift: Double = 0.0) : PartSpec
data class ThrottleBody(val airLimit: Double) : PartSpec
data class BoostControl(
    val maxPsi: Double,
    val spoolShift: Double = 0.0,
    val electronic: Boolean = false,
) : PartSpec

data class Intercooler(
    val efficiency: Double,
    val lag: Double = 0.0,
    override val kg: Double = 0.0,
) : PartSpec

data class ExhaustManifold(val flow: Double = 0.0, val spoolShift: Double = 0.0) : PartSpec
data class Exhaust(
    val airLimit: Double,
    val spoolShift: Double = 0.0,
    val lowRpmLoss: Double = 0.0,
    override val kg: Double = 0.0,
) : PartSpec

data class Nitrous(
    val horsepower: Double = 0.0,
    val seconds: Double = 0.0,
    override val kg: Double = 0.0,
) : PartSpec

data class Injectors(val ccPerMinute: Double) : PartSpec
data class FuelPump(val gramsPerSecond: Double, override val kg: Double = 0.0) : PartSpec

/** [octane] is knock resistance on the game's own scale. [stoich] is the chemically exact air-fuel ratio. */
data class Fuel(
    val octane: Double,
    val stoich: Double,
    val density: Double,
    val powerBonus: Double = 0.0,
) : PartSpec

data class Ignition(val strength: Double) : PartSpec
data class EngineComputer(
    val rpmLimit: Double,
    val timingRange: Double,
    val mixtures: ClosedFloatingPointRange<Double>,
    val zones: Boolean = false,
    val knockControl: Boolean = false,
) : PartSpec

data class Radiator(
    val capacity: Double,
    override val kg: Double = 0.0,
    val airDrag: Double = 0.0,
) : PartSpec
