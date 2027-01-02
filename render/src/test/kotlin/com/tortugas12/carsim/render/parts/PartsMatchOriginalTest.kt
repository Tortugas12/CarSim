package com.tortugas12.carsim.render.parts

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.tortugas12.carsim.render.CanvasText
import com.tortugas12.carsim.sim.catalog.Catalog
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.abs

/** Draws every part picture and compares each square with the original game's drawing in a browser. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PartsMatchOriginalTest {
    private val rows = read("/parts/rows.txt").readBytes().decodeToString().trim().lines()
    private val shelves = rows.map { id -> Catalog.categories.single { it.id == id } }

    private fun read(path: String) = checkNotNull(javaClass.getResourceAsStream(path))

    @Test
    fun everyPartLooksLikeTheOriginal() {
        assertEquals(Catalog.categories.size, shelves.size)
        val original = read("/parts/parts.png").use { BitmapFactory.decodeStream(it) }
        val ours = paint(original.width, original.height).asAndroidBitmap()
        save(ours)
        val wrong = shelves.flatMapIndexed { row, shelf ->
            shelf.options.indices
                .filter { shareOfDifferentPixels(ours, original, it * CELL, row * CELL) >= ALLOWED }
                .map { "${shelf.id} $it" }
        }
        assertEquals(emptyList<String>(), wrong)
    }

    private fun paint(width: Int, height: Int): ImageBitmap {
        val density = Density(1f)
        val fonts = createFontFamilyResolver(RuntimeEnvironment.getApplication())
        val text = CanvasText(TextMeasurer(fonts, density, LayoutDirection.Ltr))
        val image = ImageBitmap(width, height)
        val size = Size(CELL.toFloat(), CELL.toFloat())
        CanvasDrawScope().draw(density, LayoutDirection.Ltr, Canvas(image), size) {
            drawRect(Color(0xFF202425), size = Size(width.toFloat(), height.toFloat()))
            shelves.forEachIndexed { row, shelf ->
                shelf.options.indices.forEach { option ->
                    translate(option * size.width, row * size.height) {
                        drawPart(shelf, option, text, scale = 1f)
                    }
                }
            }
        }
        return image
    }

    /** Kept in the build folder, so that a failure can be looked at. */
    private fun save(picture: Bitmap) {
        val file = File("build/pictures/parts.png")
        file.parentFile?.mkdirs()
        file.outputStream().use { picture.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun shareOfDifferentPixels(ours: Bitmap, original: Bitmap, left: Int, top: Int): Double {
        val a = IntArray(CELL * CELL).also { ours.getPixels(it, 0, CELL, left, top, CELL, CELL) }
        val b = IntArray(CELL * CELL).also { original.getPixels(it, 0, CELL, left, top, CELL, CELL) }
        return a.indices.count { differs(a[it], b[it]) } / a.size.toDouble()
    }

    /** Edges are smoothed differently by Android and a browser, so a small change in shade is not a difference. */
    private fun differs(a: Int, b: Int) =
        listOf(0, 8, 16).any { abs((a shr it and 0xFF) - (b shr it and 0xFF)) > SAME_SHADE }

    private companion object {
        const val CELL = 120
        const val SAME_SHADE = 40
        const val ALLOWED = 0.02
    }
}
