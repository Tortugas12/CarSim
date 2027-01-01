package com.tortugas12.carsim.sim

data class Clutch(val torqueLimit: Double, val shiftSeconds: Double) : PartSpec

/** [bog] is the torque lost when leaving the line at low rpm. */
data class Flywheel(
    val inertia: Double,
    val shiftFactor: Double = 1.0,
    val bog: Double = 0.0,
) : PartSpec

data class Gearbox(
    val torqueLimit: Double,
    val shiftFactor: Double,
    val efficiency: Double,
    val adjustableFinalDrive: Boolean = false,
    val adjustableGears: Boolean = false,
) : PartSpec

data class Driveshaft(
    val efficiency: Double,
    val torqueLimit: Double,
    override val kg: Double = 0.0,
    val inertia: Double = 0.0,
) : PartSpec

data class Axles(
    val efficiency: Double,
    val torqueLimit: Double,
    override val kg: Double = 0.0,
    val inertia: Double = 0.0,
) : PartSpec

/** [traction] is the share of grip it can use. [push] is the understeer it adds. */
data class Differential(
    val traction: Double,
    val efficiency: Double,
    val push: Double = 0.0,
) : PartSpec

data class Tires(
    val grip: Double,
    val bestCamber: Double,
    val launchGrip: Double = 1.0,
) : PartSpec

/** Settings that a part holds at one value, because nothing on it adjusts. */
data class FixedSuspension(
    val springFront: Double,
    val springRear: Double,
    val heightFront: Double,
    val heightRear: Double,
    val damping: ClosedFloatingPointRange<Double>,
)

data class Dampers(
    val fixed: FixedSuspension? = null,
    override val kg: Double = 0.0,
    val bumpGrip: Double = 1.0,
) : PartSpec

data class SwayBars(
    val adjustableFront: Boolean = false,
    val adjustableRear: Boolean = false,
    override val kg: Double = 0.0,
) : PartSpec

data class AlignmentParts(
    val camber: ClosedFloatingPointRange<Double>? = null,
    val adjustableCaster: Boolean = false,
    override val kg: Double = 0.0,
) : PartSpec

data class Brakes(
    val maxG: Double,
    val fade: Double,
    override val kg: Double = 0.0,
) : PartSpec

data class WeightReduction(override val kg: Double = 0.0, val stiffness: Double = 1.0) : PartSpec
data class Aero(
    val downforce: Double = 0.0,
    val drag: Double = 0.0,
    override val kg: Double = 0.0,
) : PartSpec
