package com.tortugas12.carsim.game.garage

import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.sim.PartSpec
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.catalog.TopEndParts

/** The engine's parts, as the shop groups them. Driveline and chassis parts are sold on their own pages. */
class PartGroup(val title: String, val categories: List<Category<PartSpec>>)

object PartGroups {
    val engine = listOf(
        PartGroup(
            "Block",
            listOf(BlockParts.pistons, BlockParts.rods, BlockParts.crank, BlockParts.oiling, BlockParts.gasket),
        ),
        PartGroup("Head", listOf(TopEndParts.cams, TopEndParts.camGears, TopEndParts.springs, TopEndParts.head)),
        PartGroup(
            "Air and boost",
            listOf(
                AirParts.induction, AirParts.boostControl, AirParts.intercooler,
                AirParts.manifold, AirParts.throttle, AirParts.nitrous,
            ),
        ),
        PartGroup(
            "Fuel and spark",
            listOf(FuelParts.ignition, FuelParts.fuel, FuelParts.injectors, FuelParts.pump, FuelParts.ecu),
        ),
        PartGroup("Exhaust and cooling", listOf(AirParts.exhaustManifold, AirParts.exhaust, FuelParts.radiator)),
    )
}
