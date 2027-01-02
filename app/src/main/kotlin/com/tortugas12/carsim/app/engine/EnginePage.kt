package com.tortugas12.carsim.app.engine

import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.Text
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tortugas12.carsim.app.GameStore
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.garage.DemonstrationBar
import com.tortugas12.carsim.app.garage.MenuSheet
import com.tortugas12.carsim.app.garage.ProblemsButton
import com.tortugas12.carsim.app.garage.ResultsCard
import com.tortugas12.carsim.app.garage.ReturnToProblems
import com.tortugas12.carsim.app.ui.Settling
import com.tortugas12.carsim.app.ui.GameButton
import com.tortugas12.carsim.app.ui.Look
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.engine.EngineSide
import com.tortugas12.carsim.render.engine.EngineStage
import com.tortugas12.carsim.render.engine.RevGraph
import com.tortugas12.carsim.render.engine.StageView

/** The running engine, its controls and the cold-start menu. */
@Composable
fun EnginePage(game: GameViewModel, modifier: Modifier = Modifier) {
    val screen by game.engine.screen.collectAsStateWithLifecycle()
    RunFrames(game.engine)
    ReturnToProblems(game, screen.showing)
    BoxWithConstraints(modifier.fillMaxSize()) {
        val room = PageRoom(maxWidth, maxHeight)
        Settling(screen.isMenuOpen) { isMenuOpen ->
            when {
                isMenuOpen -> WithMenu(game, screen, room)
                room.isWide -> SideBySide(game, screen, room)
                else -> Stacked(game, screen, room)
            }
        }
    }
}

/** Moves the engine on with every frame that Android draws. Compose tests stop this, and move the engine themselves. */
@Composable
private fun RunFrames(station: EngineStation) = LaunchedEffect(station) {
    var last = withInfiniteAnimationFrameNanos { it }
    while (true) {
        withInfiniteAnimationFrameNanos { now ->
            station.frame((now - last) / NANOS)
            last = now
        }
    }
}

private const val NANOS = 1e9

/** How much room the page has. */
private class PageRoom(val width: Dp, val height: Dp) {
    val isWide = width > height * 1.15f && width > 520.dp
    val sideWidth = (width * 0.36f).coerceIn(360.dp, 460.dp)
    val graphHeight = (height * 0.21f).coerceIn(104.dp, 200.dp)
}

/** For phones and unfolded folds held upright. */
@Composable
private fun Stacked(game: GameViewModel, screen: EngineScreen, room: PageRoom) = Column {
    Engine(game, showsGauges = true, Modifier.weight(1f).fillMaxWidth())
    if (screen.failure == null) {
        Graph(game.engine, Modifier.fillMaxWidth().padding(horizontal = 10.dp).height(room.graphHeight))
    }
    Controls(game, screen) { MoreControls(game, screen) }
}

/** For tablets and handhelds: the engine on the left, everything to press on the right. */
@Composable
private fun SideBySide(game: GameViewModel, screen: EngineScreen, room: PageRoom) = Row {
    Box(Modifier.weight(1f).fillMaxHeight()) {
        Engine(game, showsGauges = true, Modifier.fillMaxSize())
        StatusLine(screen, Modifier.align(Alignment.BottomStart).background(Palette.Background.copy(alpha = 0.7f)))
    }
    Column(Modifier.width(room.sideWidth).padding(top = 12.dp)) {
        if (screen.failure == null) {
            Graph(game.engine, Modifier.weight(1f, fill = false).fillMaxWidth().height(300.dp).padding(end = 10.dp))
        }
        Controls(game, screen, hasStatus = false) { MoreControls(game, screen) }
    }
}

