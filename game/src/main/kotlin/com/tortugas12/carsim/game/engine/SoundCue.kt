package com.tortugas12.carsim.game.engine

/** A short sound that the game asks for. What it sounds like is decided where the sound is made. */
sealed interface SoundCue {
    /** One cylinder firing, or failing to. Used when the engine is slow enough to hear each one. */
    data class Firing(val load: Double, val missed: Boolean) : SoundCue

    /** A bang in the exhaust. */
    data class Pop(val strength: Double) : SoundCue

    /** One cylinder being squeezed while the engine turns without firing. */
    data class Compression(val starterRunning: Boolean) : SoundCue

    data object Ping : SoundCue
    data object RodKnock : SoundCue
    data object BlowOff : SoundCue
    data object Caught : SoundCue
    data object StarterGrind : SoundCue
    data object Explosion : SoundCue
}

/** The steady engine note. [pace] is the speed of time, where 1 is real time. */
data class EngineNote(
    val rpm: Double,
    val load: Double,
    val boostPsi: Double,
    val isRunning: Boolean,
    val pace: Double = 1.0,
)
