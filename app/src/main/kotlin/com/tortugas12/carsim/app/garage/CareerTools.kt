package com.tortugas12.carsim.app.garage

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.ui.GameButton
import com.tortugas12.carsim.app.ui.Heading
import com.tortugas12.carsim.app.ui.Look
import com.tortugas12.carsim.app.ui.Note
import com.tortugas12.carsim.sim.catalog.Presets

/** Under the shelves: restarting a career, or in the sandbox, ready-made cars. */
@Composable
internal fun CareerTools(game: GameViewModel) {
    val state by game.state.collectAsStateWithLifecycle()
    Column(Modifier.animateContentSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (state.isCareer) {
            Heading("Career")
            Restart(game)
        } else {
            Heading("Start from a build")
            Presets.all.forEach {
                val look = if (state.car.build == it.build) Look.Chosen else Look.Plain
                GameButton(it.name, look, onClick = { game.garage.restarts.from(it) }, Modifier.fillMaxWidth())
                Note(it.description)
            }
        }
    }
}

@Composable
private fun Restart(game: GameViewModel) {
    var isSure by remember { mutableStateOf(false) }
    val words = if (isSure) "Erase it all? Tap again" else "Restart career"
    val restart = {
        if (isSure) {
            game.garage.restarts.career()
            game.closeMenu()
        }
        isSure = !isSure
    }
    GameButton(words, if (isSure) Look.Primary else Look.Plain, restart, Modifier.fillMaxWidth())
}
