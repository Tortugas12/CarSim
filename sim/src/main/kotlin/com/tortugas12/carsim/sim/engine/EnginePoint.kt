package com.tortugas12.carsim.sim.engine

import com.tortugas12.carsim.sim.PartSpec
import com.tortugas12.carsim.sim.Category

/** What the engine is being asked to do. */
data class Conditions(
    val rpm: Double,
    /** Share of the available boost the turbo has built, 0 to 1. Null means fully settled at this rpm. */
    val spool: Double? = null,
    /** Coolant temperature in Celsius. */
    val coolant: Double = WARM,
    /** Horsepower of nitrous being sprayed. */
    val nitrous: Double = 0.0,
) {
    companion object {
        const val WARM = 90.0
    }
}

/** Everything about the engine at one rpm and full throttle. The engine view, dyno and races all read this. */
data class EnginePoint(
    val rpm: Double,
    /** Crank torque in newton-metres. */
    val torque: Double,
    val horsepower: Double,
    val boostPsi: Double,
    /** Mixture compared with ideal: above 1 is lean, below 1 is rich. */
    val lambda: Double,
    /** Knock that reaches the pistons. */
    val knock: Double,
    /** Knock before the engine computer pulls timing. */
    val knockHeard: Double,
    /** Share of cylinders that fail to fire, 0 to 0.6. */
    val misfire: Double,
    /** How long the injectors are open, in percent. 90 is the practical limit. */
    val injectorDuty: Double,
    /** Fuel needed as a percentage of what the pump can deliver. */
    val pumpLoad: Double,
    /** Air in grams a second. */
    val air: Double,
    /** Intake air temperature in kelvin. */
    val intakeTemperature: Double,
    /** How far past the valve springs' limit the engine is. Zero is fine. */
    val valveFloat: Double,
    /** Load on the weakest bottom end part. Above 1 is breaking it. */
    val bottomEndLoad: Double,
    val weakestPart: Category<PartSpec>,
    /** Boost compared with what the head gasket holds. Above 1 lifts the head. */
    val headLift: Double,
    /** Damage a second at full load. 100 destroys the engine. */
    val damage: Double,
    val turboOutOfAir: Boolean,
    /** Torque lost to friction and the supercharger belt. */
    val friction: Double,
) {
    val airFuelRatio get() = lambda * GASOLINE_RATIO

    companion object {
        const val GASOLINE_RATIO = 14.7
    }
}
