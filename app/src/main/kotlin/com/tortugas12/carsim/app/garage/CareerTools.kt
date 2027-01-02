package com.tortugas12.carsim.app.garage

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.ui.GameButton
import com.tortugas12.carsim.app.ui.Heading
import com.tortugas12.carsim.app.ui.Look
import com.tortugas12.carsim.app.ui.Note
import com.tortugas12.carsim.sim.catalog.Presets

/** Under the shelves in the sandbox: ready-made cars. */
@Composable
internal fun CareerTools(game: GameViewModel) {
    val state by game.state.collectAsStateWithLifecycle()
    Column(Modifier.animateContentSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!state.isCareer) {
            Heading("Start from a build")
            Presets.all.forEach {
                val look = if (state.car.build == it.build) Look.Chosen else Look.Plain
                GameButton(it.name, look, onClick = { game.garage.restarts.from(it) }, Modifier.fillMaxWidth())
                Note(it.description)
            }
        }
    }
}
