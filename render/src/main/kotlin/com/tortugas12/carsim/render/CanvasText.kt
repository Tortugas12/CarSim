package com.tortugas12.carsim.render

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.tortugas12.carsim.sim.Category

enum class Anchor { Start, Center, End }

/** How a label on a drawing looks. */
data class LabelStyle(
    val color: Color = Palette.Ink,
    val sizeSp: Int = 13,
    val weight: FontWeight = FontWeight.Medium,
    val anchor: Anchor = Anchor.Start,
)

/** Writes text onto drawings. Positions are the baseline, and sizes are in sp unless [label] is given a pixel size. */
class CanvasText(private val measurer: TextMeasurer) {
    fun DrawScope.label(
        text: String,
        x: Float,
        baseline: Float,
        style: LabelStyle = LabelStyle(),
        sizePx: Float? = null,
    ) {
        val font = TextStyle(
            color = style.color,
            fontFamily = Saira,
            fontWeight = style.weight,
            fontSize = sizePx?.toSp() ?: style.sizeSp.sp,
        )
        val layout = measurer.measure(text, font, softWrap = false, maxLines = 1)
        val left = when (style.anchor) {
            Anchor.Start -> x
            Anchor.Center -> x - layout.size.width / 2f
            Anchor.End -> x - layout.size.width
        }
        drawText(layout, topLeft = Offset(left, baseline - layout.firstBaseline))
    }

    /** How wide bold text of [sizePx] is. */
    fun DrawScope.widthOf(text: String, sizePx: Float): Float {
        val font = TextStyle(fontFamily = Saira, fontWeight = FontWeight.Bold, fontSize = sizePx.toSp())
        return measurer.measure(text, font, softWrap = false, maxLines = 1).size.width.toFloat()
    }
}

/**
 * Opens a [Pen] that measures in dp, for drawings that are laid out like a screen. It is handed the size to fill.
 */
fun DrawScope.inDp(text: CanvasText, only: Set<Category<*>>? = null, draw: Pen.(Size) -> Unit) {
    val area = Size(size.width / density, size.height / density)
    scale(density, density, Offset.Zero) { Pen(this, text, only).draw(area) }
}

@Composable
fun rememberCanvasText(): CanvasText {
    val measurer = rememberTextMeasurer(cacheSize = LABEL_CACHE)
    return remember(measurer) { CanvasText(measurer) }
}

/** Enough to remember every label on the busiest page, so that animations don't lay text out again each frame. */
private const val LABEL_CACHE = 64
