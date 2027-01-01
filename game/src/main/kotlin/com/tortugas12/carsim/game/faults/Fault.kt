package com.tortugas12.carsim.game.faults

import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.sim.PartSpec

/** Everything that can be wrong with a car. [id] matches the original game. */
enum class Fault(val id: String, val title: String) {
    Misfire("miss", "Misfire"),
    Knock("knock", "Knock"),
    RunningLean("lean", "Running lean"),
    Overloaded("rod", "Overloaded bottom end"),
    GasketLeak("lift", "Head gasket leaking"),
    ValveFloat("float", "Valve float"),
    ClutchSlip("slip", "Clutch slipping"),
    TurboOutOfAir("choke", "Turbo out of air"),
    TimingPulled("pull", "ECU pulling timing"),
    SmallThrottle("tb", "Throttle too small"),
    GearboxOverload("box", "Gearbox overloaded"),
    AxleOverload("axle", "Axles overloaded"),
    DriveshaftOverload("shaft", "Driveshaft overloaded"),
    OilStarvation("oil", "Oil starvation"),
    ExhaustRestriction("exh", "Exhaust restriction"),
    Overheating("heat", "Overheating"),
}

/** A fault found on a car. The player sees [symptom] first, and [cause] only when they ask. */
data class FoundFault(
    val fault: Fault,
    val symptom: String,
    val cause: String,
    /** Parts that would cure it, best first. */
    val fixes: List<Category<PartSpec>>,
    val hurtsEngine: Boolean = false,
    /** Where in the rev range it starts, if it depends on rpm. */
    val fromRpm: Double? = null,
    /** True when ignition timing can also cure it. */
    val canTuneOut: Boolean = false,
)
