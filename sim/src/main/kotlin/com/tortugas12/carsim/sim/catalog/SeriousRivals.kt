package com.tortugas12.carsim.sim.catalog

import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Setting

/** The last four rivals, in properly built cars. */
object SeriousRivals {
    val vinnie = Rival(
        id = "vinnie",
        name = "Vinnie Valet",
        car = "Pearl white, still has the dealer plate",
        track = Tracks.harbor,
        driver = 0.965,
        purse = 3000,
        lines = RivalLines(
            before = "Your uncle owes me eleven grand and one apology.",
            whenTheyLose = "This changes nothing. I am still wearing linen.",
            whenTheyWin = "Add it to the tab, kid.",
        ),
        build = Build().withParts(
            BlockParts.pistons to 1, BlockParts.rods to 1, BlockParts.gasket to 1, AirParts.induction to 3,
            AirParts.throttle to 1, AirParts.boostControl to 1, AirParts.intercooler to 1,
            AirParts.exhaustManifold to 1, AirParts.exhaust to 2, FuelParts.injectors to 3, FuelParts.pump to 1,
            FuelParts.fuel to 1, FuelParts.ignition to 1, FuelParts.ecu to 1, FuelParts.radiator to 1,
            DriveParts.clutch to 1, DriveParts.gearbox to 1, DriveParts.differential to 1, ChassisParts.tires to 1,
            ChassisParts.dampers to 1, ChassisParts.swayBars to 2, ChassisParts.alignment to 2,
            ChassisParts.brakes to 2,
        ).tuned(
            Setting.Boost to 11.0, Setting.Mixture to 11.8, Setting.RevLimit to 6600.0, Setting.FinalDrive to 3.7,
            Setting.SpringFront to 50.0, Setting.SpringRear to 55.0, Setting.BarFront to 20.0,
            Setting.BarRear to 22.0, Setting.HeightFront to -25.0, Setting.HeightRear to -20.0,
            Setting.DampingFront to 65.0, Setting.DampingRear to 65.0, Setting.CamberFront to -2.6,
            Setting.CamberRear to -1.6, Setting.Caster to 6.0,
        ),
    )
    val nates = Rival(
        id = "nates",
        name = "Nate and Also Nate",
        car = "Two drivers, one steering wheel",
        track = Tracks.half,
        driver = 0.96,
        purse = 4200,
        lines = RivalLines(
            before = "He steers. I shift. We do not talk during.",
            whenTheyLose = "This is your fault, Nate. No, YOUR fault, Nate.",
            whenTheyWin = "Nate! We did it, Nate!",
        ),
        build = Build().withParts(
            BlockParts.pistons to 1, BlockParts.rods to 1, BlockParts.crank to 1, BlockParts.gasket to 1,
            TopEndParts.cams to 1, TopEndParts.springs to 1, AirParts.induction to 6, AirParts.throttle to 2,
            AirParts.boostControl to 2, AirParts.intercooler to 1, AirParts.exhaustManifold to 1,
            AirParts.exhaust to 2, FuelParts.injectors to 2, FuelParts.pump to 2, FuelParts.fuel to 1,
            FuelParts.ignition to 2, FuelParts.ecu to 2, FuelParts.radiator to 1, DriveParts.clutch to 2,
            DriveParts.gearbox to 1, DriveParts.differential to 1, ChassisParts.tires to 3, ChassisParts.dampers to 1,
            ChassisParts.swayBars to 2, ChassisParts.alignment to 2, ChassisParts.brakes to 2,
        ).tuned(
            Setting.Boost to 14.0, Setting.Mixture to 11.8, Setting.Timing to -1.0, Setting.RevLimit to 7400.0,
            Setting.FinalDrive to 3.3, Setting.SpringFront to 50.0, Setting.SpringRear to 55.0,
            Setting.BarFront to 20.0, Setting.BarRear to 22.0, Setting.HeightFront to -25.0,
            Setting.HeightRear to -20.0, Setting.DampingFront to 65.0, Setting.DampingRear to 65.0,
            Setting.CamberFront to -2.6, Setting.CamberRear to -1.6, Setting.Caster to 6.0,
            Setting.LaunchRpm to 4500.0,
        ),
    )
    val prof = Rival(
        id = "prof",
        name = "Professor Understeer",
        car = "Immaculate notes, terrible front tires",
        track = Tracks.canyon,
        driver = 0.95,
        purse = 5500,
        lines = RivalLines(
            before = "I have published four papers on why I will win.",
            whenTheyLose = "Fascinating. I shall need a fifth paper.",
            whenTheyWin = "As predicted in section two.",
        ),
        build = Build().withParts(
            BlockParts.pistons to 5, BlockParts.rods to 2, BlockParts.crank to 1, BlockParts.oiling to 2,
            TopEndParts.cams to 2, TopEndParts.camGears to 1, TopEndParts.springs to 3, TopEndParts.head to 2,
            AirParts.induction to 5, AirParts.manifold to 1, AirParts.throttle to 1, AirParts.exhaustManifold to 2,
            AirParts.exhaust to 1, FuelParts.injectors to 3, FuelParts.pump to 1, FuelParts.fuel to 2,
            FuelParts.ignition to 1, FuelParts.ecu to 2, FuelParts.radiator to 1, DriveParts.clutch to 1,
            DriveParts.flywheel to 1, DriveParts.gearbox to 2, DriveParts.differential to 1, ChassisParts.tires to 2,
            ChassisParts.dampers to 1, ChassisParts.swayBars to 2, ChassisParts.alignment to 2,
            ChassisParts.brakes to 1, ChassisParts.weight to 2, ChassisParts.aero to 1,
        ).tuned(
            Setting.Timing to 3.0, Setting.RevLimit to 7900.0, Setting.FinalDrive to 4.6, Setting.SpringFront to 65.0,
            Setting.SpringRear to 75.0, Setting.BarFront to 20.0, Setting.BarRear to 28.0,
            Setting.HeightFront to -25.0, Setting.HeightRear to -25.0, Setting.DampingFront to 68.0,
            Setting.DampingRear to 68.0, Setting.CamberFront to -3.2, Setting.CamberRear to -1.8,
            Setting.Caster to 6.5, Setting.LaunchRpm to 4200.0,
        ),
    )
    val mother = Rival(
        id = "mother",
        name = "Vinnie's mother",
        car = "Black sedan. Nobody has seen inside.",
        track = Tracks.harbor,
        driver = 0.945,
        purse = 9000,
        lines = RivalLines(
            before = "You have been feeding my son? Good. Now get in the car.",
            whenTheyLose = "You drive like your uncle. He left something with me. It is red.",
            whenTheyWin = "Eat something, then try again.",
        ),
        build = Build().withParts(
            BlockParts.pistons to 4, BlockParts.rods to 2, BlockParts.crank to 2, BlockParts.oiling to 1,
            BlockParts.gasket to 2, TopEndParts.cams to 4, TopEndParts.camGears to 1, TopEndParts.springs to 2,
            TopEndParts.head to 2, AirParts.induction to 7, AirParts.manifold to 3, AirParts.throttle to 2,
            AirParts.boostControl to 2, AirParts.intercooler to 2, AirParts.exhaustManifold to 2,
            AirParts.exhaust to 2, FuelParts.injectors to 4, FuelParts.pump to 3, FuelParts.fuel to 2,
            FuelParts.ignition to 2, FuelParts.ecu to 3, FuelParts.radiator to 3, DriveParts.clutch to 3,
            DriveParts.flywheel to 1, DriveParts.gearbox to 2, DriveParts.driveshaft to 2, DriveParts.axles to 3,
            DriveParts.differential to 3, ChassisParts.tires to 2, ChassisParts.dampers to 1,
            ChassisParts.swayBars to 3, ChassisParts.alignment to 3, ChassisParts.brakes to 1,
            ChassisParts.weight to 2, ChassisParts.aero to 1,
        ).tuned(
            Setting.Boost to 18.0, Setting.Mixture to 11.8, Setting.RevLimit to 7600.0, Setting.FinalDrive to 3.5,
            Setting.SpringFront to 65.0, Setting.SpringRear to 72.0, Setting.BarFront to 20.0,
            Setting.BarRear to 22.0, Setting.HeightFront to -25.0, Setting.HeightRear to -20.0,
            Setting.DampingFront to 65.0, Setting.DampingRear to 65.0, Setting.CamberFront to -3.2,
            Setting.CamberRear to -2.0, Setting.Caster to 6.0, Setting.LaunchRpm to 5000.0,
        ),
    )
}
