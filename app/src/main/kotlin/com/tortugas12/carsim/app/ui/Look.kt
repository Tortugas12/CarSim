package com.tortugas12.carsim.app.ui

import androidx.compose.ui.graphics.Color
import com.tortugas12.carsim.render.Palette

/**
 * The looks a button can have. [Primary] is the main action, [Chosen] is the option in use, [Active] is working now,
 * and [Amber] plays something back.
 */
enum class Look(internal val background: Color, internal val text: Color, internal val border: Color) {
    Plain(Palette.Raised, Palette.Ink, Palette.Line),
    Primary(Palette.Red, Palette.OnRed, Palette.Red),
    Chosen(Palette.Ink, Palette.Background, Palette.Ink),
    Active(Palette.Gold, Palette.Background, Palette.Gold),
    Amber(Palette.Raised, Palette.Gold, Palette.Gold),
}

fun chosenIf(isChosen: Boolean) = if (isChosen) Look.Chosen else Look.Plain
