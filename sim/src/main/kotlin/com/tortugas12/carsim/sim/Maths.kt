package com.tortugas12.carsim.sim

/** Keeps [value] between two limits. Unlike coerceIn, it accepts limits in the wrong order. The low one then wins. */
internal fun clamp(value: Double, low: Double, high: Double) = maxOf(low, minOf(high, value))

internal fun square(value: Double) = value * value

/** Torque in newton-metres times rpm, divided by this, is horsepower. */
internal const val NM_RPM_PER_HP = 7120.9

/** Gravity in metres per second squared. */
internal const val GRAVITY = 9.81
