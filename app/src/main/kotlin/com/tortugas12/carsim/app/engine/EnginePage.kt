package com.tortugas12.carsim.app.engine

import com.tortugas12.carsim.game.engine.Key
import androidx.compose.ui.draw.alpha
import androidx.compose.animation.core.animateFloatAsState
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.garage.MenuKind
import com.tortugas12.carsim.app.garage.MenuSheet
import com.tortugas12.carsim.app.garage.ReturnToProblems
import com.tortugas12.carsim.app.ui.Settling
import com.tortugas12.carsim.render.engine.GaugeCluster
import com.tortugas12.carsim.game.garage.TuneGroup
import com.tortugas12.carsim.render.engine.EngineSide
import com.tortugas12.carsim.render.engine.RevGraph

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
    val isShort = height < 420.dp
    val sideWidth = (width * 0.34f).coerceIn(280.dp, 440.dp)
    val graphHeight = (height * 0.2f).coerceIn(96.dp, 200.dp)
    val runSize = if (isShort) 52.dp else 80.dp
}

/** For phones and unfolded folds held upright. */
@Composable
private fun Stacked(game: GameViewModel, screen: EngineScreen, room: PageRoom) = Column {
    Engine(game, Around(showsGauges = true), Modifier.weight(1f).fillMaxWidth())
    if (screen.failure == null) {
        ViewSwitch(game, Modifier.align(Alignment.CenterHorizontally).padding(vertical = 4.dp))
        Graph(game.engine, Modifier.fillMaxWidth().padding(horizontal = 10.dp).height(room.graphHeight))
    }
    Controls(game, screen, room.runSize)
}

/** For tablets and handhelds: the engine and its controls on the left, the instruments on the right. */
@Composable
private fun SideBySide(game: GameViewModel, screen: EngineScreen, room: PageRoom) = Row {
    Column(Modifier.weight(1f).fillMaxHeight()) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            Engine(game, Around(showsGauges = false, showsLamps = !room.isShort), Modifier.fillMaxSize())
            // A short screen keeps the switch in the header, clear of the engine.
            if (screen.failure == null && !room.isShort) {
                ViewSwitch(game, Modifier.align(Alignment.TopStart).padding(8.dp))
            }
        }
        Controls(game, screen, room.runSize)
    }
    Instruments(game, screen, room, Modifier.width(room.sideWidth).fillMaxHeight())
}

/** A short screen has room for the gauges or the graph, so the graph takes their place for a run. */
@Composable
private fun Instruments(game: GameViewModel, screen: EngineScreen, room: PageRoom, modifier: Modifier) {
    // The dash is dim until the key gives it power.
    val power by animateFloatAsState(if (screen.key == Key.Off) UNPOWERED else 1f, label = "dash power")
    val isGraphWanted = screen.run != RunButton.Run || screen.replay != ReplayButton.Hidden
    Column(modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (room.isShort) {
            Settling(isGraphWanted, Modifier.fillMaxSize()) { showsGraph ->
                if (showsGraph) {
                    Graph(game.engine, Modifier.fillMaxSize())
                } else {
                    GaugeCluster(game.engine.room, game.engine.time, Modifier.fillMaxSize().alpha(power))
                }
            }
        } else {
            GaugeCluster(game.engine.room, game.engine.time, Modifier.weight(1f).fillMaxWidth().alpha(power))
            Graph(game.engine, Modifier.weight(1f).fillMaxWidth())
        }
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
                Engine(game, aroundMenu(game, kind), Modifier.fillMaxSize())
                val option = shop.category?.let { state.car.build.optionIn(it) }
                PreviewTag(option != null && option != shop.option, Modifier.align(Alignment.TopStart))
            }
            KeyControls(game, screen)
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

/** Choosing parts or tuning looks at the engine in 3D, with the part in hand raised. */
@Composable
private fun aroundMenu(game: GameViewModel, kind: MenuKind): Around {
    val shop by game.garage.screen.collectAsStateWithLifecycle()
    val group by game.garage.tuner.group.collectAsStateWithLifecycle()
    val touched by game.garage.tuner.touched.collectAsStateWithLifecycle()
    return when (kind) {
        MenuKind.Parts -> Around(false, side = EngineSide.All, focus = setOfNotNull(shop.category))
        MenuKind.Tune -> Around(
            false, side = EngineSide.All, focus = setOfNotNull(touched), showsCar = group != TuneGroup.Engine,
        )
        else -> Around(showsGauges = false)
    }
}

private const val UNPOWERED = 0.45f

@Composable
private fun Graph(station: EngineStation, modifier: Modifier) = Box(modifier) {
    val revLimit = station.room.car.revLimit
    RevGraph(station.room, station.time, Modifier.fillMaxSize().dragsGraph(revLimit) { station.use { dragTo(it) } })
}
