package com.tortugas12.carsim.sim.catalog

import com.tortugas12.carsim.sim.Aspiration
import com.tortugas12.carsim.sim.BoostControl
import com.tortugas12.carsim.sim.Exhaust
import com.tortugas12.carsim.sim.ExhaustManifold
import com.tortugas12.carsim.sim.Induction
import com.tortugas12.carsim.sim.IntakeManifold
import com.tortugas12.carsim.sim.Intercooler
import com.tortugas12.carsim.sim.Nitrous
import com.tortugas12.carsim.sim.PartOption
import com.tortugas12.carsim.sim.ThrottleBody
import com.tortugas12.carsim.sim.category

/** Everything that air passes through, and nitrous. Add new options at the end of a list, never in between. */
object AirParts {
    val induction = category(
        "induction", "Turbo or intake",
        PartOption(
            "Stock airbox", 0, "Instant response", "no boost",
            Induction(),
        ),
        PartOption(
            "Cold air intake", 180, "Cooler, freer breathing", "modest gain",
            Induction(flow = 0.035),
        ),
        PartOption(
            "Small turbo", 900, "Boost from 2,500 rpm", "chokes at high rpm",
            Induction(Aspiration.Turbo, tier = 1, size = 40.0, spoolRpm = 2500.0, lag = 0.3, airLimit = 205.0),
        ),
        PartOption(
            "Medium turbo", 2100, "Strong middle and top", "noticeable lag",
            Induction(Aspiration.Turbo, tier = 2, size = 52.0, spoolRpm = 3350.0, lag = 0.6, airLimit = 320.0),
        ),
        PartOption(
            "Big turbo", 3600, "Massive top end", "asleep below 4,500 rpm",
            Induction(Aspiration.Turbo, tier = 3, size = 64.0, spoolRpm = 4500.0, lag = 1.15, airLimit = 540.0),
        ),
        PartOption(
            "Individual throttle bodies", 1900, "The sharpest NA breathing there is", "no boost, ever",
            Induction(flow = 0.095, throttlePerCylinder = true),
        ),
        PartOption(
            "Medium ball-bearing turbo", 4200, "Medium power with small-turbo response", "costs twice as much",
            Induction(
                Aspiration.Turbo,
                tier = 2,
                size = 54.0,
                spoolRpm = 2850.0,
                lag = 0.34,
                airLimit = 345.0,
                ballBearing = true,
            ),
        ),
        PartOption(
            "Large ball-bearing turbo", 6200, "Big power that arrives early", "everything else must keep up",
            Induction(
                Aspiration.Turbo,
                tier = 3,
                size = 64.0,
                spoolRpm = 3750.0,
                lag = 0.6,
                airLimit = 560.0,
                ballBearing = true,
            ),
        ),
        PartOption(
            "Twin-scroll monster", 8500, "The reason the neighbors moved", "will find every weak part",
            Induction(
                Aspiration.Turbo,
                tier = 3,
                size = 74.0,
                spoolRpm = 4100.0,
                lag = 0.75,
                airLimit = 760.0,
                ballBearing = true,
            ),
        ),
        PartOption(
            "Supercharger", 2900, "Boost rises with rpm and has no lag", "the belt steals power",
            Induction(Aspiration.Supercharger, lag = 0.02, airLimit = 330.0, kg = 16.0),
        ),
    )

    val manifold = category(
        "manifold", "Intake manifold",
        PartOption(
            "Stock", 0, "Balanced", "restrictive up top",
            IntakeManifold(),
        ),
        PartOption(
            "Short runner", 350, "Moves power up the range", "weaker low end",
            IntakeManifold(flow = 0.02, peakShift = 450.0),
        ),
        PartOption(
            "Long runner", 300, "Fattens the middle", "gives up top end",
            IntakeManifold(flow = 0.025, peakShift = -450.0),
        ),
        PartOption(
            "Billet plenum", 1300, "Even flow to every cylinder", "pricey for the gain",
            IntakeManifold(flow = 0.05, peakShift = 250.0),
        ),
    )

