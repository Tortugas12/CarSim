package com.tortugas12.carsim.app

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue

private const val MIN_TEXT_SP = 13f
private const val ROUNDING_PX = 1f

/** Fails when text is under 13 sp, cut off, or when anything hangs over the left or right edge. */
fun ComposeContentTestRule.assertLayoutRules() {
    val width = onRoot(useUnmergedTree = true).fetchSemanticsNode().size.width
    val nodes = onAllNodes(SemanticsMatcher("any") { true }, useUnmergedTree = true).fetchSemanticsNodes()
    nodes.forEach { node ->
        val left = node.positionInRoot.x
        assertTrue(
            "${node.label()} is off the side of the screen",
            left >= -ROUNDING_PX && left + node.size.width <= width + ROUNDING_PX,
        )
        node.textLayout()?.let { layout ->
            val size = layout.layoutInput.style.fontSize.value
            assertTrue("${node.label()} is $size sp", size >= MIN_TEXT_SP)
            assertFalse("${node.label()} is cut off", layout.isCutOff())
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

private fun SemanticsNode.label() = textLayout()?.layoutInput?.text?.text ?: "Element $id"
