package com.tortugas12.carsim.render.engine

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import com.tortugas12.carsim.render.DialPlace

/** Where the engine and its gauges go, in dp. */
data class StageLayout(
    val engine: Rect,
    val tachometer: DialPlace? = null,
    val small: List<DialPlace> = emptyList(),
    /** Center of the first cylinder lamp. */
    val lamps: Offset? = null,
)

const val LAMP_GAP = 27f
private const val EDGE = 14f
private const val WIDE_FROM = 400

/** With a menu open, only the engine fits. */
fun engineOnly(area: Size, showsLamps: Boolean = false) = StageLayout(
    Rect(8f, 10f, area.width - 8, area.height - 10),
    lamps = Offset(8 + LAMP_GAP / 2, area.height - 40).takeIf { showsLamps },
)

/** Gauges stand beside the engine where there is room, and above it otherwise. */
fun arrangeStage(area: Size) =
    if (area.width > area.height && area.width > WIDE_FROM) arrangeWide(area) else arrangeTall(area)

private fun arrangeTall(area: Size): StageLayout {
    val radius = minOf(area.width * 0.08f, area.height * 0.088f, 48f).coerceAtLeast(20f)
    val large = radius * 1.62f
    val gap = (area.width - 24 - large * 2 - radius * 8) / 4
    val small = List(4) {
        val x = 12 + large * 2 + gap * (it + 1) + radius * (2 * it + 1)
        DialPlace(Offset(x, 10 + radius + (large - radius) * 0.35f), radius)
    }
    val engine = Rect(4f, large * 2 + 14, area.width - 4, area.height - 8)
    return StageLayout(
        engine,
        DialPlace(Offset(12 + large, 10 + large), large),
        small,
        lamps = Offset(area.width - 12 - LAMP_GAP * 3.5f, engine.top + 14),
    )
}

private fun arrangeWide(area: Size): StageLayout {
    val large = minOf(area.height * 0.17f, area.width * 0.105f, 104f)
    val radius = minOf(large * 0.6f, area.height * 0.08f)
    val small = List(4) {
        val row = it / 2
        val column = it % 2
        val x = 14 + radius + column * (radius * 2 + 10)
        DialPlace(Offset(x, large * 2 + 28 + radius + row * (radius * 2 + 22)), radius)
    }
    val engine = Rect(maxOf(large * 2, radius * 4) + 26, EDGE, area.width - EDGE, area.height - 10)
    return StageLayout(
        engine,
        DialPlace(Offset(large + EDGE, large + EDGE), large),
        small,
        lamps = Offset(engine.left + 4 + LAMP_GAP / 2, engine.bottom - 30),
    )
}

enum class EngineSide(val id: String, val title: String, val drawing: EngineDrawing?) {
    Front("front", "Front", FrontView),
    Side("side", "Side", SideView),
    Top("top", "Top", TopView),
    All("all", "All", null),
    ;

    companion object {
        fun withId(id: String) = entries.find { it.id == id } ?: Front
    }
}

/** One engine drawing placed on the screen. */
data class PlacedDrawing(val drawing: EngineDrawing, val box: Rect) {
    val scale = minOf(box.width / drawing.width, box.height / drawing.height)
    val corner = Offset(
        box.left + (box.width - drawing.width * scale) / 2,
        box.top + (box.height - drawing.height * scale) / 2,
    )

    /** Turns a place on the drawing into a place on the screen. */
    fun onScreen(place: Offset) = corner + place * scale
}

fun StageLayout.place(side: EngineSide): List<PlacedDrawing> {
    val drawing = side.drawing
    return if (drawing != null) listOf(PlacedDrawing(drawing, engine)) else placeAll()
}

private fun StageLayout.placeAll(): List<PlacedDrawing> {
    val (width, height) = engine.size
    fun part(x: Float, y: Float, w: Float, h: Float) =
        Rect(Offset(engine.left + width * x, engine.top + height * y), Size(width * w, height * h))
    if (width <= height * 1.1f) {
        return listOf(
            PlacedDrawing(FrontView, part(0f, 0f, 1f, 0.42f)),
            PlacedDrawing(SideView, part(0f, 0.44f, 0.49f, 0.54f)),
            PlacedDrawing(TopView, part(0.51f, 0.44f, 0.49f, 0.54f)),
        )
    }
    return listOf(
        PlacedDrawing(FrontView, part(0f, 0f, 0.46f, 1f)),
        PlacedDrawing(SideView, part(0.47f, 0f, 0.53f, 0.49f)),
        PlacedDrawing(TopView, part(0.47f, 0.51f, 0.53f, 0.49f)),
    )
}
