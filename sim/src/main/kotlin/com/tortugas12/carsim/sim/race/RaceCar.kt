package com.tortugas12.carsim.sim.race

import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Driveline
import com.tortugas12.carsim.sim.GRAVITY
import com.tortugas12.carsim.sim.Setting
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.catalog.ChassisParts
import com.tortugas12.carsim.sim.catalog.DriveParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.chassis.Chassis
import com.tortugas12.carsim.sim.chassis.ChassisState
import com.tortugas12.carsim.sim.clamp
import com.tortugas12.carsim.sim.effectiveTune
import com.tortugas12.carsim.sim.engine.EngineModel
import com.tortugas12.carsim.sim.engine.EnginePoint
import kotlin.math.floor

/** Something that costs time. The race report removes one at a time to see what it is worth. */
enum class Holdup(val id: String, val title: String) {
    Wheelspin("noSpin", "Wheelspin"),
    TurboLag("noLag", "Turbo lag"),
    ClutchSlip("noSlip", "Clutch slip"),
    HeatSoak("noHeat", "Heat soak"),
    Misfires("noMiss", "Misfires"),
}

/** An engine curve that can be read at any rpm, by blending the two nearest points. */
class EngineCurve(private val points: List<EnginePoint>) {
    fun read(rpm: Double, value: (EnginePoint) -> Double): Double {
        val place = clamp(
            (rpm - EngineModel.CURVE_START_RPM) / EngineModel.CURVE_STEP_RPM, 0.0, points.size - 1 - END_MARGIN,
        )
        val index = floor(place).toInt()
        val share = place - index
        return value(points[index]) * (1 - share) + value(points[index + 1]) * share
    }

    fun torque(rpm: Double) = read(rpm) { it.torque }

    private companion object {
        const val END_MARGIN = 0.001
    }
}

/** The engine's three moods: before the turbo wakes up, at full boost, and on nitrous. */
class RaceEngine(build: Build) {
    private val model = EngineModel(build)
    private val nitrousPower = build[AirParts.nitrous].horsepower
    val offBoost = EngineCurve(model.curve(spool = 0.0))
    val onBoost = EngineCurve(model.curve(spool = 1.0))
    val onNitrous = if (nitrousPower > 0) EngineCurve(model.curve(spool = 1.0, nitrous = nitrousPower)) else null

    fun torque(rpm: Double, spool: Double) = offBoost.torque(rpm) * (1 - spool) + onBoost.torque(rpm) * spool
}

/** Everything about a car on a track that does not change during the race. */
class RaceCar(
    val build: Build,
    val track: Track,
    /** How close to the limit this person drives. 1 is perfect. */
    val driver: Double = STEADY_DRIVER,
    val removed: Holdup? = null,
    /** Present when a person launches and shifts. */
    val drag: DragPlan? = null,
    val engine: RaceEngine = RaceEngine(build),
) {
    private val tune = effectiveTune(build)
    private val flywheel = build[DriveParts.flywheel]

    val chassis: ChassisState = Chassis.of(build)
    val clutch = build[DriveParts.clutch]
    val gearbox = build[DriveParts.gearbox]
    val differential = build[DriveParts.differential]
    val axles = build[DriveParts.axles]
    val driveshaft = build[DriveParts.driveshaft]
    val brakes = build[ChassisParts.brakes]
    val radiator = build[FuelParts.radiator]
    val oiling = build[BlockParts.oiling]
    val nitrous = build[AirParts.nitrous]
    val induction = build[AirParts.induction]
    val bog = flywheel.bog

    val mass get() = chassis.mass
    val cornering = chassis.corneringG * GRAVITY
    val downforce = build[ChassisParts.aero].downforce * WING_AREA / (chassis.mass * GRAVITY)
    val airDrag = BODY_DRAG + build[ChassisParts.aero].drag * 2 + radiator.airDrag * 2
    val drivelineEfficiency = Driveline.efficiency(build)
    val revLimit = tune[Setting.RevLimit]
    val launchRpm = tune[Setting.LaunchRpm]
    val finalDrive = tune[Setting.FinalDrive]

    /** Each gear multiplied by the final drive. */
    val gears = Setting.gears.map { tune[it] * finalDrive }
    val shiftSeconds = clutch.shiftSeconds * gearbox.shiftFactor * flywheel.shiftFactor

    /** How much the spinning parts resist speeding up, compared with stock. */
    val spinningMass = 1 + flywheel.inertia * FLYWHEEL_EFFECT + build[BlockParts.crank].inertia * SHAFT_EFFECT +
        (build[BlockParts.rods].inertia + driveshaft.inertia + axles.inertia) * SHAFT_EFFECT

    /** The fastest speed at each track point, in metres a second. */
    val speedLimits: List<Double> = SpeedPlan(this).limits()

    fun rpmAt(speed: Double, gear: Int) = speed / WHEEL_RADIUS * gears[gear] * RPM_PER_RADIAN_A_SECOND

    /** Push at the road in newtons, at full boost. */
    fun force(rpm: Double, gear: Int) =
        engine.onBoost.torque(rpm) * drivelineEfficiency * gears[gear] / WHEEL_RADIUS

    fun withDrag(plan: DragPlan) = RaceCar(build, track, driver, removed, plan, engine)

    companion object {
        const val STEADY_DRIVER = 0.96
        const val WHEEL_RADIUS = 0.305
        const val RPM_PER_RADIAN_A_SECOND = 9.549
        private const val WING_AREA = 0.6
        private const val BODY_DRAG = 0.66
        private const val FLYWHEEL_EFFECT = 8
        private const val SHAFT_EFFECT = 4
    }
}
