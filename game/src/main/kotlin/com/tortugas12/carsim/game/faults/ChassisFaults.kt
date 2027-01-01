package com.tortugas12.carsim.game.faults

import com.tortugas12.carsim.game.decimals
import com.tortugas12.carsim.game.plain
import com.tortugas12.carsim.game.withCommas
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.catalog.DriveParts
import com.tortugas12.carsim.sim.catalog.Tracks
import com.tortugas12.carsim.sim.chassis.Chassis
import com.tortugas12.carsim.sim.race.Races

/** Faults that need the whole car: shifting, launching and cornering. */
internal class ChassisFaults(private val checkup: Checkup) {
    private val launch by lazy { Races.run(checkup.build, Tracks.strip) }

    fun find() = listOfNotNull(gearbox(), axles(), driveshaft(), oilStarvation())

    private fun gearbox(): FoundFault? {
        val limit = checkup[DriveParts.gearbox].torqueLimit
        if (checkup.most { it.torque } <= limit) return null
        return FoundFault(
            Fault.GearboxOverload,
            "Crunches on shifts under full power",
            "The gearbox is rated for ${plain(limit)} Nm. Every race is wearing it out.",
            listOf(DriveParts.gearbox),
        )
    }

    private fun axles(): FoundFault? {
        if (launch.axleOverloadTime <= 0) return null
        return FoundFault(
            Fault.AxleOverload,
            "Clunks and twists on a hard launch",
            "The axles are rated for ${withCommas(checkup[DriveParts.axles].torqueLimit)} Nm at the wheels. " +
                "Grip and gearing now send more than that.",
            listOf(DriveParts.axles),
            hurtsEngine = true,
        )
    }

    private fun driveshaft(): FoundFault? {
        if (launch.shaftOverloadTime <= 0) return null
        return FoundFault(
            Fault.DriveshaftOverload,
            "Shudders under full power in low gears",
            "The driveshaft is rated for ${withCommas(checkup[DriveParts.driveshaft].torqueLimit)} Nm after the " +
                "gearbox, and you are past it.",
            listOf(DriveParts.driveshaft),
            hurtsEngine = true,
        )
    }

    private fun oilStarvation(): FoundFault? {
        val corneringG = Chassis.of(checkup.build).corneringG
        val covered = checkup[BlockParts.oiling].corneringG
        if (corneringG <= covered) return null
        return FoundFault(
            Fault.OilStarvation,
            "Oil light flickers in long corners",
            "The car holds ${decimals(corneringG, 2)} g, and the pan only covers the pickup to ${plain(covered)} g. " +
                "More grip made this problem.",
            listOf(BlockParts.oiling),
            hurtsEngine = true,
        )
    }
}
