package com.tortugas12.carsim.render.engine

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.tortugas12.carsim.render.CanvasText
import com.tortugas12.carsim.render.Pen
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.abs

/** Draws each engine view and compares it, pixel by pixel, with the original game's drawing in a browser. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class EngineMatchesOriginalTest(private val view: String, private val scene: String) {
    @Test
    fun looksLikeTheOriginal() {
        val drawing = mapOf("front" to FrontView, "side" to SideView, "top" to TopView).getValue(view)
        val ours = paint(drawing, sceneNamed(scene)).asAndroidBitmap()
        save(ours)
        val original = checkNotNull(javaClass.getResourceAsStream("/pictures/$view-$scene.png")).use {
            BitmapFactory.decodeStream(it)
        }
        val different = shareOfDifferentPixels(ours, original)
        assertTrue("$view-$scene: ${different * 100}% of the picture differs", different < ALLOWED)
    }

    private fun paint(drawing: EngineDrawing, scene: EngineScene): ImageBitmap {
        val density = Density(1f)
        val fonts = createFontFamilyResolver(RuntimeEnvironment.getApplication())
        val text = CanvasText(TextMeasurer(fonts, density, LayoutDirection.Ltr))
        val image = ImageBitmap(drawing.width.toInt(), drawing.height.toInt())
        CanvasDrawScope().draw(density, LayoutDirection.Ltr, Canvas(image), Size(drawing.width, drawing.height)) {
            drawRect(Color(0xFF202425))
            drawing.draw(Pen(this, text), scene)
        }
        return image
    }

    /** Kept in the build folder, so that a failure can be looked at. */
    private fun save(picture: Bitmap) {
        val file = File("build/pictures/$view-$scene.png")
        file.parentFile?.mkdirs()
        file.outputStream().use { picture.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun shareOfDifferentPixels(ours: Bitmap, original: Bitmap): Double {
        val count = ours.width * ours.height
        val a = IntArray(count).also { ours.getPixels(it, 0, ours.width, 0, 0, ours.width, ours.height) }
        val b = IntArray(count).also { original.getPixels(it, 0, ours.width, 0, 0, ours.width, ours.height) }
        return a.indices.count { differs(a[it], b[it]) } / count.toDouble()
    }

    /** Edges are smoothed differently by Android and a browser, so a small change in shade is not a difference. */
    private fun differs(a: Int, b: Int) =
        listOf(0, 8, 16).any { abs((a shr it and 0xFF) - (b shr it and 0xFF)) > SAME_SHADE }

    companion object {
        private const val SAME_SHADE = 40
        private const val ALLOWED = 0.01

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} of {1}")
        fun pictures() = sceneNames().flatMap { scene -> listOf("front", "side", "top").map { arrayOf(it, scene) } }
    }
}
