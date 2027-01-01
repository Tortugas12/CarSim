package com.tortugas12.carsim.render.engine

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import com.tortugas12.carsim.render.DialPlace
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StageLayoutTest {
    private val sizes = listOf(Size(360f, 320f), Size(884f, 520f), Size(420f, 280f), Size(820f, 690f), Size(300f, 500f))
    private val DialPlace.box get() = Rect(center, radius)

    @Test
    fun `gauges stay on the screen and never touch each other`() = sizes.forEach { size ->
        val layout = arrangeStage(size)
        val dials = (listOfNotNull(layout.tachometer) + layout.small).map { it.box }
        assertEquals(5, dials.size)
        dials.forEach { dial ->
            assertTrue("$dial in $size", dial.left >= 0 && dial.top >= 0)
            assertTrue("$dial in $size", dial.right <= size.width && dial.bottom <= size.height)
            (dials - dial).forEach { assertFalse("$dial and $it in $size", dial.overlaps(it)) }
            assertFalse("$dial and the engine in $size", dial.overlaps(layout.engine))
        }
    }

    @Test
    fun `every drawing fits its box, and the three together don't overlap`() = sizes.forEach { size ->
        val layout = arrangeStage(size)
        EngineSide.entries.forEach { side ->
            val placed = layout.place(side)
            placed.forEach {
                assertTrue(it.box.left >= layout.engine.left - 1 && it.box.right <= layout.engine.right + 1)
                assertTrue(it.drawing.width * it.scale <= it.box.width + 1)
                assertTrue(it.drawing.height * it.scale <= it.box.height + 1)
                (placed - it).forEach { other -> assertFalse(it.box.overlaps(other.box)) }
            }
        }
    }

    @Test
    fun `the graph turns rpm into places and back`() {
        val scale = RevScale(400f, 6500.0)
        assertEquals(7000.0, scale.top, 0.0)
        listOf(1000.0, 3200.0, 7000.0).forEach { assertEquals(it, scale.rpm(scale.x(it)), 1.0) }
        assertEquals(1000.0, scale.rpm(-50f), 0.0)
        assertEquals(7000.0, scale.rpm(900f), 0.0)
    }
}
