package com.tortugas12.carsim.app.garage

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.LocalIndication
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tortugas12.carsim.app.ui.Tokens
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.ui.Panel
import com.tortugas12.carsim.app.ui.Segmented
import com.tortugas12.carsim.app.ui.Settling
import com.tortugas12.carsim.app.ui.givesWhenPressed
import com.tortugas12.carsim.game.garage.PartChoice
import com.tortugas12.carsim.game.garage.PartGroups
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.colorOf
import com.tortugas12.carsim.render.parts.PartPicture
import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.sim.PartSpec

/** The shop: every shelf, or the parts on one of them. */
@Composable
fun PartsMenu(game: GameViewModel, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val shop by game.garage.screen.collectAsStateWithLifecycle()
    Settling(shop.category, modifier) { category ->
        if (category == null) {
            AllShelves(game, onClose)
        } else {
            PartPicker(game, category, onClose)
        }
    }
}

@Composable
private fun AllShelves(game: GameViewModel, onClose: () -> Unit) = Panel("Parts", onClose) {
    var tab by rememberSaveable { mutableStateOf(0) }
    Segmented(PartGroups.engine.indices.toList(), tab, title = { TabNames[it] }, onChoose = { tab = it })
    Settling(tab) { shown ->
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val group = PartGroups.engine[shown]
            group.categories.chunked(2).forEach { pair ->
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { Shelf(game, it, Modifier.weight(1f).fillMaxHeight()) }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
    CareerTools(game)
}

/** The groups of [PartGroups.engine] in a word each, short enough for a tab. */
private val TabNames = listOf("Block", "Head", "Air", "Fuel", "Pipes")

private val PictureSize = 52.dp

/** One shelf, with what is fitted from it. The stripe shows how good that part is. */
@Composable
private fun Shelf(game: GameViewModel, category: Category<PartSpec>, modifier: Modifier) {
    val state by game.state.collectAsStateWithLifecycle()
    val choice = PartChoice(category, state.car.build.optionIn(category))
    val isSavingUp = state.isCareer && state.car.savingFor?.category == category
    val source = remember { MutableInteractionSource() }
    Column(
        modifier
            .givesWhenPressed(source)
            .clip(Tokens.CardCorner)
            .background(Palette.Raised)
            .clickable(source, LocalIndication.current) { game.garage.show(category) }
            .padding(10.dp),
    ) {
        PartPicture(category, choice.option, Modifier.size(PictureSize))
        Text(category.name, fontWeight = FontWeight.Bold)
        val words = if (isSavingUp) "Saving up" else choice.part.name
        Text(words, color = Palette.Dim, fontSize = 14.sp, lineHeight = 18.sp)
        Spacer(
            Modifier.padding(top = 6.dp).fillMaxWidth().height(3.dp)
                .background(state.car.build.colorOf(category)),
        )
    }
}
