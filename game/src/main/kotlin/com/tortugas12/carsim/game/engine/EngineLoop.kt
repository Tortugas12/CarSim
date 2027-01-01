package com.tortugas12.carsim.game.engine

import com.tortugas12.carsim.game.faults.Fault
import com.tortugas12.carsim.game.garage.CarSlot
import com.tortugas12.carsim.sim.engine.EnginePoint
import com.tortugas12.carsim.sim.engine.StartUp
import kotlin.math.exp
import kotlin.random.Random

/** What one frame did to the car. [brokeAt] is the engine's last moment, if it did not survive. */
data class EngineTick(val wear: Double, val brokeAt: EnginePoint? = null)

/** Moves everything on the engine screen forward by one frame. */
class EngineLoop(private val room: EngineRoom, private val random: Random = Random.Default) {
    private val engine = room.engine
    private val ignition = room.ignition
    private val crankshaft = Crankshaft(room, random)
    private val heat = EngineHeat(room)
    private val firing = FiringLoop(room, random)
    private val replays = ReplayLoop(room, random)
    private val controls = EngineControls(room)
    private val demonstrations = Demonstrations(room)

    fun tick(realSeconds: Double): EngineTick {
        room.replay?.let {
            replays.tick(it, realSeconds)
            return EngineTick(0.0)
        }
        val start = room.car.startUp(engine.coolant)
        turnKeyForRun()
        ignition.isCranking = isCranking()
        val isReady = ignition.isReady(engine.isRunning)
        ignition.isCoasting = engine.isRunning && !room.isBusy && engine.pedal == 0.0 &&
            (ignition.isCoasting || ignition.isAutomatic)
        val slice = Slice(realSeconds, pace())
        engine.wobble(random)
        if (!runDemonstration(realSeconds)) return EngineTick(0.0)
        engine.feelCold()
        movePedal(slice, isReady)
        val throttle = spin(slice, start, isReady)
        setLoad(throttle, start)
        heat.update(slice)
        engine.warnings.update(engine, room.car.clutchLimit)
        val wear = heat.wear(slice.engine)
        if (wear > 0 && room.wear + wear >= CarSlot.DESTROYED) {
            controls.breakDown()
            return EngineTick(wear, engine.point)
        }
        finishFrame(slice, isReady)
        return EngineTick(wear)
    }

    /** Run and Hold rpm start the engine for the player. */
    private fun turnKeyForRun() {
        if (!room.isBusy || engine.isRunning || ignition.isAutomatic || ignition.key == Key.Start) return
        ignition.isAutomatic = true
        ignition.holdBack()
    }

    private fun isCranking() = !engine.isRunning && !engine.isBroken &&
        (ignition.key == Key.Start || ignition.isAutomatic && room.isBusy)

    /** Runs are always in real time. Slow motion only affects idling, starting and holding an rpm. */
    private fun pace(): Double {
        val chosen = room.timeSpeed / PERCENT
        return when {
            room.fullRun != null || ignition.isCoasting || engine.isBroken -> 1.0
            ignition.isCranking -> maxOf(SLOWEST_CRANKING, chosen)
            else -> chosen
        }
    }

    /** Returns false when the demonstration has just ended. */
    private fun runDemonstration(seconds: Double): Boolean {
        val demo = room.demonstration ?: return true
        demo.secondsLeft -= seconds
        if (demo.fault == Fault.Overheating) engine.coolant = OVERHEATED
        if (demo.secondsLeft > 0) return true
        demonstrations.end()
        return false
    }

    private fun movePedal(slice: Slice, isReady: Boolean) {
        engine.clock += slice.real * maxOf(SLOWEST_CLOCK, slice.pace)
        if (room.isBusy) engine.pedal = if (isReady) 1.0 else 0.0
        val pedal = if (engine.isRunning) engine.pedal else 0.0
        engine.throttle += (pedal - engine.throttle) * minOf(1.0, slice.real * PEDAL_SPEED)
    }

