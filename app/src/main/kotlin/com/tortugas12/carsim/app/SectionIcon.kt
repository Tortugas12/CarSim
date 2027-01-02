package com.tortugas12.carsim.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/** Our own small line drawings for the pages, on a 24 by 24 grid. The word under each one names it. */
@Composable
fun SectionIcon(section: Section, color: Color) {
    val path = remember(section) { PathParser().parsePathString(outlineOf(section)).toPath() }
    Canvas(Modifier.size(22.dp)) {
        scale(size.width / GRID, Offset.Zero) {
            drawPath(path, color, style = Stroke(2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

private const val GRID = 24f

private fun outlineOf(section: Section) = when (section) {
    // An engine block.
    Section.Engine -> "M5 9H8L10 6H16V9H19V18H9L5 15Z M2 9V16 M22 10V16 M10 3H16"
    // A power curve.
    Section.Dyno -> "M3 3V21H21 M6 17L11 11L15 13L20 5"
    // A shift pattern.
    Section.Gearbox -> "M5 4V20 M12 4V20 M19 4V12H5"
    // A spring.
    Section.Suspension -> "M8 3H16 M12 3V5L17 7L7 10L17 13L7 16L12 19V21 M8 21H16"
    // A flag.
    Section.Race -> "M5 22V3H20L17 8L20 13H5"
}
