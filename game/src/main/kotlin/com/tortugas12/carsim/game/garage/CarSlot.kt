package com.tortugas12.carsim.game.garage

import com.tortugas12.carsim.game.dyno.PullResult
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.sim.PartSpec

/** One option in one category, such as the small turbo. */
data class PartChoice(val category: Category<PartSpec>, val option: Int) {
    val part get() = category.options[option]
}

/** A car and everything earned with it. The career and the sandbox each have one. It never changes: copy it. */
data class CarSlot(
    val build: Build = Build(),
    /** Engine wear in percent. At 100 the engine is destroyed. */
    val wear: Double = 0.0,
    val money: Int = STARTING_MONEY,
    /** Options bought in each category, by category id. Stock parts are always owned and are not listed. */
    val owned: Map<String, Set<Int>> = emptyMap(),
    val savingFor: PartChoice? = null,
    /** Which story job is active, counted from zero. */
    val job: Int = 0,
    /** Ids of the rivals beaten. */
    val beaten: Set<String> = emptySet(),
    val races: Int = 0,
    /** Best time at each track, by track id. */
    val bestTimes: Map<String, Double> = emptyMap(),
    /** How many of the speed shop's power bonuses have been paid. */
    val bonusesPaid: Int = 0,
    /** The last two dyno pulls. They are not saved. */
    val lastPull: PullResult? = null,
    val pullBefore: PullResult? = null,
) {
    fun owns(choice: PartChoice) = choice.option == 0 || choice.option in owned[choice.category.id].orEmpty()

    fun isFitted(choice: PartChoice) = build.optionIn(choice.category) == choice.option

    companion object {
        const val STARTING_MONEY = 300
        const val DESTROYED = 100.0
    }
}
