package com.tortugas12.carsim.game.race

import com.tortugas12.carsim.game.engine.SoundCue
import com.tortugas12.carsim.game.garage.CarSlot
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.catalog.Rival
import com.tortugas12.carsim.sim.race.DragRace
import com.tortugas12.carsim.sim.race.RaceCar
import com.tortugas12.carsim.sim.race.Races
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.random.Random

/** A drag race driven by hand. One control is gas, then nitrous. The other launches, then shifts. */
class DragSession(
    private val build: Build,
    val rival: Rival,
    private val wearBefore: Double,
    private val random: Random = Random.Default,
) {
    val you = Racer(DragRace.prepare(build, rival.track))
    val them = Racer(RaceCar(rival.build, rival.track, rival.driver))
    private val staging = StagingEngine(you.car, random)
    private val theirReaction = Races.reaction(rival.driver) + (random.nextDouble() - 0.5) * REACTION_RANGE
    private var theyLeft = false
    private var steps = 0
    private var brokeDown = false
    private var finishedFor: Double? = null

    /** Seconds from the green light. Below zero, the lights are still counting down. */
    var clock = -COUNTDOWN_SECONDS - random.nextDouble() * COUNTDOWN_RANGE
        private set
    var isGasDown = false
        private set
    val card = TimeCard()

    /** True after leaving too early. The car is then held at the line for half a second. */
    var isRedLight = false
        private set
    val hasLeft get() = card.reaction != null
    val cues = mutableListOf<SoundCue>()
    var outcome: RaceOutcome? = null
        private set

    val plan = checkNotNull(you.car.drag)
    val hasNitrous = you.car.nitrous.horsepower > 0
    val rpm get() = if (hasLeft) you.state.rpm else staging.rpm
    val wear get() = minOf(CarSlot.DESTROYED, wearBefore + you.state.damage)
    val isOver get() = finishedFor != null

    init {
        you.state.launchRpm = staging.rpm
    }

    /** True while tapping now would be perfect. */
    val isInWindow: Boolean
        get() {
            if (!hasLeft) return abs(staging.rpm - plan.idealLaunch) < LAUNCH_WINDOW_RPM
            val window = plan.shifts.getOrNull(you.state.gear) ?: return false
            return you.state.shiftWait <= 0 && you.state.speed > 1 && you.state.rpm >= window.from
        }

    /** The gas pedal before the launch, and the nitrous button after it. */
    fun holdLeft(isDown: Boolean) {
        if (hasLeft) you.state.nitrousOn = isDown && hasNitrous && !isOver else isGasDown = isDown
    }

    /** Launches, then shifts. */
    fun tapRight() {
        if (isOver || brokeDown) return
        when {
            hasLeft -> DragRace.shiftUp(you.car, you.state)?.let { card.shifts += it }
            isRedLight -> Unit
            clock < 0 -> isRedLight = true
            else -> launch()
        }
    }

    private fun launch() {
        card.reaction = clock
        you.state.time = clock
        card.launch = DragRace.leave(you.car, you.state, staging.rpm)
        isGasDown = false
    }

    fun advance(realSeconds: Double) {
        if (outcome != null) return
        clock += realSeconds
        if (!hasLeft) stage(realSeconds)
        val count = maxOf(1, ceil(realSeconds / STEP_SECONDS).toInt())
        repeat(count) { step(realSeconds / count) }
        if (wear >= CarSlot.DESTROYED && !brokeDown) {
            brokeDown = true
            cues += SoundCue.Explosion
        }
        if (you.state.isFinished || brokeDown) end(realSeconds)
    }

    private fun stage(seconds: Double) {
        you.state.damage += staging.advance(seconds, isGasDown)
        if (staging.isOnLimiter && random.nextDouble() < POP_CHANCE) cues += SoundCue.Pop(POP_STRENGTH)
        you.state.rpm = staging.rpm
        if (isRedLight && clock >= RED_LIGHT_SECONDS) launch()
    }

    private fun step(seconds: Double) {
        if (hasLeft && !you.state.isFinished) drive(seconds)
        if (clock >= theirReaction && !theyLeft) {
            theyLeft = true
            them.state.time = clock
        }
        if (theyLeft) them.advance(seconds)
        if (steps++ % STEPS_PER_TRACE == 0) {
            if (hasLeft && !brokeDown) you.note()
            if (theyLeft) them.note()
        }
    }

    private fun drive(seconds: Double) {
        if (brokeDown) {
            you.rollToStop(seconds)
        } else {
            you.advance(seconds)
            card.follow(you.state)
        }
    }

    /** Lets the finish sink in for a moment before the result. */
    private fun end(seconds: Double) {
        you.state.nitrousOn = false
        val waited = (finishedFor ?: JUST_FINISHED) + seconds
        finishedFor = waited
        if (waited <= CELEBRATION_SECONDS) return
        while (!them.state.isFinished && them.state.time < TIME_LIMIT) them.advance(FINISHING_STEP)
        card.best = Races.dragPass(build, rival.track).time
        outcome = RaceOutcome(
            rival = rival,
            yourSeconds = you.state.time,
            theirSeconds = them.state.time,
            didFinish = !brokeDown,
            runSeconds = you.state.time - (card.reaction ?: 0.0),
            brokeAt = if (brokeDown) weakestMoment(build) else null,
        )
    }

    private companion object {
        const val COUNTDOWN_SECONDS = 3.0
        const val COUNTDOWN_RANGE = 0.9
        const val REACTION_RANGE = 0.06
        const val LAUNCH_WINDOW_RPM = 300
        const val RED_LIGHT_SECONDS = 0.5
        const val POP_CHANCE = 0.3
        const val POP_STRENGTH = 0.15
        const val STEP_SECONDS = 0.01
        const val STEPS_PER_TRACE = 10
        const val JUST_FINISHED = 1e-6
        const val CELEBRATION_SECONDS = 1.5
        const val TIME_LIMIT = 90
        const val FINISHING_STEP = 0.02
    }
}
