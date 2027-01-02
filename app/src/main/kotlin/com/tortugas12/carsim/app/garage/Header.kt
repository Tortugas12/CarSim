package com.tortugas12.carsim.app.garage

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.ui.GameButton
import com.tortugas12.carsim.app.ui.Look
import com.tortugas12.carsim.app.ui.Settling
import com.tortugas12.carsim.game.dollars
import com.tortugas12.carsim.render.Palette

/** The title, the money, and the two buttons that work from every page. */
@Composable
fun Header(game: GameViewModel, isShort: Boolean, showsStory: Boolean = false) {
    val state by game.state.collectAsStateWithLifecycle()
    val shop by game.garage.screen.collectAsStateWithLifecycle()
    val space = if (isShort) 0.dp else 4.dp
    Row(
        Modifier.fillMaxWidth().background(Palette.Header).padding(horizontal = 12.dp, vertical = space),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("CarSim", fontSize = if (isShort) 18.sp else 22.sp, fontWeight = FontWeight.Bold)
        val money = if (state.isCareer) dollars(state.car.money) else "Free parts"
        Settling(money, Modifier.weight(1f)) {
            Text(it, color = Palette.HeaderText, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
        if (showsStory) {
            SavingChip(game)
            GoalChip(game)
        }
        val undo = Modifier.semantics { contentDescription = "Undo last change" }
        GameButton("Undo", Look.Plain, game.garage::undo, undo, enabled = shop.canUndo, isCompact = true)
        val other = if (state.isCareer) "Sandbox" else "Career"
        GameButton(other, Look.Plain, game.garage::switchMode, isCompact = true)
    }
}
