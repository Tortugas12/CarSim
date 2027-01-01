package com.tortugas12.carsim.game.garage

import com.tortugas12.carsim.game.roundHalfUp
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.catalog.Catalog

/** Buying, selling and fitting. Each function returns the changed car, or the same one if it isn't allowed. */
object Shop {
    /** Parts from this price up arrive in a crate. */
    const val BIG_PART = 700

    fun canBuy(car: CarSlot, choice: PartChoice) = !car.owns(choice) && car.money >= choice.part.price

    /** Pays for a part. Fitting it is a separate step, because big parts are delivered first. */
    fun buy(car: CarSlot, choice: PartChoice): CarSlot {
        if (!canBuy(car, choice)) return car
        val id = choice.category.id
        return car.copy(
            money = car.money - choice.part.price,
            owned = car.owned + (id to car.owned[id].orEmpty() + choice.option),
            savingFor = car.savingFor.takeIf { it != choice },
        )
    }

    fun fit(car: CarSlot, choice: PartChoice) = car.copy(build = car.build.fit(choice.category, choice.option))

    fun salePrice(choice: PartChoice) = roundHalfUp(choice.part.price * 0.5)

    /** Sells a spare part for half of what it cost. A fitted part has to come off first. */
    fun sell(car: CarSlot, choice: PartChoice): CarSlot {
        if (choice.option == 0 || !car.owns(choice) || car.isFitted(choice)) return car
        val id = choice.category.id
        return car.copy(
            money = car.money + salePrice(choice),
            owned = car.owned + (id to car.owned[id].orEmpty() - choice.option),
        )
    }

    /** Marks the part to save up for. Choosing the same one again clears it. */
    fun saveFor(car: CarSlot, choice: PartChoice) = car.copy(savingFor = choice.takeIf { it != car.savingFor })

    /** Goes back to an [earlier] build. In a career, parts sold since then stay as they are now. */
    fun restore(car: CarSlot, earlier: Build, isCareer: Boolean): CarSlot {
        if (!isCareer) return car.copy(build = earlier)
        val sold = Catalog.categories.filterNot { car.owns(PartChoice(it, earlier.optionIn(it))) }
        return car.copy(
            build = sold.fold(earlier) { build, category ->
                build.withPart(category, car.build.optionIn(category))
            },
        )
    }
}
