package com.tortugas12.carsim.render.engine

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import com.tortugas12.carsim.game.engine.ProblemSpot
import com.tortugas12.carsim.game.faults.Fault
import com.tortugas12.carsim.render.Anchor
import com.tortugas12.carsim.render.LabelStyle
import com.tortugas12.carsim.render.Line
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.render.glow
import kotlin.math.hypot

private val LampOff = Color(40, 44, 46)
private val LampOn = Color(255, 194, 86)
private val Alarms = setOf(Fault.Overloaded, Fault.GasketLeak, Fault.Knock)

/** Four numbered lamps that flash as the cylinders fire, and turn red for one that did not. */
internal fun Pen.cylinderLamps(frame: StageFrame) {
    val first = frame.layout.lamps ?: return
    frame.scene.fire.forEachIndexed { index, fire ->
        val isDead = frame.scene.missed[index] > 0.3f
        val x = first.x + index * LAMP_GAP
        dot(x, first.y, 11f, if (isDead) Palette.Red else lerp(LampOff, LampOn, fire.coerceIn(0f, 1f)))
        ring(x, first.y, 11f, Line(Palette.Shaft, 2f))
        val color = if (fire > 0.5f || isDead) Palette.Background else Palette.Dim
        label("${index + 1}", x, first.y + 5, LabelStyle(color, weight = FontWeight.Bold, anchor = Anchor.Center))
    }
}

/** Names the worst problem right where it is happening. */
internal fun Pen.pointAtProblem(frame: StageFrame, area: Size) {
    val problem = frame.problem ?: return
    if (problem.fault in Alarms) redEdges(area, frame.pulse)
    val place = frame.screenPlace(problem) ?: return
    callout(place, frame.nameOf(problem), area)
}

/** Prefers the drawing that shows the part best, when several are on the screen. */
private fun StageFrame.screenPlace(problem: ProblemSpot): Offset? {
    val part = problem.part
    val best = drawings.find { it.drawing == SideView }
    val order = listOfNotNull(best) + drawings
    return order.firstNotNullOfOrNull { placed ->
        val place = if (part == null) placed.drawing.cylinders[problem.cylinder] else {
            placed.drawing.places(scene.build)[part]
        }
        place?.let(placed::onScreen)
    }
}

/** The front view only shows cylinder 1, so there it can't say which cylinder misfired. */
private fun StageFrame.nameOf(problem: ProblemSpot) =
    if (problem.fault == Fault.Misfire && view.side != EngineSide.Front) {
        "Cylinder ${problem.cylinder + 1} did not fire"
    } else {
        problem.fault.title
    }

private fun Pen.redEdges(area: Size, pulse: Float) {
    val radius = maxOf(area.width, area.height) * 0.72f
    val clear = (minOf(area.width, area.height) * 0.4f / radius).coerceAtMost(0.9f)
    val red = glow(
        area.width / 2, area.height / 2, radius,
        clear to Palette.Red.copy(alpha = 0f), 1f to Palette.Red.copy(alpha = 0.34f * pulse),
    )
    block(0f, 0f, area.width, area.height, red)
}

private fun Pen.callout(place: Offset, words: String, area: Size) {
    val style = LabelStyle(Palette.OnRed, sizeSp = 17, weight = FontWeight.Bold, anchor = Anchor.Center)
    val width = widthOf(words, style) + 22
    val beside = if (place.x > area.width / 2) -width - 30 else 30f
    val x = (place.x + beside).coerceIn(8f, maxOf(8f, area.width - width - 8))
    val y = (place.y - 70).coerceIn(8f, maxOf(8f, area.height - 60))
    val joint = place.x.coerceIn(x + 10, x + width - 10)
    if (hypot(joint - place.x, y + 15 - place.y) > 4) line(place.x, place.y, joint, y + 15, Palette.Red, 3f)
    dot(place.x, place.y, 5f, Palette.Red)
    box(x, y, width, 30f, 5f, Palette.Red, edge = 0f)
    label(words, x + width / 2, y + 21, style)
}
