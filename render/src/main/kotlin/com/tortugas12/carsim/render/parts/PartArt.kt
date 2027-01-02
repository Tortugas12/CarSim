package com.tortugas12.carsim.render.parts

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.tortugas12.carsim.render.CanvasText
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.render.rememberCanvasText
import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.sim.Induction
import com.tortugas12.carsim.sim.PartSpec

/** A drawing runs from -50 to 50 both ways, around its middle. */
private const val DRAWING_SPAN = 100f

/** A little room around the drawing, for parts that are turned. */
private const val ROOM = 1.08f

/** A small picture of one part, colored by how good it is. */
@Composable
fun PartPicture(category: Category<PartSpec>, option: Int, modifier: Modifier = Modifier) {
    val text = rememberCanvasText()
    Canvas(modifier) { drawPart(category, option, text, size.minDimension / (DRAWING_SPAN * ROOM)) }
}

/** Draws the part around [middle], [scale] pixels to each of the drawing's units. */
internal fun DrawScope.drawPart(
    category: Category<PartSpec>,
    option: Int,
    text: CanvasText,
    scale: Float,
    middle: Offset = center,
) {
    val piece = Piece(category, option)
    val pen = Pen(this, text)
    pen.at(middle.x, middle.y, scaleX = scale) { drawing(piece) }
}

private val shapes: Map<String, Pen.(Piece) -> Unit> = mapOf(
    "pistons" to { piston(it.color) },
    "rods" to { rod(it.color) },
    "crank" to { crankshaft(it.color) },
    "oiling" to { oilPan(it.color) },
    "gasket" to { gasket(it.color) },
    "cams" to { camshaft(it.color) },
    "camgears" to { bigGear(it.color) },
    "flywheel" to { bigGear(it.color) },
    "springs" to { valveSprings(it.color) },
    "head" to { cylinderHead(it.color) },
    "induction" to { intake(it) },
    "manifold" to { runners(it.color) },
    "throttle" to { butterfly(it.color) },
    "wastegate" to { boostValve(it.color) },
    "intercooler" to { coolerCore(it.color) },
    "cooling" to { coolerCore(it.color) },
    "exman" to { exhaustHeader(it.color) },
    "exhaust" to { muffler(it.color) },
    "nitrous" to { bottle() },
    "injectors" to { injectors(it.color) },
    "pump" to { fuelPump(it.color) },
    "fuel" to { fuelCan(it) },
    "ignition" to { sparkPlug(it.color) },
    "ecu" to { computer(it.color) },
    "clutch" to { clutchDisc(it.color) },
    "gearbox" to { gearPair(it.color) },
    "diff" to { gearPair(it.color) },
    "shaft" to { driveShaft(it.color) },
    "axles" to { axle(it.color) },
    "tires" to { tire(it.color) },
    "dampers" to { damper(it.color) },
    "bars" to { swayBar(it.color) },
    "arms" to { controlArm(it.color) },
    "brakes" to { brakeDisc(it.color) },
    "weight" to { seat(it.color) },
    "aero" to { wing(it.color) },
)

private fun Pen.drawing(piece: Piece) {
    shapes.getValue(piece.category.id).invoke(this, piece)
}

/** Without a turbo, the induction shelf holds a supercharger, separate throttles or a filter. */
private fun Pen.intake(piece: Piece) {
    val spec = piece.spec as Induction
    when {
        spec.isTurbo -> turbo(spec, piece.color)
        spec.isSupercharger -> fuelPump(piece.color)
        spec.throttlePerCylinder -> runners(piece.color)
        else -> airFilter(isStock = piece.option == 0)
    }
}
