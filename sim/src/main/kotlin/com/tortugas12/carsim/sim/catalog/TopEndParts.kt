package com.tortugas12.carsim.sim.catalog

import com.tortugas12.carsim.sim.CamGears
import com.tortugas12.carsim.sim.Cams
import com.tortugas12.carsim.sim.CylinderHead
import com.tortugas12.carsim.sim.PartOption
import com.tortugas12.carsim.sim.ValveSprings
import com.tortugas12.carsim.sim.category

/** The top of the engine. Add new options at the end of a list, never in between. */
object TopEndParts {
    val cams = category(
        "cams", "Camshafts",
        PartOption(
            "Stock 232°", 0, "Strong low end, smooth idle", "runs out of breath up top",
            Cams(peakRpm = 4100.0, width = 3000.0, flow = 0.0, lift = 13.0),
        ),
        PartOption(
            "Street 256°", 420, "Wider power band", "softer below 3,000 rpm",
            Cams(peakRpm = 4800.0, width = 3050.0, flow = 0.03, lift = 15.5),
        ),
        PartOption(
            "Race 272°", 780, "Pulls hard to redline", "needs valve springs and revs",
            Cams(peakRpm = 5800.0, width = 3100.0, flow = 0.06, lift = 18.0),
        ),
        PartOption(
            "Drag 288°", 1100, "Huge top end", "barely idles, dead down low",
            Cams(peakRpm = 6700.0, width = 3100.0, flow = 0.08, lift = 20.0),
        ),
        PartOption(
            "Turbo grind 260°", 900, "Low overlap keeps boost in the cylinder", "ordinary without boost",
            Cams(peakRpm = 5300.0, width = 3150.0, flow = 0.015, lift = 17.0, boostFlow = 0.07),
        ),
    )

    val camGears = category(
        "camgears", "Cam gears",
        PartOption(
            "Fixed", 0, "Nothing to get wrong", "cam timing is locked",
            CamGears(),
        ),
        PartOption(
            "Adjustable", 240, "Unlocks cam timing on the dyno", "easy to lose power with",
            CamGears(adjustable = true),
        ),
    )

    val springs = category(
        "springs", "Valve springs",
        PartOption(
            "Stock", 0, "Low friction", "valves float near 6,800 rpm",
            ValveSprings(floatRpm = 6750.0),
        ),
        PartOption(
            "Stiff singles", 220, "Safe to about 7,900 rpm", "slightly more drag",
            ValveSprings(floatRpm = 7900.0, friction = 0.03),
        ),
        PartOption(
            "Dual titanium", 780, "Safe to about 9,200 rpm", "more valvetrain drag",
            ValveSprings(floatRpm = 9200.0, friction = 0.06),
        ),
        PartOption(
            "Beehive", 480, "Safe to about 8,500 rpm with little drag", "limited boost headroom",
            ValveSprings(floatRpm = 8500.0, friction = 0.02),
        ),
    )

    val head = category(
        "head", "Cylinder head",
        PartOption(
            "Stock ports", 0, "Good port speed", "limits airflow",
            CylinderHead(flow = 0.0),
        ),
        PartOption(
            "Ported and polished", 900, "Breathes better everywhere", "more air needs more fuel",
            CylinderHead(flow = 0.065),
        ),
        PartOption(
            "CNC head, big valves", 2600, "The best airflow on sale", "wants cams and revs to use it",
            CylinderHead(flow = 0.12, peakShift = 200.0),
        ),
    )
}
