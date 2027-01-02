package com.tortugas12.carsim.app.garage

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.ui.draw.shadow
import com.tortugas12.carsim.app.ui.Tokens
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.engine.RunButton
import com.tortugas12.carsim.game.GameState
import com.tortugas12.carsim.game.career.Story
import com.tortugas12.carsim.render.Palette

private const val SANDBOX_WORDS = "Every part is free and nothing counts. Your career car is safe in the other garage."

/** A job that has not been read yet is open. A tap opens or closes it. */
private const val TAPPED_OPEN = -2

/** Who is talking, and what has to happen next. */
/** Dot's message and the savings, dropping down from the goal in the header. */
@Composable
fun JobCard(game: GameViewModel, isShort: Boolean, modifier: Modifier = Modifier) {
    val state by game.state.collectAsStateWithLifecycle()
    val delivery by game.garage.delivery.state.collectAsStateWithLifecycle()
    val screen by game.engine.screen.collectAsStateWithLifecycle()
    // It stays out of the way of a results card, an open menu and a running engine.
    val isQuiet = !screen.isRunning && screen.run == RunButton.Run && screen.failure == null
    AnimatedVisibility(
        state.isOpen(isShort) && isQuiet && delivery.fitted == null && !screen.isMenuOpen,
        modifier.padding(8.dp).widthIn(max = 440.dp),
        enter = slideInVertically(spring(Spring.DampingRatioLowBouncy)) { -it / 3 } + fadeIn(),
        exit = slideOutVertically { -it / 3 } + fadeOut(),
    ) { Story(game, state.banner(), isShort) }
}

/** The goal, in the header. A tap opens the story. */
@Composable
fun GoalChip(game: GameViewModel, isShort: Boolean, modifier: Modifier = Modifier) {
    val state by game.state.collectAsStateWithLifecycle()
    val isOpen = state.isOpen(isShort)
    val toggle = { game.prefer { it.copy(jobSeen = nextSeen(state, isOpen)) } }
    Text(
        state.banner().goal,
        modifier
            .heightIn(min = Tokens.ControlHeight)
            .clip(Tokens.Corner)
            .background(Palette.Raised)
            .clickable(onClick = toggle)
            .semantics { stateDescription = if (isOpen) "Open" else "Closed" }
            .wrapContentHeight()
            .padding(horizontal = 12.dp),
        color = Palette.Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 16.sp, maxLines = 2,
    )
}

@Composable
private fun Story(game: GameViewModel, words: Banner, isShort: Boolean) {
    val state by game.state.collectAsStateWithLifecycle()
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(16.dp, Tokens.CardCorner)
            .clip(Tokens.CardCorner)
            .background(Palette.Raised)
            .border(1.dp, Palette.Line, Tokens.CardCorner)
            .clickable { game.prefer { it.copy(jobSeen = nextSeen(state, isOpen = true)) } }
            .animateContentSize(),
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = if (isShort) 6.dp else 10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Words(words.who, Modifier.weight(1f), isBold = true)
                Text(words.goal, color = Palette.Red, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Words(words.story)
        }
        SavingBar(game)
    }
}

private class Banner(val who: String, val goal: String, val story: String)

private fun GameState.banner(): Banner {
    if (!isCareer) return Banner("Sandbox", "Break things", SANDBOX_WORDS)
    val job = Story.current(career)
    return Banner(job.speaker, job.goal, job.text)
}

/** On a short screen the story stays closed until asked for, because the page needs the room. */
internal fun GameState.isOpen(isShort: Boolean): Boolean {
    val seen = preferences.jobSeen
    if (seen == TAPPED_OPEN) return true
    return isCareer && !isShort && seen != career.job
}

private fun nextSeen(state: GameState, isOpen: Boolean) = if (isOpen) state.career.job else TAPPED_OPEN

@Composable
private fun Words(words: String, modifier: Modifier = Modifier, isBold: Boolean = false) = Text(
    words, modifier, Palette.Ink,
    fontSize = 14.sp, lineHeight = 19.sp, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
)
