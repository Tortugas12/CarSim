package com.tortugas12.carsim.render

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class ChartPoint(val x: Double, val y: Double)
data class ChartLine(
    val points: List<ChartPoint>,
    val color: Color,
    val widthDp: Float = 3f,
    val dashed: Boolean = false,
)
data class ChartAxis(val from: Double, val to: Double, val step: Double, val label: (Double) -> String)
data class ChartKey(val text: String, val color: Color)

data class ChartModel(
    val title: String,
    val x: ChartAxis,
    val y: ChartAxis,
    val lines: List<ChartLine>,
    val keys: List<ChartKey> = emptyList(),
)

/** A line graph with a grid. [description] is read aloud to people who can't see it. */
@Composable
fun LineChart(model: ChartModel, description: String, modifier: Modifier = Modifier) {
    val text = rememberCanvasText()
    Canvas(modifier.semantics { contentDescription = description }) { chart(model, text) }
}

private fun DrawScope.chart(model: ChartModel, text: CanvasText) {
    val plot = Rect(40.dp.toPx(), 28.dp.toPx(), size.width - 14.dp.toPx(), size.height - 26.dp.toPx())
    val scale = ChartScale(model, plot)
    grid(model, scale, text)
    heading(model, text)
    clipRect(plot.left, plot.top, plot.right, plot.bottom) { model.lines.forEach { line(it, scale) } }
}

private class ChartScale(private val model: ChartModel, val plot: Rect) {
    fun x(value: Double) = plot.left + share(value, model.x) * plot.width
    fun y(value: Double) = plot.bottom - share(value, model.y) * plot.height
    private fun share(value: Double, axis: ChartAxis) = ((value - axis.from) / (axis.to - axis.from)).toFloat()
}

private fun ChartAxis.ticks(every: Double = step) =
    generateSequence(from) { it + every }.takeWhile { it <= to + every / 1000 }.toList()

private fun DrawScope.grid(model: ChartModel, scale: ChartScale, text: CanvasText) {
    val plot = scale.plot
    val gap = plot.width / model.x.ticks().size
    val stepX = if (gap < 34.dp.toPx()) model.x.step * 2 else model.x.step
    val dim = LabelStyle(Palette.Dim)
    with(text) {
        model.x.ticks(stepX).forEach {
            val x = scale.x(it)
            drawLine(Palette.Grid, Offset(x, plot.top), Offset(x, plot.bottom), 1.dp.toPx())
            label(model.x.label(it), x, plot.bottom + 17.dp.toPx(), dim.copy(anchor = Anchor.Center))
        }
        model.y.ticks().forEach {
            val y = scale.y(it)
            drawLine(Palette.Grid, Offset(plot.left, y), Offset(plot.right, y), 1.dp.toPx())
            label(model.y.label(it), plot.left - 7.dp.toPx(), y + 4.dp.toPx(), dim.copy(anchor = Anchor.End))
        }
    }
}

private fun DrawScope.heading(model: ChartModel, text: CanvasText) = with(text) {
    label(model.title, 4.dp.toPx(), 17.dp.toPx(), LabelStyle(sizeSp = 14))
    model.keys.reversed().forEachIndexed { index, key ->
        val style = LabelStyle(key.color, sizeSp = 15, weight = FontWeight.Bold, anchor = Anchor.End)
        label(key.text, size.width - (14 + index * 46).dp.toPx(), 17.dp.toPx(), style)
    }
}

private fun DrawScope.line(line: ChartLine, scale: ChartScale) {
    if (line.points.isEmpty()) return
    val path = Path().apply {
        line.points.forEachIndexed { index, point ->
            val x = scale.x(point.x)
            val y = scale.y(point.y)
            if (index == 0) moveTo(x, y) else lineTo(x, y)
        }
    }
    val dashes = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())).takeIf { line.dashed }
    drawPath(path, line.color, style = Stroke(line.widthDp.dp.toPx(), join = StrokeJoin.Round, pathEffect = dashes))
}
