package com.tortugas12.carsim.app.garage

/** What can be open next to the engine. */
enum class MenuKind {
    Parts,
    Problems,
    Starting,
    ;

    companion object {
        fun of(shop: GarageScreen) = when {
            shop.isOpen -> Parts
            shop.isListingProblems -> Problems
            else -> Starting
        }
    }
}
