package com.tortugas12.carsim.render.engine

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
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
import com.tortugas12.carsim.render.DialArt
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.render.TURN
import com.tortugas12.carsim.render.dial
import com.tortugas12.carsim.render.inDp
import com.tortugas12.carsim.render.rememberCanvasText
import com.tortugas12.carsim.render.rememberDialArt
import com.tortugas12.carsim.sim.Category
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** How the engine screen is being looked at. */
data class StageView(
    val side: EngineSide,
    /** False while a menu covers part of the screen. */
    val showsGauges: Boolean = true,
    /** True when the player asked Android to remove animations. */
    val isCalm: Boolean = false,
    val showsLamps: Boolean = showsGauges,
    /** The parts to light up, drawn in front of everything else. */
    val focus: Set<Category<*>> = emptySet(),
    /** Draws the whole car in place of the engine. */
    val showsCar: Boolean = false,
    /** Whether the key gives the gauges power. Without it they are dim. */
    val isPowered: Boolean = true,
)

/**
 * The running engine with its gauges. [time] counts real seconds, and a change in it draws the next frame. A tap on
 * a part reports it to [onPart].
 */
@Composable
fun EngineStage(
    room: EngineRoom,
    view: StageView,
    time: State<Float>,
    modifier: Modifier = Modifier,
    onPart: (Category<*>) -> Unit = {},
) {
    val text = rememberCanvasText()
    val art = rememberDialArt()
    val outline = rememberGraphicsLayer()
    val tint = rememberGraphicsLayer()
    val ghost = rememberGraphicsLayer()
    val raised = if (view.focus.isEmpty()) 0f else 1f
    val fade by animateFloatAsState(raised, tween(FADING), label = "see-through")
    // The last parts picked, so that the rest can fade back in around them once the choice is dropped.
    val picked = remember { LastPicked() }
    if (view.focus.isNotEmpty()) picked.parts = view.focus
    // Read the rendered engine ahead, away from the screen's thread.
    val isRendered = view.side == EngineSide.All && !view.showsCar
    val build = room.car.build
    LaunchedEffect(isRendered, build) { if (isRendered) withContext(Dispatchers.Default) { IsoView.preload(build) } }
    val description =
        if (view.showsCar) "The whole car" else "Engine, seen from the ${view.side.title.lowercase()}"
    val dim by animateFloatAsState(if (view.isPowered) 0f else UNPOWERED, label = "power")
    Canvas(modifier.tapsParts(room, view, onPart).semantics { contentDescription = description }) {
        val layout = layoutOf(view, size.width / density, size.height / density)
        val frame = StageFrame(room, view, layout, time.value)
        inDp(text) {
            gauges(frame, art)
            shade(frame.layout, dim)
        }
        engine(frame, text, ghost, picked.parts, fade)
        val light = Spotlight(outline, tint)
        val failing = room.failingParts()
        if (failing.isNotEmpty()) spotlight(frame, text, failing, light)
        inDp(text) {
            cylinderLamps(frame)
            if (view.focus.isEmpty()) pointAtProblem(frame, it)
        }
    }
}

private const val FADING = 260

/** How much of the other parts still shows while one is being worked on. */
private const val GHOST = 0.3f

private class LastPicked(var parts: Set<Category<*>> = emptySet())

/** The engine. While [parts] are being worked on, [fade] turns everything else see-through. */
private fun DrawScope.engine(
    frame: StageFrame,
    text: CanvasText,
    ghost: GraphicsLayer,
    parts: Set<Category<*>>,
    fade: Float,
) {
    if (fade <= 0f) {
        inDp(text) { drawEngine(frame) }
        return
    }
    ghost.record(Density(density, fontScale), layoutDirection, size.toIntSize()) {
        inDp(text) { drawEngine(frame) }
    }
    ghost.alpha = 1f - fade * (1f - GHOST)
    drawLayer(ghost)
    inDp(text, only = parts) { drawEngine(frame) }
}

private fun layoutOf(view: StageView, width: Float, height: Float): StageLayout {
    val area = Size(width, height)
    return if (view.showsGauges) arrangeStage(area) else engineOnly(area, view.showsLamps)
}

private fun StageView.drawings(layout: StageLayout) =
    if (showsCar) listOf(PlacedDrawing(CarView, layout.engine)) else layout.place(side)

private fun Modifier.tapsParts(room: EngineRoom, view: StageView, onPart: (Category<*>) -> Unit) =
    pointerInput(view) {
        detectTapGestures { tap ->
            val layout = layoutOf(view, size.width / density, size.height / density)
            val build = room.car.build
            view.drawings(layout)
                .flatMap { placed -> placed.drawing.places(build).map { it.key to placed.onScreen(it.value) } }
                .minByOrNull { (_, place) -> (place - tap / density).getDistance() }
                ?.takeIf { (_, place) -> (place - tap / density).getDistance() <= REACH }
                ?.let { (part, _) -> onPart(part) }
        }
    }

/** How far from a part, in dp, a tap still means it. */
private const val REACH = 44f

internal class StageFrame(
    val room: EngineRoom,
    val view: StageView,
    val layout: StageLayout,
    time: Float,
) {
    val scene = room.scene(view.isCalm).copy(focus = view.focus)
    val drawings = view.drawings(layout)
    val problem = room.problemInSight()

    /** A slow throb that draws the eye, from 0.4 to 1. */
    val pulse = if (view.isCalm) 0.8f else 0.7f + 0.3f * sin(time * 3.85f)
}

private fun Pen.shade(layout: StageLayout, dim: Float) {
    if (dim <= 0f) return
    (listOfNotNull(layout.tachometer) + layout.small).forEach {
        dot(it.center.x, it.center.y, it.radius + 2, Palette.Background.copy(alpha = dim))
    }
}

private const val UNPOWERED = 0.55f

private fun Pen.gauges(frame: StageFrame, art: DialArt) {
    val place = frame.layout.tachometer ?: return
    val gauges = gaugesOf(frame.room, place.radius)
    dial(place, gauges.tachometer, art)
    frame.layout.small.zip(gauges.small).forEach { (at, model) -> dial(at, model, art) }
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
) {
    val measures = Density(density, fontScale)
    val paint: DrawScope.() -> Unit = { inDp(text, only = parts) { drawEngine(frame) } }
    for (layer in listOf(light.outline, light.tint)) {
        layer.record(measures, layoutDirection, size.toIntSize(), paint)
        layer.colorFilter = ColorFilter.tint(Palette.Red)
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
