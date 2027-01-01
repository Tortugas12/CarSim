package com.tortugas12.carsim.sim

import com.tortugas12.carsim.sim.catalog.DriveParts

/** Where power is lost between the crank and the road. */
object Driveline {
    private const val HUBS_AND_TIRES = 0.955

    /** The share of power that each part passes on, in the order power reaches it. The last is hubs and tires. */
    data class Share(val category: Category<PartSpec>?, val efficiency: Double)

    fun shares(build: Build) = listOf(
        Share(DriveParts.gearbox, build[DriveParts.gearbox].efficiency),
        Share(DriveParts.driveshaft, build[DriveParts.driveshaft].efficiency),
        Share(DriveParts.differential, build[DriveParts.differential].efficiency),
        Share(DriveParts.axles, build[DriveParts.axles].efficiency),
        Share(null, HUBS_AND_TIRES),
    )

    /** The share of crank power that reaches the road. */
    fun efficiency(build: Build) = shares(build).fold(1.0) { total, share -> total * share.efficiency }
}
