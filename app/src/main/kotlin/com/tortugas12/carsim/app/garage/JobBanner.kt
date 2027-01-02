package com.tortugas12.carsim.app.garage

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.game.GameState
import com.tortugas12.carsim.game.career.Story
import com.tortugas12.carsim.render.Palette

private const val SANDBOX_WORDS = "Every part is free and nothing counts. Your career car is safe in the other garage."

/** A job that has not been read yet is open. A tap opens or closes it. */
private const val TAPPED_OPEN = -2

/** Who is talking, and what has to happen next. */
@Composable
fun JobBanner(game: GameViewModel, isShort: Boolean, modifier: Modifier = Modifier) {
    val state by game.state.collectAsStateWithLifecycle()
    val words = state.banner()
    val isOpen = state.isOpen(isShort)
    // A short screen has no row to spare, so there the goal sits in the header until it is tapped.
    AnimatedVisibility(isOpen || !isShort) { Story(game, words, isOpen, isShort, modifier) }
}

/** The goal on its own, for the header of a short screen. A tap opens the story. */
@Composable
fun GoalChip(game: GameViewModel, modifier: Modifier = Modifier) {
    val state by game.state.collectAsStateWithLifecycle()
    Text(
        state.banner().goal,
        modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Palette.Ink)
            .clickable { game.prefer { it.copy(jobSeen = nextSeen(state, state.isOpen(isShort = true))) } }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        color = Palette.Header, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 16.sp,
    )
}

@Composable
private fun Story(game: GameViewModel, words: Banner, isOpen: Boolean, isShort: Boolean, modifier: Modifier) {
    val state by game.state.collectAsStateWithLifecycle()
    Column(
        modifier
            .fillMaxWidth()
            .background(Palette.Ink)
            .clickable { game.prefer { it.copy(jobSeen = nextSeen(state, isOpen)) } }
            .semantics { stateDescription = if (isOpen) "Open" else "Closed" }
            .animateContentSize()
            .padding(horizontal = 14.dp, vertical = if (isShort) 3.dp else 6.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Words(words.who, Modifier.weight(1f), isBold = true)
            Text(words.goal, color = Palette.Header, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        AnimatedVisibility(isOpen) { Words(words.story) }
    }
}

private class Banner(val who: String, val goal: String, val story: String)

private fun GameState.banner(): Banner {
    if (!isCareer) return Banner("Sandbox", "Break things", SANDBOX_WORDS)
    val job = Story.current(career)
    return Banner(job.speaker, job.goal, job.text)
}

/** On a short screen the story stays closed until asked for, because the page needs the room. */
private fun GameState.isOpen(isShort: Boolean): Boolean {
    val seen = preferences.jobSeen
    if (seen == TAPPED_OPEN) return true
    return isCareer && !isShort && seen != career.job
}

private fun nextSeen(state: GameState, isOpen: Boolean) = if (isOpen) state.career.job else TAPPED_OPEN

@Composable
private fun Words(words: String, modifier: Modifier = Modifier, isBold: Boolean = false) = Text(
    words, modifier, Palette.Background,
    fontSize = 14.sp, lineHeight = 19.sp, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
)
