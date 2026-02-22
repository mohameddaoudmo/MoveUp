package com.moveup.semicolonltd.presentation.search.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Color Palette
val AppBlue = Color(0xFF007AFF)
val LightGray = Color(0xFFF2F2F7)
val BorderColor = Color(0xFFE5E5EA)

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(vertical = 12.dp)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultiSelectChipGroup(
    options: List<String>,
    selectedOptions: Set<String>,
    onOptionToggled: (String) -> Unit
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        options.forEach { option ->
            val isSelected = selectedOptions.contains(option)
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onOptionToggled(option) }
                    .border(
                        width = 1.dp,
                        color = AppBlue,
                        shape = RoundedCornerShape(20.dp)
                    ),
                color = if (isSelected) AppBlue else Color.Transparent,
                contentColor = if (isSelected) Color.White else AppBlue
            ) {
                Text(
                    text = option,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun CustomTimePicker(label: String) {
    Column {
        Text(label, fontSize = 14.sp, color = Color.Black)
        Row(verticalAlignment = Alignment.CenterVertically) {
            TimeDigitBox("08")
            Text(" : ", fontWeight = FontWeight.Bold)
            TimeDigitBox("05")
            Spacer(modifier = Modifier.width(16.dp))
            // AM/PM Toggle
            Row(modifier = Modifier.border(1.dp, BorderColor, RoundedCornerShape(4.dp))) {
                Text("AM", modifier = Modifier.background(AppBlue).padding(8.dp), color = Color.White)
                Text("PM", modifier = Modifier.padding(8.dp), color = Color.Gray)
            }
        }
    }
}

@Composable
fun TimeDigitBox(value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.KeyboardArrowUp, contentDescription = null, modifier = Modifier.size(20.dp))
        Box(modifier = Modifier.border(1.dp, BorderColor, RoundedCornerShape(4.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
            Text(value, fontSize = 16.sp)
        }
        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(20.dp))
    }
}
