package com.tortugas12.carsim.sim

/**
 * Everything the player can tune, with the value of the untouched car.
 * [id] is the name used in saved games, so never change it.
 */
enum class Setting(val id: String, val standard: Double) {
    Boost("boost", 7.0),
    Mixture("afr", 12.8),
    Timing("timing", 0.0),
    RevLimit("limit", 6500.0),
    Gear1("g1", 3.32),
    Gear2("g2", 1.90),
    Gear3("g3", 1.31),
    Gear4("g4", 1.0),
    Gear5("g5", 0.76),
    FinalDrive("fd", 4.08),
    SpringFront("sF", 22.0),
    SpringRear("sR", 24.0),
    BarFront("bF", 12.0),
    BarRear("bR", 6.0),
    HeightFront("hF", 0.0),
    HeightRear("hR", 0.0),
    DampingFront("dF", 30.0),
    DampingRear("dR", 30.0),
    CamberFront("cF", -0.5),
    CamberRear("cR", -0.7),
    ToeFront("tF", 0.0),
    ToeRear("tR", 0.1),
    Caster("caster", 5.0),
    PressureFront("pF", 32.0),
    PressureRear("pR", 32.0),
    TimingMid("tM", 0.0),
    TimingHigh("tH", 0.0),
    CamTiming("cg", 0.0),
    LaunchRpm("launch", 3200.0),
    ;

    companion object {
        val gears = listOf(Gear1, Gear2, Gear3, Gear4, Gear5)
        fun find(id: String) = entries.find { it.id == id }
    }
}
