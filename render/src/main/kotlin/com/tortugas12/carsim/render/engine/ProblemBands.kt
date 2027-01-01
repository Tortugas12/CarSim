package com.tortugas12.carsim.render.engine

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.tortugas12.carsim.game.engine.ProblemBand
import com.tortugas12.carsim.game.faults.Fault
import com.tortugas12.carsim.render.Anchor
import com.tortugas12.carsim.render.LabelStyle
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen

/** How a problem is marked on a graph. */
class BandLook(val name: String, val color: Color)

val ProblemBand.look: BandLook
    get() = when (fault) {
        Fault.Misfire -> BandLook("Misfire", Palette.Gold)
        Fault.Knock -> BandLook("Knock", Palette.Red)
        Fault.RunningLean -> BandLook("Lean", Color(0xFF96BEFF))
        Fault.Overloaded -> BandLook("Overload", Color.White)
        Fault.GasketLeak -> BandLook("Gasket", Palette.Cool)
        Fault.ValveFloat -> BandLook("Valve float", Color(0xFFC9B3F0))
        Fault.ClutchSlip -> BandLook("Clutch slip", Color(0xFFF08A4B))
        else -> BandLook("Turbo limit", Color(0xFFA9C08F))
    }

/** Where the rows of bands go. [x] turns rpm into a place on the graph, and [left] is its left edge. */
class BandPlace(val left: Float, val top: Float, val rowHeight: Float, val x: (Double) -> Float)

/** One row for each problem, with a bar over the rpm where it happens. Only shows what the run has [reached]. */
fun Pen.problemBands(bands: List<ProblemBand>, reached: Double, place: BandPlace) =
    bands.forEachIndexed { index, band ->
        val look = band.look
        val middle = place.top + (index + 0.5f) * place.rowHeight
        band.spans.filter { it.start <= reached }.forEach { span ->
            val from = place.x(span.start)
            val to = place.x(minOf(span.endInclusive, reached))
            block(from, middle - 4, maxOf(5f, to - from), 8f, look.color)
        }
        bandName(look, place.x(band.startsAt), middle, place)
    }

private fun Pen.bandName(look: BandLook, startX: Float, middle: Float, place: BandPlace) {
    val style = LabelStyle(look.color, sizeSp = 14, weight = FontWeight.Bold)
    val width = widthOf(look.name, style)
    if (startX - width - 8 > place.left) {
        label(look.name, startX - 6, middle + 5, style.copy(anchor = Anchor.End))
    } else {
        block(startX + 4, middle - place.rowHeight / 2 + 1, width + 8, place.rowHeight - 2, Color(0xFF16191A))
        label(look.name, startX + 8, middle + 5, style)
    }
}
