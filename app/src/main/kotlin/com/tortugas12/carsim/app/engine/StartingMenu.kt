package com.tortugas12.carsim.app.engine

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tortugas12.carsim.app.ui.GameButton
import com.tortugas12.carsim.app.ui.Heading
import com.tortugas12.carsim.app.ui.HoldButton
import com.tortugas12.carsim.app.ui.Look
import com.tortugas12.carsim.app.ui.Note
import com.tortugas12.carsim.app.ui.Panel
import com.tortugas12.carsim.app.ui.Tokens
import com.tortugas12.carsim.game.Morning
import com.tortugas12.carsim.render.Palette

private const val SPARK_TEST_MILLIS = 1600L

/** Cold starts and the spark test. The key stays on the screen next to this menu. */
@Composable
fun StartingMenu(station: EngineStation, morning: Morning, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val info by station.starting.collectAsStateWithLifecycle()
    Panel("Starting", onClose, modifier) {
        Heading("Cold start")
        FlowRow(horizontalArrangement = RowGap, verticalArrangement = RowGap) {
            Morning.entries.forEach {
                val look = if (it == morning) Look.Chosen else Look.Plain
                GameButton(it.title, look, onClick = { station.waitFor(it) })
            }
        }
        Note("Picking a morning leaves the car outside overnight. Then hold Start.")
        FlowRow(horizontalArrangement = RowGap, verticalArrangement = RowGap) {
            GameButton("Leave it overnight again", Look.Plain, onClick = { station.waitFor(morning) })
            val skip = { station.doChore { skipWarmUp() } }
            GameButton("Skip the warm-up", Look.Plain, onClick = skip, enabled = !info.isWarm)
        }
        Text(info.engine, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        if (info.lastStart.isNotEmpty()) Note(info.lastStart)
        Heading("Spark test")
        Note("Turns the engine over without letting it start, so you can watch the spark at each plug.")
        HoldButton(
            "Hold to crank with the fuel off", Look.Plain,
            onHold = { station.doChore { startSparkTest() } },
            onRelease = { station.doChore { endSparkTest() } },
            tapMillis = SPARK_TEST_MILLIS,
        )
        Plugs(info.plugs)
    }
}

@Composable
private fun Plugs(plugs: List<PlugSpark>) = plugs.withIndex().chunked(2).forEach { pair ->
    Row(horizontalArrangement = RowGap) {
        pair.forEach { (index, spark) -> Plug(index + 1, spark, Modifier.weight(1f)) }
    }
}

@Composable
private fun Plug(number: Int, spark: PlugSpark, modifier: Modifier) {
    val color = when (spark) {
        PlugSpark.Untested -> Palette.Track
        PlugSpark.Strong -> Palette.Cool
        PlugSpark.Fair -> Palette.Gold
        PlugSpark.Weak -> Palette.Red
    }
    Row(modifier.height(IntrinsicSize.Min).clip(Tokens.InnerCorner).background(Palette.Raised)) {
        Box(Modifier.width(4.dp).fillMaxHeight().background(color))
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text("Cylinder $number", fontWeight = FontWeight.Bold)
            Text(spark.title)
        }
    }
}
