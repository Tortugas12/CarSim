package com.tortugas12.carsim.game.garage

import com.tortugas12.carsim.game.decimals
import com.tortugas12.carsim.game.roundHalfUp
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.sim.PartSpec
import com.tortugas12.carsim.sim.Setting
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.ChassisParts
import com.tortugas12.carsim.sim.catalog.DriveParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.catalog.TopEndParts
import com.tortugas12.carsim.sim.limitsOf
import kotlin.math.abs

enum class TuneGroup(val title: String) { Engine("Engine"), Gearbox("Gearbox"), Suspension("Suspension") }

/** The part that has to be fitted before a setting can be changed. */
data class TuneLock(val category: Category<PartSpec>, val needs: String)

/** One setting as the fitted parts allow it. When [low] and [high] meet, it is locked. */
data class Dial(
    val setting: Setting,
    val name: String,
    val low: Double,
    val high: Double,
    val step: Double,
    val unit: String = "",
    val places: Int = 0,
    val tip: String? = null,
    val value: Double = 0.0,
    val lock: TuneLock? = null,
) {
    val isLocked get() = low >= high

    /** The nearest step the dial can stop on. */
    fun snap(wanted: Double): Double {
        val stepped = roundHalfUp(wanted / step) * step
        return roundHalfUp(stepped.coerceIn(low, high) * THOUSANDTHS) / THOUSANDTHS
    }

    /** [value] with its unit, and a plus sign where the setting goes both ways. */
    val reading: String
        get() {
            val sign = if (value < 0) "−" else if (value > 0 && low < 0) "+" else ""
            return sign + decimals(abs(value), places) + unit
        }
}

private const val THOUSANDTHS = 1000.0

/** The settings of one [group] on this car, in the order they are shown. */
fun dialsFor(group: TuneGroup, build: Build): List<Dial> {
    val limits = limitsOf(build)
    val induction = build[AirParts.induction]
    val hasBoost = induction.isTurbo || induction.isSupercharger
    return dials.getValue(group).filter { it.setting != Setting.Boost || hasBoost }.map { dial ->
        val limit = limits[dial.setting]
        val low = maxOf(dial.low, limit?.low ?: dial.low)
        val high = minOf(dial.high, limit?.high ?: dial.high)
        val value = build.tune[dial.setting].coerceIn(low, maxOf(low, high))
        dial.copy(low = low, high = high, value = value, lock = lockOf(dial.setting))
    }
}

private fun lockOf(setting: Setting): TuneLock? = locks.entries.firstOrNull { setting in it.key }?.value

private val locks: Map<List<Setting>, TuneLock> = mapOf(
    listOf(Setting.Boost) to TuneLock(AirParts.boostControl, "a boost controller"),
    listOf(Setting.Mixture, Setting.Timing, Setting.RevLimit) to TuneLock(FuelParts.ecu, "a piggyback ECU"),
    listOf(Setting.TimingMid, Setting.TimingHigh, Setting.LaunchRpm) to TuneLock(FuelParts.ecu, "a standalone ECU"),
    listOf(Setting.CamTiming) to TuneLock(TopEndParts.camGears, "adjustable cam gears"),
    listOf(Setting.FinalDrive) to TuneLock(DriveParts.gearbox, "a rebuilt gearbox"),
    Setting.gears to TuneLock(DriveParts.gearbox, "a close-ratio box"),
    listOf(Setting.CamberFront, Setting.CamberRear) to TuneLock(ChassisParts.alignment, "camber bolts"),
    listOf(Setting.Caster) to TuneLock(ChassisParts.alignment, "adjustable arms"),
    listOf(Setting.BarFront) to TuneLock(ChassisParts.swayBars, "adjustable bars"),
    listOf(Setting.BarRear) to TuneLock(ChassisParts.swayBars, "an adjustable rear bar"),
    listOf(Setting.DampingFront, Setting.DampingRear) to TuneLock(ChassisParts.dampers, "sport dampers"),
    listOf(Setting.SpringFront, Setting.SpringRear, Setting.HeightFront, Setting.HeightRear) to
        TuneLock(ChassisParts.dampers, "coilovers"),
)

