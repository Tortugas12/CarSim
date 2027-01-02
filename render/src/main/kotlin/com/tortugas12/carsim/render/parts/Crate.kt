package com.tortugas12.carsim.render.parts

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.font.FontWeight
import com.tortugas12.carsim.render.Anchor
import com.tortugas12.carsim.render.CanvasText
import com.tortugas12.carsim.render.LabelStyle
import com.tortugas12.carsim.render.rememberCanvasText
import com.tortugas12.carsim.render.tierOf
import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.sim.PartSpec
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/*
 * The delivery crate, ported from the original. It is drawn on a field 320 wide and 260 high, around the middle
 * of the crate's top edge. [opening] runs from 0, shut, to 1, with the part risen out of it.
 */

private const val FIELD_WIDTH = 320f
private const val FIELD_HEIGHT = 260f
private const val STANDS_AT = 0.66f
private const val SHAKES_UNTIL = 0.42f
private const val LID_TIME = 0.3f
private const val RISE_FROM = 0.5f
private const val RISE_TIME = 0.42f

private val Wood = Color(0xFFA5713F)
private val Seam = Color(0xFF6D4523)
private val Corner = Color(0xFF8A5A2E)
private val Lid = Color(0xFFB98250)
private val Inside = Color(0xFF2A1C12)
private val Stamp = LabelStyle(Color(0xFF4A2C12), weight = FontWeight.Bold, anchor = Anchor.Center)

@Composable
fun DeliveryCrate(category: Category<PartSpec>, option: Int, opening: Float, modifier: Modifier = Modifier) {
    val text = rememberCanvasText()
    Canvas(modifier) {
        val fit = min(size.width / FIELD_WIDTH, size.height / FIELD_HEIGHT)
        val shake = if (opening < SHAKES_UNTIL) sin(opening * 95) * 0.03f * opening * 2.4f else 0f
        translate(size.width / 2, size.height * STANDS_AT) {
            scale(fit, Offset.Zero) {
                val turned = Math.toDegrees(shake.toDouble()).toFloat()
                rotate(turned, Offset.Zero) { crate(category, option, opening, text) }
            }
        }
    }
}

private fun DrawScope.crate(category: Category<PartSpec>, option: Int, opening: Float, text: CanvasText) {
    val open = ((opening - SHAKES_UNTIL) / LID_TIME).coerceIn(0f, 1f)
    val left = 1 - ((opening - RISE_FROM) / RISE_TIME).coerceIn(0f, 1f)
    val rise = 1 - left * left * left
    if (open > 0) rays(tierOf(category, option).color, opening, open)
    block(-80f, -22f, 160f, 24f, Inside)
    // The part grows as it comes up. Its drawing runs 50 units each way.
    if (open > 0) drawPart(category, option, text, (20 + rise * 46) / 50, Offset(0f, 6 - rise * 76))
    front(text)
    translate(0f, -12 - open * 120) {
        rotate(Math.toDegrees(open * 1.5).toFloat(), Offset.Zero) {
            block(-90f, -12f, 180f, 22f, Lid.copy(alpha = 1 - open))
        }
    }
}

private fun DrawScope.block(x: Float, y: Float, width: Float, height: Float, color: Color) =
    drawRect(color, Offset(x, y), Size(width, height))

private fun DrawScope.front(text: CanvasText) {
    block(-84f, 0f, 168f, 84f, Wood)
    listOf(22f, 46f, 68f).forEach { drawLine(Seam, Offset(-82f, it), Offset(82f, it), strokeWidth = 3f) }
    block(-84f, 0f, 14f, 84f, Corner)
    block(70f, 0f, 14f, 84f, Corner)
    with(text) { label("THIS WAY UP", 0f, 52f, Stamp, sizePx = 17f) }
}

private fun DrawScope.rays(color: Color, turn: Float, strength: Float) = translate(0f, -50f) {
    val glow = Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), Offset.Zero, 200f)
    repeat(12) {
        val from = it * 2 * Math.PI.toFloat() / 12 + turn * 0.5f
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(cos(from) * 210, sin(from) * 210)
            lineTo(cos(from + 0.24f) * 210, sin(from + 0.24f) * 210)
            close()
        }
        drawPath(path, glow, alpha = strength * 0.5f)
    }
}
