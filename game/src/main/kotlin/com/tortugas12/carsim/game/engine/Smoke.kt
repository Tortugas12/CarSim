package com.tortugas12.carsim.game.engine

/** One puff leaving the exhaust. Positions are measured from the tailpipe. [life] runs from 1 to 0. */
class Puff(var radius: Double, val isOily: Boolean = false, val isFlame: Boolean = false) {
    var x = 0.0
    var y = 0.0
    var life = 1.0
}

class Smoke {
    private var due = 0.0
    private val all = mutableListOf<Puff>()
    val puffs: List<Puff> get() = all

    /** A flame from the exhaust. */
    fun flame(radius: Double) {
        if (all.size < FLAME_LIMIT) all += Puff(radius, isFlame = true)
    }

    fun update(seconds: Double, load: Double, isOily: Boolean, isRunning: Boolean) {
        if (isRunning) {
            due += seconds * (IDLE_PUFFS + load * LOAD_PUFFS + if (isOily) OILY_PUFFS else 0.0)
        }
        while (due > 1) {
            due--
            all += Puff(SMALLEST + load * SMALLEST, isOily)
        }
        all.forEach { it.drift(seconds, load) }
        all.removeAll { it.life <= 0 }
        while (all.size > LIMIT) all.removeAt(0)
    }

    private fun Puff.drift(seconds: Double, load: Double) {
        x += (DRIFT + load * LOAD_DRIFT) * seconds
        y += (if (isFlame) FLAME_RISE else RISE) * seconds
        radius += GROWTH * seconds
        life -= seconds * if (isFlame) FLAME_FADE else FADE
    }

    fun clear() {
        all.clear()
    }

    private companion object {
        const val FLAME_LIMIT = 40
        const val LIMIT = 60
        const val IDLE_PUFFS = 3
        const val LOAD_PUFFS = 16
        const val OILY_PUFFS = 10.0
        const val SMALLEST = 5.0
        const val DRIFT = 10
        const val LOAD_DRIFT = 26
        const val RISE = 20
        const val FLAME_RISE = 60
        const val GROWTH = 16
        const val FADE = 1.5
        const val FLAME_FADE = 5.0
    }
}
