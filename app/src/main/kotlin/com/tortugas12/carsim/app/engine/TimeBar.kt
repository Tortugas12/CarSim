package com.tortugas12.carsim.app.engine

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tortugas12.carsim.app.ui.GameButton
import com.tortugas12.carsim.app.ui.GameSlider
import com.tortugas12.carsim.app.ui.Look
import com.tortugas12.carsim.game.engine.TimeSpeed
import com.tortugas12.carsim.render.Palette

/** The Run button and the speed of time. */
@Composable
fun TimeBar(screen: EngineScreen, station: EngineStation, modifier: Modifier = Modifier) {
    val speed = screen.timeSpeed
    Row(modifier, horizontalArrangement = RowGap, verticalAlignment = Alignment.CenterVertically) {
        val look = if (screen.run == RunButton.Stop) Look.Chosen else Look.Primary
        GameButton(screen.run.title, look, { station.use { toggleRun() } }, Modifier.width(80.dp))
        StepButton("▼", "Slower") { station.setTimeSpeed(TimeSpeed.slower(speed)) }
        Column(Modifier.weight(1f, fill = false).widthIn(max = 300.dp)) {
            val name = if (screen.isFullSpeed) "Full speed" else "Speed of time"
            Text(name, color = Palette.Dim, fontSize = 13.sp, lineHeight = 13.sp, maxLines = 1)
            GameSlider(
                "Speed of time", TimeSpeed.onSlider(speed),
                onChange = { station.setTimeSpeed(TimeSpeed.fromSlider(it)) },
                Modifier.height(30.dp),
            )
        }
        StepButton("▲", "Faster") { station.setTimeSpeed(TimeSpeed.faster(speed)) }
        SpeedField(speed, station::setTimeSpeed)
    }
}

@Composable
private fun StepButton(sign: String, name: String, onClick: () -> Unit) =
    GameButton(sign, Look.Plain, onClick, Modifier.semantics { contentDescription = name }, isCompact = true)
