package com.tortugas12.carsim.render.engine

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.toIntSize
import com.tortugas12.carsim.game.engine.EngineRoom
import com.tortugas12.carsim.game.engine.failingParts
import com.tortugas12.carsim.game.engine.problemInSight
import com.tortugas12.carsim.render.CanvasText
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.render.TURN
import com.tortugas12.carsim.render.dial
import com.tortugas12.carsim.render.inDp
import com.tortugas12.carsim.render.rememberCanvasText
import com.tortugas12.carsim.sim.Category
import kotlin.math.cos
import kotlin.math.sin

/** How the engine screen is being looked at. */
data class StageView(
    val side: EngineSide,
    /** False while a menu covers part of the screen. */
    val showsGauges: Boolean = true,
    /** True when the player asked Android to remove animations. */
    val isCalm: Boolean = false,
    val showsLamps: Boolean = showsGauges,
)

/** The running engine with its gauges. [time] counts real seconds, and a change in it draws the next frame. */
@Composable
fun EngineStage(room: EngineRoom, view: StageView, time: State<Float>, modifier: Modifier = Modifier) {
    val text = rememberCanvasText()
    val outline = rememberGraphicsLayer()
    val tint = rememberGraphicsLayer()
    val description = "Engine, seen from the ${view.side.title.lowercase()}"
    Canvas(modifier.semantics { contentDescription = description }) {
        val area = Size(size.width / density, size.height / density)
        val layout = if (view.showsGauges) arrangeStage(area) else engineOnly(area, view.showsLamps)
        val frame = StageFrame(room, view, layout, time.value)
        inDp(text) {
            gauges(frame)
            drawEngine(frame)
        }
        val failing = room.failingParts()
        if (failing.isNotEmpty() && view.side != EngineSide.All) {
            spotlight(frame, text, failing, Spotlight(outline, tint))
        }
        inDp(text) {
            cylinderLamps(frame)
            pointAtProblem(frame, it)
        }
    }
}

internal class StageFrame(val room: EngineRoom, val view: StageView, val layout: StageLayout, time: Float) {
    val scene = room.scene(view.isCalm)
    val drawings = layout.place(view.side)
    val problem = room.problemInSight()

    /** A slow throb that draws the eye, from 0.4 to 1. */
    val pulse = if (view.isCalm) 0.8f else 0.7f + 0.3f * sin(time * 3.85f)
}

private fun Pen.gauges(frame: StageFrame) {
    val place = frame.layout.tachometer ?: return
    val gauges = gaugesOf(frame.room, place.radius)
    dial(place, gauges.tachometer)
    frame.layout.small.zip(gauges.small).forEach { (at, model) -> dial(at, model) }
}

private fun Pen.drawEngine(frame: StageFrame) = frame.drawings.forEach { placed ->
    at(placed.corner.x, placed.corner.y, scaleX = placed.scale) { placed.drawing.draw(this, frame.scene) }
}

private class Spotlight(val outline: GraphicsLayer, val tint: GraphicsLayer)

/** Draws [parts] again, in red and with a glowing outline in their real shape. */
private fun DrawScope.spotlight(
    frame: StageFrame,
    text: CanvasText,
    parts: Set<Category<*>>,
    light: Spotlight,
    color: Color = Palette.Red,
) {
    val measures = Density(density, fontScale)
    val paint: DrawScope.() -> Unit = { inDp(text, only = parts) { drawEngine(frame) } }
    for (layer in listOf(light.outline, light.tint)) {
        layer.record(measures, layoutDirection, size.toIntSize(), paint)
        layer.colorFilter = ColorFilter.tint(color)
    }
    light.outline.alpha = frame.pulse
    light.tint.alpha = 0.45f * frame.pulse
    val reach = 3 * density
    repeat(OUTLINE_COPIES) {
        val angle = it * TURN / OUTLINE_COPIES
        translate(cos(angle) * reach, sin(angle) * reach) { drawLayer(light.outline) }
    }
    paint()
    drawLayer(light.tint)
}

private const val OUTLINE_COPIES = 12
