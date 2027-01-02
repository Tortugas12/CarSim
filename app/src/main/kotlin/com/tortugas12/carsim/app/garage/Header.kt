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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.ui.Settling
import com.tortugas12.carsim.game.dollars
import com.tortugas12.carsim.render.Palette

/** The money, the goal and the menu of everything that is not used often. */
@Composable
fun Header(
    game: GameViewModel,
    isShort: Boolean,
    showsGoal: Boolean,
    extra: @Composable () -> Unit = {},
) {
    val state by game.state.collectAsStateWithLifecycle()
    Row(
        Modifier.fillMaxWidth().background(Palette.Header).padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val money = if (state.isCareer) dollars(state.car.money) else "Free parts"
        Settling(money, Modifier.weight(1f)) {
            Text(it, color = Palette.HeaderText, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
        extra()
        if (showsGoal) {
            // While the story is open the savings are shown there instead.
            if (!state.isOpen(isShort)) SavingChip(game)
            GoalChip(game, isShort)
        }
        MoreMenu(game)
    }
}
