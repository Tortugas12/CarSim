package com.tortugas12.carsim.sim

/** One thing on the shelf. [helps] and [strains] are the two sides of the trade shown in the shop. */
data class PartOption<out S : PartSpec>(
    val name: String,
    val price: Int,
    val helps: String,
    val strains: String,
    val spec: S,
)

/**
 * All the options for one place on the car. The first is always the stock part.
 * [id] and the order of [options] are written into saved games, so never change or reorder them.
 */
class Category<out S : PartSpec>(val id: String, val name: String, val options: List<PartOption<S>>) {
    override fun toString() = id
}

internal fun <S : PartSpec> category(id: String, name: String, vararg options: PartOption<S>) =
    Category(id, name, options.toList())
