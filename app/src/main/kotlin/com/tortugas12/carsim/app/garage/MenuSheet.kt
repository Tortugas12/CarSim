package com.tortugas12.carsim.app.garage

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.engine.StartingMenu

@Composable
fun MenuSheet(game: GameViewModel, kind: MenuKind, modifier: Modifier = Modifier) {
    val state by game.state.collectAsStateWithLifecycle()
    when (kind) {
        MenuKind.Parts -> PartsMenu(game, onClose = game::closeMenu, modifier)
        MenuKind.Problems -> ProblemsMenu(game, modifier)
        MenuKind.Tune -> TuneMenu(game, modifier)
        MenuKind.Starting -> StartingMenu(game.engine, state.morning, onClose = game::closeMenu, modifier)
    }
}
