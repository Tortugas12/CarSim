package com.tortugas12.carsim.render.engine

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.tortugas12.carsim.game.POUND_FEET
import com.tortugas12.carsim.game.engine.EngineRoom
import com.tortugas12.carsim.game.engine.ProblemBand
import com.tortugas12.carsim.game.engine.RunGraph
import com.tortugas12.carsim.game.roundHalfUp
import com.tortugas12.carsim.game.roundToTens
import com.tortugas12.carsim.game.withCommas
import com.tortugas12.carsim.render.Anchor
import com.tortugas12.carsim.render.LabelStyle
import com.tortugas12.carsim.render.Line
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.render.inDp
import com.tortugas12.carsim.render.rememberCanvasText
import com.tortugas12.carsim.sim.engine.WheelPoint
import kotlin.math.ceil

/** Power, torque and problems by rpm. It fills in during a run. */
@Composable
fun RevGraph(room: EngineRoom, time: State<Float>, modifier: Modifier = Modifier) {
    val text = rememberCanvasText()
    Canvas(modifier.semantics { contentDescription = "Power and problems by engine speed" }) {
        time.value
        inDp(text) { area -> revGraph(RevGraphFrame(room, area)) }
    }
}

/** The left edge is at 1,000 rpm, and the right edge at the next full thousand past the rev limit. */
class RevScale(private val width: Float, revLimit: Double) {
    val top = ceil(revLimit / 1000) * 1000
    private val span = width - LEFT - RIGHT
    val left = LEFT
    val right = width - RIGHT

    fun x(rpm: Double) = LEFT + ((rpm - 1000) / (top - 1000)).coerceIn(0.0, 1.0).toFloat() * span
    fun rpm(x: Float) = 1000 + ((x - LEFT) / span).coerceIn(0f, 1f) * (top - 1000)

    private companion object {
        const val LEFT = 34f
        const val RIGHT = 10f
    }
}

private class RevGraphFrame(val room: EngineRoom, val area: Size) {
    val scale = RevScale(area.width, room.car.revLimit)
    val graph: RunGraph? = room.currentGraph
    val reached = graph?.revealedTo ?: 0.0
    val bands: List<ProblemBand> = graph?.bands.orEmpty().filter { it.startsAt <= reached }.take(MOST_BANDS)
    val base = area.height - 20
    val top = 32f
    val curveBase = base - bands.size * BAND_HEIGHT - 4

    companion object {
        const val MOST_BANDS = 5
        const val BAND_HEIGHT = 17f
    }
}

private fun Pen.revGraph(frame: RevGraphFrame) {
    val (width, height) = frame.area
    box(0f, 0f, width, height, 8f, Color(0xC70E1011), edge = 0f)
    var rpm = 1000.0
    while (rpm <= frame.scale.top) {
        val x = frame.scale.x(rpm)
        line(x, frame.top, x, frame.base, Palette.Grid, 1f)
        label("${(rpm / 1000).toInt()}k", x, frame.base + 15, LabelStyle(Palette.Dim, anchor = Anchor.Center))
        rpm += 1000
    }
    val graph = frame.graph
    if (graph != null && frame.reached >= FIRST_POINT) curves(frame, graph) else hint(frame)
    val place = BandPlace(
        frame.scale.left, frame.base - frame.bands.size * RevGraphFrame.BAND_HEIGHT, RevGraphFrame.BAND_HEIGHT,
        frame.scale::x,
    )
    problemBands(frame.bands, frame.reached, place)
    marker(frame)
}

private const val FIRST_POINT = 1800

