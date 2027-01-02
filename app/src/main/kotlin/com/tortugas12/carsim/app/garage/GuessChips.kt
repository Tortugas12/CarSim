package com.tortugas12.carsim.app.garage

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tortugas12.carsim.app.ui.Note
import com.tortugas12.carsim.game.garage.Guess
import com.tortugas12.carsim.game.garage.PartChoice
import com.tortugas12.carsim.game.garage.guessFor
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.sim.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** What the part would do to this car. It takes a few races to work out, so that happens in the background. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun GuessChips(choice: PartChoice, build: Build, modifier: Modifier = Modifier) {
    val guesses by produceState<List<Guess>?>(null, choice, build) {
        value = withContext(Dispatchers.Default) { guessFor(choice, build) }
    }
    Column(modifier.animateContentSize()) {
        AnimatedVisibility(guesses != null) {
            Column {
                Note("Dot's guess on your car:")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) { guesses.orEmpty().forEach { Chip(it) } }
            }
        }
    }
}

@Composable
private fun Chip(guess: Guess) {
    val color = when (guess.isGood) {
        true -> Palette.Good
        false -> Palette.Red
        null -> Palette.Ink
    }
    val shape = RoundedCornerShape(percent = 50)
    Text(
        guess.words,
        Modifier.background(Palette.Background, shape).padding(horizontal = 10.dp, vertical = 3.dp),
        color = color, fontSize = 14.sp,
    )
}