/** The engine and its key stay on the screen next to an open menu. */
@Composable
private fun WithMenu(game: GameViewModel, screen: EngineScreen, room: PageRoom) {
    val state by game.state.collectAsStateWithLifecycle()
    val shop by game.garage.screen.collectAsStateWithLifecycle()
    // Kept while the menu fades away, so that it does not turn into another menu on its way out.
    val kind = remember { shop.menu }
    BackHandler { if (shop.category == null) game.closeMenu() else game.garage.show(null) }
    val engine: @Composable (Modifier) -> Unit = { place ->
        Column(place) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                Engine(game, showsGauges = false, Modifier.fillMaxSize())
                val option = shop.category?.let { state.car.build.optionIn(it) }
                PreviewTag(option != null && option != shop.option, Modifier.align(Alignment.TopStart))
            }
            Controls(game, screen)
        }
    }
    val menu: @Composable (Modifier) -> Unit = { MenuSheet(game, kind, it) }
    if (room.isWide) {
        Row {
            engine(Modifier.weight(1f).fillMaxHeight())
            menu(Modifier.width(room.sideWidth))
        }
    } else {
        Column {
            engine(Modifier.weight(1f).fillMaxWidth())
            menu(Modifier.height(room.height * state.preferences.menuHeight.toFloat()).fillMaxWidth())
        }
    }
}

/** Says that the engine is showing a part that is not on the car. */
@Composable
private fun PreviewTag(isShown: Boolean, modifier: Modifier) =
    AnimatedVisibility(isShown, modifier, enter = fadeIn(), exit = fadeOut()) {
        Text("Preview", Modifier.padding(12.dp), Palette.Gold, fontWeight = FontWeight.Bold)
    }

/** The key, with room for [more] below it. A destroyed engine has nothing to control, so it shows the damage. */
@Composable
private fun Controls(
    game: GameViewModel,
    screen: EngineScreen,
    hasStatus: Boolean = true,
    more: @Composable ColumnScope.() -> Unit = {},
) = Column(
    Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
) {
    if (screen.showing != null) {
        DemonstrationBar(screen.showing, onDone = { game.engine.doChore { endDemonstration() } })
    } else if (screen.failure == null) {
        if (hasStatus) StatusLine(screen)
        KeyRow(screen, game.engine)
        more()
    } else {
        val state by game.state.collectAsStateWithLifecycle()
        BrokenEngine(screen.failure, state, onRebuild = game.engine::rebuild)
    }
}

@Composable
private fun MoreControls(game: GameViewModel, screen: EngineScreen) {
    val state by game.state.collectAsStateWithLifecycle()
    Row(horizontalArrangement = RowGap) {
        SideButtons(EngineSide.withId(state.preferences.engineSide), onChoose = game::lookFrom)
        Spacer(Modifier.weight(1f))
        GameButton("Parts", Look.Primary, onClick = game::openShop, isCompact = true)
        GameButton("Starting", Look.Plain, onClick = { game.engine.openMenu(true) }, isCompact = true)
    }
    TimeBar(screen, game.engine)
}

@Composable
private fun Graph(station: EngineStation, modifier: Modifier) = Box(modifier) {
    val revLimit = station.room.car.revLimit
    RevGraph(station.room, station.time, Modifier.fillMaxSize().dragsGraph(revLimit) { station.use { dragTo(it) } })
}

@Composable
private fun Engine(game: GameViewModel, showsGauges: Boolean, modifier: Modifier) = Box(modifier) {
    val state by game.state.collectAsStateWithLifecycle()
    val side = EngineSide.withId(state.preferences.engineSide)
    val view = StageView(side, showsGauges, isCalm = isCalm())
    EngineStage(game.engine.room, view, game.engine.time, Modifier.fillMaxSize())
    // Kept clear of the buttons along the bottom.
    ResultsCard(game, Modifier.align(Alignment.TopCenter).padding(bottom = if (showsGauges) 56.dp else 0.dp))
    // Left off while a menu is open, which has no gauges either, and while a problem is on show.
    val screen by game.engine.screen.collectAsStateWithLifecycle()
    if (showsGauges && screen.showing == null) {
        Row(Modifier.align(Alignment.BottomEnd).padding(8.dp), horizontalArrangement = RowGap) {
            GameButton("Tune", Look.Plain, onClick = game::openTuning, isCompact = true)
            ProblemsButton(state.car.build, game::openProblems)
        }
    }
}

private fun GameStore.lookFrom(side: EngineSide) = prefer { it.copy(engineSide = side.id) }

/** True when the player turned animations off in Android's settings. */
@Composable
private fun isCalm(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember { Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
}