    val throttle = category(
        "throttle", "Throttle body",
        PartOption(
            "60 mm stock", 0, "Smooth", "chokes past about 200 whp",
            ThrottleBody(airLimit = 250.0),
        ),
        PartOption(
            "70 mm", 260, "Opens up the top end", "touchy at low speed",
            ThrottleBody(airLimit = 430.0),
        ),
        PartOption(
            "80 mm", 520, "Never a restriction", "very touchy",
            ThrottleBody(airLimit = 900.0),
        ),
    )

    val boostControl = category(
        "wastegate", "Boost control",
        PartOption(
            "Stock actuator", 0, "Safe", "boost is fixed at 7 psi",
            BoostControl(maxPsi = 7.0),
        ),
        PartOption(
            "Manual controller", 140, "Up to 17 psi", "crude",
            BoostControl(maxPsi = 17.0),
        ),
        PartOption(
            "External gate, electronic", 680, "Up to 34 psi, and spools sooner", "enough rope to hang yourself",
            BoostControl(maxPsi = 34.0, spoolShift = -150.0, electronic = true),
        ),
    )

    val intercooler = category(
        "intercooler", "Intercooler",
        PartOption(
            "None", 0, "No extra lag", "hot air invites knock",
            Intercooler(efficiency = 0.0),
        ),
        PartOption(
            "Front mount", 480, "Cooler, denser air", "slight lag",
            Intercooler(efficiency = 0.7, lag = 0.05, kg = 8.0),
        ),
        PartOption(
            "Oversized core", 900, "Shrugs off heat", "more volume to fill",
            Intercooler(efficiency = 0.84, lag = 0.16, kg = 14.0),
        ),
        PartOption(
            "Air to water", 1600, "The coldest charge, short pipes", "heaviest option",
            Intercooler(efficiency = 0.92, lag = 0.03, kg = 19.0),
        ),
    )

    val exhaustManifold = category(
        "exman", "Exhaust manifold",
        PartOption(
            "Cast log", 0, "Never cracks", "cylinders fight each other",
            ExhaustManifold(),
        ),
        PartOption(
            "Tubular header", 420, "Better flow and quicker spool", "runs hot",
            ExhaustManifold(flow = 0.02, spoolShift = -150.0),
        ),
        PartOption(
            "Equal-length race header", 1150, "Best flow, quickest spool, best noise", "expensive welding",
            ExhaustManifold(flow = 0.045, spoolShift = -350.0),
        ),
    )

    val exhaust = category(
        "exhaust", "Exhaust",
        PartOption(
            "Rusty stock", 0, "Quiet", "chokes above stock power",
            Exhaust(airLimit = 165.0),
        ),
        PartOption(
            "2.5 inch cat-back", 320, "Frees the middle", "louder",
            Exhaust(airLimit = 280.0, spoolShift = -100.0),
        ),
        PartOption(
            "3 inch straight", 640, "Turbo spools sooner", "loses a little NA torque",
            Exhaust(airLimit = 520.0, spoolShift = -250.0, lowRpmLoss = 0.02),
        ),
        PartOption(
            "3.5 inch titanium", 1900, "Flows everything and saves weight", "the police know you by name",
            Exhaust(airLimit = 820.0, spoolShift = -300.0, lowRpmLoss = 0.025, kg = -9.0),
        ),
    )

    val nitrous = category(
        "nitrous", "Nitrous",
        PartOption(
            "None", 0, "Nothing to refill", "no panic button",
            Nitrous(),
        ),
        PartOption(
            "50 shot", 550, "Press it mid-race for 50 hp", "raises knock and heat",
            Nitrous(horsepower = 50.0, seconds = 6.0, kg = 9.0),
        ),
        PartOption(
            "100 shot", 900, "A real shove for 6 seconds", "needs strong rods",
            Nitrous(horsepower = 100.0, seconds = 6.0, kg = 10.0),
        ),
        PartOption(
            "200 shot", 1700, "Rearranges the scenery", "breaks stock engines instantly",
            Nitrous(horsepower = 200.0, seconds = 6.0, kg = 14.0),
        ),
    )
}
