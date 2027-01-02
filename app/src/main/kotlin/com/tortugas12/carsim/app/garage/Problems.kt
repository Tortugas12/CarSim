package com.tortugas12.carsim.app.garage

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.ui.GameButton
import com.tortugas12.carsim.app.ui.Look
import com.tortugas12.carsim.app.ui.Note
import com.tortugas12.carsim.app.ui.Panel
import com.tortugas12.carsim.game.engine.Demonstrations
import com.tortugas12.carsim.game.faults.FaultFinder
import com.tortugas12.carsim.game.faults.FoundFault
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.sim.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

/** What is wrong with [build], or null while that is still being worked out in the background. */
@Composable
private fun problemsOf(build: Build): List<FoundFault>? {
    val found by produceState<List<FoundFault>?>(null, build) {
        value = withContext(Dispatchers.Default) { FaultFinder.check(build) }
    }
    return found
}

private fun counted(problems: Int) = when (problems) {
    0 -> "No problems"
    1 -> "1 problem"
    else -> "$problems problems"
}

/** Says how many things are wrong, and opens the list of them. */
@Composable
fun ProblemsButton(build: Build, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val found = problemsOf(build)
    GameButton(
        found?.let { counted(it.size) } ?: "Checking",
        if (found.isNullOrEmpty()) Look.Plain else Look.Chosen,
        onClick,
        modifier.animateContentSize(),
        isCompact = true,
    )
}

@Composable
fun ProblemsMenu(game: GameViewModel, modifier: Modifier = Modifier) {
    val state by game.state.collectAsStateWithLifecycle()
    val found = problemsOf(state.car.build)
    Panel(found?.let { counted(it.size) } ?: "Checking", game::closeMenu, modifier) {
        if (found?.isEmpty() == true) {
            Text("Nothing sounds wrong. That can change with one more part.", color = Palette.Good)
        }
        found.orEmpty().forEach { Problem(game, it) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Problem(game: GameViewModel, found: FoundFault) {
    val explained by game.garage.explained.collectAsStateWithLifecycle()
    val isExplained = found.fault in explained
    val tone = if (found.hurtsEngine) Palette.Red else Palette.Gold
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(Palette.Raised)
            .animateContentSize().padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(found.fault.title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(if (found.hurtsEngine) "Damaging the engine" else "Costing you speed", color = tone, fontSize = 14.sp)
        Text("${found.symptom}.")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (Demonstrations.canShow(found.fault)) {
                GameButton("Show me", Look.Primary, onClick = { game.showProblem(found) }, isCompact = true)
            }
            if (!isExplained) {
                val ask = { game.garage.explained.update { it + found.fault } }
                GameButton("Ask Dot why", Look.Plain, ask, isCompact = true)
            }
        }
        AnimatedVisibility(isExplained) { Answer(game, found) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Answer(game: GameViewModel, found: FoundFault) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Dot says: ${found.cause}")
        if (found.fixes.isNotEmpty()) Note("Parts that would help:")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            found.fixes.forEach {
                GameButton(it.name, Look.Plain, onClick = { game.openShelf(it) }, isCompact = true)
            }
        }
    }
}

/** What is on show, and the way back. It takes the place of the key while the engine is held. */
@Composable
fun DemonstrationBar(title: String, onDone: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Palette.Gold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Note("Slowed down so you can see it. It does no damage.")
        }
        GameButton("Done", Look.Primary, onClick = onDone)
    }
}

/** Opens the list again once a demonstration is over. */
@Composable
fun ReturnToProblems(game: GameViewModel, showing: String?) {
    var wasShowing by remember { mutableStateOf(false) }
    LaunchedEffect(showing) {
        if (showing != null) {
            wasShowing = true
        } else if (wasShowing) {
            wasShowing = false
            game.openProblems()
        }
    }
}
