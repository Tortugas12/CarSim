package com.tortugas12.carsim.sim.race

import com.tortugas12.carsim.sim.GRAVITY
import com.tortugas12.carsim.sim.chassis.Chassis
import com.tortugas12.carsim.sim.clamp
import com.tortugas12.carsim.sim.square
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.sqrt

private const val FULL_THROTTLE = 0.5
private const val LAUNCH_SPEED = 11
private const val BOG_SPEED = 9
private const val LAST_GEAR = 4

/** Moves one car forward by a fraction of a second. Simulated races and hands-on drag races both use it. */
class RaceStep(private val car: RaceCar) {
    private val pedals = Pedals(car)
    private val stress = DrivelineStress(car)
    private val byHand = car.drag != null

    fun advance(state: RaceState, seconds: Double, pace: Pace = Pace.Steady) {
        if (state.isFinished) return
        val here = clamp(floor(state.distance / Track.STEP), 0.0, car.track.size - 1.0).toInt()
        val tooFast = state.speed - pedals.targetSpeed(state, here, pace)
        pedals.changeGear(state, seconds, pace)
        state.rpm = engineRpm(state)
        pedals.setPedals(state, tooFast)
        buildBoost(state, seconds)

        val onNitrous = state.nitrousOn && state.nitrousLeft > 0 && state.throttle > FULL_THROTTLE &&
            car.engine.onNitrous != null
        if (onNitrous) state.nitrousLeft -= seconds
        val torque = stress.throughClutch(state, engineTorque(state, onNitrous), seconds)
        val push = tirePush(state, torque, here, seconds)
        stress.corner(state, state.speed * state.speed * abs(car.track.curvature[here]) / GRAVITY, seconds)
        move(state, push, tooFast, seconds)
        warm(state, torque, seconds, pace)
        wear(state, onNitrous, seconds)
        finish(state)
    }

    private fun engineRpm(state: RaceState): Double {
        val lowest = when {
            state.gear > 0 -> CRUISING_RPM
            else -> minOf(if (byHand) state.launchRpm else car.launchRpm, car.revLimit - LAUNCH_MARGIN)
        }
        return minOf(car.revLimit, maxOf(car.rpmAt(state.speed, state.gear), lowest))
    }

    private fun buildBoost(state: RaceState, seconds: Double) {
        val goal = if (state.throttle > FULL_THROTTLE) 1.0 else CLOSED_THROTTLE_SPOOL
        state.spool += (goal - state.spool) * minOf(1.0, seconds / car.induction.lag)
    }

    private fun spoolOf(state: RaceState) = if (car.removed == Holdup.TurboLag) 1.0 else state.spool

    private fun engineTorque(state: RaceState, onNitrous: Boolean): Double {
        val heatSoak = if (car.removed == Holdup.HeatSoak) 0.0 else maxOf(0.0, state.coolant - HOT_COOLANT) * HEAT_LOSS
        var torque = car.engine.torque(state.rpm, spoolOf(state)) * (1 - heatSoak)
        if (car.removed == Holdup.Misfires) {
            torque /= 1 - minOf(MOST_MISFIRE, car.engine.onBoost.read(state.rpm) { it.misfire })
        }
        if (onNitrous) torque = checkNotNull(car.engine.onNitrous).torque(state.rpm) * (1 - heatSoak)
        if (state.gear == 0 && state.speed < BOG_SPEED) {
            torque *= 1 - car.bog * clamp((NO_BOG_RPM - car.launchRpm) / BOG_RANGE_RPM, 0.0, 1.0) * BOG_EFFECT
        }
        return torque
    }

    /** Push at the road, after the tires have had their say. */
    private fun tirePush(state: RaceState, torque: Double, here: Int, seconds: Double): Double {
        val launching = byHand && state.gear == 0 && state.speed < LAUNCH_SPEED
        var push = torque * car.drivelineEfficiency * car.gears[state.gear] / RaceCar.WHEEL_RADIUS * state.throttle
        if (launching) push *= state.launchPush
        val cornerLoad = state.speed * state.speed * abs(car.track.curvature[here])
        val used = minOf(1.0, cornerLoad / (car.cornering * (1 + car.downforce * state.speed * state.speed)))
        val rearLoad = car.mass * GRAVITY * REAR_WEIGHT +
            car.mass * maxOf(0.0, state.acceleration) * car.chassis.centerOfGravity / WHEELBASE
        val grip = car.chassis.launchG * rearLoad * car.differential.traction *
            sqrt(1 - minOf(MOST_CORNER_USE, used * used * CORNER_USE)) * if (launching) state.launchGrip else 1.0
        state.isSpinning = push > grip && car.removed != Holdup.Wheelspin
        if (state.isSpinning) {
            state.spinTime += seconds
            push = grip * SPINNING_GRIP
        }
        stress.shafts(state, push, seconds)
        return push
    }

    private fun move(state: RaceState, push: Double, tooFast: Double, seconds: Double) {
        val resistance = 0.5 * AIR_DENSITY * car.airDrag * state.speed * state.speed +
            ROLLING_RESISTANCE * car.mass * GRAVITY
        val spinning = BASE_INERTIA + INERTIA_PER_GEAR * car.spinningMass * square(car.gears[state.gear])
        state.acceleration = if (state.isBraking) {
            -minOf(tooFast / seconds, car.chassis.launchG * GRAVITY * BRAKING_GRIP)
        } else {
            (push - resistance) / (car.mass * spinning)
        }
        state.brakeHeat = if (state.isBraking) {
            state.brakeHeat - state.acceleration * state.speed * seconds * BRAKE_HEATING
        } else {
            maxOf(0.0, state.brakeHeat - seconds * BRAKE_COOLING)
        }
        state.speed = maxOf(0.0, state.speed + state.acceleration * seconds)
        state.distance += state.speed * seconds
        state.time += seconds
    }

