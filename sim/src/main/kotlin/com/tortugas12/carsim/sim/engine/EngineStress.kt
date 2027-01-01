package com.tortugas12.carsim.sim.engine

import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.sim.PartSpec
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.square

private const val RPM_LOAD = 0.98
private const val SAME = 1e-6

private const val SAFE_KNOCK = 0.8
private const val KNOCK_DAMAGE = 1.5
private const val BOTTOM_END_DAMAGE = 45
private const val HEAD_LIFT_DAMAGE = 40
private const val LEAN_BOOST_PSI = 3
private const val LEAN_LAMBDA = 0.95
private const val LEAN_DAMAGE = 60
private const val HOT_COOLANT = 115
private const val HEAT_DAMAGE = 0.8
private const val VALVE_FLOAT_DAMAGE = 6

internal class BottomEnd(val load: Double, val weakest: Category<PartSpec>)

/** Compares what the engine makes with what its parts can take. */
internal class EngineStress(build: Build) {
    private val pistons = build[BlockParts.pistons]
    private val rods = build[BlockParts.rods]
    private val crank = build[BlockParts.crank]
    private val gasketPsi = build[BlockParts.gasket].maxPsi
    private val boosted = build[AirParts.induction].makesBoost

    fun bottomEnd(rpm: Double, torque: Double): BottomEnd {
        val crankLoad = maxOf(torque / crank.torqueLimit, square(rpm / crank.rpmLimit) * RPM_LOAD)
        val pistonLoad = torque / pistons.torqueLimit
        val rodLoad = maxOf(torque / rods.torqueLimit, square(rpm / rods.rpmLimit) * RPM_LOAD)
        val load = maxOf(crankLoad, pistonLoad, rodLoad)
        val weakest = when {
            crankLoad >= load - SAME -> BlockParts.crank
            pistonLoad >= load - SAME -> BlockParts.pistons
            else -> BlockParts.rods
        }
        return BottomEnd(load, weakest)
    }

    fun headLift(psi: Double) = if (boosted) psi / gasketPsi else 0.0

    /** Damage a second at full load. */
    fun damage(coolant: Double, charge: Charge, lambda: Double, knock: Double, bottomEndLoad: Double): Double {
        val lean = if (charge.boostPsi > LEAN_BOOST_PSI) maxOf(0.0, lambda - LEAN_LAMBDA) * LEAN_DAMAGE else 0.0
        return maxOf(0.0, knock - SAFE_KNOCK) * KNOCK_DAMAGE * pistons.brittleness +
            maxOf(0.0, bottomEndLoad - 1) * BOTTOM_END_DAMAGE +
            maxOf(0.0, headLift(charge.boostPsi) - 1) * HEAD_LIFT_DAMAGE + lean +
            maxOf(0.0, coolant - HOT_COOLANT) * HEAT_DAMAGE + charge.valveFloat * VALVE_FLOAT_DAMAGE
    }
}
