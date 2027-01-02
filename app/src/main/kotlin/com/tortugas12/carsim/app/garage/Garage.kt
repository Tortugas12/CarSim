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
    val isOpen: Boolean = false,
    val category: Category<PartSpec>? = null,
    val option: Int = 0,
    val canUndo: Boolean = false,
    val isListingProblems: Boolean = false,
)

/** The parts shop: what is open in it, and buying, fitting and selling. */
class Garage(private val game: GameStore) {
    private val history = UndoHistory()
    private val current = MutableStateFlow(GarageScreen())
    val screen: StateFlow<GarageScreen> = current.asStateFlow()

    private val car get() = game.state.value.car

    /** The problems that the player has asked Dot to explain. */
    val explained = MutableStateFlow(emptySet<Fault>())

    fun open() = current.update { it.copy(isOpen = true, category = null, isListingProblems = false) }

    fun listProblems() = current.update { it.copy(isOpen = false, category = null, isListingProblems = true) }

    fun close() = current.update { it.copy(isOpen = false, category = null, isListingProblems = false) }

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

    /** Pays for a part and fits it. */
    fun buy(choice: PartChoice) {
        if (Shop.canBuy(car, choice)) change { Shop.fit(Shop.buy(it, choice), choice) }
    }

    fun fit(choice: PartChoice) {
        if (owns(car, choice) && !car.isFitted(choice)) change { Shop.fit(it, choice) }
    }

    fun sell(choice: PartChoice) {
        if (game.state.value.isCareer) game.change { state -> state.withCar { Shop.sell(it, choice) } }
    }

    fun saveFor(choice: PartChoice) = game.change { state -> state.withCar { Shop.saveFor(it, choice) } }

    fun undo() {
        val earlier = history.takeLast() ?: return
        val isCareer = game.state.value.isCareer
        game.change { state -> state.withCar { Shop.restore(it, earlier, isCareer) } }
        refresh()
    }

    /** Swaps between career and sandbox. Each has its own car, so there is nothing left to undo. */
    fun switchMode() {
        history.clear()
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