    private fun warm(state: RaceState, torque: Double, seconds: Double, pace: Pace) {
        val kilowatts = maxOf(0.0, torque * state.rpm / NM_RPM_PER_KW) * state.throttle * pace.heat
        val cooling = car.radiator.capacity * (state.coolant - THERMOSTAT) * COOLING *
            (STANDING_AIRFLOW + state.speed / AIRFLOW_SPEED)
        state.coolant = maxOf(COOLEST, state.coolant + (kilowatts * HEATING - cooling) * seconds)
    }

    private fun wear(state: RaceState, onNitrous: Boolean, seconds: Double) {
        if (state.throttle <= FULL_THROTTLE) return
        val curve = if (onNitrous) checkNotNull(car.engine.onNitrous) else car.engine.onBoost
        val share = if (onNitrous) 1.0 else spoolOf(state)
        state.damage += curve.read(state.rpm) { it.damage } * share * seconds * RACE_WEAR +
            maxOf(0.0, state.coolant - OVERHEATING) * 0.5 * seconds
    }

    private fun finish(state: RaceState) {
        if (state.distance < car.track.length) return
        state.isFinished = true
        state.time -= (state.distance - car.track.length) / maxOf(1.0, state.speed)
    }

    private companion object {
        const val CRUISING_RPM = 1100.0
        const val LAUNCH_MARGIN = 200
        const val CLOSED_THROTTLE_SPOOL = 0.15
        const val HOT_COOLANT = 105
        const val HEAT_LOSS = 0.012
        const val MOST_MISFIRE = 0.6
        const val NO_BOG_RPM = 4800
        const val BOG_RANGE_RPM = 1600
        const val BOG_EFFECT = 4
        const val REAR_WEIGHT = 0.45
        const val WHEELBASE = Chassis.WHEELBASE
        const val MOST_CORNER_USE = 0.95
        const val CORNER_USE = 0.9
        const val SPINNING_GRIP = 0.93
        const val AIR_DENSITY = 1.2
        const val ROLLING_RESISTANCE = 0.014
        const val BASE_INERTIA = 1.02
        const val INERTIA_PER_GEAR = 0.0016
        const val BRAKING_GRIP = 1.05
        const val BRAKE_HEATING = 0.06
        const val BRAKE_COOLING = 1.5
        const val NM_RPM_PER_KW = 9549
        const val THERMOSTAT = 78
        const val COOLING = 0.012
        const val STANDING_AIRFLOW = 0.55
        const val AIRFLOW_SPEED = 60
        const val HEATING = 0.0062
        const val COOLEST = 82.0
        const val OVERHEATING = 115
        const val RACE_WEAR = 0.55
    }
}

/** Gas, brake and shifting, as a computer driver does them. By hand, only the rev limiter is watched here. */
private class Pedals(private val car: RaceCar) {
    fun targetSpeed(state: RaceState, here: Int, pace: Pace): Double {
        val fade = 1 - minOf(MOST_FADE, state.brakeHeat * FADE_PER_HEAT * car.brakes.fade)
        return car.speedLimits[here] * sqrt(car.driver + pace.driver) * if (car.track.hasCorners) fade else 1.0
    }

    fun setPedals(state: RaceState, tooFast: Double) {
        state.isBraking = tooFast > BRAKE_ABOVE
        state.throttle = when {
            state.shiftWait > 0 || state.isBraking -> 0.0
            tooFast > COAST_ABOVE -> COASTING
            else -> 1.0
        }
    }

    fun changeGear(state: RaceState, seconds: Double, pace: Pace) {
        state.shiftWait = maxOf(0.0, state.shiftWait - seconds)
        if (car.drag != null) {
            if (car.rpmAt(state.speed, state.gear) >= car.revLimit && state.speed > 1) {
                state.limiterTime += seconds
                state.damage += seconds * LIMITER_DAMAGE
            }
            return
        }
        shiftAutomatically(state, car.revLimit - pace.earlyShift)
        if (state.gear == LAST_GEAR && car.rpmAt(state.speed, LAST_GEAR) >= car.revLimit) state.limiterTime += seconds
    }

    private fun shiftAutomatically(state: RaceState, redline: Double) {
        if (state.shiftWait > 0) return
        if (state.gear < LAST_GEAR && car.rpmAt(state.speed, state.gear) > redline) {
            state.gear++
            state.shiftWait = car.shiftSeconds
            state.shifts++
        } else if (state.gear > 0 && car.rpmAt(state.speed, state.gear - 1) < redline * DOWNSHIFT_AT) {
            state.gear--
        }
    }

    private companion object {
        const val MOST_FADE = 0.12
        const val FADE_PER_HEAT = 0.0009
        const val BRAKE_ABOVE = 0.4
        const val COAST_ABOVE = -0.3
        const val COASTING = 0.35
        const val LIMITER_DAMAGE = 1.5
        const val DOWNSHIFT_AT = 0.8
    }
}
