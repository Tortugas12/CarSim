package com.tortugas12.carsim.game.engine

import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

/** Speeds of time in percent, where 100 is real time. */
object TimeSpeed {
    private const val FASTEST = 100.0
    private val steps = listOf(1, 2, 3, 5, 7, 10, 15, 20, 30, 50, 75, 100)

    fun slower(than: Int) = steps.lastOrNull { it < than } ?: steps.first()
    fun faster(than: Int) = steps.firstOrNull { it > than } ?: steps.last()

    /** Slow speeds get most of a slider's length, because that is where small changes matter. */
    fun onSlider(speed: Int) = (ln(speed.toDouble()) / ln(FASTEST)).toFloat()
    fun fromSlider(share: Float) = FASTEST.pow(share.toDouble()).roundToInt()
}
