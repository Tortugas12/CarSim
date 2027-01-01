package com.tortugas12.carsim.game.garage

import com.tortugas12.carsim.game.roundToTens
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.engine.EnginePoint

/** How an engine can die. */
enum class Failure(val title: String, val story: String) {
    HeadGasket(
        "The head gasket let go",
        "Boost pushed the head off its seat, coolant got in, and that was that.",
    ),
    Rod("A rod left the building", "Torque beat the connecting rod. It exited through the side of the block."),
    MeltedPiston("Melted a piston", "Knock hammered the piston until it gave up."),
    BurnedPiston("Burned a piston", "It ran lean under boost and torched the crown."),
    Bearings("The bearings are glitter now", "Heat and wear finished the bottom end."),
    ;

    companion object {
        private const val DEADLY_KNOCK = 0.8
        private const val DEADLY_LAMBDA = 0.95

        /** Works out what gave way from the engine's last moment. Null means it was simply worn out. */
        fun at(point: EnginePoint?) = when {
            point == null -> Bearings
            point.headLift > 1 && point.headLift > point.bottomEndLoad -> HeadGasket
            point.bottomEndLoad > 1 -> Rod
            point.knock > DEADLY_KNOCK -> MeltedPiston
            point.lambda > DEADLY_LAMBDA -> BurnedPiston
            else -> Bearings
        }
    }
}

/** Rebuilding a dead engine and freshening a worn one. Dot runs a tab, so money can go below zero. */
object Repairs {
    private const val LABOR = 250
    private const val SHARE_OF_PARTS = 0.15
    private const val DOLLARS_PER_PERCENT = 5

    fun rebuildCost(car: CarSlot): Int {
        val internals = listOf(BlockParts.pistons, BlockParts.rods, BlockParts.crank, BlockParts.gasket)
        return LABOR + roundToTens(internals.sumOf { car.build.partIn(it).price } * SHARE_OF_PARTS)
    }

    fun freshenCost(car: CarSlot) = roundToTens(car.wear * DOLLARS_PER_PERCENT)

    fun rebuild(car: CarSlot, isCareer: Boolean) =
        car.copy(wear = 0.0, money = car.money - if (isCareer) rebuildCost(car) else 0)

    fun freshen(car: CarSlot, isCareer: Boolean) = when {
        !isCareer -> car.copy(wear = 0.0)
        car.money < freshenCost(car) -> car
        else -> car.copy(wear = 0.0, money = car.money - freshenCost(car))
    }
}
