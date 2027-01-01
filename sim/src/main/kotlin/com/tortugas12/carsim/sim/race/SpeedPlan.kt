package com.tortugas12.carsim.sim.race

import com.tortugas12.carsim.sim.GRAVITY
import com.tortugas12.carsim.sim.square
import kotlin.math.abs
import kotlin.math.sqrt

/** Works backward around a track to find how fast a car can be at each point and still make the next corner. */
internal class SpeedPlan(private val car: RaceCar) {
    private val track = car.track
    private val braking = minOf(car.brakes.maxG, car.chassis.launchG * BRAKING_GRIP) * GRAVITY

    fun limits(): List<Double> {
        val limits = DoubleArray(track.size) { cornerSpeed(abs(track.curvature[it])) }
        // Twice, so that on a loop the first corner also slows the end of the lap.
        repeat(2) { slowForCorners(limits) }
        return limits.asList()
    }

    private fun cornerSpeed(curvature: Double) = minOf(
        TOP_SPEED,
        sqrt(car.cornering / maxOf(curvature - car.cornering * car.downforce, STRAIGHT_CURVATURE)),
    )

    private fun slowForCorners(limits: DoubleArray) {
        for (here in track.size - 1 downTo 0) {
            val next = here + 1
            if (next >= track.size && !track.isLoop) continue
            val nextSpeed = limits[next % track.size]
            val cornerLoad = nextSpeed * nextSpeed * abs(track.curvature[here])
            val used = minOf(1.0, cornerLoad / (car.cornering * (1 + car.downforce * nextSpeed * nextSpeed)))
            val gained = 2 * Track.STEP * braking * sqrt(1 - square(used))
            limits[here] = minOf(limits[here], sqrt(nextSpeed * nextSpeed + gained))
        }
    }

    private companion object {
        const val TOP_SPEED = 95.0
        const val STRAIGHT_CURVATURE = 1e-4
        const val BRAKING_GRIP = 0.98
    }
}
