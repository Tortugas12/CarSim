package com.tortugas12.carsim.app

import com.tortugas12.carsim.app.garage.MenuKind
import com.tortugas12.carsim.sim.PartSpec
import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.game.faults.FoundFault
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tortugas12.carsim.app.engine.EngineStation
import com.tortugas12.carsim.app.garage.Garage
import com.tortugas12.carsim.game.GameState
import com.tortugas12.carsim.game.save.SaveFile
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

/** Keeps the game and its engine alive while Android rebuilds the screen, for example when a phone is folded. */
class GameViewModel(app: Application, random: Random) : AndroidViewModel(app), GameStore {
    /** The one Android uses. Tests pass their own random numbers, to get the same result every time. */
    constructor(app: Application) : this(app, Random.Default)

    private val file = SaveFile(app.filesDir)
    private val writer: CoroutineDispatcher = Dispatchers.IO.limitedParallelism(1)

    // The save is a few kilobytes, so reading it here is quicker than showing a loading screen.
    private val current = MutableStateFlow(file.load())
    override val state: StateFlow<GameState> = current.asStateFlow()

    val engine: EngineStation = EngineStation(this, random) { garage.previewBuild() }
    val garage: Garage = Garage(this)

    override fun update(action: (GameState) -> GameState) = current.update(action)

    override fun saveSoon() {
        viewModelScope.launch(writer) { file.save(current.value) }
    }

    fun open(section: Section) {
        if (section != Section.Engine) {
            garage.close()
            engine.leave()
        }
        prefer { it.copy(page = section.id) }
    }

    fun openShop() {
        garage.open()
        engine.openMenu(true)
    }

    fun openProblems() {
        garage.open(MenuKind.Problems)
        engine.openMenu(true)
    }

    fun openTuning() {
        garage.open(MenuKind.Tune)
        engine.openMenu(true)
    }

    /** Opens the shelf that cures a problem. */
    fun openShelf(category: Category<PartSpec>) {
        openShop()
        garage.show(category)
    }

    /** Gets the menu out of the way and holds the engine where the problem happens. */
    fun showProblem(found: FoundFault) {
        closeMenu()
        engine.doChore { showFault(found) }
    }

    fun closeMenu() {
        garage.close()
        engine.openMenu(false)
    }

    /** Saves before returning. Android may close the app right after it leaves the screen. */
    fun saveNow() {
        file.save(current.value)
    }
}
