package com.tortugas12.carsim.render.engine

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import org.json.JSONArray
import org.json.JSONObject

/**
 * The rendered pictures of the 3D engine, and where they go. `tools/art/engine.py` makes both.
 *
 * Positions are in the pixels of the full picture. Pictures are read when first drawn and kept while there is room.
 */
internal object EngineArt {
    private val places by lazy { JSONObject(open("places.json").bufferedReader().use { it.readText() }) }
    private val cache = object : LruCache<String, Bitmap>(ROOM) {
        override fun sizeOf(key: String, value: Bitmap) = value.allocationByteCount
    }

    val width get() = places.getJSONArray("size").getInt(0).toFloat()
    val height get() = places.getJSONArray("size").getInt(1).toFloat()

    /** Where to point for each cylinder, cylinder 1 first. */
    val cylinders by lazy {
        val all = places.getJSONArray("cylinders")
        List(all.length()) { all.getJSONArray(it).toOffset() }
    }

    fun picture(name: String) = bitmap(name).asImageBitmap()

    /** The top left corner of a picture. */
    fun corner(name: String) = places.getJSONObject("pictures").optJSONArray(name)?.toOffset() ?: Offset.Zero

    /** The middle of a part. */
    fun spot(part: String) = places.getJSONObject("spots").getJSONArray(part).toOffset()

    /** How many pictures a moving assembly has: "turn" or "cycle". */
    fun frames(assembly: String) = places.getJSONObject("frames").getInt(assembly)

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

    private fun JSONArray.toOffset() = Offset(getInt(0).toFloat(), getInt(1).toFloat())

    private const val ROOM = 128 * 1024 * 1024
}
