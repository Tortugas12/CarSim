package com.tortugas12.carsim.game.garage

import com.tortugas12.carsim.game.plain
import com.tortugas12.carsim.game.roundHalfUp
import com.tortugas12.carsim.game.withCommas
import com.tortugas12.carsim.sim.AlignmentParts
import com.tortugas12.carsim.sim.Axles
import com.tortugas12.carsim.sim.BoostControl
import com.tortugas12.carsim.sim.Brakes
import com.tortugas12.carsim.sim.Cams
import com.tortugas12.carsim.sim.Clutch
import com.tortugas12.carsim.sim.Crank
import com.tortugas12.carsim.sim.Differential
import com.tortugas12.carsim.sim.Driveshaft
import com.tortugas12.carsim.sim.EngineComputer
import com.tortugas12.carsim.sim.Exhaust
import com.tortugas12.carsim.sim.FuelPump
import com.tortugas12.carsim.sim.Gearbox
import com.tortugas12.carsim.sim.HeadGasket
import com.tortugas12.carsim.sim.Induction
import com.tortugas12.carsim.sim.Injectors
import com.tortugas12.carsim.sim.Intercooler
import com.tortugas12.carsim.sim.Nitrous
import com.tortugas12.carsim.sim.OilSystem
import com.tortugas12.carsim.sim.PartSpec
import com.tortugas12.carsim.sim.Pistons
import com.tortugas12.carsim.sim.Rods
import com.tortugas12.carsim.sim.ThrottleBody
import com.tortugas12.carsim.sim.ValveSprings

/** Litres of the stock engine. */
private const val STOCK_LITRES = 2.389
private const val NO_CORNERING_LIMIT = 2.0
private const val NO_REV_LIMIT = 9800
private const val PERCENT = 100

/** The one line of numbers shown for a part in the shop. Parts with nothing to measure give an empty line. */
fun specText(spec: PartSpec): String = engineText(spec) ?: airText(spec) ?: drivelineText(spec) ?: ""

private fun engineText(spec: PartSpec) = when (spec) {
    is Pistons -> "${plain(spec.compression)}:1, holds ${plain(spec.torqueLimit)} Nm"
    is Rods -> "${plain(spec.torqueLimit)} Nm, ${withCommas(spec.rpmLimit)} rpm"
    is Crank -> "%.1f L, ${plain(spec.torqueLimit)} Nm, ${withCommas(spec.rpmLimit)} rpm"
        .format(java.util.Locale.US, STOCK_LITRES * spec.displacement)
    is OilSystem -> oilText(spec)
    is HeadGasket -> "Seals ${plain(spec.maxPsi)} psi"
    is Cams -> "Power band centered at ${withCommas(spec.peakRpm)} rpm"
    is ValveSprings -> "${withCommas(spec.floatRpm)} rpm"
    is EngineComputer -> computerText(spec)
    else -> null
}

private fun oilText(spec: OilSystem) =
    if (spec.corneringG > NO_CORNERING_LIMIT) "No cornering limit" else "Good to ${plain(spec.corneringG)} g"

private fun computerText(spec: EngineComputer): String {
    val limit = if (spec.rpmLimit > NO_REV_LIMIT) "No rpm limit" else "${withCommas(spec.rpmLimit)} rpm"
    val timing = if (spec.timingRange > 0) "timing ±${plain(spec.timingRange)}°" else "no tuning"
    return "$limit, $timing"
}

private fun airText(spec: PartSpec) = when (spec) {
    is Induction -> inductionText(spec)
    is ThrottleBody -> "Good to ${plain(spec.airLimit)} g/s"
    is BoostControl -> "${plain(spec.maxPsi)} psi maximum"
    is Intercooler -> if (spec.efficiency > 0) "Removes ${percent(spec.efficiency)}% of the heat" else ""
    is Exhaust -> "Good to ${plain(spec.airLimit)} g/s"
    is Nitrous -> if (spec.horsepower > 0) "+${plain(spec.horsepower)} hp for ${plain(spec.seconds)} seconds" else ""
    is Injectors -> "${withCommas(spec.ccPerMinute)} cc/min each"
    is FuelPump -> "${plain(spec.gramsPerSecond)} g/s"
    else -> null
}

private fun inductionText(spec: Induction) = when {
    spec.isTurbo -> "Spools by ${withCommas(spec.spoolRpm)} rpm, flows ${plain(spec.airLimit)} g/s"
    spec.isSupercharger -> "Up to 13 psi, flows ${plain(spec.airLimit)} g/s"
    else -> ""
}

private fun drivelineText(spec: PartSpec) = when (spec) {
    is Driveshaft -> "Passes ${tenths(spec.efficiency)}%, holds ${withCommas(spec.torqueLimit)} Nm"
    is Axles -> "Passes ${tenths(spec.efficiency)}%, holds ${withCommas(spec.torqueLimit)} Nm"
    is Differential -> "Passes ${tenths(spec.efficiency)}%"
    is Clutch -> "Holds ${plain(spec.torqueLimit)} Nm, ${plain(spec.shiftSeconds)} s shifts"
    is Gearbox -> "Passes ${tenths(spec.efficiency)}%, holds ${plain(spec.torqueLimit)} Nm"
    is Brakes -> "Up to ${plain(spec.maxG)} g"
    is AlignmentParts -> ""
    else -> if (spec.kg != 0.0) "${plain(spec.kg)} kg" else ""
}

private fun percent(share: Double) = roundHalfUp(share * PERCENT)

private fun tenths(share: Double) = "%.1f".format(java.util.Locale.US, share * PERCENT)
