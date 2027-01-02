package com.tortugas12.carsim.app.ui

import com.tortugas12.carsim.render.Palette
import androidx.compose.ui.unit.dp
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp

/** The one big round action of a page. */
@Composable
fun RoundButton(
    words: String,
    look: Look,
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val source = remember { MutableInteractionSource() }
    val fill by animateColorAsState(if (enabled) look.background else Palette.Raised, label = "round")
    val text by animateColorAsState(if (enabled) look.text else Palette.Dim, label = "round words")
    Box(
        modifier
            .givesWhenPressed(source)
            .size(size)
            .shadow(if (enabled) GLOW else 0.dp, CircleShape, ambientColor = fill, spotColor = fill)
            .background(fill, CircleShape)
            .focusRing(source, CircleShape)
            .clickable(source, LocalIndication.current, enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(words, color = text, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

private val GLOW = 12.dp
