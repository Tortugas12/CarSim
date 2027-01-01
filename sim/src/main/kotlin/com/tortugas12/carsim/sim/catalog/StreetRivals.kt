package com.tortugas12.carsim.sim.catalog

import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Setting

/** The first four rivals, in cars you could build in a driveway. */
object StreetRivals {
    val dave = Rival(
        id = "dave",
        name = "Dial-Up Dave",
        car = "Beige hatch, one hubcap",
        track = Tracks.strip,
        driver = 0.95,
        purse = 500,
        lines = RivalLines(
            before = "I live-stream all my races. Eleven viewers. Nine are my mom.",
            whenTheyLose = "Chat, he CLEARLY had more tires than me.",
            whenTheyWin = "Clip it! CLIP IT! Mom, are you seeing this?",
        ),
        build = Build().withParts(
            AirParts.induction to 1, FuelParts.ignition to 3,
        ),
    )
    val carl = Rival(
        id = "carl",
        name = "Coupon Carl",
        car = "Every part was on sale",
        track = Tracks.canyon,
        driver = 0.95,
        purse = 800,
        lines = RivalLines(
            before = "These brake pads were buy one, get one. I bought one.",
            whenTheyLose = "I would like to return this race.",
            whenTheyWin = "And I got here using only discount parts!",
        ),
        build = Build().withParts(
            AirParts.induction to 1, AirParts.exhaust to 1, FuelParts.ignition to 3, ChassisParts.tires to 5,
            ChassisParts.brakes to 2, ChassisParts.weight to 1,
        ),
    )
    val linda = Rival(
        id = "linda",
        name = "Launch Control Linda",
        car = "Purple coupe, no muffler, no regrets",
        track = Tracks.strip,
        driver = 0.98,
        purse = 1400,
        lines = RivalLines(
            before = "I have practiced my launch in this parking lot since 2009.",
            whenTheyLose = "Fine. Best of three hundred.",
            whenTheyWin = "That launch was for my ex-husband.",
        ),
        build = Build().withParts(
            AirParts.induction to 2, AirParts.boostControl to 1, AirParts.exhaustManifold to 1, AirParts.exhaust to 1,
            FuelParts.injectors to 1, FuelParts.pump to 1, FuelParts.fuel to 3, FuelParts.ignition to 1,
            FuelParts.ecu to 1, FuelParts.radiator to 1, DriveParts.clutch to 1, DriveParts.differential to 2,
            ChassisParts.tires to 1,
        ).tuned(
            Setting.Boost to 8.0, Setting.Mixture to 11.8, Setting.Timing to -2.0,
        ),
    )
    val deb = Rival(
        id = "deb",
        name = "Downforce Deb",
        car = "Small wagon, enormous wing",
        track = Tracks.ring,
        driver = 0.965,
        purse = 2000,
        lines = RivalLines(
            before = "The wing is load-bearing. Emotionally.",
            whenTheyLose = "You had more power. I had more wing. Somehow you won.",
            whenTheyWin = "Physics says hello.",
        ),
        build = Build().withParts(
            BlockParts.pistons to 3, BlockParts.rods to 3, BlockParts.oiling to 1, TopEndParts.cams to 1,
            TopEndParts.springs to 1, TopEndParts.head to 1, AirParts.induction to 1, AirParts.manifold to 1,
            AirParts.exhaustManifold to 1, AirParts.exhaust to 1, FuelParts.fuel to 3, FuelParts.ignition to 3,
            FuelParts.ecu to 1, FuelParts.radiator to 1, DriveParts.gearbox to 1, DriveParts.differential to 1,
            ChassisParts.tires to 1, ChassisParts.dampers to 1, ChassisParts.swayBars to 2,
            ChassisParts.alignment to 2, ChassisParts.brakes to 2, ChassisParts.weight to 2, ChassisParts.aero to 2,
        ).tuned(
            Setting.RevLimit to 7200.0, Setting.FinalDrive to 4.3, Setting.SpringFront to 50.0,
            Setting.SpringRear to 55.0, Setting.BarFront to 20.0, Setting.BarRear to 22.0,
            Setting.HeightFront to -25.0, Setting.HeightRear to -20.0, Setting.DampingFront to 65.0,
            Setting.DampingRear to 65.0, Setting.CamberFront to -2.6, Setting.CamberRear to -1.6,
            Setting.Caster to 6.0,
        ),
    )
}
