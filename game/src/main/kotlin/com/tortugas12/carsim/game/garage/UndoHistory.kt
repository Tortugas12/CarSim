package com.tortugas12.carsim.game.garage

import com.tortugas12.carsim.sim.Build

/** The last few builds, so that a change can be taken back. */
class UndoHistory {
    private val builds = ArrayDeque<Build>()

    val isEmpty get() = builds.isEmpty()

    fun remember(build: Build) {
        builds.addLast(build)
        if (builds.size > LIMIT) builds.removeFirst()
    }

    fun takeLast(): Build? = builds.removeLastOrNull()

    fun clear() = builds.clear()

    private companion object {
        const val LIMIT = 40
    }
}
