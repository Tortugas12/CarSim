package com.tortugas12.carsim.sim

import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.ChassisParts
import com.tortugas12.carsim.sim.catalog.DriveParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.catalog.TopEndParts

/** The values a setting may take. When both ends are the same, the fitted part locks it. */
data class SettingRange(val low: Double, val high: Double) {
    fun isFixed() = low == high
}

typealias Limits = Map<Setting, SettingRange>

private const val STOCK_BOOST = 7.0
private val SUPERCHARGER_BOOST = SettingRange(4.0, 13.0)
private const val LOWEST_BOOST = 4.0
private const val LOWEST_REV_LIMIT = 5500.0
private const val HIGHEST_REV_LIMIT = 9800.0
private const val ZONE_TIMING = 6.0
private const val CAM_TIMING = 10.0
private val LAUNCH_CONTROL = SettingRange(2200.0, 6500.0)

private fun fixed(value: Double) = SettingRange(value, value)
private fun locked(setting: Setting) = fixed(setting.standard)
private fun either(way: Double) = SettingRange(-way, way)
private fun ClosedFloatingPointRange<Double>.asRange() = SettingRange(start, endInclusive)

/** What the fitted parts allow. A setting that is missing has no limit beyond its slider. */
fun limitsOf(build: Build): Limits = buildMap {
    putEngineLimits(build)
    putGearLimits(build)
    putSuspensionLimits(build)
}

/** The tune in force: what the player asked for, held inside what the parts allow. */
fun effectiveTune(build: Build, limits: Limits = limitsOf(build)): Tune =
    build.tune.with(limits.map { (setting, range) -> setting to clamp(build.tune[setting], range.low, range.high) })

private fun MutableMap<Setting, SettingRange>.putEngineLimits(build: Build) {
    val computer = build[FuelParts.ecu]
    val maxBoost = build[AirParts.boostControl].maxPsi
    val zoneTiming = if (computer.zones) ZONE_TIMING else 0.0
    put(
        Setting.Boost,
        when {
            build[AirParts.induction].isSupercharger -> SUPERCHARGER_BOOST
            maxBoost > STOCK_BOOST -> SettingRange(LOWEST_BOOST, maxBoost)
            else -> fixed(STOCK_BOOST)
        },
    )
    put(
        Setting.RevLimit,
        if (computer.timingRange > 0) {
            SettingRange(LOWEST_REV_LIMIT, minOf(computer.rpmLimit, HIGHEST_REV_LIMIT))
        } else {
            locked(Setting.RevLimit)
        },
    )
    put(Setting.Timing, either(computer.timingRange))
    put(Setting.Mixture, computer.mixtures.asRange())
    put(Setting.TimingMid, either(zoneTiming))
    put(Setting.TimingHigh, either(zoneTiming))
    put(Setting.CamTiming, either(if (build[TopEndParts.camGears].adjustable) CAM_TIMING else 0.0))
    put(Setting.LaunchRpm, if (computer.zones) LAUNCH_CONTROL else locked(Setting.LaunchRpm))
}

private fun MutableMap<Setting, SettingRange>.putGearLimits(build: Build) {
    val gearbox = build[DriveParts.gearbox]
    if (!gearbox.adjustableFinalDrive) put(Setting.FinalDrive, locked(Setting.FinalDrive))
    if (!gearbox.adjustableGears) Setting.gears.forEach { put(it, locked(it)) }
}

private fun MutableMap<Setting, SettingRange>.putSuspensionLimits(build: Build) {
    build[ChassisParts.dampers].fixed?.let {
        put(Setting.SpringFront, fixed(it.springFront))
        put(Setting.SpringRear, fixed(it.springRear))
        put(Setting.HeightFront, fixed(it.heightFront))
        put(Setting.HeightRear, fixed(it.heightRear))
        put(Setting.DampingFront, it.damping.asRange())
        put(Setting.DampingRear, it.damping.asRange())
    }
    val bars = build[ChassisParts.swayBars]
    if (!bars.adjustableFront) put(Setting.BarFront, locked(Setting.BarFront))
    if (!bars.adjustableRear) put(Setting.BarRear, locked(Setting.BarRear))

    val alignment = build[ChassisParts.alignment]
    if (!alignment.adjustableCaster) put(Setting.Caster, locked(Setting.Caster))
    put(Setting.CamberFront, alignment.camber?.asRange() ?: locked(Setting.CamberFront))
    put(Setting.CamberRear, alignment.camber?.asRange() ?: locked(Setting.CamberRear))
}
