package com.tortugas12.carsim.render.engine

import com.tortugas12.carsim.game.decimals
import com.tortugas12.carsim.game.engine.EngineRoom
import com.tortugas12.carsim.game.engine.EngineState
import com.tortugas12.carsim.game.roundHalfUp
import com.tortugas12.carsim.game.roundToTens
import com.tortugas12.carsim.game.withCommas
import com.tortugas12.carsim.render.DialModel
import com.tortugas12.carsim.sim.NM_RPM_PER_HP
import com.tortugas12.carsim.sim.catalog.AirParts
import kotlin.math.ceil

/** What the engine screen's gauges show. */
class Gauges(val tachometer: DialModel, val small: List<DialModel>)

private const val RED_BEFORE_LIMIT = 200
private const val BIGGEST_SMALL_TURBO = 6
private const val OVERHEATING = 108.0
private const val VACUUM_AT_IDLE = 9

/** [radius] is the rev counter's. Small ones have no room for the word rpm. */
fun gaugesOf(room: EngineRoom, radius: Float): Gauges {
    val engine = room.engine
    val isTurning = engine.isRunning || room.replay != null
    val small = listOf(power(room), temperature(engine), mixture(engine, isTurning), boost(room, isTurning))
    return Gauges(tachometer(room, radius), small)
}

private fun tachometer(room: EngineRoom, radius: Float): DialModel {
    val rpm = room.engine.rpm
    val redFrom = room.car.revLimit - RED_BEFORE_LIMIT
    val top = ceil((room.car.revLimit + 700) / 1000) * 1000
    return DialModel(
        rpm, 0.0..top, withCommas(roundToTens(rpm)),
        label = if (radius < 48) "" else "rpm",
        redFrom = redFrom,
        ticks = (top / 1000).toInt(),
        isAlarming = rpm > redFrom,
        numbers = { roundHalfUp(it / 1000).toString() },
    )
}

private fun power(room: EngineRoom): DialModel {
    val engine = room.engine
    val atCrank = engine.point.torque * engine.load * engine.rpm / NM_RPM_PER_HP
    val power = if (engine.isLoaded) maxOf(0.0, atCrank) * room.car.drivelineEfficiency else 0.0
    val isBig = power > 380 || room.car.build.optionIn(AirParts.induction) > BIGGEST_SMALL_TURBO
    val label = if (engine.isLoaded) "whp" else "no load"
    return DialModel(power, 0.0..if (isBig) 800.0 else 400.0, "${roundHalfUp(power)}", label)
}

private fun temperature(engine: EngineState) = DialModel(
    engine.coolant, -20.0..130.0, "${roundHalfUp(engine.coolant)}°".withMinus(), "engine °C",
    redFrom = OVERHEATING, ticks = 5, isAlarming = engine.coolant > OVERHEATING,
)

private fun mixture(engine: EngineState, isTurning: Boolean): DialModel {
    val ratio = when {
        !isTurning -> 9.0
        engine.load > 0.3 -> engine.point.airFuelRatio
        // A cold engine gets extra fuel, as a choke would give it.
        else -> 14.7 - 3.2 * engine.chill
    }
    return DialModel(
        ratio, 9.0..18.0, if (isTurning) decimals(ratio, 1) else "–", "air-fuel",
        redFrom = 15.2, ticks = 6, isAlarming = engine.warnings.isLean,
    )
}

private fun boost(room: EngineRoom, isTurning: Boolean): DialModel {
    val engine = room.engine
    val makesBoost = room.car.build[AirParts.induction].makesBoost
    val psi = when {
        !isTurning -> 0.0
        makesBoost -> if (engine.spool > 0.05) engine.point.boostPsi else 0.0
        else -> -VACUUM_AT_IDLE * (1 - engine.throttle)
    }
    return DialModel(psi, -10.0..30.0, "${roundHalfUp(psi)}".withMinus(), if (makesBoost) "boost psi" else "vacuum")
}

private fun String.withMinus() = replace('-', '−')
