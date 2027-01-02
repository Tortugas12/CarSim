package com.tortugas12.carsim.render.engine

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap

/**
 * The rendered pictures of the 3D engine, and where they go. `tools/art/engine.py` makes both.
 *
 * Positions are in the pixels of the full picture. Pictures are read when first drawn and kept while there is room.
 */
internal object EngineArt {
    /** Each line of the positions file: what it is about, then its name if it has one, then numbers. */
    private val places by lazy {
        open("places.txt").bufferedReader().use { it.readLines() }.associate { line ->
            val words = line.split(' ')
            val named = words.takeWhile { it.toIntOrNull() == null }
            val numbers = words.drop(named.size).map { it.toInt() }
            named.joinToString(" ") to numbers
        }
    }
    private val cache = object : LruCache<String, Bitmap>(ROOM) {
        override fun sizeOf(key: String, value: Bitmap) = value.allocationByteCount
    }

    val width get() = places.getValue("size")[0].toFloat()
    val height get() = places.getValue("size")[1].toFloat()

    /** Where to point for each cylinder, cylinder 1 first. */
    val cylinders by lazy {
        List(ISO_CYLINDERS) { places.getValue("cylinder$it").toOffset() }
    }

    fun picture(name: String) = bitmap(name).asImageBitmap()

    /** The top left corner of a picture. */
    fun corner(name: String) = places["picture $name"]?.toOffset() ?: Offset.Zero

    /** The middle of a part. */
    fun spot(part: String) = places.getValue("spot $part").toOffset()

    /** How many pictures a moving assembly has: "turn" or "cycle". */
    fun frames(assembly: String) = places.getValue("frames $assembly").first()

    /** Reads the running engine's pictures ahead, so that it does not stutter on its first turn. */
    fun preload() {
        bitmap("still")
        listOf("turn", "cycle").forEach { assembly -> repeat(frames(assembly)) { bitmap(frame(assembly, it)) } }
    }

    fun frame(name: String, index: Int) = "${name}_${index.toString().padStart(2, '0')}"

    private fun bitmap(name: String): Bitmap = cache[name]
        ?: open("$name.webp").use { BitmapFactory.decodeStream(it) }.also { cache.put(name, it) }

    private fun open(file: String) = checkNotNull(EngineArt::class.java.getResourceAsStream("/engine/$file")) {
        "Missing engine picture $file"
    }

    private fun List<Int>.toOffset() = Offset(this[0].toFloat(), this[1].toFloat())

    private const val ROOM = 128 * 1024 * 1024
}
