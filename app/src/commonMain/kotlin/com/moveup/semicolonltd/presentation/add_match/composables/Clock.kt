package com.moveup.semicolonltd.presentation.add_match.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// --- Colors & Shapes ---
val BlueHighlight = Color(0xFF2196F3)
val GrayBackground = Color(0xFFF5F5F5)
val TextBlack = Color.Black
val BorderGray = Color(0xFFCCCCCC)
val InputShape = RoundedCornerShape(8.dp)

/** KMP-safe time string builder: produces "HH:MM AM/PM" */
private fun buildTimeString(hour: Int, minute: Int, isAm: Boolean): String {
    val h = hour.toString().padStart(2, '0')
    val m = minute.toString().padStart(2, '0')
    val ampm = if (isAm) "AM" else "PM"
    return "$h:$m $ampm"
}

@Composable
fun CompactTimeInputScreen(
    time: String,
    onTimeChange: (String) -> Unit,
    onHourIncrement: (() -> Unit)? = null,
    onHourDecrement: (() -> Unit)? = null,
    onMinuteIncrement: (() -> Unit)? = null,
    onMinuteDecrement: (() -> Unit)? = null
) {
    // Parse the time string "HH:mm aa" (e.g., "08:00 PM")
    // If parsing fails, default to sensible values
    val parts = time.split(" ")
    val timeParts = parts.getOrNull(0)?.split(":")

    val currentHourStr = timeParts?.getOrNull(0) ?: ""
    val currentMinuteStr = timeParts?.getOrNull(1) ?: "00"
    val currentHour = currentHourStr.toIntOrNull() ?: 12
    val currentMinute = currentMinuteStr.toIntOrNull() ?: 0
    val isAm = parts.getOrNull(1) == "AM"

    CompactTimeInputComponent(
        hour = currentHourStr,
        onHourChange = { newHourStr ->
            val newHour = newHourStr.toIntOrNull() ?: 0
            if (newHourStr.isEmpty() || (newHourStr.length <= 2 && newHour <= 12)) {
                onTimeChange(buildTimeString(newHour, currentMinute, isAm))
            }
        },
        minute = currentMinuteStr,
        onMinuteChange = { newMinuteStr ->
            val newMinute = newMinuteStr.toIntOrNull() ?: 0
            if (newMinuteStr.isEmpty() || (newMinuteStr.length <= 2 && newMinute <= 59)) {
                onTimeChange(buildTimeString(currentHour, newMinute, isAm))
            }
        },
        isAm = isAm,
        onAmPmChange = { newIsAm ->
            onTimeChange(buildTimeString(currentHour, currentMinute, newIsAm))
        },
        onHourIncrement = onHourIncrement,
        onHourDecrement = onHourDecrement,
        onMinuteIncrement = onMinuteIncrement,
        onMinuteDecrement = onMinuteDecrement
    )
}

@Composable
fun CompactTimeInputComponent(
    hour: String,
    onHourChange: (String) -> Unit,
    minute: String,
    onMinuteChange: (String) -> Unit,
    isAm: Boolean,
    onAmPmChange: (Boolean) -> Unit,
    onHourIncrement: (() -> Unit)? = null,
    onHourDecrement: (() -> Unit)? = null,
    onMinuteIncrement: (() -> Unit)? = null,
    onMinuteDecrement: (() -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // Hour section with arrows
        if (onHourIncrement != null && onHourDecrement != null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                androidx.compose.material3.IconButton(onClick = onHourIncrement, modifier = Modifier.size(40.dp)) {
                    androidx.compose.material3.Icon(
                        Icons.Default.KeyboardArrowUp,
                        tint = TextBlack,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp)
                    )
                }

                CompactNumberInputBox(value = hour, onValueChange = onHourChange)

                androidx.compose.material3.IconButton(onClick = onHourDecrement, modifier = Modifier.size(40.dp)) {
                    androidx.compose.material3.Icon(
                        Icons.Default.KeyboardArrowDown,
                        tint = TextBlack,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
        } else {
            // 1. Hour Input (without arrows)
            CompactNumberInputBox(value = hour, onValueChange = onHourChange)
        }

        // 2. Colon
        Text(
            text = ":",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TextBlack,
            modifier = Modifier.padding(horizontal = 6.dp)
        )

        // Minute section with arrows
        if (onMinuteIncrement != null && onMinuteDecrement != null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                androidx.compose.material3.IconButton(onClick = onMinuteIncrement, modifier = Modifier.size(40.dp)) {
                    androidx.compose.material3.Icon(
                        Icons.Default.KeyboardArrowUp,
                        tint = TextBlack,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp)
                    )
                }

                CompactNumberInputBox(value = minute, onValueChange = onMinuteChange)

                androidx.compose.material3.IconButton(onClick = onMinuteDecrement, modifier = Modifier.size(40.dp)) {
                    androidx.compose.material3.Icon(
                        Icons.Default.KeyboardArrowDown,
                        tint = TextBlack,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
        } else {
            // 3. Minute Input (without arrows)
            CompactNumberInputBox(value = minute, onValueChange = onMinuteChange)
        }

        Spacer(modifier = Modifier.width(12.dp))

        // 4. AM/PM Switch
        CompactAmPmSwitch(isAm = isAm, onSelectionChange = onAmPmChange)
    }
}

@Composable
fun CompactNumberInputBox(
    value: String,
    onValueChange: (String) -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    val backgroundColor = if (isFocused) Color.White else GrayBackground
    val borderColor = if (isFocused) BlueHighlight else Color.Transparent
    val borderWidth = if (isFocused) 1.5.dp else 0.dp

    BasicTextField(
        value = value,
        onValueChange = { if (it.all { char -> char.isDigit() }) onValueChange(it) },
        readOnly = true,
        textStyle = TextStyle(
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextBlack,
            textAlign = TextAlign.Center
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        cursorBrush = SolidColor(TextBlack),
        singleLine = true,
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .width(55.dp)
                    .height(35.dp)
                    .clip(InputShape)
                    .background(backgroundColor)
                    .border(borderWidth, borderColor, InputShape),
                contentAlignment = Alignment.Center
            ) {
                innerTextField()
            }
        },
        modifier = Modifier.onFocusChanged { isFocused = it.isFocused }
    )
}

@Composable
fun CompactAmPmSwitch(
    isAm: Boolean,
    onSelectionChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .height(35.dp)
            .width(80.dp)
            .border(1.dp, BorderGray, InputShape)
            .clip(InputShape)
            .background(Color.White)
    ) {
        // AM
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(if (isAm) BlueHighlight else Color.White)
                .clickable { onSelectionChange(true) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "AM",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isAm) Color.White else Color.Gray
            )
        }

        // PM
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(if (!isAm) BlueHighlight else Color.White)
                .clickable { onSelectionChange(false) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "PM",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (!isAm) Color.White else Color.Gray
            )
        }
    }
}
