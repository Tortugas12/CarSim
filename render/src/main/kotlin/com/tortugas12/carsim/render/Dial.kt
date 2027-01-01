package com.tortugas12.carsim.render

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** What a round gauge shows. [redFrom] is where its red zone starts. */
data class DialModel(
    val value: Double,
    val range: ClosedFloatingPointRange<Double>,
    val text: String,
    val label: String,
    val redFrom: Double? = null,
    val ticks: Int = 8,
    val isAlarming: Boolean = false,
    /** Writes numbers around a large dial. */
    val numbers: ((Double) -> String)? = null,
)

data class DialPlace(val center: Offset, val radius: Float)

private const val START = 135f
private const val SWEEP = 270f
private val Needle = Color(0xFFFF7A3C)

/** A gauge with a needle. Its value is written below the middle, where the needle never goes. */
fun Pen.dial(place: DialPlace, model: DialModel) = at(place.center.x, place.center.y) {
    val radius = place.radius
    dot(0f, 0f, radius, Palette.Edge)
    ring(0f, 0f, radius, Line(Color(0xFF4A5051), maxOf(2f, radius * 0.05f)))
    model.redFrom?.let { red ->
        val zone = Path().apply { arc(0f, 0f, radius * 0.86f, model.angle(red), START + SWEEP) }
        shape(zone, Line(Palette.Red, radius * 0.08f, cap = StrokeCap.Butt))
    }
    repeat(model.ticks + 1) { tick(radius, model, it) }
    at(0f, 0f, model.angle(model.value)) {
        val needle = outline(-radius * 0.16f, -radius * 0.035f, radius * 0.8f, 0f, -radius * 0.16f, radius * 0.035f)
        solid(needle, if (model.isAlarming) Palette.Red else Needle, edge = 0f)
    }
    dot(0f, 0f, radius * 0.09f, Palette.Dark)
    readout(radius, model)
}

private fun DialModel.angle(at: Double): Float {
    val share = ((at - range.start) / (range.endInclusive - range.start)).coerceIn(0.0, 1.0)
    return START + SWEEP * share.toFloat()
}

private fun Pen.tick(radius: Float, model: DialModel, index: Int) {
    val value = model.range.start + (model.range.endInclusive - model.range.start) * index / model.ticks
    val angle = model.angle(value) * (PI / 180).toFloat()
    val x = cos(angle) * radius
    val y = sin(angle) * radius
    line(x * 0.9f, y * 0.9f, x * 0.76f, y * 0.76f, Palette.Ink, maxOf(1f, radius * 0.025f))
    val numbers = model.numbers ?: return
    if (radius <= 52) return
    val size = (radius * 0.17f).roundToInt().coerceAtLeast(13)
    label(numbers(value), x * 0.6f, y * 0.6f + size * 0.35f, LabelStyle(sizeSp = size, anchor = Anchor.Center))
}

private fun Pen.readout(radius: Float, model: DialModel) {
    val isLarge = radius > 60 || model.numbers != null
    val size = (radius * if (isLarge) 0.27f else 0.32f).roundToInt().coerceAtLeast(14)
    val color = if (model.isAlarming) Palette.Red else Palette.Ink
    val below = radius * if (isLarge) 0.62f else 0.66f
    label(model.text, 0f, below, LabelStyle(color, size, FontWeight.Bold, Anchor.Center))
    if (model.label.isEmpty()) return
    val labelY = if (isLarge) radius * 0.88f else radius + 15
    label(model.label, 0f, labelY, LabelStyle(Palette.Dim, anchor = Anchor.Center))
}
