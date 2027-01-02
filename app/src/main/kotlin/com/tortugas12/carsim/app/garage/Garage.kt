package com.tortugas12.carsim.app.garage

import com.tortugas12.carsim.app.GameStore
import com.tortugas12.carsim.game.faults.Fault
import com.tortugas12.carsim.game.garage.CarSlot
import com.tortugas12.carsim.game.garage.PartChoice
import com.tortugas12.carsim.game.garage.Shop
import com.tortugas12.carsim.game.garage.UndoHistory
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.sim.PartSpec
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** What the shop is showing. [category] is the shelf being looked at, and [option] the part picked on it. */
data class GarageScreen(
    /** Which menu is open beside the engine, or the last one that was. */
    val menu: MenuKind = MenuKind.Starting,
    val category: Category<PartSpec>? = null,
    val option: Int = 0,
    val canUndo: Boolean = false,
) {
    val isOpen get() = menu == MenuKind.Parts
}

/** The parts shop: what is open in it, and buying, fitting and selling. */
class Garage(private val game: GameStore) {
    private val history = UndoHistory()
    private val current = MutableStateFlow(GarageScreen())
    val screen: StateFlow<GarageScreen> = current.asStateFlow()

    private val car get() = game.state.value.car

    /** The problems that the player has asked Dot to explain. */
    val explained = MutableStateFlow(emptySet<Fault>())

    /** Crates on the way, and what new parts did. */
    val delivery = Delivery()

    /** Starting over. */
    val restarts = Restarts(game, history) {
        delivery.clear()
        refresh()
    }

    /** The tuning sliders. */
    val tuner = Tuner(game, history, ::refresh)

    fun open(menu: MenuKind = MenuKind.Parts) {
        tuner.letGo()
        current.update { it.copy(menu = menu, category = null) }
    }

    fun close() = open(MenuKind.Starting)

    /** Opens the shelf for [category], or goes back to all of them. */
    fun show(category: Category<PartSpec>?) =
        current.update { it.copy(category = category, option = category?.let(car.build::optionIn) ?: 0) }

    fun pick(option: Int) = current.update { it.copy(option = option) }

    /** The car with the part being looked at on it, or null when there is nothing to try. */
    fun previewBuild(): Build? {
        val shown = current.value
        val category = shown.category ?: return null
        return car.build.fit(category, shown.option).takeIf { it != car.build }
    }

    /** In the sandbox, everything is already yours. */
    fun owns(car: CarSlot, choice: PartChoice) = !game.state.value.isCareer || car.owns(choice)

    /** Pays for a part. A small one goes straight on, and a big one is delivered in a crate. */
    fun buy(choice: PartChoice) {
        if (!Shop.canBuy(car, choice)) return
        val before = car.build
        if (choice.part.price >= Shop.BIG_PART) {
            change { Shop.buy(it, choice) }
            delivery.arrive(choice)
        } else {
            change { Shop.fit(Shop.buy(it, choice), choice) }
            delivery.report(choice, before, car.build)
        }
    }

    /** Fits what came in the crate. */
    fun boltIn() {
        val choice = delivery.open() ?: return
        val before = car.build
        fit(choice)
        delivery.report(choice, before, car.build)
    }

    fun fit(choice: PartChoice) {
        if (owns(car, choice) && !car.isFitted(choice)) change { Shop.fit(it, choice) }
    }

    fun sell(choice: PartChoice) {
        if (game.state.value.isCareer) game.change { state -> state.withCar { Shop.sell(it, choice) } }
    }

    fun saveFor(choice: PartChoice) = game.change { state -> state.withCar { Shop.saveFor(it, choice) } }

    fun undo() {
        tuner.letGo()
        delivery.clear()
        val earlier = history.takeLast() ?: return
        val isCareer = game.state.value.isCareer
        game.change { state -> state.withCar { Shop.restore(it, earlier, isCareer) } }
        refresh()
    }

    /** Swaps between career and sandbox. Each has its own car, so there is nothing left to undo. */
    fun switchMode() {
        history.clear()
        delivery.clear()
        game.change { it.switchMode() }
        current.update { it.copy(category = null) }
        refresh()
    }

    private fun change(action: (CarSlot) -> CarSlot) {
        history.remember(car.build)
        game.change { it.withCar(action) }
        refresh()
    }

    private fun refresh() = current.update { it.copy(canUndo = !history.isEmpty) }
}
