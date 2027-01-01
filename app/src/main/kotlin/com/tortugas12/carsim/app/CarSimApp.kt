package com.tortugas12.carsim.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tortugas12.carsim.app.dyno.DynoPage
import com.tortugas12.carsim.render.Palette

/** The frame around every page: header, the page itself and the bottom bar. */
@Composable
fun CarSimApp(modifier: Modifier = Modifier) {
    var section by rememberSaveable { mutableStateOf(Section.Engine) }
    Column(modifier.fillMaxSize().background(Palette.Background).safeDrawingPadding()) {
        Header()
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            when (section) {
                Section.Dyno -> DynoPage()
                else -> Text("${section.title} page is being built", color = Palette.Dim)
            }
        }
        SectionBar(section, onSelect = { section = it })
    }
}

@Composable
private fun Header() {
    Box(Modifier.fillMaxWidth().background(Palette.Header).padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text("CarSim", fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}