private fun Pen.curves(frame: RevGraphFrame, graph: RunGraph) {
    val older = frame.room.olderGraph?.takeIf { it != graph }
    val highest = (graph.points.flatMap { listOf(it.engine.horsepower, it.engine.torque * POUND_FEET) } +
        older?.points.orEmpty().map { it.horsepower }).max()
    val top = ceil(highest / 50) * 50
    fun y(value: Double) = frame.curveBase - (value / top).toFloat() * (frame.curveBase - frame.top)
    for (mark in listOf(0.0, top / 2, top)) {
        label("${roundHalfUp(mark)}", frame.scale.left - 5, y(mark) + 4, LabelStyle(Palette.Dim, anchor = Anchor.End))
    }
    fun trace(points: List<WheelPoint>, line: Line, value: (WheelPoint) -> Double) {
        val path = Path()
        points.forEachIndexed { index, point ->
            val x = frame.scale.x(point.rpm)
            if (index == 0) path.moveTo(x, y(value(point))) else path.lineTo(x, y(value(point)))
        }
        shape(path, line)
    }
    older?.let { trace(it.points, Line(Color(0xFFA5452F), 1.5f, 5f to 5f)) { point -> point.horsepower } }
    val run = graph.points.filter { it.rpm <= frame.reached }
    trace(run, Line(CrankPower, 1.5f, 2f to 3f)) { it.engine.horsepower }
    trace(run, Line(CrankTorque, 1.5f, 2f to 3f)) { it.engine.torque * POUND_FEET }
    trace(run, Line(Palette.Cool, 3f)) { it.torque * POUND_FEET }
    trace(run, Line(Palette.Red, 3f)) { it.horsepower }
    peaks(run, graph.efficiency)
}

private val CrankPower = Color(0xFFFF9A80)
private val CrankTorque = Color(0xFFA9DDE1)

private fun Pen.peaks(run: List<WheelPoint>, efficiency: Double) {
    val power = run.maxOfOrNull { it.horsepower } ?: 0.0
    val bold = LabelStyle(Palette.Red, sizeSp = 15, weight = FontWeight.Bold)
    val wheel = "${roundHalfUp(power)} whp"
    label(wheel, 10f, 17f, bold)
    val crank = "${roundHalfUp(power / efficiency)} at the crank (dotted)"
    label(crank, 20 + widthOf(wheel, bold), 17f, LabelStyle(Palette.Dim, sizeSp = 14))
}

/** What to do when there is nothing to show yet. */
private fun Pen.hint(frame: RevGraphFrame) {
    val room = frame.room
    val words = when {
        frame.graph != null -> if (room.engine.isRunning) "Building revs" else "Starting"
        room.heldRpm != null -> return
        !room.engine.isLoaded -> "Free rev: no load, so no power to measure"
        else -> "Press Run to graph power and problems"
    }
    val middle = (frame.scale.left + frame.scale.right) / 2
    val style = LabelStyle(Palette.Dim, sizeSp = 15, anchor = Anchor.Center)
    val isTooWide = widthOf(words, style) > frame.scale.right - frame.scale.left
    val lines = if (isTooWide) words.splitInHalf() else listOf(words)
    lines.forEachIndexed { index, line -> label(line, middle, frame.base / 2 + 6 + index * 19, style) }
}

private fun String.splitInHalf(): List<String> {
    val space = indexOf(' ', length / 2)
    return if (space < 0) listOf(this) else listOf(substring(0, space), substring(space + 1))
}

/** The line that shows the engine's speed now. */
private fun Pen.marker(frame: RevGraphFrame) {
    val room = frame.room
    val rpm = room.engine.rpm
    if (rpm <= 1050) return
    val x = frame.scale.x(rpm)
    line(x, 6f, x, frame.base, Palette.Ink, 2f)
    if (!room.isBusy && room.replay == null) return
    val middle = x.coerceIn(30f, frame.area.width - 30)
    box(middle - 26, -12f, 52f, 21f, 4f, Palette.Ink, edge = 0f)
    val style = LabelStyle(Palette.Background, sizeSp = 15, weight = FontWeight.Bold, anchor = Anchor.Center)
    label(withCommas(roundToTens(rpm)), middle, 4f, style)
}
