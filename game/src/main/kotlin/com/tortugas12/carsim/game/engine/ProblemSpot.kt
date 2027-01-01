package com.tortugas12.carsim.game.engine

import com.tortugas12.carsim.game.faults.Fault
import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.catalog.DriveParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.catalog.TopEndParts

/** A problem the player can see right now, and where to point. Without a [part], point at [cylinder]. */
data class ProblemSpot(val fault: Fault, val part: Category<*>? = null, val cylinder: Int = 0)

/** The most urgent problem on show, or null if there is nothing to point at. */
fun EngineRoom.problemInSight(): ProblemSpot? {
    val demo = demonstration
    return when {
        engine.isBroken -> null
        demo?.fault == Fault.Misfire -> missedCylinder()
        demo != null -> ProblemSpot(demo.fault, placeOf(demo.fault), cylinders.lastMissed)
        else -> mechanicalProblem() ?: runningProblem()
    }
}

private fun EngineRoom.missedCylinder() =
    if (cylinders.pointFor > 0) ProblemSpot(Fault.Misfire, cylinder = cylinders.lastMissed) else null

/** Problems that are breaking something. */
private fun EngineRoom.mechanicalProblem(): ProblemSpot? {
    val warnings = engine.warnings
    return when {
        warnings.isOverloaded -> Fault.Overloaded
        warnings.isGasketLifting -> Fault.GasketLeak
        warnings.knock > AUDIBLE_KNOCK -> Fault.Knock
        warnings.isLean -> Fault.RunningLean
        warnings.isHot -> Fault.Overheating
        else -> null
    }?.let { ProblemSpot(it, placeOf(it), cylinders.lastMissed) }
}

/** Problems that only cost power. */
private fun EngineRoom.runningProblem(): ProblemSpot? {
    val isHard = engine.isWorkingHard()
    return when {
        isHard && cylinders.pointFor > 0 -> missedCylinder()
        engine.warnings.isClutchSlipping -> ProblemSpot(Fault.ClutchSlip, DriveParts.clutch)
        isHard && engine.point.valveFloat > 0 -> ProblemSpot(Fault.ValveFloat, TopEndParts.springs)
        else -> null
    }
}

private fun EngineRoom.placeOf(fault: Fault): Category<*>? = when (fault) {
    Fault.Overloaded -> engine.point.weakestPart
    Fault.GasketLeak -> BlockParts.gasket
    Fault.Overheating -> FuelParts.radiator
    Fault.ClutchSlip -> DriveParts.clutch
    Fault.ValveFloat -> TopEndParts.springs
    else -> null
}

/** Parts to light up in red, because they are failing now. */
fun EngineRoom.failingParts(): Set<Category<*>> {
    val warnings = engine.warnings
    return listOfNotNull(
        engine.point.weakestPart.takeIf { warnings.isOverloaded },
        BlockParts.gasket.takeIf { warnings.isGasketLifting },
        TopEndParts.springs.takeIf { warnings.valveFloat > VISIBLE_FLOAT && engine.isWorkingHard() },
        DriveParts.clutch.takeIf { warnings.isClutchSlipping },
        FuelParts.radiator.takeIf { warnings.isHot },
    ).toSet()
}

private const val VISIBLE_FLOAT = 0.05
