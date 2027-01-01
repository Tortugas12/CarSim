package com.tortugas12.carsim.sim

/** A value for every [Setting]. It never changes: [with] makes a new one. */
class Tune private constructor(private val values: DoubleArray) {
    operator fun get(setting: Setting) = values[setting.ordinal]

    fun with(vararg changes: Pair<Setting, Double>) = with(changes.asList())

    fun with(changes: Iterable<Pair<Setting, Double>>): Tune {
        val next = values.copyOf()
        // Adding zero turns -0.0 into 0.0, which would otherwise count as a different tune.
        changes.forEach { (setting, value) -> next[setting.ordinal] = value + 0.0 }
        return Tune(next)
    }

    override fun equals(other: Any?) = other is Tune && values.contentEquals(other.values)

    override fun hashCode() = values.contentHashCode()

    override fun toString() = Setting.entries.joinToString { "${it.id}=${this[it]}" }

    companion object {
        val Standard = Tune(DoubleArray(Setting.entries.size) { Setting.entries[it].standard })
    }
}
