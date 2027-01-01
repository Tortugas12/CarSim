package com.tortugas12.carsim.sim.catalog

import com.tortugas12.carsim.sim.Crank
import com.tortugas12.carsim.sim.HeadGasket
import com.tortugas12.carsim.sim.OilSystem
import com.tortugas12.carsim.sim.PartOption
import com.tortugas12.carsim.sim.Pistons
import com.tortugas12.carsim.sim.Rods
import com.tortugas12.carsim.sim.category

/** The bottom of the engine. Add new options at the end of a list, never in between. */
object BlockParts {
    val pistons = category(
        "pistons", "Pistons",
        PartOption(
            "Cast 9.5:1", 0, "Fine for a stock engine", "brittle under knock",
            Pistons(compression = 9.5, torqueLimit = 400.0, brittleness = 1.6),
        ),
        PartOption(
            "Forged dish 8.5:1", 850, "Lots of room for boost before knock", "lazy off boost",
            Pistons(compression = 8.5, torqueLimit = 900.0),
        ),
        PartOption(
            "Forged dome 11.5:1", 950, "More torque everywhere without boost", "knocks early on pump fuel",
            Pistons(compression = 11.5, torqueLimit = 800.0),
        ),
        PartOption(
            "Hypereutectic 10:1", 320, "A cheap step up in torque", "still brittle under knock",
            Pistons(compression = 10.0, torqueLimit = 470.0, brittleness = 1.3),
        ),
        PartOption(
            "Forged flat-top 9:1", 1100, "Boost friendly and awake off boost", "a compromise at both ends",
            Pistons(compression = 9.0, torqueLimit = 1000.0),
        ),
        PartOption(
            "Race dome 12.8:1", 1400, "The most torque an NA engine can make", "needs race fuel or E85",
            Pistons(compression = 12.8, torqueLimit = 850.0),
        ),
    )

    val rods = category(
        "rods", "Connecting rods",
        PartOption(
            "Tired cast rods", 0, "Already in there", "weakest link once boosted",
            Rods(torqueLimit = 345.0, rpmLimit = 7100.0),
        ),
        PartOption(
            "Forged H-beam", 780, "Holds serious torque", "slightly heavier",
            Rods(torqueLimit = 620.0, rpmLimit = 8300.0),
        ),
        PartOption(
            "Billet", 1900, "Very hard to break", "heaviest option",
            Rods(torqueLimit = 1000.0, rpmLimit = 9200.0),
        ),
        PartOption(
            "Shot-peened stock, new bolts", 260, "A cheap safety margin", "still cast",
            Rods(torqueLimit = 430.0, rpmLimit = 7600.0),
        ),
        PartOption(
            "Titanium", 3400, "Light enough for huge revs", "painful price",
            Rods(torqueLimit = 880.0, rpmLimit = 10200.0, inertia = -0.02),
        ),
    )

    val crank = category(
        "crank", "Crankshaft",
        PartOption(
            "Stock cast 2.4", 0, "Known quantity", "shakes at high rpm",
            Crank(displacement = 1.0, torqueLimit = 520.0, rpmLimit = 7900.0),
        ),
        PartOption(
            "Balanced and knife-edged", 450, "Revs faster and smoother", "no extra torque",
            Crank(displacement = 1.0, torqueLimit = 560.0, rpmLimit = 8800.0, inertia = -0.03),
        ),
        PartOption(
            "Forged 2.6 stroker", 2200, "More displacement, more torque everywhere", "lower safe rpm",
            Crank(displacement = 1.085, torqueLimit = 850.0, rpmLimit = 8100.0),
        ),
        PartOption(
            "Billet 2.7 stroker", 4200, "The biggest this block can be", "needs air, fuel and clutch to match",
            Crank(displacement = 1.135, torqueLimit = 1200.0, rpmLimit = 8600.0),
        ),
    )

    val oiling = category(
        "oiling", "Oil system",
        PartOption(
            "Stock pan", 0, "Simple", "oil sloshes away from the pickup above 0.95 g",
            OilSystem(corneringG = 0.97),
        ),
        PartOption(
            "Baffled pan", 380, "Keeps the pickup covered to about 1.2 g", "slight weight",
            OilSystem(corneringG = 1.2, kg = 2.0),
        ),
        PartOption(
            "Dry sump", 2900, "Never starves, and the engine sits lower", "expensive plumbing",
            OilSystem(corneringG = 3.0, kg = 6.0, centerOfGravity = -0.012),
        ),
    )

    val gasket = category(
        "gasket", "Head gasket",
        PartOption(
            "Old composite", 0, "Seals a stock engine", "lifts at about 9.5 psi",
            HeadGasket(maxPsi = 9.5),
        ),
        PartOption(
            "Steel with head studs", 340, "Seals serious boost", "stress moves to the rods",
            HeadGasket(maxPsi = 28.0),
        ),
        PartOption(
            "O-ringed block", 980, "Seals anything", "machine work",
            HeadGasket(maxPsi = 50.0),
        ),
        PartOption(
            "Multi-layer steel", 160, "Good to about 16 psi", "stock bolts stretch",
            HeadGasket(maxPsi = 16.0),
        ),
    )
}
