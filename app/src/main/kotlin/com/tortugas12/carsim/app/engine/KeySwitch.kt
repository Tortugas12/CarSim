package com.tortugas12.carsim.app.engine

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.tortugas12.carsim.app.ui.GameButton
import com.tortugas12.carsim.app.ui.HoldButton
import com.tortugas12.carsim.app.ui.Look
import com.tortugas12.carsim.game.engine.Key
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.R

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
    Box(Modifier.size(BARREL)) {
        Image(painterResource(R.drawable.art_lock), null, Modifier.fillMaxSize())
        Image(painterResource(R.drawable.art_key), null, Modifier.fillMaxSize().graphicsLayer { rotationZ = angle })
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
private const val PAST = 105f
private val BARREL = 48.dp
