package com.tortugas12.carsim.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tortugas12.carsim.app.dyno.DynoPage
import com.tortugas12.carsim.app.engine.EnginePage
import com.tortugas12.carsim.app.garage.CrateScreen
import com.tortugas12.carsim.app.garage.Header
import com.tortugas12.carsim.app.garage.JobBanner
import com.tortugas12.carsim.app.garage.SavingBar
import com.tortugas12.carsim.render.Palette

/** The frame around every page: header, the page itself and the bottom bar. A delivery takes its place. */
@Composable
fun CarSimApp(game: GameViewModel, modifier: Modifier = Modifier) {
    val delivery by game.garage.delivery.state.collectAsStateWithLifecycle()
    AnimatedContent(
        delivery.crate,
        modifier.fillMaxSize().background(Palette.Background).safeDrawingPadding(),
        transitionSpec = { fadeIn(tween(FADE)) togetherWith fadeOut(tween(FADE)) },
        label = "app",
    ) { crate ->
        if (crate == null) Pages(game) else CrateScreen(game, crate)
    }
}

private const val FADE = 220

@Composable
private fun Pages(game: GameViewModel) {
    val state by game.state.collectAsStateWithLifecycle()
    val section = Section.withId(state.preferences.page)
    val isShort = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() } < SHORT
    Column(Modifier.fillMaxSize()) {
        // The story keeps to the engine page. The other pages need all of a small screen.
        val isHome = section == Section.Engine
        Header(game, isShort, showsStory = isShort && isHome)
        AnimatedVisibility(isHome) {
            Column {
                JobBanner(game, isShort)
                if (!isShort) SavingBar(game)
            }
        }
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

/** Below this height, as on a handheld held sideways, pages need every bit of room. */
private val SHORT = 560.dp
