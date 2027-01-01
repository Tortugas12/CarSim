package com.tortugas12.carsim.sim.race

import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.GRAVITY
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.clamp
import kotlin.math.abs

/** The best rpm to shift at, with the window that counts as perfect. */
data class ShiftWindow(val best: Double, val from: Double, val to: Double)

data class DragPlan(val idealLaunch: Double, val hasLaunchControl: Boolean, val shifts: List<ShiftWindow>)

enum class Launch { Perfect, Good, Bogged, Wheelspin }
enum class Shift { Perfect, Good, Early, Late }

/** Drag racing by hand: the driver launches, shifts and uses nitrous. The physics is the same as in any race. */
object DragRace {
    private const val LOWEST_LAUNCH = 2800
    private const val RPM_STEP = 50
    private const val LAUNCH_MARGIN = 700
    private const val REAR_LOAD = 0.52
    private const val ENOUGH_PUSH = 1.02
    private const val LOWEST_SHIFT = 3200
    private const val LIMITER_MARGIN = 60
    private const val GEAR_CHANGES = 4
    private const val NARROWEST_WINDOW = 220.0
    private const val WINDOW_SECONDS = 0.17
    private const val WINDOW_AFTER = 0.7

    private const val PERFECT_LAUNCH_RPM = 300
    private const val GOOD_LAUNCH_RPM = 450
    private const val SLOWEST_LAUNCH_RPM = 1100.0
    private const val LAUNCH_LIMITER_MARGIN = 200
    private const val MOST_BOG = 0.4
    private const val BOG_RANGE_RPM = 3200
    private const val MOST_SPIN = 0.32
    private const val SPIN_RANGE_RPM = 5000
    private const val PERFECT_GRIP = 1.04

    private const val LIMITER_TOUCH_SECONDS = 0.02
    private const val GOOD_SHIFT_RANGE = 1.6
    private const val PERFECT_SHIFT_TIME = 0.65
    private const val LATE_SHIFT_TIME = 1.15

    fun prepare(build: Build, track: Track): RaceCar {
        val car = RaceCar(build, track)
        val grip = car.chassis.launchG * car.mass * GRAVITY * REAR_LOAD * car.differential.traction
        return car.withDrag(
            DragPlan(
                idealLaunch = idealLaunch(car, grip),
                hasLaunchControl = build[FuelParts.ecu].zones,
                shifts = (0 until GEAR_CHANGES).map { shiftWindow(car, it, grip) },
            ),
        )
    }

    /** Just enough rpm to reach the limit of grip, or peak push if the car never gets there. */
    private fun idealLaunch(car: RaceCar, grip: Double): Double {
        val toRoad = car.drivelineEfficiency * car.gears[0] / RaceCar.WHEEL_RADIUS
        var best = LOWEST_LAUNCH
        var most = 0.0
        for (rpm in LOWEST_LAUNCH..(car.revLimit - LAUNCH_MARGIN).toInt() step RPM_STEP) {
            val spool = spoolAtLine(car, rpm.toDouble())
            val push = minOf(car.engine.torque(rpm.toDouble(), spool) * toRoad, car.clutch.torqueLimit * toRoad)
            if (push > most + 1) {
                most = push
                best = rpm
            }
            if (push >= grip * ENOUGH_PUSH) break
        }
        return best.toDouble()
    }

    private fun spoolAtLine(car: RaceCar, rpm: Double) =
        if (car.induction.isTurbo) RaceState.spoolAtLine(rpm) else 1.0

    /** The best shift is where the next gear starts to pull harder than this one. */
    private fun shiftWindow(car: RaceCar, gear: Int, grip: Double): ShiftWindow {
        val latest = car.revLimit - LIMITER_MARGIN
        val drop = car.gears[gear + 1] / car.gears[gear]
        val best = generateSequence(LOWEST_SHIFT) { it + RPM_STEP }.map { it.toDouble() }.takeWhile { it < latest }
            .find { car.force(it, gear) <= car.force(maxOf(SLOWEST_RPM, it * drop), gear + 1) } ?: latest
        val rpmPerSecond = minOf(car.force(best, gear), grip) / car.mass / RaceCar.WHEEL_RADIUS * car.gears[gear] *
            RaceCar.RPM_PER_RADIAN_A_SECOND
        val width = maxOf(NARROWEST_WINDOW, rpmPerSecond * WINDOW_SECONDS)
        return ShiftWindow(best, best - width, minOf(car.revLimit, best + width * WINDOW_AFTER))
    }

    /** Leaves the line at [rpm]. Too few bogs the engine, and too many spins the tires. */
    fun leave(car: RaceCar, state: RaceState, rpm: Double): Launch {
        val error = rpm - planOf(car).idealLaunch
        val beyond = maxOf(0.0, abs(error) - PERFECT_LAUNCH_RPM)
        state.launchRpm = clamp(rpm, SLOWEST_LAUNCH_RPM, car.revLimit - LAUNCH_LIMITER_MARGIN)
        if (car.induction.isTurbo) state.spool = spoolAtLine(car, rpm)
        val spins = error > 0 && beyond > 0
        state.launchGrip = when {
            spins -> 1 - minOf(MOST_SPIN, beyond / SPIN_RANGE_RPM)
            error <= 0 && error > -PERFECT_LAUNCH_RPM -> PERFECT_GRIP
            else -> 1.0
        }
        state.launchPush = when {
            spins -> 1 - (1 - state.launchGrip) * 0.5
            error < 0 -> 1 - minOf(MOST_BOG, beyond / BOG_RANGE_RPM)
            else -> 1.0
        }
        return when {
            beyond == 0.0 -> Launch.Perfect
            beyond < GOOD_LAUNCH_RPM -> Launch.Good
            error < 0 -> Launch.Bogged
            else -> Launch.Wheelspin
        }
    }

    /** Shifts up. Returns null when there is nothing to shift to, or a shift is already happening. */
    fun shiftUp(car: RaceCar, state: RaceState): Shift? {
        if (state.gear >= GEAR_CHANGES || state.shiftWait > 0 || state.isFinished) return null
        val window = planOf(car).shifts[state.gear]
        val hitLimiter = state.limiterTime > state.limiterTimeSeen + LIMITER_TOUCH_SECONDS
        state.limiterTimeSeen = state.limiterTime
        val quality = when {
            hitLimiter -> Shift.Late
            state.rpm >= window.from -> Shift.Perfect
            state.rpm >= window.from - (window.best - window.from) * GOOD_SHIFT_RANGE -> Shift.Good
            else -> Shift.Early
        }
        state.gear++
        state.shifts++
        state.shiftWait = car.shiftSeconds * when (quality) {
            Shift.Perfect -> PERFECT_SHIFT_TIME
            Shift.Late -> LATE_SHIFT_TIME
            else -> 1.0
        }
        return quality
    }

    private fun planOf(car: RaceCar) = requireNotNull(car.drag) { "Use DragRace.prepare to make this car" }

    private const val SLOWEST_RPM = 1000.0
}
