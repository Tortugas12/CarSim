package com.tortugas12.carsim.render.parts

import androidx.compose.ui.graphics.Color
import com.tortugas12.carsim.render.tierOf
import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.sim.PartSpec

/** The part being drawn: its shelf, which one it is, and the color of its tier. */
internal class Piece(val category: Category<PartSpec>, val option: Int) {
    val spec get() = category.options[option].spec
    val color: Color = tierOf(category, option).color
}
