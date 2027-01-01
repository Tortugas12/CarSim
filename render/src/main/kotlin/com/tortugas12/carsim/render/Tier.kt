package com.tortugas12.carsim.render

import androidx.compose.ui.graphics.Color
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Category

/** How good a part is for its category, and the color that shows it. */
enum class Tier(val title: String, val color: Color) {
    Stock("Stock", Color(0xFF8A7462)),
    Street("Street", Color(0xFFB9BFBD)),
    Sport("Sport", Color(0xFFE3B04B)),
    Race("Race", Color(0xFFB9A5E0)),
}

/** Graded by price: the dearest is Race, the cheaper half is Street, and the rest are Sport. */
fun tierOf(category: Category<*>, option: Int): Tier {
    val prices = category.options.map { it.price }.sorted()
    val price = category.options[option].price
    val place = prices.indexOf(price)
    return when {
        price == 0 -> Tier.Stock
        place == prices.lastIndex -> Tier.Race
        place <= prices.lastIndex / 2.0 -> Tier.Street
        else -> Tier.Sport
    }
}

/** The color of the part fitted in [category]. */
fun Build.colorOf(category: Category<*>) = tierOf(category, optionIn(category)).color
