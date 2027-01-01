package com.tortugas12.carsim.game.faults

import com.tortugas12.carsim.game.plain
import com.tortugas12.carsim.game.roundHalfUp
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.catalog.DriveParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.catalog.TopEndParts

private const val MISFIRING = 0.01
private const val TOO_LEAN_TO_LIGHT = 1.1
private const val KNOCKING = 0.5
private const val FULL_PUMP = 100
private const val PUMP_SHARE = 0.9

/** Faults that show in the running engine and depend on rpm. */
internal class EngineFaults(private val checkup: Checkup) {
    fun find() = listOfNotNull(misfire(), knock(), lean(), overload(), gasket(), valveFloat(), clutchSlip())

    private fun misfire() = checkup.first { it.misfire > MISFIRING }?.let {
        val lean = it.lambda > TOO_LEAN_TO_LIGHT
        FoundFault(
            Fault.Misfire,
            "Stumbles and skips a cylinder from ${it.rpmText} rpm",
            if (lean) {
                "The mixture is too lean to light. Fix the fuel supply before the spark."
            } else {
                "The spark cannot jump the gap at that cylinder pressure. Look at plugs and ignition."
            },
            if (lean) listOf(FuelParts.injectors, FuelParts.pump) else listOf(FuelParts.ignition),
            fromRpm = it.rpm,
        )
    }

    private fun knock() = checkup.first { it.knock > KNOCKING }?.let {
        val needsComputer = checkup[FuelParts.ecu].timingRange == 0.0
        val boosted = checkup[AirParts.induction].makesBoost
        FoundFault(
            Fault.Knock,
            "Pinging under load from ${it.rpmText} rpm",
            "The charge is going off early. Pull timing, cool the air, run better fuel, or lower the boost or " +
                "compression.",
            listOfNotNull(
                FuelParts.ecu.takeIf { needsComputer },
                FuelParts.fuel,
                if (boosted) AirParts.intercooler else BlockParts.pistons,
            ),
            hurtsEngine = true,
            fromRpm = it.rpm,
            canTuneOut = true,
        )
    }

    private fun lean() = checkup.first { it.lambda > checkup.leanLimit }?.let {
        val pumpLoad = checkup.most { point -> point.pumpLoad }
        val pumpIsOut = pumpLoad > FULL_PUMP && pumpLoad * PUMP_SHARE > checkup.most { point -> point.injectorDuty }
        FoundFault(
            Fault.RunningLean,
            "Mixture drifts lean from ${it.rpmText} rpm",
            if (pumpIsOut) {
                "The fuel pump is flat out (${roundHalfUp(pumpLoad)}% of its flow). " +
                    "Injector size will not fix this one."
            } else {
                "The injectors are open as long as they can be. Larger ones, or less boost."
            },
            listOf(if (pumpIsOut) FuelParts.pump else FuelParts.injectors),
            hurtsEngine = true,
            fromRpm = it.rpm,
        )
    }

    private fun overload() = checkup.first { it.bottomEndLoad > 1 }?.let {
        FoundFault(
            Fault.Overloaded,
            "Deep thud from the block near ${it.rpmText} rpm",
            "The ${it.weakestPart.id} cannot take this. Stronger ones, or less torque and rpm.",
            listOf(it.weakestPart),
            hurtsEngine = true,
            fromRpm = it.rpm,
        )
    }

    private fun gasket() = checkup.first { it.headLift > 1 }?.let {
        FoundFault(
            Fault.GasketLeak,
            "Sweet smell, white smoke and rising coolant from ${it.rpmText} rpm",
            "Boost is lifting the cylinder head. It needs a stronger gasket and studs.",
            listOf(BlockParts.gasket),
            hurtsEngine = true,
            fromRpm = it.rpm,
        )
    }

    private fun valveFloat() = checkup.first { it.valveFloat > 0 }?.let {
        FoundFault(
            Fault.ValveFloat,
            "Clatter up top, and power falls away past ${it.rpmText} rpm",
            "The valves are no longer following the cams. Stiffer springs, or stop revving there.",
            listOf(TopEndParts.springs),
            hurtsEngine = true,
            fromRpm = it.rpm,
        )
    }

    private fun clutchSlip() = checkup.points.find { it.clutchSlips }?.engine?.let {
        val clutch = checkup.build.partIn(DriveParts.clutch)
        FoundFault(
            Fault.ClutchSlip,
            "Revs flare without the car pulling harder at ${it.rpmText} rpm",
            "The ${clutch.name.lowercase()} clutch holds ${plain(clutch.spec.torqueLimit)} Nm. You are past that.",
            listOf(DriveParts.clutch),
            fromRpm = it.rpm,
        )
    }
}
