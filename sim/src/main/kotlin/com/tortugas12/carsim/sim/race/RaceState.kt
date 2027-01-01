package com.tortugas12.carsim.sim.race

import com.tortugas12.carsim.sim.clamp

/** How hard the driver is asked to push. */
enum class Pace(val driver: Double, val earlyShift: Double, val heat: Double) {
    Push(0.03, 60.0, 1.12),
    Steady(0.0, 60.0, 1.0),
    Save(-0.05, 700.0, 0.85),
}

/** A car part way through a race. It changes with every step. Distances are metres, and speeds metres a second. */
class RaceState(car: RaceCar) {
    var time = 0.0
    var distance = 0.0
    var speed = 0.0
    var acceleration = 0.0
    var gear = 0
    var rpm = START_RPM
    var throttle = 1.0
    var isBraking = false
    var isFinished = false

    /** Seconds left in the current shift. */
    var shiftWait = 0.0
    var shifts = 0

    /** Share of boost built, 0 to 1. */
    var spool = spoolAtLine(car.launchRpm)
    var coolant = START_COOLANT
    var brakeHeat = 0.0
    var nitrousLeft = car.nitrous.seconds
    var nitrousOn = false
    var isSpinning = false

    /** Engine and driveline damage so far. */
    var damage = 0.0

    /** Seconds spent doing things that cost time or break parts. */
    var spinTime = 0.0
    var slipTime = 0.0
    var limiterTime = 0.0
    var oilStarvedTime = 0.0
    var gearboxOverloadTime = 0.0
    var axleOverloadTime = 0.0
    var shaftOverloadTime = 0.0

    /** How the line was left: the rpm held, the share of push kept, and the share of grip kept. */
    var launchRpm = car.launchRpm
    var launchPush = 1.0
    var launchGrip = 1.0
    internal var limiterTimeSeen = 0.0

    companion object {
        private const val START_RPM = 3500.0
        private const val START_COOLANT = 90.0
        private const val SPOOL_START_RPM = 2200
        private const val SPOOL_RANGE_RPM = 5000
        private const val LEAST_SPOOL = 0.1
        private const val MOST_SPOOL = 0.85

        /** How much boost the turbo builds while holding [rpm] at the line. */
        fun spoolAtLine(rpm: Double) =
            clamp(LEAST_SPOOL + (rpm - SPOOL_START_RPM) / SPOOL_RANGE_RPM, LEAST_SPOOL, MOST_SPOOL)
    }
}
