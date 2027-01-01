package com.tortugas12.carsim.game.career

import com.tortugas12.carsim.game.garage.CarSlot
import com.tortugas12.carsim.game.roundToTens
import com.tortugas12.carsim.sim.catalog.Rival
import com.tortugas12.carsim.sim.catalog.Rivals
import com.tortugas12.carsim.sim.race.Odds
import com.tortugas12.carsim.sim.race.Races

/** Who can be raced, and what it pays. */
object Ladder {
    private const val SWEEPING_PAY = 100

    /** In a career, a rival opens when everyone before them is beaten. */
    fun isOpen(car: CarSlot, rival: Rival, isCareer: Boolean) =
        !isCareer || Rivals.all.takeWhile { it != rival }.all { it.id in car.beaten }

    /** The rival with this id if they will race, or else the last one who will. */
    fun chosen(car: CarSlot, id: String, isCareer: Boolean): Rival {
        val wanted = Rivals.find(id) ?: Rivals.all.first()
        return if (isOpen(car, wanted, isCareer)) wanted else Rivals.all.last { isOpen(car, it, isCareer) }
    }

    /** The first win pays in full. After that, the easier the race, the less it pays. */
    fun purse(car: CarSlot, rival: Rival, odds: () -> Odds): Int =
        if (rival.id in car.beaten) {
            roundToTens(rival.purse * Races.rematchShare(odds().percent))
        } else {
            rival.purse
        }

    /** A player who is broke and has never won can sweep the shop, so nobody gets stuck. */
    fun canSweep(car: CarSlot) = Rivals.all.first().id !in car.beaten && car.money < SWEEPING_PAY

    fun sweep(car: CarSlot) = if (canSweep(car)) car.copy(money = car.money + SWEEPING_PAY) else car
}
