package com.tortugas12.carsim.game.career

import com.tortugas12.carsim.game.garage.CarSlot

/** A mark on the speed shop's board, paid once when a dyno pull reaches it. */
data class PowerMark(val horsepower: Int, val pays: Int)

object PowerBoard {
    val marks = listOf(
        PowerMark(140, 150),
        PowerMark(170, 250),
        PowerMark(200, 400),
        PowerMark(250, 600),
        PowerMark(300, 900),
        PowerMark(350, 1200),
        PowerMark(400, 1600),
        PowerMark(500, 2500),
        PowerMark(600, 4000),
    )

    fun next(car: CarSlot) = marks.getOrNull(car.bonusesPaid)

    /** The marks that this much power newly reaches. */
    fun newlyReached(car: CarSlot, horsepower: Double) =
        marks.drop(car.bonusesPaid).takeWhile { horsepower >= it.horsepower }
}
