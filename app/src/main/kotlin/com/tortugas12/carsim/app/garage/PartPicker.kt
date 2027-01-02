package com.tortugas12.carsim.app.garage

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import kotlinx.coroutines.launch
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.ui.GameButton
import com.tortugas12.carsim.app.ui.Look
import com.tortugas12.carsim.app.ui.Note
import com.tortugas12.carsim.app.ui.Panel
import com.tortugas12.carsim.game.GameState
import com.tortugas12.carsim.game.dollars
import com.tortugas12.carsim.game.garage.PartChoice
import com.tortugas12.carsim.game.garage.Shop
import com.tortugas12.carsim.game.garage.specText
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.parts.PartPicture
import com.tortugas12.carsim.render.tierOf
import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.sim.PartSpec

/** The parts on one shelf, cheapest first. The one picked opens up to show what can be done with it. */
@Composable
internal fun PartPicker(game: GameViewModel, category: Category<PartSpec>, onClose: () -> Unit) {
    val state by game.state.collectAsStateWithLifecycle()
    val shop by game.garage.screen.collectAsStateWithLifecycle()
    Panel(category.name, onClose) {
        GameButton("‹ All parts", Look.Plain, onClick = { game.garage.show(null) }, isCompact = true)
        category.options.indices.sortedBy { category.options[it].price }.forEach { option ->
            val choice = PartChoice(category, option)
            PartCard(game, state, choice, isPicked = shop.option == option)
        }
    }
}

@Composable
private fun PartCard(game: GameViewModel, state: GameState, choice: PartChoice, isPicked: Boolean) {
    val edge by animateColorAsState(if (isPicked) Palette.Ink else Color.Transparent, label = "picked")
    val shape = RoundedCornerShape(6.dp)
    val view = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    Column(
        // The picked card grows as it opens, so keep scrolling until all of it shows.
        Modifier.bringIntoViewRequester(view)
            .onSizeChanged { if (isPicked) scope.launch { view.bringIntoView() } }
            .fillMaxWidth().clip(shape).background(Palette.Raised).border(1.dp, edge, shape)
            .selectable(isPicked) { game.garage.pick(choice.option) }
            .padding(10.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PartPicture(choice.category, choice.option, Modifier.size(52.dp))
            Column(Modifier.weight(1f)) { Facts(game, state, choice) }
        }
        AnimatedVisibility(isPicked) { Actions(game, state, choice) }
    }
}

@Composable
private fun Facts(game: GameViewModel, state: GameState, choice: PartChoice) {
    val part = choice.part
    val tier = tierOf(choice.category, choice.option)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(part.name, Modifier.weight(1f), fontWeight = FontWeight.Bold)
        val tag = when {
            state.car.isFitted(choice) -> "Fitted"
            !game.garage.owns(state.car, choice) -> dollars(part.price)
            state.isCareer -> "Owned"
            else -> ""
        }
        val color = if (state.car.isFitted(choice)) Palette.Good else Palette.Ink
        Text(tag, color = color, fontWeight = FontWeight.SemiBold)
    }
    val numbers = listOf(tier.title, specText(part.spec)).filter { it.isNotEmpty() }.joinToString(". ")
    Small(numbers, tier.color)
    Small("+ ${part.helps}", Palette.Good)
    Small("− ${part.strains.replaceFirstChar { it.uppercase() }}", Palette.Red)
}

@Composable
private fun Small(words: String, color: Color) = Text(words, color = color, fontSize = 14.sp, lineHeight = 19.sp)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Actions(game: GameViewModel, state: GameState, choice: PartChoice) {
    val car = state.car
    Column(Modifier.padding(top = 6.dp)) {
        if (car.isFitted(choice)) {
            Note("This is on the car now.")
        } else {
            GuessChips(choice, car.build, Modifier.padding(bottom = 4.dp))
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!game.garage.owns(car, choice)) {
                Purchase(game, state, choice)
            } else if (!car.isFitted(choice)) {
                GameButton("Fit it", Look.Primary, onClick = { game.garage.fit(choice) })
                if (state.isCareer && choice.option != 0) {
                    val label = "Sell for ${dollars(Shop.salePrice(choice))}"
                    GameButton(label, Look.Plain, onClick = { game.garage.sell(choice) })
                }
            }
        }
    }
}

@Composable
private fun Purchase(game: GameViewModel, state: GameState, choice: PartChoice) {
    val short = choice.part.price - state.car.money
    val label = if (short > 0) "${dollars(short)} short" else "Buy for ${dollars(choice.part.price)}"
    GameButton(label, Look.Primary, onClick = { game.garage.buy(choice) }, enabled = short <= 0)
    val isSaving = state.car.savingFor == choice
    val words = if (isSaving) "Saving for it" else "Save for it"
    GameButton(words, if (isSaving) Look.Chosen else Look.Plain, onClick = { game.garage.saveFor(choice) })
}
