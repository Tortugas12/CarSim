package com.tortugas12.carsim.app.garage

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.ui.Tokens
import com.tortugas12.carsim.app.ui.focusRing
import com.tortugas12.carsim.app.ui.givesWhenPressed
import com.tortugas12.carsim.render.Palette

/** Undo, the other mode, and starting the career over. */
@Composable
fun MoreMenu(game: GameViewModel, modifier: Modifier = Modifier) {
    var isOpen by remember { mutableStateOf(false) }
    val source = remember { MutableInteractionSource() }
    Box(modifier) {
        Box(
            Modifier
                .givesWhenPressed(source)
                .size(Tokens.ControlHeight)
                .clip(Tokens.Corner)
                .background(Palette.Raised)
                .focusRing(source)
                .clickable(source, LocalIndication.current, role = Role.Button) { isOpen = !isOpen }
                .semantics { contentDescription = "More" },
            contentAlignment = Alignment.Center,
        ) {
            Text("\u22ef", color = Palette.Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        DropdownMenu(isOpen, onDismissRequest = { isOpen = false }, containerColor = Palette.Raised) {
            Items(game) { isOpen = false }
        }
    }
}

@Composable
private fun Items(game: GameViewModel, close: () -> Unit) {
    val state by game.state.collectAsStateWithLifecycle()
    val shop by game.garage.screen.collectAsStateWithLifecycle()
    val undo = {
        game.garage.undo()
        close()
    }
    DropdownMenuItem(
        { Words("Undo last change", if (shop.canUndo) Palette.Ink else Palette.Dim) }, undo, enabled = shop.canUndo,
    )
    val other = if (state.isCareer) "Sandbox" else "Career"
    val switch = {
        game.garage.switchMode()
        close()
    }
    DropdownMenuItem({ Words(other, Palette.Ink) }, switch)
    if (state.isCareer) Restart(game, close)
}

/** Erasing a career can't be taken back, so it asks twice. */
@Composable
private fun Restart(game: GameViewModel, close: () -> Unit) {
    var isSure by remember { mutableStateOf(false) }
    val restart = {
        if (isSure) {
            game.garage.restarts.career()
            game.closeMenu()
            close()
        }
        isSure = !isSure
    }
    val words = if (isSure) "Erase it all? Tap again" else "Restart career"
    DropdownMenuItem({ Words(words, if (isSure) Palette.Red else Palette.Ink) }, restart)
}

@Composable
private fun Words(words: String, color: androidx.compose.ui.graphics.Color) =
    Text(words, color = color, fontSize = 16.sp)
