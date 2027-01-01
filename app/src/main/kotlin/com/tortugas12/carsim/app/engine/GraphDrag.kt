package com.tortugas12.carsim.app.engine

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import com.tortugas12.carsim.render.engine.RevScale

/** Reports the rpm under the finger, from the first touch until it lifts. */
fun Modifier.dragsGraph(revLimit: Double, onRpm: (Double) -> Unit) = pointerInput(revLimit) {
    awaitEachGesture {
        val finger = awaitFirstDown()
        onRpm(rpmAt(finger.position.x, revLimit))
        drag(finger.id) { moved ->
            onRpm(rpmAt(moved.position.x, revLimit))
            moved.consume()
        }
    }
}

private fun PointerInputScope.rpmAt(x: Float, revLimit: Double) =
    RevScale(size.width / density, revLimit).rpm(x / density)
