package com.tortugas12.carsim.sim.catalog

import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.sim.PartSpec

/** Every category, in the order the original game used. New categories go at the end. */
object Catalog {
    val categories: List<Category<PartSpec>> = listOf(
        BlockParts.pistons,
        BlockParts.rods,
        BlockParts.crank,
        BlockParts.oiling,
        BlockParts.gasket,
        TopEndParts.cams,
        TopEndParts.camGears,
        TopEndParts.springs,
        TopEndParts.head,
        AirParts.induction,
        AirParts.manifold,
        AirParts.throttle,
        AirParts.boostControl,
        AirParts.intercooler,
        AirParts.exhaustManifold,
        AirParts.exhaust,
        AirParts.nitrous,
        FuelParts.injectors,
        FuelParts.pump,
        FuelParts.fuel,
        FuelParts.ignition,
        FuelParts.ecu,
        FuelParts.radiator,
        DriveParts.clutch,
        DriveParts.flywheel,
        DriveParts.gearbox,
        DriveParts.driveshaft,
        DriveParts.axles,
        DriveParts.differential,
        ChassisParts.tires,
        ChassisParts.dampers,
        ChassisParts.swayBars,
        ChassisParts.alignment,
        ChassisParts.brakes,
        ChassisParts.weight,
        ChassisParts.aero,
    )

    private val byId = categories.associateBy { it.id }

    /** Finds a category by its saved name, or null if there is none. */
    fun find(id: String): Category<PartSpec>? = byId[id]
}
