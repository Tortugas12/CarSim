package com.tortugas12.carsim.sim.catalog

import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Setting

/** A ready-made car for the sandbox. */
data class Preset(val id: String, val name: String, val description: String, val build: Build)

object Presets {
    val stock = Preset(
        "stock", "As found", "Tired, honest and slow",
        Build(),
    )
    val na = Preset(
        "na", "High-revving NA", "Compression, cams and corners",
        Build().withParts(
            BlockParts.pistons to 2, BlockParts.rods to 1, BlockParts.crank to 1, BlockParts.oiling to 1,
            TopEndParts.cams to 2, TopEndParts.camGears to 1, TopEndParts.springs to 3, TopEndParts.head to 1,
            AirParts.induction to 5, AirParts.manifold to 1, AirParts.throttle to 1, AirParts.exhaustManifold to 2,
            AirParts.exhaust to 1, FuelParts.injectors to 1, FuelParts.pump to 1, FuelParts.fuel to 1,
            FuelParts.ignition to 1, FuelParts.ecu to 2, FuelParts.radiator to 1, DriveParts.clutch to 1,
            DriveParts.flywheel to 1, DriveParts.gearbox to 2, DriveParts.differential to 1, ChassisParts.tires to 1,
            ChassisParts.dampers to 1, ChassisParts.swayBars to 2, ChassisParts.alignment to 2,
            ChassisParts.brakes to 1, ChassisParts.weight to 1,
        ).tuned(
            Setting.Timing to 3.0, Setting.RevLimit to 7800.0, Setting.FinalDrive to 4.6, Setting.SpringFront to 60.0,
            Setting.SpringRear to 65.0, Setting.BarFront to 20.0, Setting.BarRear to 22.0,
            Setting.HeightFront to -25.0, Setting.HeightRear to -25.0, Setting.DampingFront to 68.0,
            Setting.DampingRear to 68.0, Setting.CamberFront to -3.0, Setting.CamberRear to -1.8,
            Setting.Caster to 6.5, Setting.LaunchRpm to 4200.0,
        ),
    )
    val street = Preset(
        "street", "Street turbo", "A sensible first boost build",
        Build().withParts(
            BlockParts.pistons to 1, BlockParts.rods to 1, BlockParts.gasket to 1, TopEndParts.cams to 1,
            TopEndParts.springs to 1, AirParts.induction to 3, AirParts.throttle to 1, AirParts.boostControl to 1,
            AirParts.intercooler to 1, AirParts.exhaustManifold to 1, AirParts.exhaust to 2, FuelParts.injectors to 3,
            FuelParts.pump to 1, FuelParts.fuel to 1, FuelParts.ignition to 1, FuelParts.ecu to 1,
            FuelParts.radiator to 1, DriveParts.clutch to 1, DriveParts.gearbox to 1, DriveParts.differential to 1,
            ChassisParts.tires to 1, ChassisParts.dampers to 1, ChassisParts.swayBars to 2,
            ChassisParts.alignment to 2, ChassisParts.brakes to 2,
        ).tuned(
            Setting.Boost to 12.0, Setting.Mixture to 11.8, Setting.RevLimit to 7100.0, Setting.FinalDrive to 3.7,
            Setting.SpringFront to 50.0, Setting.SpringRear to 55.0, Setting.BarFront to 20.0,
            Setting.BarRear to 22.0, Setting.HeightFront to -25.0, Setting.HeightRear to -20.0,
            Setting.DampingFront to 65.0, Setting.DampingRear to 65.0, Setting.CamberFront to -2.6,
            Setting.CamberRear to -1.6, Setting.Caster to 6.0,
        ),
    )
    val big = Preset(
        "big", "Big money", "The best of everything on E85",
        Build().withParts(
            BlockParts.pistons to 4, BlockParts.rods to 2, BlockParts.crank to 3, BlockParts.oiling to 2,
            BlockParts.gasket to 2, TopEndParts.cams to 4, TopEndParts.camGears to 1, TopEndParts.springs to 2,
            TopEndParts.head to 2, AirParts.induction to 8, AirParts.manifold to 3, AirParts.throttle to 2,
            AirParts.boostControl to 2, AirParts.intercooler to 3, AirParts.exhaustManifold to 2,
            AirParts.exhaust to 3, FuelParts.injectors to 4, FuelParts.pump to 3, FuelParts.fuel to 2,
            FuelParts.ignition to 2, FuelParts.ecu to 3, FuelParts.radiator to 3, DriveParts.clutch to 3,
            DriveParts.flywheel to 1, DriveParts.gearbox to 3, DriveParts.driveshaft to 2, DriveParts.axles to 3,
            DriveParts.differential to 3, ChassisParts.tires to 4, ChassisParts.dampers to 3,
            ChassisParts.swayBars to 3, ChassisParts.alignment to 3, ChassisParts.brakes to 3,
            ChassisParts.weight to 3, ChassisParts.aero to 2,
        ).tuned(
            Setting.Boost to 28.0, Setting.Mixture to 11.8, Setting.RevLimit to 8400.0, Setting.FinalDrive to 3.2,
            Setting.SpringFront to 85.0, Setting.SpringRear to 95.0, Setting.BarFront to 22.0,
            Setting.BarRear to 26.0, Setting.HeightFront to -30.0, Setting.HeightRear to -28.0,
            Setting.DampingFront to 68.0, Setting.DampingRear to 68.0, Setting.CamberFront to -3.4,
            Setting.CamberRear to -2.3, Setting.Caster to 7.0, Setting.LaunchRpm to 5000.0,
        ),
    )
    val bomb = Preset(
        "bomb", "Ticking bomb", "Every mistake at once. Try it.",
        Build().withParts(
            TopEndParts.cams to 1, AirParts.induction to 3, AirParts.boostControl to 1, AirParts.exhaust to 1,
            FuelParts.ecu to 1,
        ).tuned(
            Setting.Boost to 15.0, Setting.Mixture to 13.5, Setting.Timing to 5.0, Setting.RevLimit to 7000.0,
        ),
    )

    val all = listOf(stock, na, street, big, bomb)
}
