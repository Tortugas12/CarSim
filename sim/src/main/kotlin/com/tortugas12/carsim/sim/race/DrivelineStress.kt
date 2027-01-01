package com.tortugas12.carsim.sim.race

/** What a race does to the clutch, gearbox, shafts and oil supply. */
internal class DrivelineStress(private val car: RaceCar) {
    /** The torque that gets past the gearbox and clutch. */
    fun throughClutch(state: RaceState, torque: Double, seconds: Double): Double {
        val onGas = state.throttle > FULL_THROTTLE
        if (onGas && torque > car.gearbox.torqueLimit) {
            state.gearboxOverloadTime += seconds
            state.damage += (torque / car.gearbox.torqueLimit - 1) * GEARBOX_DAMAGE * seconds
        }
        var passed = torque
        if (onGas && torque > car.clutch.torqueLimit && car.removed != Holdup.ClutchSlip) {
            state.slipTime += seconds
            passed = car.clutch.torqueLimit * SLIPPING
        }
        val canHitLimiter = car.drag != null || state.gear == LAST_GEAR
        return if (canHitLimiter && car.rpmAt(state.speed, state.gear) >= car.revLimit) 0.0 else passed
    }

    fun shafts(state: RaceState, push: Double, seconds: Double) {
        val wheelTorque = push * RaceCar.WHEEL_RADIUS
        val axleLoad = wheelTorque / car.axles.torqueLimit
        if (axleLoad > 1) {
            state.axleOverloadTime += seconds
            state.damage += (axleLoad - 1) * SHAFT_DAMAGE * seconds
        }
        val shaftLoad = wheelTorque / car.finalDrive / car.driveshaft.torqueLimit
        if (shaftLoad > 1) {
            state.shaftOverloadTime += seconds
            state.damage += (shaftLoad - 1) * SHAFT_DAMAGE * seconds
        }
    }

    /** Oil sloshes away from the pickup when the car corners harder than the pan allows. */
    fun corner(state: RaceState, corneringG: Double, seconds: Double) {
        if (corneringG <= car.oiling.corneringG) return
        state.oilStarvedTime += seconds
        state.damage += (corneringG / car.oiling.corneringG - 1) * OIL_DAMAGE * seconds + seconds * ANY_STARVING_DAMAGE
    }

    private companion object {
        const val FULL_THROTTLE = 0.5
        const val LAST_GEAR = 4
        const val SLIPPING = 0.97
        const val GEARBOX_DAMAGE = 9
        const val SHAFT_DAMAGE = 35
        const val OIL_DAMAGE = 22
        const val ANY_STARVING_DAMAGE = 0.4
    }
}
