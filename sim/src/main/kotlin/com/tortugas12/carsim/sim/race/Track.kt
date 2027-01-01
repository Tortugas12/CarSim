package com.tortugas12.carsim.sim.race

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class TrackPoint(val x: Double, val y: Double)

/** A road, sampled every two metres. [curvature] is one over the corner radius, and its sign is the direction. */
class Track(
    val id: String,
    val name: String,
    val description: String,
    val points: List<TrackPoint>,
    val curvature: List<Double>,
    val isLoop: Boolean,
) {
    val size = points.size

    /** Length in metres. */
    val length = (size - 1) * STEP

    /** Drag strips are straight, and are driven by hand. */
    val hasCorners = curvature.any { it != 0.0 }

    companion object {
        const val STEP = 2.0
    }
}

/** Turns a few hand-placed points into a smooth road. */
internal class TrackBuilder(
    private val corners: List<TrackPoint>,
    private val isLoop: Boolean,
    private val scale: Double,
) {
    fun points(): List<TrackPoint> = evenlySpaced(smoothCurve())

    private fun corner(index: Int) =
        if (isLoop) corners[(index + corners.size) % corners.size] else corners[index.coerceIn(corners.indices)]

    /** A Catmull-Rom curve through every corner point. */
    private fun smoothCurve(): List<TrackPoint> {
        val sections = if (isLoop) corners.size else corners.size - 1
        val curve = (0 until sections).flatMap { section ->
            curveSteps.map { u -> TrackPoint(between(section, u) { it.x }, between(section, u) { it.y }) }
        }
        return curve + if (isLoop) curve.first() else corners.last().let { TrackPoint(it.x * scale, it.y * scale) }
    }

    /** A point [u] of the way from one corner to the next, heading smoothly through both. */
    private fun between(section: Int, u: Double, axis: (TrackPoint) -> Double): Double {
        val from = axis(corner(section))
        val to = axis(corner(section + 1))
        val leaving = (to - axis(corner(section - 1))) / 2
        val arriving = (axis(corner(section + 2)) - from) / 2
        val squared = u * u
        val cubed = squared * u
        val blend = 3 * squared - 2 * cubed
        return scale * (
            from * (1 - blend) + to * blend + leaving * (cubed - 2 * squared + u) + arriving * (cubed - squared)
            )
    }

    private fun evenlySpaced(curve: List<TrackPoint>): List<TrackPoint> {
        val result = mutableListOf(curve.first())
        var left = Track.STEP
        for ((from, to) in curve.zipWithNext()) {
            var x = from.x
            var y = from.y
            var gap = hypot(to.x - x, to.y - y)
            while (gap >= left) {
                val share = left / gap
                x += (to.x - x) * share
                y += (to.y - y) * share
                result += TrackPoint(x, y)
                gap -= left
                left = Track.STEP
            }
            left -= gap
        }
        return result
    }

    private companion object {
        private const val CURVE_STEP = 0.01

        /** Steps are added up, not multiplied, to land on the same points as the original game. */
        val curveSteps = generateSequence(0.0) { it + CURVE_STEP }.takeWhile { it < 1 }.toList()
    }
}

/** Measures how tightly a road bends at each point, then smooths it so that corners build up gradually. */
internal class CurvatureMeter(private val points: List<TrackPoint>, private val isLoop: Boolean) {
    fun measure(): List<Double> {
        var result = points.indices.map { bendAt(it) }
        repeat(SMOOTHING_PASSES) { result = smooth(result) }
        return result
    }

    private fun wrap(index: Int) =
        if (isLoop) (index + points.size) % points.size else index.coerceIn(points.indices)

    private fun bendAt(index: Int): Double {
        val before = points[wrap(index - REACH)]
        val here = points[wrap(index)]
        val after = points[wrap(index + REACH)]
        val turn = atan2(after.y - here.y, after.x - here.x) - atan2(here.y - before.y, here.x - before.x)
        return atan2(sin(turn), cos(turn)) / (REACH * Track.STEP)
    }

    private fun smooth(bends: List<Double>) = bends.indices.map { i ->
        (-SMOOTHING_REACH..SMOOTHING_REACH).sumOf { bends[wrap(i + it)] } / (2 * SMOOTHING_REACH + 1)
    }

    private companion object {
        const val REACH = 4
        const val SMOOTHING_REACH = 3
        const val SMOOTHING_PASSES = 3
    }
}
