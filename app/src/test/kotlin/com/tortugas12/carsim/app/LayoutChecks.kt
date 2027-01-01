package com.tortugas12.carsim.app

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue

private const val MIN_TEXT_SP = 13f
private const val ROUNDING_PX = 1f

/** The usual minimum for large text. Anti-aliasing means small text rarely shows its full color. */
private const val MIN_CONTRAST = 3f

/**
 * Fails when text is under 13 sp, cut off or too faint, when a drawing has no size, or when anything hangs over the
 * left or right edge.
 */
fun ComposeContentTestRule.assertLayoutRules() {
    val width = onRoot(useUnmergedTree = true).fetchSemanticsNode().size.width
    val nodes = onAllNodes(SemanticsMatcher("any") { true }, useUnmergedTree = true).fetchSemanticsNodes()
    val screen = onRoot().captureToImage().toPixelMap()
    nodes.forEach { node ->
        val left = node.positionInRoot.x
        assertTrue(
            "${node.label()} is off the side of the screen",
            left >= -ROUNDING_PX && left + node.size.width <= width + ROUNDING_PX,
        )
        if (SemanticsProperties.ContentDescription in node.config) {
            assertTrue("${node.label()} has no size", node.size.width > 0 && node.size.height > 0)
        }
        node.textLayout()?.let { layout ->
            val size = layout.layoutInput.style.fontSize.value
            assertTrue("${node.label()} is $size sp", size >= MIN_TEXT_SP)
            assertFalse("${node.label()} is cut off", layout.isCutOff())
            val contrast = screen.contrastInside(node.boundsInRoot)
            assertTrue("${node.label()} is hard to read: contrast $contrast", contrast >= MIN_CONTRAST)
        }
    }
}

// hasVisualOverflow compares with the width that was offered, so it reports short text in a wide row. Measure instead.
private fun TextLayoutResult.isCutOff(): Boolean {
    val lines = 0 until lineCount
    val tooWide = lines.any { getLineRight(it) - getLineLeft(it) > size.width + ROUNDING_PX }
    return tooWide || didOverflowHeight || lines.any { isLineEllipsized(it) }
}

private fun SemanticsNode.textLayout(): TextLayoutResult? {
    val results = mutableListOf<TextLayoutResult>()
    val found = config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results) ?: false
    return if (found) results.firstOrNull() else null
}

/** How far apart the lightest and darkest pixels are. Text that is off the screen counts as readable. */
private fun PixelMap.contrastInside(bounds: Rect): Float {
    val columns = bounds.left.toInt().coerceAtLeast(0) until bounds.right.toInt().coerceAtMost(width)
    val rows = bounds.top.toInt().coerceAtLeast(0) until bounds.bottom.toInt().coerceAtMost(height)
    if (columns.isEmpty() || rows.count() < MIN_TEXT_SP) return Float.MAX_VALUE
    val brightness = rows.flatMap { y -> columns.map { x -> this[x, y].luminance() } }
    return (brightness.max() + GLARE) / (brightness.min() + GLARE)
}

/** Part of the standard contrast formula. */
private const val GLARE = 0.05f

private fun SemanticsNode.label() = textLayout()?.layoutInput?.text?.text
    ?: config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()
    ?: "Element $id"
