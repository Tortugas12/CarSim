package com.tortugas12.carsim.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tortugas12.carsim.app.dyno.DynoPage
import com.tortugas12.carsim.app.engine.EnginePage
import com.tortugas12.carsim.render.Palette

/** The frame around every page: header, the page itself and the bottom bar. */
@Composable
fun CarSimApp(game: GameViewModel, modifier: Modifier = Modifier) {
    val state by game.state.collectAsStateWithLifecycle()
    val section = Section.withId(state.preferences.page)
    val isShort = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() } < SHORT
    Column(modifier.fillMaxSize().background(Palette.Background).safeDrawingPadding()) {
        Header(isShort)
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            when (section) {
                Section.Engine -> EnginePage(game)
                Section.Dyno -> DynoPage()
                else -> Text("${section.title} page is being built", color = Palette.Dim)
            }
        }
        SectionBar(section, onSelect = game::open, isShort)
    }
}

@Composable
private fun Header(isShort: Boolean) {
    val space = if (isShort) 1.dp else 8.dp
    Box(Modifier.fillMaxWidth().background(Palette.Header).padding(horizontal = 16.dp, vertical = space)) {
        Text("CarSim", fontSize = if (isShort) 18.sp else 22.sp, fontWeight = FontWeight.Bold)
    }
}

/** Below this height, as on a handheld held sideways, pages need every bit of room. */
private val SHORT = 560.dp
