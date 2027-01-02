package com.tortugas12.carsim.app.engine

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.tortugas12.carsim.app.ui.GameButton
import com.tortugas12.carsim.app.ui.HoldButton
import com.tortugas12.carsim.app.ui.Look
import com.tortugas12.carsim.game.engine.Key
import com.tortugas12.carsim.render.Palette

/**
 * The key, with Off, ACC and IGN around its barrel. IGN is held to crank and springs back when let go.
 * With [hasBarrel] off it is only the three positions, for screens with little height.
 */
@Composable
fun KeySwitch(screen: EngineScreen, station: EngineStation, modifier: Modifier = Modifier, hasBarrel: Boolean = true) {
    Row(modifier, Arrangement.spacedBy(2.dp), Alignment.Bottom) {
        Position("Off", screen.key == Key.Off) { station.use { turnKey(Key.Off) } }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Position("ACC", screen.key == Key.Acc) { station.use { turnKey(Key.Acc) } }
            if (hasBarrel) Barrel(screen.key)
        }
        val name = Modifier.semantics { contentDescription = "Ignition, hold to start" }
        HoldButton(
            "IGN", ignitionLook(screen),
            onHold = { station.crank() },
            onRelease = { station.use { releaseStart() } },
            modifier = name,
            outline = Palette.Good.takeIf { screen.isRunning },
        )
    }
}

/** A running engine shows as a green ring, so the fill would only hide it. */
private fun ignitionLook(screen: EngineScreen) = when {
    screen.key == Key.Start -> Look.Active
    screen.key == Key.On && !screen.isRunning -> Look.Chosen
    else -> Look.Plain
}

@Composable
private fun Position(words: String, isThere: Boolean, onTurn: () -> Unit) =
    GameButton(words, if (isThere) Look.Chosen else Look.Plain, onTurn, Modifier.width(48.dp), isCompact = true)

/** An engine that already runs is not cranked again. Holding IGN then only takes over from Run. */
private fun EngineStation.crank() {
    val isRunning = room.engine.isRunning
    if (!isRunning) use { turnKey(Key.Start) } else if (room.ignition.isAutomatic) use { turnKey(Key.On) }
}

/** The lock with the key in it, turned to where it is. */
@Composable
private fun Barrel(key: Key) {
    val angle by animateFloatAsState(key.angle, spring(KEY_BOUNCE, KEY_STIFF), label = "key")
    Canvas(Modifier.size(40.dp)) {
        drawCircle(Palette.Raised)
        drawCircle(Palette.Dim, style = Stroke(2.dp.toPx()))
        rotate(angle) { key() }
    }
}

/** Straight up is the ACC position. */
private val Key.angle: Float
    get() = when (this) {
        Key.Off -> -TURN
        Key.Acc -> 0f
        Key.On -> TURN
        Key.Start -> PAST
    }

private const val TURN = 70f
private const val KEY_BOUNCE = 0.55f
private const val KEY_STIFF = 320f
private const val KEY_LENGTH = 0.72f
private const val DOT = 0.4f
private const val PAST = 105f

private fun DrawScope.key() {
    val wide = 8.dp.toPx()
    val long = size.height * KEY_LENGTH
    val corner = CornerRadius(wide / 2)
    drawRoundRect(Palette.Ink, Offset(center.x - wide / 2, center.y - long / 2), Size(wide, long), corner)
    drawCircle(Palette.Red, wide * DOT, Offset(center.x, center.y - long / 2 + wide / 2))
}
