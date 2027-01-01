package com.tortugas12.carsim.sim.catalog

import com.tortugas12.carsim.sim.EngineComputer
import com.tortugas12.carsim.sim.Fuel
import com.tortugas12.carsim.sim.FuelPump
import com.tortugas12.carsim.sim.Ignition
import com.tortugas12.carsim.sim.Injectors
import com.tortugas12.carsim.sim.PartOption
import com.tortugas12.carsim.sim.Radiator
import com.tortugas12.carsim.sim.category

/** Fuel, spark, control and cooling. Add new options at the end of a list, never in between. */
object FuelParts {
    val injectors = category(
        "injectors", "Injectors",
        PartOption(
            "270 cc", 0, "Fine for stock power", "runs lean with boost",
            Injectors(ccPerMinute = 270.0),
        ),
        PartOption(
            "550 cc", 260, "Feeds a street turbo", "short of fuel on E85",
            Injectors(ccPerMinute = 550.0),
        ),
        PartOption(
            "1,000 cc", 620, "Feeds a big turbo", "rougher idle",
            Injectors(ccPerMinute = 1000.0),
        ),
        PartOption(
            "750 cc", 420, "Headroom for a healthy street build", "E85 eats the headroom",
            Injectors(ccPerMinute = 750.0),
        ),
        PartOption(
            "1,650 cc", 1150, "Feeds anything, on any fuel", "needs a pump to match",
            Injectors(ccPerMinute = 1650.0),
        ),
    )

    val pump = category(
        "pump", "Fuel pump",
        PartOption(
            "Stock", 0, "Quiet", "gives up near 230 hp",
            FuelPump(gramsPerSecond = 18.0),
        ),
        PartOption(
            "255 L/h", 160, "Good to about 450 hp on gasoline", "E85 needs more",
            FuelPump(gramsPerSecond = 37.0),
        ),
        PartOption(
            "340 L/h", 320, "Good to about 600 hp on gasoline", "noisy",
            FuelPump(gramsPerSecond = 52.0),
        ),
        PartOption(
            "Twin pumps and surge tank", 780, "More fuel than you can burn", "smells like a race car",
            FuelPump(gramsPerSecond = 115.0, kg = 7.0),
        ),
    )

    val fuel = category(
        "fuel", "Fuel",
        PartOption(
            "91 pump", 0, "Easy to find", "knocks first",
            Fuel(octane = 6.0, stoich = 14.7, density = 0.74),
        ),
        PartOption(
            "100 race", 350, "More timing and boost", "smells expensive, is",
            Fuel(octane = 11.0, stoich = 14.7, density = 0.74),
        ),
        PartOption(
            "E85 conversion", 450, "Excellent knock resistance", "needs about 45% more fuel flow",
            Fuel(octane = 17.0, stoich = 9.8, density = 0.78, powerBonus = 0.03),
        ),
        PartOption(
            "93 pump", 60, "A bit more margin", "only a bit",
            Fuel(octane = 7.5, stoich = 14.7, density = 0.74),
        ),
    )

    val ignition = category(
        "ignition", "Ignition",
        PartOption(
            "Worn plugs and cap", 0, "It mostly works", "misses at high rpm",
            Ignition(strength = 0.83),
        ),
        PartOption(
            "Cold plugs, coil packs", 240, "Clean spark on moderate boost", "can blow out at high boost",
            Ignition(strength = 1.95),
        ),
        PartOption(
            "CDI system", 620, "Lights any mixture", "overkill on a stock engine",
            Ignition(strength = 4.5),
        ),
        PartOption(
            "Fresh plugs and cap", 45, "All four cylinders, every time", "blows out under boost",
            Ignition(strength = 1.5),
        ),
    )

    val ecu = category(
        "ecu", "Engine computer",
        PartOption(
            "Stock ECU", 0, "Safe map", "fuel, timing and rev limit are all locked",
            EngineComputer(rpmLimit = 6500.0, timingRange = 0.0, mixtures = 12.8..12.8),
        ),
        PartOption(
            "Piggyback", 380, "Unlocks fuel, timing and up to 7,400 rpm", "one setting for the whole range",
            EngineComputer(rpmLimit = 7400.0, timingRange = 6.0, mixtures = 11.4..13.8),
        ),
        PartOption(
            "Standalone", 1500, "Full control, with separate mid and top maps",
            "will let you do anything, including stupid things",
            EngineComputer(rpmLimit = 10000.0, timingRange = 14.0, mixtures = 10.5..14.7, zones = true),
        ),
        PartOption(
            "Standalone with knock control", 3200, "Pulls timing by itself when it hears knock",
            "hides problems until it cannot",
            EngineComputer(
                rpmLimit = 10000.0,
                timingRange = 14.0,
                mixtures = 10.5..14.7,
                zones = true,
                knockControl = true,
            ),
        ),
    )

    val radiator = category(
        "cooling", "Radiator",
        PartOption(
            "Tired radiator", 0, "No extra weight", "heat builds on long pulls",
            Radiator(capacity = 1.0),
        ),
        PartOption(
            "Aluminum radiator", 280, "Steady on track", "slight weight",
            Radiator(capacity = 1.9, kg = 4.0),
        ),
        PartOption(
            "Radiator and oil cooler", 560, "Survives big power", "nose weight",
            Radiator(capacity = 3.0, kg = 11.0),
        ),
        PartOption(
            "Ducted race package", 1200, "Flat temperatures all day", "a little more drag",
            Radiator(capacity = 4.6, kg = 13.0, airDrag = 0.015),
        ),
    )
}
