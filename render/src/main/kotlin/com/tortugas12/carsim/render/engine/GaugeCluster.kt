package com.tortugas12.carsim.render.engine

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.tortugas12.carsim.game.engine.EngineRoom
import com.tortugas12.carsim.render.DialPlace
import com.tortugas12.carsim.render.dial
import com.tortugas12.carsim.render.inDp
import com.tortugas12.carsim.render.rememberCanvasText
import com.tortugas12.carsim.render.rememberDialArt

/** The gauges on their own: a large rev counter over four small ones. */
@Composable
fun GaugeCluster(room: EngineRoom, time: State<Float>, modifier: Modifier = Modifier) {
    val text = rememberCanvasText()
    val art = rememberDialArt()
    Canvas(modifier.semantics { contentDescription = "Gauges" }) {
        time.value
        inDp(text) { area ->
            val places = clusterPlaces(area)
            val gauges = gaugesOf(room, places.first().radius)
            places.zip(listOf(gauges.tachometer) + gauges.small).forEach { (place, model) -> dial(place, model, art) }
        }
    }
}

/** Room under a small dial for its name. */
private const val NAME = 22f

/** The rev counter first, then the small ones in two columns, or in one row when the space is low. */
fun clusterPlaces(area: Size): List<DialPlace> {
    val large = minOf(area.width * 0.3f, area.height * 0.3f, 108f)
    val radius = minOf(area.width * 0.11f, (area.height - large * 2 - NAME * 2) / 4, large * 0.6f)
    val top = DialPlace(Offset(area.width / 2, large + 2), large)
    val isLow = radius < large * 0.34f
    val small = List(4) {
        if (isLow) {
            val each = area.width / 4
            val size = minOf(each * 0.42f, (area.height - large * 2 - NAME) / 2)
            DialPlace(Offset(each * (it + 0.5f), large * 2 + 8 + size), size)
        } else {
            val x = area.width / 2 + (if (it % 2 == 0) -1 else 1) * area.width * 0.22f
            DialPlace(Offset(x, large * 2 + 10 + radius + (it / 2) * (radius * 2 + NAME)), radius)
        }
    }
    return listOf(top) + small
}
