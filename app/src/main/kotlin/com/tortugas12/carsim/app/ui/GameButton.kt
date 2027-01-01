package com.tortugas12.carsim.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tortugas12.carsim.render.Saira

/** The one button style used everywhere, tall enough for a thumb. */
@Composable
fun GameButton(
    label: String,
    look: Look,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, look.border),
        colors = ButtonDefaults.buttonColors(containerColor = look.background, contentColor = look.text),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        modifier = modifier.heightIn(min = 48.dp).semantics { selected = look == Look.Chosen },
    ) {
        Text(
            label,
            fontFamily = Saira,
            fontWeight = if (look == Look.Plain) FontWeight.Medium else FontWeight.Bold,
            fontSize = if (look == Look.Primary) 18.sp else 16.sp,
            textAlign = TextAlign.Center,
        )
    }
}