    private fun spin(slice: Slice, start: StartUp, isReady: Boolean): Double {
        val car = room.car
        engine.point = car.point(maxOf(LOWEST_POINT, engine.rpm), engine.spool, maxOf(COOLEST_POINT, engine.coolant))
        val boost = engine.throttle * if (engine.isLoaded) 1.0 else FREE_REV_BOOST
        val delay = if (boost > engine.spool) car.boostDelay * BOOST_RISE else BOOST_FALL_SECONDS
        engine.spool += (boost - engine.spool) * minOf(1.0, slice.engine / delay)
        var throttle = 0.0
        when {
            engine.isRunning -> throttle = crankshaft.run(slice, start, isReady)
            ignition.isCranking -> crankshaft.crank(slice, start)
            else -> crankshaft.windDown(slice)
        }
        crankshaft.flare(slice.engine, start.extraIdle)
        return throttle
    }

    private fun setLoad(throttle: Double, start: StartUp) {
        engine.load = throttle * if (engine.isLoaded) 1.0 else FREE_REV_LOAD
        engine.misfire = when {
            !engine.isRunning -> 0.0
            room.demonstration?.fault == Fault.Misfire -> SHOWN_MISFIRE
            else -> minOf(MOST_MISFIRE, misfire(start))
        }
    }

    private fun misfire(start: StartUp): Double {
        val lumpyIdle = if (room.car.hasDragCams && engine.rpm < LUMPY_BELOW) LUMPY_MISFIRE else 0.0
        val coldRunning = when {
            room.demonstration != null -> 0.0
            else -> engine.chill * start.roughness * exp(-ignition.sinceCaught / SMOOTH_OUT_SECONDS)
        }
        return engine.point.misfire * (LIGHT_LOAD_MISFIRE + (1 - LIGHT_LOAD_MISFIRE) * engine.load) +
            lumpyIdle + coldRunning
    }

    private fun finishFrame(slice: Slice, isReady: Boolean) {
        val fired = record(slice, isReady)
        followRun(slice, isReady)
        firing.turn(crankshaft, slice, fired)
        val isSmoky = room.wear > WORN || engine.chill > SMOKY_CHILL ||
            engine.point.headLift > 1 && engine.isWorkingHard()
        room.smoke.update(slice.engine, engine.load, isSmoky, engine.isRunning)
    }

    private fun record(slice: Slice, isReady: Boolean): List<Boolean?>? {
        if (room.fullRun == null || !isReady || !engine.isLoaded) return null
        return room.graph?.recording?.add(engine, slice.engine, random)
    }

    private fun followRun(slice: Slice, isReady: Boolean) {
        val run = room.fullRun ?: return
        if (!isReady) return
        run.seconds += slice.engine
        if (engine.isLoaded) room.graph?.let { it.revealedTo = maxOf(it.revealedTo, engine.rpm) }
        if (crankshaft.isOnLimiter || run.seconds > LONGEST_RUN) controls.endRun(reachedLimit = true)
    }

    private companion object {
        const val PERCENT = 100.0
        const val SLOWEST_CRANKING = 0.2
        const val SLOWEST_CLOCK = 0.12
        const val OVERHEATED = 114.0
        const val PEDAL_SPEED = 14
        const val LOWEST_POINT = 800.0
        const val COOLEST_POINT = 70.0
        const val FREE_REV_BOOST = 0.2
        const val FREE_REV_LOAD = 0.45
        const val BOOST_RISE = 1.4
        const val BOOST_FALL_SECONDS = 0.25
        const val SHOWN_MISFIRE = 0.55
        const val MOST_MISFIRE = 0.7
        const val LUMPY_BELOW = 1700
        const val LUMPY_MISFIRE = 0.1
        const val SMOOTH_OUT_SECONDS = 9
        const val LIGHT_LOAD_MISFIRE = 0.3
        const val WORN = 60
        const val SMOKY_CHILL = 0.3
        const val LONGEST_RUN = 16
    }
}
