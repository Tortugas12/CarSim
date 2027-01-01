package com.tortugas12.carsim.sim.engine

import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Driveline
import com.tortugas12.carsim.sim.NM_RPM_PER_HP
import com.tortugas12.carsim.sim.catalog.DriveParts

/** An engine point as a chassis dyno reads it, at the wheels and after any clutch slip. */
data class WheelPoint(val engine: EnginePoint, val torque: Double, val clutchSlips: Boolean) {
    val rpm get() = engine.rpm
    val horsepower get() = torque * rpm / NM_RPM_PER_HP
}

data class DynoPull(val points: List<WheelPoint>) {
    /** maxBy keeps the first of equals, as the original did. */
    val peakPower = points.maxBy { it.horsepower }
    val peakTorque = points.maxBy { it.torque }
}

object Dyno {
    private const val START_RPM = 1800

    /** A full sweep from 1,800 rpm to the rev limit. */
    fun pull(build: Build, coolant: Double = Conditions.WARM): DynoPull {
        val clutch = build[DriveParts.clutch].torqueLimit
        val efficiency = Driveline.efficiency(build)
        val points = EngineModel(build).curve(coolant = coolant).filter { it.rpm >= START_RPM }
        return DynoPull(
            points.map { WheelPoint(it, minOf(it.torque, clutch) * efficiency, clutchSlips = it.torque > clutch) },
        )
    }
}
