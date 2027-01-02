package com.tortugas12.carsim.render.engine

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.tortugas12.carsim.game.engine.CYCLE_DEGREES
import com.tortugas12.carsim.game.engine.EngineRoom
import com.tortugas12.carsim.game.engine.FIRING_ANGLES
import com.tortugas12.carsim.game.engine.Puff
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Category
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin

/** What the engine is doing in one picture. */
data class EngineScene(
    val build: Build,
    /** Crank position in degrees, 0 to 720. Cylinder 1 fires at 0. */
    val crankAngle: Float = 0f,
    val load: Float = 0f,
    val throttle: Float = 0f,
    val airFlow: Float = 0f,
    val turboAngle: Float = 0f,
    val clock: Float = 0f,
    val shakeX: Float = 0f,
    val shakeY: Float = 0f,
    /** Random from 0 to 1, new in every frame. */
    val flicker: Float = 0.5f,
    val coolant: Float = 88f,
    val exhaustHeat: Float = 0f,
    val wear: Float = 0f,
    val isFiring: Boolean = false,
    val misfire: Float = 0f,
    val trouble: Trouble = Trouble(),
    /** Flash of each cylinder firing, and the mark of each one that missed, 0 to 1. */
    val fire: List<Float> = List(FIRING_ANGLES.size) { 0f },
    val missed: List<Float> = List(FIRING_ANGLES.size) { 0f },
    val puffs: List<Puff> = emptyList(),
    /** The parts being worked on, and how far the casing has cleared away from them, 0 to 1. */
    val focus: Set<Category<*>> = emptySet(),
    val lift: Float = 0f,
) {
    /** How far cylinder [index] is through its own cycle, in degrees after it fires. */
    fun cycleOf(index: Int) =
        (crankAngle + CYCLE_DEGREES.toFloat() - FIRING_ANGLES[index].toFloat()) % CYCLE_DEGREES.toFloat()

    val isOilDirty get() = wear > 45
    val exhaustColor get() = lerp(COLD_IRON, HOT_IRON, exhaustHeat.coerceIn(0f, 1f))
    val waterColor get() = lerp(COOL_WATER, HOT_WATER, ((coolant - 80) / 45).coerceIn(0f, 1f))

    private companion object {
        val COLD_IRON = Color(125, 105, 95)
        val HOT_IRON = Color(245, 95, 40)
        val COOL_WATER = Color(70, 150, 165)
        val HOT_WATER = Color(255, 70, 50)
    }
}

/** What is going wrong in the picture. */
data class Trouble(
    val knock: Float = 0f,
    val valveFloat: Float = 0f,
    val isLean: Boolean = false,
    val isGasketLifting: Boolean = false,
    val isHot: Boolean = false,
    val isClutchSlipping: Boolean = false,
    val isBroken: Boolean = false,
)

fun EngineRoom.scene(isCalm: Boolean = false): EngineScene {
    val engine = engine
    val warnings = engine.warnings
    val shake = if (isCalm) 0.0 else warnings.shake
    return EngineScene(
        build = car.build,
        crankAngle = engine.crankAngle.toFloat(),
        load = engine.load.toFloat(),
        throttle = engine.throttle.toFloat(),
        airFlow = engine.airFlow.toFloat(),
        turboAngle = engine.turboAngle.toFloat(),
        clock = engine.clock.toFloat(),
        shakeX = (engine.jitterX * shake).toFloat(),
        shakeY = (engine.jitterY * shake).toFloat(),
        flicker = (engine.jitterX + 0.5).toFloat(),
        coolant = engine.coolant.toFloat(),
        exhaustHeat = engine.exhaustHeat.toFloat(),
        wear = wear.toFloat(),
        isFiring = engine.isRunning,
        misfire = engine.misfire.toFloat(),
        trouble = Trouble(
            warnings.knock.toFloat(), warnings.valveFloat.toFloat(), warnings.isLean, warnings.isGasketLifting,
            warnings.isHot, warnings.isClutchSlipping, engine.isBroken,
        ),
        fire = cylinders.fire.map { it.toFloat() },
        missed = cylinders.missed.map { it.toFloat() },
        puffs = smoke.puffs,
    )
}

/** One way of looking at the engine, drawn [width] by [height] units large. */
interface EngineDrawing {
    val width: Float
    val height: Float

    /** Where each part is, so the page can point at it. Parts that can't be seen are left out. */
    fun places(build: Build): Map<Category<*>, Offset>

    /** Where to point for each cylinder. */
    val cylinders: List<Offset>

    fun draw(pen: Pen, scene: EngineScene)
}

/** How far a valve is open, 0 to 1, when the cam lifts it between two angles. */
internal fun valveLift(angle: Float, opens: Float, closes: Float): Float {
    val share = (angle - opens) / (closes - opens)
    return if (share > 0 && share < 1) sin(share * PI).pow(1.4).toFloat() else 0f
}

internal const val DEGREE = (PI / 180).toFloat()

/** A missed firing fainter than this is no longer drawn. */
internal const val FAINTEST = 0.05f
internal val Steam = Color(235, 240, 240)
internal val RawFuel = Color(150, 190, 200)
internal val Flame = Color(255, 81, 48)