private val engineDials = listOf(
    Dial(Setting.Boost, "Boost target", low = 4.0, high = 26.0, step = 0.5, unit = " psi", places = 1),
    Dial(
        Setting.Mixture, "Air-fuel target", low = 10.5, high = 14.7, step = 0.1, places = 1,
        tip = "Gasoline scale. Lower is richer, cooler and safer.",
    ),
    Dial(
        Setting.Timing, "Ignition timing", low = -12.0, high = 12.0, step = 0.5, unit = "°", places = 1,
        tip = "Add until it stops helping or starts pinging.",
    ),
    Dial(
        Setting.TimingMid, "Mid-range timing trim", low = -6.0, high = 6.0, step = 0.5, unit = "°", places = 1,
        tip = "Around 4,500 rpm, where knock usually starts.",
    ),
    Dial(
        Setting.TimingHigh, "Top-end timing trim", low = -6.0, high = 6.0, step = 0.5, unit = "°", places = 1,
        tip = "From about 6,500 rpm.",
    ),
    Dial(
        Setting.CamTiming, "Cam timing", low = -10.0, high = 10.0, step = 1.0, unit = "°",
        tip = "Advance for low-end torque, retard for top end.",
    ),
    Dial(Setting.RevLimit, "Rev limit", low = 5500.0, high = 9800.0, step = 100.0, unit = " rpm"),
)

private fun gear(setting: Setting, name: String, low: Double, high: Double) =
    Dial(setting, name, low = low, high = high, step = 0.01, places = 2)

private val gearboxDials = listOf(
    Dial(
        Setting.LaunchRpm, "Launch control", low = 2200.0, high = 6500.0, step = 100.0, unit = " rpm",
        tip = "Higher builds boost on the line, and spins the tires more easily.",
    ),
    Dial(
        Setting.FinalDrive, "Final drive", low = 2.8, high = 5.4, step = 0.02, places = 2,
        tip = "Moves every gear at once. Higher accelerates harder and tops out sooner.",
    ),
    gear(Setting.Gear1, "First gear", low = 2.2, high = 4.2),
    gear(Setting.Gear2, "Second gear", low = 1.4, high = 2.6),
    gear(Setting.Gear3, "Third gear", low = 1.0, high = 1.9),
    gear(Setting.Gear4, "Fourth gear", low = 0.75, high = 1.4),
    gear(Setting.Gear5, "Fifth gear", low = 0.55, high = 1.1),
)

private fun camber(setting: Setting, name: String, low: Double) =
    Dial(setting, name, low = low, high = 1.0, step = 0.1, unit = "°", places = 1)

private fun toe(setting: Setting, name: String, tip: String) =
    Dial(setting, name, low = -0.4, high = 0.4, step = 0.05, unit = "°", places = 2, tip = tip)

private fun spring(setting: Setting, name: String) =
    Dial(setting, name, low = 15.0, high = 120.0, step = 1.0, unit = " N/mm")

private fun bar(setting: Setting, name: String) =
    Dial(setting, name, low = 0.0, high = 45.0, step = 1.0, unit = " N/mm")

private fun height(setting: Setting, name: String) =
    Dial(setting, name, low = -70.0, high = 15.0, step = 1.0, unit = " mm")

private fun damping(setting: Setting, name: String) =
    Dial(setting, name, low = 15.0, high = 120.0, step = 1.0, unit = "%")

private fun pressure(setting: Setting, name: String) =
    Dial(setting, name, low = 22.0, high = 44.0, step = 0.5, unit = " psi", places = 1)

private val suspensionDials = listOf(
    camber(Setting.CamberFront, "Front camber", low = -5.0),
    camber(Setting.CamberRear, "Rear camber", low = -4.0),
    toe(Setting.ToeFront, "Front toe", tip = "Negative is toe-out: sharper turn-in, more tire wear."),
    toe(Setting.ToeRear, "Rear toe", tip = "Positive is toe-in: a steadier rear."),
    Dial(
        Setting.Caster, "Caster", low = 2.0, high = 9.0, step = 0.5, unit = "°", places = 1,
        tip = "Adds camber as you steer, for the outside front tire.",
    ),
    spring(Setting.SpringFront, "Front springs"),
    spring(Setting.SpringRear, "Rear springs"),
    bar(Setting.BarFront, "Front sway bar"),
    bar(Setting.BarRear, "Rear sway bar"),
    height(Setting.HeightFront, "Front ride height"),
    height(Setting.HeightRear, "Rear ride height"),
    damping(Setting.DampingFront, "Front damping"),
    damping(Setting.DampingRear, "Rear damping"),
    pressure(Setting.PressureFront, "Front pressure"),
    pressure(Setting.PressureRear, "Rear pressure"),
)

private val dials = mapOf(
    TuneGroup.Engine to engineDials,
    TuneGroup.Gearbox to gearboxDials,
    TuneGroup.Suspension to suspensionDials,
)
