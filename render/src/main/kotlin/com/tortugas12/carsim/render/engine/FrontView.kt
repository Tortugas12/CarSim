package com.tortugas12.carsim.render.engine

import androidx.compose.ui.geometry.Offset
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.catalog.TopEndParts
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** A cut through cylinder 1, seen from the front. The origin is the middle of the cylinder, near the head gasket. */
object FrontView : EngineDrawing {
    override val width = 720f
    override val height = 640f
    override val cylinders = List(4) { Offset(middle(hasTurbo = false), ORIGIN_Y + 90) }

    override fun draw(pen: Pen, scene: EngineScene) {
        val shape = FrontShape(scene)
        pen.at(middle(shape.hasTurbo) + scene.shakeX, ORIGIN_Y + scene.shakeY) {
            exhaustPipes(shape)
            block(shape)
            gas(shape)
            crankAndRod(shape)
            piston(shape)
            head(shape)
            valveTrain(shape)
            camCoverAndPlug(shape)
            intake(shape)
            if (shape.hasTurbo) turboAndPiping(shape) else airFilter(shape)
            movingAir(shape)
            frontTrouble(shape)
        }
    }

    override fun places(build: Build): Map<Category<*>, Offset> {
        val hasTurbo = build[AirParts.induction].isTurbo
        val seen = mutableMapOf<Category<*>, Offset>(
            BlockParts.pistons to Offset(0f, 150f),
            BlockParts.rods to Offset(0f, 260f),
            BlockParts.crank to Offset(0f, CRANK_Y + 50),
            BlockParts.oiling to Offset(0f, 434f),
            BlockParts.gasket to Offset(86f, 59f),
            TopEndParts.cams to Offset(85f, -90f),
            TopEndParts.springs to Offset(62f, -28f),
            TopEndParts.head to Offset(-90f, -50f),
            FuelParts.injectors to Offset(-128f, -48f),
            FuelParts.ignition to Offset(0f, -90f),
            FuelParts.radiator to Offset(89f, 140f),
            AirParts.manifold to Offset(-262f, -34f),
            AirParts.exhaustManifold to Offset(130f, 18f),
            AirParts.exhaust to Offset(if (hasTurbo) TURBO_X + 16 else 222f, 330f),
            AirParts.induction to if (hasTurbo) Offset(TURBO_X, TURBO_Y) else Offset(-328f, -34f),
        )
        if (hasTurbo) seen[AirParts.boostControl] = Offset(TURBO_X, TURBO_Y - 30)
        if (hasTurbo && build.optionIn(AirParts.intercooler) > 0) seen[AirParts.intercooler] = Offset(-264f, 110f)
        return seen.mapValues { it.value + Offset(middle(hasTurbo), ORIGIN_Y) }
    }

    /** The turbo needs room on the right. */
    private fun middle(hasTurbo: Boolean) = 360f - if (hasTurbo) 18 else 0

    private const val ORIGIN_Y = 173f
}

/** Where the moving parts are at this crank angle. */
internal class FrontShape(val scene: EngineScene) {
    val build = scene.build
    val angle = scene.crankAngle
    val hasTurbo = build[AirParts.induction].isTurbo
    val pinX = THROW * sin(angle * DEGREE)
    val pinY = CRANK_Y - THROW * cos(angle * DEGREE)

    /** Height of the pin that joins rod and piston, and of the piston's top. */
    val wristY = pinY - sqrt(ROD * ROD - pinX * pinX)
    val crown = wristY - 40

    private val extraDuration = floatArrayOf(0f, 8f, 16f, 24f, 6f)[build.optionIn(TopEndParts.cams)]
    val intakeOpen = valveLift(angle, 345 - extraDuration, 590 + extraDuration)
    val exhaustOpen = valveLift(angle, 130 - extraDuration, 375 + extraDuration)
}

internal const val BORE = 63f
internal const val THROW = 52f
internal const val ROD = 165f
internal const val CRANK_Y = 330f
internal const val TURBO_X = 232f
internal const val TURBO_Y = 96f

internal fun <T> Build.pick(category: Category<*>, options: List<T>) = options[optionIn(category)]
