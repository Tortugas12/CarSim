package com.tortugas12.carsim.render

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp

enum class Anchor { Start, Center, End }

/** How a label on a drawing looks. */
data class LabelStyle(
    val color: Color = Palette.Ink,
    val sizeSp: Int = 13,
    val weight: FontWeight = FontWeight.Medium,
    val anchor: Anchor = Anchor.Start,
)

/** Writes text onto drawings. Positions are the baseline, and sizes are in sp like all other text. */
class CanvasText(private val measurer: TextMeasurer) {
    fun DrawScope.label(text: String, x: Float, baseline: Float, style: LabelStyle = LabelStyle()) {
        val font = TextStyle(
            color = style.color,
            fontFamily = Saira,
            fontWeight = style.weight,
            fontSize = style.sizeSp.sp,
        )
        val layout = measurer.measure(text, font, softWrap = false, maxLines = 1)
        val left = when (style.anchor) {
            Anchor.Start -> x
            Anchor.Center -> x - layout.size.width / 2f
            Anchor.End -> x - layout.size.width
        }
        drawText(layout, topLeft = Offset(left, baseline - layout.firstBaseline))
    }
}

@Composable
fun rememberCanvasText(): CanvasText {
    val measurer = rememberTextMeasurer(cacheSize = LABEL_CACHE)
    return remember(measurer) { CanvasText(measurer) }
}

/** Enough to remember every label on the busiest page, so that animations don't lay text out again each frame. */
private const val LABEL_CACHE = 64
