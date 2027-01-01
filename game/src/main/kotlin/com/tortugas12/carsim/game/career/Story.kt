package com.tortugas12.carsim.game.career

import com.tortugas12.carsim.game.garage.CarSlot
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.catalog.Rivals
import com.tortugas12.carsim.sim.engine.Dyno

/** One step of the story: who is talking, what they say, and what has to happen next. */
class Job(val speaker: String, val text: String, val goal: String, val isDone: (CarSlot) -> Boolean)

/** The story jobs in order. Saves store the position, so add new jobs at the end. */
object Story {
    private const val DOT = "Dot, mechanic"
    private const val NO_MISFIRE = 0.01
    private const val NO_DAMAGE = 0.5

    val jobs = listOf(
        Job(
            DOT,
            "Your uncle is gone, Vinnie is circling, and this car runs on three and a half cylinders. Rev it " +
                "and listen. Something is skipping.",
            goal = "Cure the misfire",
        ) { runsClean(it.build) },
        race(
            "dave",
            DOT,
            "Four whole cylinders. Look at you. Dial-Up Dave takes bets down at the airport road, and he bets " +
                "against everyone. An exhaust would help.",
        ),
        Job(
            DOT,
            "Real money! Do not spend it on snacks. Open the shop, find a part that scares you a little, and " +
                "mark it as the one you are saving for.",
            goal = "Pick a part to save for",
        ) { it.savingFor != null },
        race(
            "carl",
            DOT,
            "Carl runs the canyon on coupons. Corners matter there: tires, brake pads, and the rear seats you " +
                "never use.",
        ),
        Job(
            DOT,
            "Now it needs lungs. Get me 150 at the wheels on the dyno with no pinging. Cams or boost, your " +
                "choice, and both need friends.",
            goal = "150 whp, no damage",
        ) { madePower(it, 150) },
        race(
            "linda",
            DOT,
            "Linda heard about your number. Linda does not like other people having numbers. Putting power down " +
                "matters more than making it.",
        ),
        race(
            "deb",
            DOT,
            "Deb wants you at the industrial ring. Long straights, mean corners. Time to open the Suspension " +
                "page and read the tread temperatures.",
        ),
        Job(
            DOT,
            "Vinnie will bring real boost. So bring some. 225 at the wheels, and I want to hear it pull clean " +
                "to the top.",
            goal = "225 whp, no damage",
        ) { madePower(it, 225) },
        race(
            "vinnie",
            "Vinnie Valet",
            "Harbor loop. One lap. If I win, I take the garage and the good coffee machine.",
        ),
        race(
            "nates",
            DOT,
            "Vinnie left an envelope. A photo of a red car under a tarp, and on the back in your uncle's " +
                "writing: \"Ask his mother.\" She only races people who have beaten the Nates.",
        ),
        race(
            "prof",
            DOT,
            "The Professor keeps her schedule. He will not give up an appointment without a race and a lecture.",
        ),
        race(
            "mother",
            "Vinnie's mother",
            "You are too thin and your car is too slow. Harbor loop. Bring everything you have.",
        ),
        Job(
            DOT,
            "She tossed you a key. Under the tarp: a red twin-turbo legend, in about four hundred pieces. That " +
                "is a story for the next version.",
            goal = "End of the demo. Keep building.",
        ) { false },
    )

    fun current(car: CarSlot) = jobs[car.job.coerceIn(jobs.indices)]

    /** Moves past every job that is already done. */
    fun advance(car: CarSlot): CarSlot {
        var at = car.job.coerceIn(jobs.indices)
        while (at < jobs.lastIndex && jobs[at].isDone(car)) at++
        return if (at == car.job) car else car.copy(job = at)
    }

    private fun race(rivalId: String, speaker: String, text: String): Job {
        val rival = checkNotNull(Rivals.find(rivalId))
        return Job(speaker, text, goal = "Beat ${rival.name}") { rivalId in it.beaten }
    }

    private fun runsClean(build: Build) = Dyno.pull(build).points.all { it.engine.misfire < NO_MISFIRE }

    private fun madePower(car: CarSlot, horsepower: Int): Boolean {
        val pull = car.lastPull ?: return false
        return pull.peakHorsepower >= horsepower && pull.wear < NO_DAMAGE
    }
}
