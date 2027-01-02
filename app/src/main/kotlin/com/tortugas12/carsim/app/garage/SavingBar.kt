package com.tortugas12.carsim.app.garage

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.Section
import com.tortugas12.carsim.game.dollars
import com.tortugas12.carsim.game.garage.PartChoice
import com.tortugas12.carsim.render.Palette

/** The same in a few characters, for the header of a short screen. */
@Composable
fun SavingChip(game: GameViewModel, modifier: Modifier = Modifier) {
    val state by game.state.collectAsStateWithLifecycle()
    val wanted = state.car.savingFor.takeIf { state.isCareer } ?: return
    val isEnough = state.car.money >= wanted.part.price
    Text(
        if (isEnough) "Go get it" else "${dollars(maxOf(0, state.car.money))} of ${dollars(wanted.part.price)}",
        modifier.clickable(enabled = isEnough) { goTo(game, wanted) }.padding(horizontal = 6.dp, vertical = 6.dp),
        color = if (isEnough) Palette.Good else Palette.Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold,
    )
}

private fun goTo(game: GameViewModel, choice: PartChoice) {
    game.open(Section.Engine)
    game.openShelf(choice.category)
    game.garage.pick(choice.option)
}

/** How close the money is to the part being saved for. Once there is enough, a tap goes to it. */
@Composable
fun SavingBar(game: GameViewModel, modifier: Modifier = Modifier) {
    val state by game.state.collectAsStateWithLifecycle()
    val wanted = state.car.savingFor.takeIf { state.isCareer }
    AnimatedContent(
        wanted,
        modifier,
        transitionSpec = { (expandVertically() + fadeIn()) togetherWith (shrinkVertically() + fadeOut()) },
        label = "saving",
    ) { choice -> if (choice != null) Bar(game, choice, state.car.money) }
}

@Composable
private fun Bar(game: GameViewModel, choice: PartChoice, money: Int) {
    val price = choice.part.price
    val isEnough = money >= price
    val share by animateFloatAsState((money.toFloat() / price).coerceIn(0f, 1f), label = "saved")
    Column(
        Modifier.fillMaxWidth().background(Palette.Bay)
            .clickable(enabled = isEnough) { goTo(game, choice) }
            .padding(horizontal = 14.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        if (isEnough) {
            Words("You can afford it: ${choice.part.name}", "Go get it", Palette.Good)
        } else {
            Words("Saving for ${choice.part.name}", "${dollars(maxOf(0, money))} of ${dollars(price)}", Palette.Gold)
        }
        Progress(share, if (isEnough) Palette.Good else Palette.Gold)
    }
}

@Composable
private fun Words(what: String, amount: String, color: Color) =
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(what, Modifier.weight(1f), fontSize = 14.sp, lineHeight = 18.sp)
        Text(amount, color = color, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }

@Composable
private fun Progress(share: Float, color: Color) =
    Box(Modifier.fillMaxWidth().height(4.dp).background(Palette.Track)) {
        Box(Modifier.fillMaxWidth(share).fillMaxHeight().background(color))
    }
