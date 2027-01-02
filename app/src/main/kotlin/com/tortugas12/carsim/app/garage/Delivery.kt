package com.tortugas12.carsim.app.garage

import com.tortugas12.carsim.game.garage.PartChoice
import com.tortugas12.carsim.sim.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** A part that has just gone on, and the car before and after it. */
data class NewPart(val choice: PartChoice, val before: Build, val after: Build)

data class DeliveryState(
    /** A paid-for part waiting in its crate. */
    val crate: PartChoice? = null,
    val fitted: NewPart? = null,
)

/** Crates on the way, and what new parts did. */
class Delivery {
    private val current = MutableStateFlow(DeliveryState())
    val state: StateFlow<DeliveryState> = current.asStateFlow()

    fun arrive(choice: PartChoice) {
        current.value = DeliveryState(crate = choice)
    }

    /** Takes the part out of the crate, if there is one. */
    fun open(): PartChoice? {
        val choice = current.value.crate
        current.update { it.copy(crate = null) }
        return choice
    }

    fun report(choice: PartChoice, before: Build, after: Build) {
        current.value = DeliveryState(fitted = NewPart(choice, before, after))
    }

    fun dismiss() = current.update { it.copy(fitted = null) }

    fun clear() {
        current.value = DeliveryState()
    }
}
