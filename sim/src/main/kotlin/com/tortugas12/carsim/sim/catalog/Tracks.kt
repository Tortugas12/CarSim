package com.tortugas12.carsim.sim.catalog

import com.tortugas12.carsim.sim.race.CurvatureMeter
import com.tortugas12.carsim.sim.race.Track
import com.tortugas12.carsim.sim.race.TrackBuilder
import com.tortugas12.carsim.sim.race.TrackPoint

/** The five venues. Corner points are placed by hand on a map, then scaled to metres. */
object Tracks {
    val strip = track(
        "strip", "Quarter mile", "Old airport service road", isLoop = false, scale = 1.0,
        corners = listOf(
            0.0 to 0.0, 402.4 to 0.0,
        ),
    )
    val harbor = track(
        "harbor", "Harbor loop", "One lap, standing start", isLoop = true, scale = 6.2,
        corners = listOf(
            10.0 to 62.0, 30.0 to 63.0, 52.0 to 62.0, 74.0 to 62.0, 88.0 to 57.0, 91.0 to 45.0, 83.0 to 36.0,
            71.0 to 38.0, 62.0 to 45.0, 53.0 to 40.0, 54.0 to 28.0, 66.0 to 20.0, 74.0 to 10.0, 64.0 to 2.0,
            46.0 to 4.0, 34.0 to 12.0, 33.0 to 26.0, 29.0 to 37.0, 18.0 to 38.0, 8.0 to 32.0, 0.0 to 38.0,
            0.0 to 53.0,
        ),
    )
    val half = track(
        "half", "Half mile", "Closed section of the bypass", isLoop = false, scale = 1.0,
        corners = listOf(
            0.0 to 0.0, 804.7 to 0.0,
        ),
    )
    val canyon = track(
        "canyon", "Canyon run", "One way, and watch the drop", isLoop = false, scale = 6.6,
        corners = listOf(
            0.0 to 60.0, 14.0 to 58.0, 24.0 to 49.0, 21.0 to 38.0, 30.0 to 29.0, 43.0 to 33.0, 48.0 to 45.0,
            59.0 to 51.0, 70.0 to 44.0, 68.0 to 32.0, 76.0 to 22.0, 89.0 to 24.0, 95.0 to 36.0, 108.0 to 40.0,
            118.0 to 30.0, 113.0 to 17.0, 122.0 to 6.0, 138.0 to 6.0, 156.0 to 10.0,
        ),
    )
    val ring = track(
        "ring", "Industrial ring", "Long straights between the warehouses", isLoop = true, scale = 7.6,
        corners = listOf(
            10.0 to 60.0, 35.0 to 60.0, 62.0 to 60.0, 90.0 to 60.0, 104.0 to 54.0, 106.0 to 42.0, 98.0 to 32.0,
            84.0 to 29.0, 74.0 to 21.0, 82.0 to 10.0, 76.0 to 2.0, 60.0 to 0.0, 38.0 to 0.0, 16.0 to 0.0,
            3.0 to 6.0, 0.0 to 20.0, 1.0 to 36.0, 0.0 to 50.0,
        ),
    )

    val all = listOf(strip, harbor, half, canyon, ring)

    fun find(id: String): Track? = all.find { it.id == id }

    private fun track(
        id: String,
        name: String,
        description: String,
        isLoop: Boolean,
        scale: Double,
        corners: List<Pair<Double, Double>>,
    ): Track {
        val points = TrackBuilder(corners.map { TrackPoint(it.first, it.second) }, isLoop, scale).points()
        val isStraight = corners.size == 2
        val curvature = if (isStraight) points.map { 0.0 } else CurvatureMeter(points, isLoop).measure()
        return Track(id, name, description, points, curvature, isLoop)
    }
}
