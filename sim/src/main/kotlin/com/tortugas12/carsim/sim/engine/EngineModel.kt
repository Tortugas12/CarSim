package com.tortugas12.carsim.sim.engine

import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.NM_RPM_PER_HP
import com.tortugas12.carsim.sim.Setting
import com.tortugas12.carsim.sim.effectiveTune

/**
 * The engine of one car. Make one for a build and ask it for as many points as you need.
 * The engine view, dyno and races all use this, so they always agree.
 */
class EngineModel(build: Build) {
    private val tune = effectiveTune(build)
    private val air = AirPath(build, tune)
    private val fuel = FuelSystem(build, tune)
    private val combustion = Combustion(build, tune, air.displacement)
    private val stress = EngineStress(build)

    /** One full-throttle operating point. */
    fun point(at: Conditions): EnginePoint {
        val charge = air.at(at.rpm, at.spool)
        val mixture = fuel.feed(charge.grams)
        val knock = combustion.knock(at, charge, mixture.lambda)
        val misfire = combustion.misfire(at, charge, mixture.lambda)
        val torque = combustion.torque(at, charge, mixture.lambda, knock, misfire)
        val bottomEnd = stress.bottomEnd(at.rpm, torque.crank)
        return EnginePoint(
            rpm = at.rpm,
            torque = torque.crank,
            horsepower = torque.crank * at.rpm / NM_RPM_PER_HP,
            boostPsi = charge.boostPsi,
            lambda = mixture.lambda,
            knock = knock.felt,
            knockHeard = knock.heard,
            misfire = misfire,
            injectorDuty = mixture.injectorDuty,
            pumpLoad = mixture.pumpLoad,
            air = charge.grams,
            intakeTemperature = charge.kelvin,
            valveFloat = charge.valveFloat,
            bottomEndLoad = bottomEnd.load,
            weakestPart = bottomEnd.weakest,
            headLift = stress.headLift(charge.boostPsi),
            damage = stress.damage(at.coolant, charge, mixture.lambda, knock.felt, bottomEnd.load),
            turboOutOfAir = charge.outOfAir,
            friction = torque.friction,
        )
    }

    /** Points every 100 rpm, from 1,000 up to the rev limit. */
    fun curve(spool: Double? = null, coolant: Double = Conditions.WARM, nitrous: Double = 0.0): List<EnginePoint> {
        val steps = ((tune[Setting.RevLimit] - CURVE_START_RPM) / CURVE_STEP_RPM).toInt()
        return (0..steps).map { point(Conditions(CURVE_START_RPM + it * CURVE_STEP_RPM, spool, coolant, nitrous)) }
    }

    companion object {
        const val CURVE_START_RPM = 1000.0
        const val CURVE_STEP_RPM = 100.0
    }
}
