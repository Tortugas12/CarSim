package com.tortugas12.carsim.sim

import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.Catalog

/**
 * One car: the option fitted in each category, and its tune. Physics functions all start from this.
 * It never changes. [fit] and [tuned] make a new one.
 */
data class Build(private val fitted: Map<String, Int> = emptyMap(), val tune: Tune = Tune.Standard) {
    /** The option number fitted in [category]. Zero is the stock part. */
    fun optionIn(category: Category<*>) = fitted[category.id] ?: 0

    /** The physics numbers of the part fitted in [category]. */
    operator fun <S : PartSpec> get(category: Category<S>): S = partIn(category).spec

    /** The part fitted in [category], falling back to stock if the number is unknown. */
    fun <S : PartSpec> partIn(category: Category<S>): PartOption<S> =
        category.options.getOrElse(optionIn(category)) { category.options.first() }

    fun withPart(category: Category<*>, option: Int): Build {
        val next = if (option == 0) fitted - category.id else fitted + (category.id to option)
        return copy(fitted = next)
    }

    fun withParts(vararg parts: Pair<Category<*>, Int>) =
        parts.fold(this) { build, (category, option) -> build.withPart(category, option) }

    fun tuned(vararg changes: Pair<Setting, Double>) = copy(tune = tune.with(*changes))

    /**
     * Fits a part the way a player does. A setting that the new part unlocks starts from where the old part held it,
     * unless it was already tuned.
     */
    fun fit(category: Category<*>, option: Int): Build {
        val before = limitsOf(this)
        val held = effectiveTune(this, before)
        val next = withPart(category, option)
        val after = limitsOf(next)
        val unlocked = before.entries.filter { (setting, range) ->
            range.isFixed() && after[setting]?.isFixed() != true && tune[setting] == setting.standard
        }
        return next.copy(tune = next.tune.with(unlocked.map { it.key to held[it.key] }))
    }

    /** Weight of the car and driver in kilograms. */
    val mass: Double
        get() {
            val turboPiping = if (this[AirParts.induction].isTurbo) TURBO_PIPING_KG else 0.0
            return CAR_KG + DRIVER_KG + Catalog.categories.sumOf { this[it].kg } + turboPiping
        }

    private companion object {
        const val CAR_KG = 1245.0
        const val DRIVER_KG = 75.0
        const val TURBO_PIPING_KG = 18.0
    }
}
