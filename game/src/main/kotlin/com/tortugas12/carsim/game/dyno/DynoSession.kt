package com.tortugas12.carsim.game.dyno

import com.tortugas12.carsim.game.career.PowerBoard
import com.tortugas12.carsim.game.engine.SoundCue
import com.tortugas12.carsim.game.faults.FaultFinder
import com.tortugas12.carsim.game.garage.CarSlot
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Driveline
import com.tortugas12.carsim.sim.engine.Dyno
import com.tortugas12.carsim.sim.engine.WheelPoint
import kotlin.math.floor
import kotlin.random.Random

/** One pull on the dyno, run in real time so that the player can watch and listen. */
class DynoSession(private val build: Build, wearBefore: Double, private val random: Random = Random.Default) {
    private val pull = Dyno.pull(build)
    private val efficiency = Driveline.efficiency(build)
    private var seconds = 0.0
    private var shown = 0

    /** Engine wear now, in percent. */
    var wear = wearBefore
        private set
    private var wearCaused = 0.0

    /** What the graph shows so far. */
    var result = PullResult(emptyList(), efficiency)
        private set
    var isFinished = false
        private set

    /** The point that destroyed the engine, if it did not survive. */
    var brokeAt: WheelPoint? = null
        private set
    val cues = mutableListOf<SoundCue>()
    val latest: WheelPoint? get() = pull.points.getOrNull(shown - 1)

    fun advance(elapsed: Double) {
        if (isFinished || brokeAt != null) return
        seconds += elapsed
        val total = pull.points.size
        val due = minOf(total, floor(seconds / PULL_SECONDS * total).toInt() + 1)
        while (shown < due && brokeAt == null) pass(pull.points[shown++])
        result = result.copy(points = pull.points.take(shown), wear = wearCaused)
        if (brokeAt == null && shown == total) finish()
    }

    private fun pass(point: WheelPoint) {
        val worn = point.engine.damage * PULL_SECONDS / pull.points.size
        wearCaused += worn
        wear += worn
        if (point.engine.knock > 1 && random.nextDouble() < PING_CHANCE) cues += SoundCue.Ping
        if (random.nextDouble() < point.engine.misfire) cues += SoundCue.Pop(POP_STRENGTH)
        if (wear >= CarSlot.DESTROYED) brokeAt = point
    }

    private fun finish() {
        result = result.copy(faults = FaultFinder.check(build))
        isFinished = true
    }

    companion object {
        const val PULL_SECONDS = 4.6
        private const val PING_CHANCE = 0.6
        private const val POP_STRENGTH = 0.3
    }
}

/** Files a finished pull. In a career, the speed shop pays for each new mark it reached. */
fun CarSlot.withPull(result: PullResult, isCareer: Boolean): CarSlot {
    val marks = if (isCareer) PowerBoard.newlyReached(this, result.peakHorsepower) else emptyList()
    val bonus = marks.sumOf { it.pays }
    return copy(
        money = money + bonus,
        bonusesPaid = bonusesPaid + marks.size,
        pullBefore = lastPull,
        lastPull = result.copy(bonus = bonus),
    )
}
