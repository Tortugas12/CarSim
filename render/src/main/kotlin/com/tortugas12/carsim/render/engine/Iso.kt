package com.tortugas12.carsim.render.engine

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import com.tortugas12.carsim.render.Line
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.sim.Category

/**
 * A fixed corner view of things in space: x runs along the crankshaft towards the viewer's right, y towards the
 * viewer's left, and z up.
 */
internal fun iso(x: Float, y: Float, z: Float) = Offset((x - y) * COS, (x + y) * SIN - z)

private const val COS = 0.866f
private const val SIN = 0.5f

/** A circle lying flat shows as an ellipse this much wider and lower. */
private const val WIDE = 1.22f
private const val LEFT_SHADE = 0.25f
private const val RIGHT_SHADE = 0.45f
private const val LOW = 0.71f

internal class IsoSpan(val from: Float, val to: Float) {
    val middle get() = (from + to) / 2
}

internal class IsoPaint(val color: Color, val alpha: Float = 1f)

private fun face(corners: List<Offset>) = Path().apply {
    moveTo(corners[0].x, corners[0].y)
    corners.drop(1).forEach { lineTo(it.x, it.y) }
    close()
}

/** A box: the top and the two sides that face the viewer, each in its own shade. */
internal fun Pen.cuboid(x: IsoSpan, y: IsoSpan, z: IsoSpan, paint: IsoPaint) {
    fun side(path: Path, shade: Float) {
        solid(path, lerp(paint.color, Color.Black, shade).copy(alpha = paint.alpha), edge = 0f)
        shape(path, Line(Palette.Shine, 1.5f))
    }
    val corner = { px: Float, py: Float, pz: Float -> iso(px, py, pz) }
    val top = listOf(
        corner(x.from, y.from, z.to), corner(x.to, y.from, z.to),
        corner(x.to, y.to, z.to), corner(x.from, y.to, z.to),
    )
    val left = listOf(
        corner(x.from, y.to, z.to), corner(x.to, y.to, z.to),
        corner(x.to, y.to, z.from), corner(x.from, y.to, z.from),
    )
    val right = listOf(
        corner(x.to, y.from, z.to), corner(x.to, y.to, z.to),
        corner(x.to, y.to, z.from), corner(x.to, y.from, z.from),
    )
    side(face(top), 0f)
    side(face(left), LEFT_SHADE)
    side(face(right), RIGHT_SHADE)
}

/** A round thing standing up, such as a piston. */
internal fun Pen.drum(x: Float, y: Float, z: IsoSpan, radius: Float, color: Color) {
    val bottom = iso(x, y, z.from)
    val top = iso(x, y, z.to)
    val wide = radius * WIDE
    disc(bottom, radius, lerp(color, Color.Black, 0.4f))
    block(top.x - wide, top.y, wide * 2, bottom.y - top.y, lerp(color, Color.Black, 0.2f))
    disc(top, radius, color)
}

private fun Pen.disc(center: Offset, radius: Float, color: Color) =
    at(center.x, center.y, scaleX = WIDE, scaleY = LOW) { dot(0f, 0f, radius, color) }

/** A tube through points in space. */
internal fun Pen.tube(radius: Float, color: Color, points: List<Triple<Float, Float, Float>>) {
    val path = Path()
    points.forEachIndexed { index, (x, y, z) ->
        val at = iso(x, y, z)
        if (index == 0) path.moveTo(at.x, at.y) else path.lineTo(at.x, at.y)
    }
    pipe(path, radius, color)
}

internal fun xyz(x: Float, y: Float, z: Float) = Triple(x, y, z)

/** Draws a part, raised out of its place while it is the one being worked on. */
internal fun Pen.piece(scene: EngineScene, category: Category<*>, draw: Pen.() -> Unit) = part(category) {
    val rise = if (category in scene.focus) -RISE * scene.lift else 0f
    at(0f, rise) { draw() }
}

private const val RISE = 56f
