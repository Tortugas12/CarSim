package com.tortugas12.carsim.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Saira

/** The one button style used everywhere, tall enough for a thumb. */
@Composable
fun GameButton(
    label: String,
    look: Look,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    /** Narrower, for rows with many buttons. Still tall enough to tap. */
    isCompact: Boolean = false,
) {
    // Android would surround narrow buttons with empty space to make them 48 dp wide.
    val minimum = if (isCompact) Dp.Unspecified else LocalMinimumInteractiveComponentSize.current
    val source = remember { MutableInteractionSource() }
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimum) {
        Button(
            onClick = onClick,
            enabled = enabled,
            shape = Tokens.Corner,
            interactionSource = source,
            border = BorderStroke(1.dp, look.border),
            colors = ButtonDefaults.buttonColors(
                containerColor = look.background,
                contentColor = look.text,
                // Still readable while it cannot be pressed.
                disabledContainerColor = Palette.Raised,
                disabledContentColor = Palette.Dim,
            ),
            contentPadding = PaddingValues(horizontal = if (isCompact) 7.dp else 14.dp, vertical = 4.dp),
            modifier = modifier
                .givesWhenPressed(source)
                .defaultMinSize(minWidth = 44.dp, minHeight = Tokens.ControlHeight)
                .focusRing(source)
                .semantics { selected = look == Look.Chosen },
        ) {
            Text(
                label,
                fontFamily = Saira,
                fontWeight = if (look == Look.Plain) FontWeight.Medium else FontWeight.Bold,
                fontSize = look.textSize(isCompact).sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun Look.textSize(isCompact: Boolean) = when {
    isCompact -> SMALL_TEXT
    this == Look.Primary -> LARGE_TEXT
    else -> TEXT
}

private const val SMALL_TEXT = 14
private const val TEXT = 16
private const val LARGE_TEXT = 18
