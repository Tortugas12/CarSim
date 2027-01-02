package com.tortugas12.carsim.app.garage

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.ui.GameButton
import com.tortugas12.carsim.app.ui.Look
import com.tortugas12.carsim.game.garage.PartChoice
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.parts.DeliveryCrate

private const val UNPACKING = 1600

/** A big part arrives. The crate takes the place of the page until the part is bolted in. */
@Composable
fun CrateScreen(game: GameViewModel, choice: PartChoice, modifier: Modifier = Modifier) {
    val opening = remember { Animatable(0f) }
    val button = remember { FocusRequester() }
    LaunchedEffect(choice) {
        game.closeMenu()
        button.requestFocus()
        opening.animateTo(1f, tween(UNPACKING, easing = LinearEasing))
    }
    val bolt = game.garage::boltIn
    BackHandler(onBack = bolt)
    Column(
        modifier.fillMaxSize().semantics { paneTitle = "Delivery" }.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        DeliveryCrate(choice.category, choice.option, opening.value, Modifier.weight(1f).fillMaxWidth())
        Text("Delivery", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(choice.part.name, color = Palette.Dim)
        GameButton("Bolt it in and see what it does", Look.Primary, bolt, Modifier.focusRequester(button))
    }
}
