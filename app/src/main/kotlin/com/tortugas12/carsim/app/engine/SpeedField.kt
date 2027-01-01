package com.tortugas12.carsim.app.engine

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.text.input.then
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tortugas12.carsim.render.Palette

private val Shape = RoundedCornerShape(6.dp)
private val DigitsOnly = InputTransformation.maxLengthTrim(3).then {
    if (!asCharSequence().all(Char::isDigit)) revertAllChanges()
}

/** The speed of time as a number that can be typed. */
@Composable
fun SpeedField(speed: Int, onChange: (Int) -> Unit) {
    val text = rememberTextFieldState("$speed")
    var isTyping by remember { mutableStateOf(false) }
    val change by rememberUpdatedState(onChange)
    val focus = LocalFocusManager.current
    // While someone types, the field may be empty for a moment, so it only follows the real speed at other times.
    LaunchedEffect(speed, isTyping) { if (!isTyping) text.setTextAndPlaceCursorAtEnd("$speed") }
    LaunchedEffect(text) {
        snapshotFlow { text.text.toString() }.collect { typed ->
            if (isTyping) typed.toIntOrNull()?.takeIf { it > 0 }?.let(change)
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.width(44.dp).height(42.dp).background(Palette.Hole, Shape).border(1.dp, Palette.Line, Shape),
            contentAlignment = Alignment.Center,
        ) {
            BasicTextField(
                text,
                Modifier.onFocusChanged { isTyping = it.isFocused }
                    .semantics { contentDescription = "Speed of time in percent" },
                inputTransformation = DigitsOnly,
                textStyle = LocalTextStyle.current.copy(
                    color = Palette.Ink, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold,
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                onKeyboardAction = { focus.clearFocus() },
                lineLimits = TextFieldLineLimits.SingleLine,
                cursorBrush = SolidColor(Palette.Ink),
            )
        }
        Text("%", fontWeight = FontWeight.Bold)
    }
}
