package com.moveup.semicolonltd.presentation.search.components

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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.material3.Text

// --- Colors & Shapes ---
val BlueHighlight = Color(0xFF2196F3)
val GrayBackground = Color(0xFFF5F5F5)
val TextBlack = Color.Black
val BorderGray = Color(0xFFCCCCCC)
val InputShape = RoundedCornerShape(8.dp)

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
    val parts = time.split(" ")
    val timeParts = parts.getOrNull(0)?.split(":")
    
    val currentHour = timeParts?.getOrNull(0) ?: ""
    val currentMinute = timeParts?.getOrNull(1) ?: "00"
    val isAm = parts.getOrNull(1) == "AM"

    CompactTimeInputComponent(
        hour = currentHour,
        onHourChange = { newHour ->
            if (newHour.isEmpty() || (newHour.length <= 2 && (newHour.toIntOrNull() ?: 0) <= 12)) {
                val formattedTime = "$newHour:$currentMinute ${if (isAm) "AM" else "PM"}"
                onTimeChange(formattedTime)
            }
        },
        minute = currentMinute,
        onMinuteChange = { newMinute ->
            if (newMinute.isEmpty() || (newMinute.length <= 2 && (newMinute.toIntOrNull() ?: 0) <= 59)) {
                val formattedTime = "$currentHour:$newMinute ${if (isAm) "AM" else "PM"}"
                onTimeChange(formattedTime)
            }
        },
        isAm = isAm,
        onAmPmChange = { newIsAm ->
            val formattedTime = "$currentHour:$currentMinute ${if (newIsAm) "AM" else "PM"}"
            onTimeChange(formattedTime)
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
                IconButton(onClick = onHourIncrement, modifier = Modifier.size(40.dp)) {
                    Icon(
                        Icons.Default.KeyboardArrowUp,
                        tint = TextBlack,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp)
                    )
                }
                
                CompactNumberInputBox(value = hour, onValueChange = onHourChange)
                
                IconButton(onClick = onHourDecrement, modifier = Modifier.size(40.dp)) {
                    Icon(
                        Icons.Default.KeyboardArrowDown,
                        tint = TextBlack,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
        } else {
            CompactNumberInputBox(value = hour, onValueChange = onHourChange)
        }

        // Colon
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
                IconButton(onClick = onMinuteIncrement, modifier = Modifier.size(40.dp)) {
                    Icon(
                        Icons.Default.KeyboardArrowUp,
                        tint = TextBlack,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp)
                    )
                }
                
                CompactNumberInputBox(value = minute, onValueChange = onMinuteChange)
                
                IconButton(onClick = onMinuteDecrement, modifier = Modifier.size(40.dp)) {
                    Icon(
                        Icons.Default.KeyboardArrowDown,
                        tint = TextBlack,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
        } else {
            CompactNumberInputBox(value = minute, onValueChange = onMinuteChange)
        }

        Spacer(modifier = Modifier.width(12.dp))

        // AM/PM Switch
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
