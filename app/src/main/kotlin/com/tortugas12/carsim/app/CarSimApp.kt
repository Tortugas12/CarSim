package com.tortugas12.carsim.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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
import com.tortugas12.carsim.app.engine.ViewSwitch
import com.tortugas12.carsim.app.garage.CrateScreen
import com.tortugas12.carsim.app.garage.Header
import com.tortugas12.carsim.app.garage.JobCard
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
    val window = with(LocalDensity.current) {
        LocalWindowInfo.current.containerSize.let { it.width.toDp() to it.height.toDp() }
    }
    val isShort = window.second < SHORT
    val isRail = window.first > window.second && window.first > RAIL_FROM
    Row(Modifier.fillMaxSize()) {
        if (isRail) SectionBar(section, onSelect = game::open, isRail = true)
        Column(Modifier.weight(1f).fillMaxHeight()) {
            // The story keeps to the engine page. The other pages need all of a small screen.
            val isHome = section == Section.Engine
            Header(game, isShort, showsGoal = isHome) {
                // A menu picks the view itself, so the switch makes way for it.
                val screen by game.engine.screen.collectAsStateWithLifecycle()
                AnimatedVisibility(isHome && isShort && isRail && !screen.isMenuOpen) { ViewSwitch(game) }
            }
            Page(game, section, isShort, window.first > RAIL_FROM, Modifier.weight(1f).fillMaxWidth())
            if (!isRail) SectionBar(section, onSelect = game::open, isRail = false)
        }
    }
}

@Composable
private fun Page(game: GameViewModel, section: Section, isShort: Boolean, isWide: Boolean, modifier: Modifier) =
    Box(modifier, contentAlignment = Alignment.Center) {
        when (section) {
            Section.Engine -> EnginePage(game)
            Section.Dyno -> DynoPage()
            else -> Text("${section.title} page is being built", color = Palette.Dim)
        }
        // The story drops over the page from the goal in the header. On a wide screen it lands over the instruments.
        val corner = if (isWide) Alignment.TopEnd else Alignment.TopStart
        if (section == Section.Engine) JobCard(game, isShort, Modifier.align(corner))
    }

/** Below this height, as on a handheld held sideways, pages need every bit of room. */
private val SHORT = 560.dp
private val RAIL_FROM = 520.dp
