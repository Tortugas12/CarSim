package com.tortugas12.carsim.app

/** The five pages in the bottom bar. [id] is saved, so never change it. */
enum class Section(val id: String, val title: String) {
    Engine("engine", "Engine"),
    Dyno("dyno", "Dyno"),
    Gearbox("gears", "Gearbox"),
    Suspension("chassis", "Suspension"),
    Race("race", "Race"),
    ;

    companion object {
        fun withId(id: String) = entries.find { it.id == id } ?: Engine
    }
}
