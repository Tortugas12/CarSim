package com.tortugas12.carsim.render

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform

/** Draws simple shapes. Everything solid gets a dark edge unless told otherwise. */
open class ShapePen(private val scope: DrawScope) {
    fun box(x: Float, y: Float, width: Float, height: Float, corner: Float, fill: Brush, edge: Float = EDGE) {
        if (width <= 0 || height <= 0) return
        val at = Offset(x, y)
        val size = Size(width, height)
        val round = CornerRadius(minOf(corner, width / 2, height / 2))
        scope.drawRoundRect(fill, at, size, round)
        if (edge > 0) scope.drawRoundRect(Palette.Edge, at, size, round, Stroke(edge, join = StrokeJoin.Round))
    }

    fun box(x: Float, y: Float, width: Float, height: Float, corner: Float, fill: Color, edge: Float = EDGE) =
        box(x, y, width, height, corner, SolidColor(fill), edge)

    /** A plain rectangle without an edge. */
    fun block(x: Float, y: Float, width: Float, height: Float, fill: Brush) =
        scope.drawRect(fill, Offset(x, y), Size(width, height))

    fun block(x: Float, y: Float, width: Float, height: Float, fill: Color) =
        scope.drawRect(fill, Offset(x, y), Size(width, height))

    fun frame(x: Float, y: Float, width: Float, height: Float, line: Line) =
        shape(rectangle(x, y, width, height), line)

    fun dot(x: Float, y: Float, radius: Float, fill: Color, edge: Float = 0f) =
        dot(x, y, radius, SolidColor(fill), edge)

    fun dot(x: Float, y: Float, radius: Float, fill: Brush, edge: Float = 0f) {
        if (radius <= 0) return
        scope.drawCircle(fill, radius, Offset(x, y))
        if (edge > 0) ring(x, y, radius, Line(Palette.Edge, edge))
    }

    fun ring(x: Float, y: Float, radius: Float, line: Line) =
        scope.drawCircle(line.color, radius, Offset(x, y), style = Stroke(line.width))

    fun line(x1: Float, y1: Float, x2: Float, y2: Float, color: Color, width: Float) =
        scope.drawLine(color, Offset(x1, y1), Offset(x2, y2), width, StrokeCap.Round)

    /** A rendered picture, [side] wide, with its middle at ([x], [y]). Its height follows its shape. */
    fun picture(image: ImageBitmap, x: Float, y: Float, side: Float) {
        val size = side / image.width
        scope.withTransform({
            translate(x - side / 2, y - side * image.height / image.width / 2)
            scale(size, size, Offset.Zero)
        }) { drawImage(image, filterQuality = FilterQuality.High) }
    }

    /** A filled shape with a dark edge. */
    fun solid(path: Path, fill: Brush, edge: Float = EDGE) {
        scope.drawPath(path, fill)
        if (edge > 0) shape(path, Line(Palette.Edge, edge))
    }

    fun solid(path: Path, fill: Color, edge: Float = EDGE) = solid(path, SolidColor(fill), edge)

    fun shape(path: Path, line: Line) = with(line) {
        val effect = dash?.let { PathEffect.dashPathEffect(floatArrayOf(it.first, it.second), dashOffset) }
        scope.drawPath(path, color, style = Stroke(width, cap = cap, join = StrokeJoin.Round, pathEffect = effect))
    }

    /** A hose or tube along [path]. */
    fun pipe(path: Path, radius: Float, color: Color) {
        shape(path, Line(Palette.Edge, radius * 2 + PIPE_EDGE))
        shape(path, Line(color, radius * 2))
        shape(path, Line(Palette.Shine, radius / 2))
    }

    private companion object {
        const val EDGE = 3f
        const val PIPE_EDGE = 6f
    }
}

data class Line(
    val color: Color,
    val width: Float,
    val dash: Pair<Float, Float>? = null,
    val dashOffset: Float = 0f,
    val cap: StrokeCap = StrokeCap.Round,
)
