package com.tortugas12.carsim.app.garage

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.ui.GameButton
import com.tortugas12.carsim.app.ui.Look
import com.tortugas12.carsim.app.ui.Note
import com.tortugas12.carsim.game.garage.Results
import com.tortugas12.carsim.game.garage.resultsOf
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.parts.PartPicture
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** What the new part really did. It stays until it is closed, so there is time to read it. */
@Composable
fun ResultsCard(game: GameViewModel, modifier: Modifier = Modifier) {
    val delivery by game.garage.delivery.state.collectAsStateWithLifecycle()
    AnimatedContent(
        delivery.fitted,
        modifier,
        transitionSpec = {
            (slideInVertically { -it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut())
        },
        label = "results",
    ) { new -> if (new != null) Card(new, onUndo = game.garage::undo, onClose = game.garage.delivery::dismiss) }
}

@Composable
private fun Card(new: NewPart, onUndo: () -> Unit, onClose: () -> Unit) {
    val results by produceState<Results?>(null, new) {
        value = withContext(Dispatchers.Default) { resultsOf(new.choice, new.before, new.after) }
    }
    val shape = RoundedCornerShape(8.dp)
    Column(
        Modifier.padding(10.dp).widthIn(max = 420.dp).fillMaxWidth().shadow(8.dp, shape)
            .background(Palette.Raised, shape)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .animateContentSize().verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PartPicture(new.choice.category, new.choice.option, Modifier.size(46.dp))
            Text("${new.choice.part.name} fitted", Modifier.weight(1f), fontWeight = FontWeight.Bold)
            GameButton("Undo", Look.Plain, onUndo, isCompact = true)
            GameButton("OK", Look.Plain, onClose, isCompact = true)
        }
        results?.let { Found(it) } ?: Note("Trying it out…")
    }
}

@Composable
private fun Found(results: Results) {
    if (results.changes.isEmpty()) {
        Note("This part is not the bottleneck right now. It is headroom for what comes next.")
    }
    results.changes.forEach {
        Row {
            Text(it.name, Modifier.weight(1f), color = Palette.Dim)
            Text(it.words, color = if (it.isBetter) Palette.Good else Palette.Red, fontWeight = FontWeight.Bold)
        }
    }
    results.heldBack?.let {
        Text("Unlocked ${it.unlocked} of about ${it.possible} whp", color = Palette.Gold, fontWeight = FontWeight.Bold)
        Note("Holding it back: ${it.by.joinToString()}.")
    }
}
