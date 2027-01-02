package com.tortugas12.carsim.render

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource

/** The rendered pictures a gauge is put together from. `tools/art/dash.py` makes them. */
class DialArt(val body: ImageBitmap, val needle: ImageBitmap, val alarm: ImageBitmap, val cap: ImageBitmap)

@Composable
fun rememberDialArt(): DialArt {
    val body = ImageBitmap.imageResource(R.drawable.art_gauge_body)
    val needle = ImageBitmap.imageResource(R.drawable.art_gauge_needle)
    val alarm = ImageBitmap.imageResource(R.drawable.art_gauge_needle_alarm)
    val cap = ImageBitmap.imageResource(R.drawable.art_gauge_cap)
    return remember(body, needle, alarm, cap) { DialArt(body, needle, alarm, cap) }
}
