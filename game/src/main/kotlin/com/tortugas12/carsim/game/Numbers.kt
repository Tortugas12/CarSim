package com.tortugas12.carsim.game

import java.util.Locale
import kotlin.math.floor

/** Newton-metres to pound-feet. */
const val POUND_FEET = 0.7376

/** Metres a second to miles an hour. */
const val MPH = 2.237

private const val TEN = 10

/** Rounds halves up, as the original game did. */
fun roundHalfUp(value: Double) = floor(value + 0.5).toInt()

fun roundToTens(value: Double) = roundHalfUp(value / TEN) * TEN

/** 12345 becomes "12,345". */
fun withCommas(value: Number): String = String.format(Locale.US, "%,d", roundHalfUp(value.toDouble()))

fun decimals(value: Double, places: Int): String = String.format(Locale.US, "%.${places}f", value)

/** 1.05 stays "1.05", and 400.0 becomes "400". */
fun plain(value: Double): String = if (value == floor(value)) value.toLong().toString() else value.toString()

fun dollars(value: Int) = (if (value < 0) "-$" else "$") + withCommas(if (value < 0) -value else value)
