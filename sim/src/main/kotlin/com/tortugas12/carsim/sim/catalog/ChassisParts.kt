package com.tortugas12.carsim.sim.catalog

import com.tortugas12.carsim.sim.Aero
import com.tortugas12.carsim.sim.AlignmentParts
import com.tortugas12.carsim.sim.Brakes
import com.tortugas12.carsim.sim.Dampers
import com.tortugas12.carsim.sim.FixedSuspension
import com.tortugas12.carsim.sim.PartOption
import com.tortugas12.carsim.sim.SwayBars
import com.tortugas12.carsim.sim.Tires
import com.tortugas12.carsim.sim.WeightReduction
import com.tortugas12.carsim.sim.category

/** Tires, suspension, brakes, weight and aero. Add new options at the end of a list, never in between. */
object ChassisParts {
    val tires = category(
        "tires", "Tires",
        PartOption(
            "Bargain all-seasons", 0, "They are round", "very little grip",
            Tires(grip = 0.92, bestCamber = -0.6),
        ),
        PartOption(
            "Summer performance", 560, "Strong street grip", "wants real camber",
            Tires(grip = 1.09, bestCamber = -1.0),
        ),
        PartOption(
            "Semi-slicks", 980, "Track grip", "more roll, fussy alignment",
            Tires(grip = 1.3, bestCamber = -1.6),
        ),
        PartOption(
            "Drag radials", 720, "Huge launch traction", "vague in corners",
            Tires(grip = 1.04, bestCamber = -0.5, launchGrip = 1.38),
        ),
        PartOption(
            "Full slicks", 1900, "The most grip you can buy", "needs oil control and stiff springs",
            Tires(grip = 1.47, bestCamber = -2.0),
        ),
        PartOption(
            "Used summer tires", 220, "Real rubber, second hand", "two different brands",
            Tires(grip = 1.0, bestCamber = -0.8),
        ),
    )

    val dampers = category(
        "dampers", "Springs and dampers",
        PartOption(
            "Worn stock struts", 0, "Soft on potholes", "floaty, and nothing on them adjusts",
            Dampers(FixedSuspension(22.0, 24.0, 0.0, 0.0, 30.0..30.0)),
        ),
        PartOption(
            "Adjustable coilovers", 1200, "Unlocks spring rate, ride height and damping", "easy to set up badly",
            Dampers(kg = -6.0),
        ),
        PartOption(
            "Lowering springs, sport dampers", 420, "Lower and firmer, with a damping knob",
            "spring rate and height are fixed",
            Dampers(FixedSuspension(38.0, 42.0, -28.0, -24.0, 30.0..65.0)),
        ),
        PartOption(
            "3-way race dampers", 3600, "The tire never leaves the road", "will expose bad settings",
            Dampers(kg = -8.0, bumpGrip = 1.035),
        ),
    )

    val swayBars = category(
        "bars", "Sway bars",
        PartOption(
            "Stock bars", 0, "Comfortable", "nothing to adjust",
            SwayBars(),
        ),
        PartOption(
            "Adjustable rear bar", 190, "Unlocks the rear bar, to dial out the push", "front stays stock",
            SwayBars(adjustableRear = true),
        ),
        PartOption(
            "Adjustable front and rear", 420, "Unlocks both bars", "slight weight",
            SwayBars(adjustableFront = true, adjustableRear = true, kg = 3.0),
        ),
        PartOption(
            "Hollow race bars", 980, "Unlocks both bars, and saves weight", "clunks over every driveway",
            SwayBars(adjustableFront = true, adjustableRear = true, kg = -4.0),
        ),
    )

    val alignment = category(
        "arms", "Alignment parts",
        PartOption(
            "Stock arms", 0, "Toe can be set at any alignment shop", "camber and caster are fixed",
            AlignmentParts(),
        ),
        PartOption(
            "Camber bolts", 70, "Unlocks camber down to about −2°", "caster stays fixed",
            AlignmentParts(camber = -2.0..0.0),
        ),
        PartOption(
            "Adjustable arms and top mounts", 560, "Unlocks full camber and caster", "more road noise",
            AlignmentParts(camber = -5.0..1.0, adjustableCaster = true),
        ),
        PartOption(
            "Race arms, solid joints", 1450, "Full adjustment and less weight", "you will feel painted lines",
            AlignmentParts(camber = -5.0..1.0, adjustableCaster = true, kg = -6.0),
        ),
    )

    val brakes = category(
        "brakes", "Brakes",
        PartOption(
            "Stock", 0, "Light", "fade over a lap",
            Brakes(maxG = 0.86, fade = 1.0),
        ),
        PartOption(
            "Big brake kit", 1500, "Later braking, no fade", "unsprung weight",
            Brakes(maxG = 1.3, fade = 0.15, kg = 7.0),
        ),
        PartOption(
            "Track pads and fluid", 180, "Bite harder, fade less", "squeal at every stop sign",
            Brakes(maxG = 1.0, fade = 0.5),
        ),
        PartOption(
            "Carbon race brakes", 4200, "Stop the planet", "cost as much as the car did",
            Brakes(maxG = 1.7, fade = 0.0, kg = -9.0),
        ),
    )

    val weight = category(
        "weight", "Weight reduction",
        PartOption(
            "Full interior", 0, "Cup holders", "95 kg of them",
            WeightReduction(),
        ),
        PartOption(
            "Rear seats and carpet out", 40, "Free speed", "no more friends in the back",
            WeightReduction(kg = -32.0),
        ),
        PartOption(
            "Gutted with cage", 750, "Much lighter and stiffer", "no radio",
            WeightReduction(kg = -64.0, stiffness = 1.01),
        ),
        PartOption(
            "Carbon panels", 3800, "Light enough to feel in every corner", "do not lean on it",
            WeightReduction(kg = -128.0, stiffness = 1.01),
        ),
    )

    val aero = category(
        "aero", "Aero",
        PartOption(
            "None", 0, "Least drag", "floats at speed",
            Aero(),
        ),
        PartOption(
            "Lip and trunk wing", 350, "Some grip in fast corners", "a little drag",
            Aero(downforce = 0.35, drag = 0.03, kg = 4.0),
        ),
        PartOption(
            "Splitter and GT wing", 1600, "Serious grip in fast corners", "slower on long straights",
            Aero(downforce = 1.0, drag = 0.1, kg = 11.0),
        ),
    )
}
