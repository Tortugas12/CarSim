package com.tortugas12.carsim.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tortugas12.carsim.render.Palette

/** A menu with a title and a close button, over scrolling content. */
@Composable
fun Panel(
    title: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.background(Palette.Bay).padding(horizontal = 16.dp)) {
        Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                title, Modifier.weight(1f).semantics { heading() },
                fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold,
            )
            val close = Modifier.width(48.dp).semantics { contentDescription = "Close" }
            GameButton("✕", Look.Plain, onClose, close, isCompact = true)
        }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content,
        )
    }
}

@Composable
fun Heading(words: String) = Text(
    words, Modifier.semantics { heading() },
    color = Palette.Dim, fontWeight = FontWeight.SemiBold,
)

/** Smaller, quieter words that explain something. */
@Composable
fun Note(words: String) = Text(words, color = Palette.Dim, fontSize = 14.sp, lineHeight = 19.sp)
