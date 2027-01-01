package com.tortugas12.carsim.game.race

import com.tortugas12.carsim.game.garage.CarSlot
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.catalog.Rival
import com.tortugas12.carsim.sim.clamp
import com.tortugas12.carsim.sim.race.Pace
import com.tortugas12.carsim.sim.race.RaceCar
import com.tortugas12.carsim.sim.race.Track
import kotlin.math.abs
import kotlin.math.floor
import kotlin.random.Random

/** A road race. The car drives itself, and the player chooses the pace and when to use nitrous. */
class RoadRace(
    private val build: Build,
    val rival: Rival,
    private val wearBefore: Double,
    private val random: Random = Random.Default,
) {
    val you = Racer(RaceCar(build, rival.track))
    val them = Racer(RaceCar(rival.build, rival.track, rival.driver))
    var pace = Pace.Steady

    /** Seconds until the start. */
    var countdown = COUNTDOWN_SECONDS
        private set

    /** Times the car slid wide from pushing too hard. */
    var slides = 0
        private set
    var message = ""
        private set
    private var messageLeft = 0.0
    private var steps = 0
    private var brokeDown = false

    /** Set when both cars are done. */
    var outcome: RaceOutcome? = null
        private set

    val wear get() = minOf(CarSlot.DESTROYED, wearBefore + you.state.damage)

    fun toggleNitrous() {
        you.state.nitrousOn = !you.state.nitrousOn
    }

    /** [speed] is how many times faster than real time to show it. */
    fun advance(realSeconds: Double, speed: Int = 1) {
        if (outcome != null) return
        if (countdown > 0) {
            countdown -= realSeconds
            return
        }
        var left = minOf(LONGEST_FRAME, realSeconds) * speed
        while (left > 0 && outcome == null) {
            left -= STEP_SECONDS
            step()
        }
        messageLeft = maxOf(0.0, messageLeft - realSeconds)
        if (messageLeft == 0.0) message = ""
    }

    private fun step() {
        if (brokeDown) you.rollToStop(STEP_SECONDS) else you.advance(STEP_SECONDS, pace)
        them.advance(STEP_SECONDS)
        slideIfPushing()
        if (steps++ % STEPS_PER_TRACE == 0) noteTraces()
        if (wear >= CarSlot.DESTROYED && !brokeDown) {
            brokeDown = true
            say("Engine failure", FAILURE_SECONDS)
        }
        if ((you.state.isFinished || brokeDown) && them.state.isFinished) finish()
    }

    private fun noteTraces() {
        if (!brokeDown) you.note()
        them.note()
    }

    private fun slideIfPushing() {
        val state = you.state
        if (pace != Pace.Push || state.isFinished) return
        val here = clamp(floor(state.distance / Track.STEP), 0.0, rival.track.size - 1.0).toInt()
        if (abs(rival.track.curvature[here]) > CORNER && random.nextDouble() < SLIDE_CHANCE) {
            state.speed *= SPEED_KEPT
            slides++
            say("Pushed too hard and slid wide", SLIDE_SECONDS)
        }
    }

    private fun say(text: String, seconds: Double) {
        message = text
        messageLeft = seconds
    }

    private fun finish() {
        val ranDry = you.state.oilStarvedTime > RAN_DRY_SECONDS
        outcome = RaceOutcome(
            rival = rival,
            yourSeconds = you.state.time,
            theirSeconds = them.state.time,
            didFinish = !brokeDown,
            brokeAt = if (brokeDown && !ranDry) weakestMoment(build) else null,
        )
    }

    private companion object {
        const val COUNTDOWN_SECONDS = 1.6
        const val LONGEST_FRAME = 0.1
        const val STEP_SECONDS = 0.02
        const val STEPS_PER_TRACE = 5
        const val CORNER = 0.012
        const val SLIDE_CHANCE = 0.0035
        const val SPEED_KEPT = 0.86
        const val SLIDE_SECONDS = 1.6
        const val FAILURE_SECONDS = 9.0
        const val RAN_DRY_SECONDS = 2
    }
}
