package com.tortugas12.carsim.app

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Saira

private val Colors = darkColorScheme(
    primary = Palette.Red,
    onPrimary = Palette.OnRed,
    background = Palette.Background,
    onBackground = Palette.Ink,
    surface = Palette.Bay,
    onSurface = Palette.Ink,
    outline = Palette.Line,
)

private val Body = TextStyle(
    fontFamily = Saira,
    fontWeight = FontWeight.Medium,
    fontSize = 16.sp,
    lineHeight = 1.4.em,
)

/** The dark workshop look used by every screen. */
@Composable
fun CarSimTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors) {
        // Surface sets the background and the text color that goes with it. Buttons then set their own.
        Surface(color = Palette.Background, contentColor = Palette.Ink) {
            CompositionLocalProvider(LocalTextStyle provides Body, content = content)
        }
    }
}
