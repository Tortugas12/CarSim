package com.tortugas12.carsim.render

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import com.tortugas12.carsim.sim.Category

/**
 * Draws the machinery, in the units of whichever drawing is open.
 *
 * Wrap the drawing of each part in [part]. With [only] set, everything else is left out, so a part can be drawn
 * again by itself to outline or light it in its real shape.
 */
class Pen(private val scope: DrawScope, private val text: CanvasText, private val only: Set<Category<*>>? = null) :
    ShapePen(scope) {
    fun part(category: Category<*>, draw: Pen.() -> Unit) {
        if (only == null || category in only) draw()
    }

    /** Anything that isn't a part the player can change. */
    fun rest(draw: Pen.() -> Unit) {
        if (only == null) draw()
    }

    /** Only when [category] is drawn by itself, never as part of the whole picture. */
    fun alone(category: Category<*>, draw: Pen.() -> Unit) {
        if (only != null && category in only) draw()
    }

    /** Draws with the origin moved to ([x], [y]), turned by [degrees] and resized by [scaleX] and [scaleY]. */
    fun at(x: Float, y: Float, degrees: Float = 0f, scaleX: Float = 1f, scaleY: Float = scaleX, draw: Pen.() -> Unit) {
        val pen = this
        scope.withTransform({
            translate(x, y)
            rotate(degrees, Offset.Zero)
            scale(scaleX, scaleY, Offset.Zero)
        }) { pen.draw() }
    }

    /** Lettering that is part of the drawing, so it grows and shrinks with it. */
    fun words(words: String, x: Float, baseline: Float, size: Float, color: Color) = with(text) {
        val style = LabelStyle(color, weight = FontWeight.Bold, anchor = Anchor.Center)
        scope.label(words, x, baseline, style, size)
    }

    /** Text to read. It follows the text size chosen in Android's settings. */
    fun label(words: String, x: Float, baseline: Float, style: LabelStyle = LabelStyle()) = with(text) {
        scope.label(words, x, baseline, style, style.sizeSp * scope.fontScale)
    }

    fun widthOf(words: String, style: LabelStyle) = with(text) { scope.widthOf(words, style.sizeSp * scope.fontScale) }

    fun clip(path: Path, draw: Pen.() -> Unit) {
        val pen = this
        scope.withTransform({ clipPath(path) }) { pen.draw() }
    }
}
