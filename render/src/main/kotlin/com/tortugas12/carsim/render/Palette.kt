package com.tortugas12.carsim.render

import androidx.compose.ui.graphics.Color

/** Every color in the game. Red is danger, amber a preview or warning, blue-green cooling, air or torque. */
object Palette {
    val Background = Color(0xFF07090B)
    val Bay = Color(0xFF10141A)
    val Raised = Color(0xFF181E27)
    val Line = Color(0xFF262F3A)
    val Grid = Color(0xFF1C232D)
    val Ink = Color(0xFFEEF2F6)
    val Dim = Color(0xFF97A3B2)
    val Red = Color(0xFFFF4D2E)
    val OnRed = Color(0xFF170500)
    val Cool = Color(0xFF4FD1C5)
    val Gold = Color(0xFFFFB347)
    val Good = Color(0xFF7EE08A)
    val Track = Color(0xFF2C3542)
    val Iron = Color(0xFF5D6465)
    val Alloy = Color(0xFFB9BFBD)
    val Dark = Color(0xFF2A2E2F)

    /** The dark edge around every part, and the highlight along pipes. */
    val Edge = Color(0xFF0D0F10)
    val Shine = Color(0x29FFFFFF)

    /** Colors shared by the engine drawings. */
    val Rubber = Color(0xFF25292A)
    val Hole = Color(0xFF111415)
    val CamCover = Color(0xFFC23A20)
    val Porcelain = Color(0xFFF3EFE4)
    val Oil = Color(0xFFA9782F)
    val DirtyOil = Color(0xFF4A3420)
    val Rust = Color(0xFF7A4B33)
    val Shaft = Color(0xFF596061)
    val Steel = Color(0xFFA5ACAA)
    val ColdPipe = Color(0xFF99A2A0)
    val PlugLead = Color(0xFF4A4038)
    val Violet = Color(0xFFB9A5E0)
    val StockGasket = Color(0xFF38302A)

    val Header = Color(0xFF10141A)
    val HeaderText = Color(0xFFEEF2F6)
    val Paper = Color(0xFF181E27)
    val OnPaper = Color(0xFFEEF2F6)
    val PaperRed = Color(0xFFFF6A4D)
}
