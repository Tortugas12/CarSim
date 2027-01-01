package com.tortugas12.carsim.app.engine

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tortugas12.carsim.app.ui.GameButton
import com.tortugas12.carsim.app.ui.Look
import com.tortugas12.carsim.game.GameState
import com.tortugas12.carsim.game.dollars
import com.tortugas12.carsim.game.garage.Failure
import com.tortugas12.carsim.game.garage.Repairs
import com.tortugas12.carsim.render.Palette

/** What killed the engine, and the way back. */
@Composable
fun BrokenEngine(failure: Failure, game: GameState, onRebuild: () -> Unit, modifier: Modifier = Modifier) {
    val price = dollars(Repairs.rebuildCost(game.car))
    val offer = if (game.isCareer) "Dot can rebuild it for $price, and runs a tab if you are short." else ""
    Column(
        modifier
            .fillMaxWidth()
            .background(Palette.Paper, RoundedCornerShape(8.dp))
            .padding(16.dp)
            .semantics { liveRegion = LiveRegionMode.Assertive },
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            failure.title,
            color = Palette.PaperRed, fontSize = 24.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold,
        )
        val words = listOf(failure.story, offer, "Fix the cause or it will happen again.")
        Text(words.filter { it.isNotEmpty() }.joinToString(" "), color = Palette.OnPaper)
        val label = if (game.isCareer) "Rebuild for $price" else "Rebuild the engine"
        GameButton(label, Look.Primary, onRebuild)
    }
}
