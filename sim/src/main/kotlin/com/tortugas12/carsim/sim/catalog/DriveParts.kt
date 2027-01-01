package com.tortugas12.carsim.sim.catalog

import com.tortugas12.carsim.sim.Axles
import com.tortugas12.carsim.sim.Clutch
import com.tortugas12.carsim.sim.Differential
import com.tortugas12.carsim.sim.Driveshaft
import com.tortugas12.carsim.sim.Flywheel
import com.tortugas12.carsim.sim.Gearbox
import com.tortugas12.carsim.sim.PartOption
import com.tortugas12.carsim.sim.category

/** From the clutch to the wheels. Add new options at the end of a list, never in between. */
object DriveParts {
    val clutch = category(
        "clutch", "Clutch",
        PartOption(
            "Glazed stock", 0, "Easy to drive", "slips past 265 Nm",
            Clutch(torqueLimit = 265.0, shiftSeconds = 0.42),
        ),
        PartOption(
            "Stage 2", 420, "Grips a street turbo", "heavier pedal",
            Clutch(torqueLimit = 460.0, shiftSeconds = 0.32),
        ),
        PartOption(
            "Twin disc", 1100, "Holds big power, fast shifts", "harsh",
            Clutch(torqueLimit = 850.0, shiftSeconds = 0.24),
        ),
        PartOption(
            "Triple disc", 2200, "Holds everything", "on or off, nothing between",
            Clutch(torqueLimit = 1400.0, shiftSeconds = 0.22),
        ),
    )

    val flywheel = category(
        "flywheel", "Flywheel",
        PartOption(
            "Stock 9 kg", 0, "Stores energy for launches", "revs slowly",
            Flywheel(inertia = 0.0),
        ),
        PartOption(
            "Chromoly 5 kg", 290, "Revs and shifts faster", "easier to bog at launch",
            Flywheel(inertia = -0.035, shiftFactor = 0.92, bog = 0.03),
        ),
        PartOption(
            "Aluminum 3 kg", 620, "Snaps up through the gears", "bogs without revs at launch",
            Flywheel(inertia = -0.05, shiftFactor = 0.86, bog = 0.06),
        ),
    )

    val gearbox = category(
        "gearbox", "Gearbox",
        PartOption(
            "Worn 5-speed", 0, "It has gears", "ratios locked, crunches past 380 Nm",
            Gearbox(torqueLimit = 380.0, shiftFactor = 1.0, efficiency = 0.965),
        ),
        PartOption(
            "Rebuilt, choice of final drive", 350, "Unlocks the final drive", "gears still locked",
            Gearbox(torqueLimit = 460.0, shiftFactor = 0.92, efficiency = 0.972, adjustableFinalDrive = true),
        ),
        PartOption(
            "Close-ratio dog box", 2400, "Unlocks every ratio, much faster shifts", "whines constantly",
            Gearbox(
                torqueLimit = 800.0,
                shiftFactor = 0.55,
                efficiency = 0.98,
                adjustableFinalDrive = true,
                adjustableGears = true,
            ),
        ),
        PartOption(
            "Sequential", 6500, "Shifts in a blink", "sounds like a dentist",
            Gearbox(
                torqueLimit = 1500.0,
                shiftFactor = 0.22,
                efficiency = 0.982,
                adjustableFinalDrive = true,
                adjustableGears = true,
            ),
        ),
    )

    val driveshaft = category(
        "shaft", "Driveshaft",
        PartOption(
            "Two-piece steel", 0, "Quiet and cheap", "heavy, with a worn center bearing",
            Driveshaft(efficiency = 0.985, torqueLimit = 900.0),
        ),
        PartOption(
            "One-piece aluminum", 340, "Lighter, with one less joint to lose power in", "more vibration",
            Driveshaft(efficiency = 0.99, torqueLimit = 1400.0, kg = -5.0, inertia = -0.004),
        ),
        PartOption(
            "Carbon fiber", 1150, "Almost no weight to spin up", "hates being scraped on speed bumps",
            Driveshaft(efficiency = 0.993, torqueLimit = 2300.0, kg = -9.0, inertia = -0.007),
        ),
    )

    val axles = category(
        "axles", "Axles",
        PartOption(
            "Tired stock", 0, "They still turn", "torn boots, dry joints, and weak on sticky tires",
            Axles(efficiency = 0.982, torqueLimit = 2900.0),
        ),
        PartOption(
            "Fresh joints and bearings", 160, "Rolls freely again", "no stronger than stock",
            Axles(efficiency = 0.987, torqueLimit = 3100.0),
        ),
        PartOption(
            "Chromoly axles", 780, "Survives hard launches", "slightly heavier",
            Axles(efficiency = 0.988, torqueLimit = 4700.0, kg = 2.0),
        ),
        PartOption(
            "Race axles, low-drag bearings", 1900, "Strongest, and wastes the least", "needs regular service",
            Axles(efficiency = 0.992, torqueLimit = 7500.0, kg = -2.0, inertia = -0.002),
        ),
    )

    val differential = category(
        "diff", "Differential",
        PartOption(
            "Open", 0, "Turns in easily", "spins the inside tire",
            Differential(traction = 0.8, efficiency = 0.965),
        ),
        PartOption(
            "1.5-way limited slip", 900, "Both tires drive", "pushes slightly on entry",
            Differential(traction = 1.0, efficiency = 0.962, push = 0.012),
        ),
        PartOption(
            "Welded", 90, "Both tires drive, for the price of lunch", "pushes badly in corners",
            Differential(traction = 0.98, efficiency = 0.966, push = 0.07),
        ),
        PartOption(
            "Active", 1900, "Full drive with no push", "price",
            Differential(traction = 1.03, efficiency = 0.966),
        ),
        PartOption(
            "Helical, polished gears", 1300, "Less friction, and no push", "less bite than plates on a hard launch",
            Differential(traction = 0.96, efficiency = 0.977),
        ),
    )
}
