package com.moveup.semicolonltd.presentation.search.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moveup.semicolonltd.domain.repository.MatchFilters
import com.moveup.semicolonltd.domain.repository.PlaygroundFilters
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.moveup.semicolonltd.generated.resources.Res
import com.moveup.semicolonltd.generated.resources.*
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterMatchesSheetContent(
    initialFilters: MatchFilters,
    onApply: (MatchFilters) -> Unit,
    onReset: () -> Unit
) {
    var selectedPlayers by remember { 
        mutableStateOf(initialFilters.playersPerSide?.let { setOf("$it a side") } ?: emptySet()) 
    }
    var priceRange by remember { 
        val endPrice = 20f
        mutableStateOf(0f..endPrice.coerceAtLeast(10f)) 
    }
    var selectedGender by remember { mutableStateOf(initialFilters.gender ?: "Male") }

    var selectedDate by remember { mutableStateOf<String?>(initialFilters.date) }
    var selectedTime by remember { mutableStateOf<String?>(initialFilters.startTime) }

    var showDatePicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.9f)
            .background(Color.White)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Filter",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            TextButton(onClick = {
                selectedPlayers = emptySet()
                priceRange = 0f..20f
                selectedGender = "Male"
                selectedDate = null
                selectedTime = null
                onReset()
            }) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = Color(0xFF007AFF))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Reset", color = Color(0xFF007AFF))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Date selection
        Text("Date", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                .clickable { showDatePicker = true }
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(selectedDate ?: "Select Date", color = if (selectedDate != null) Color.Black else Color.Gray)
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Players per Side
        Text("Players per side", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Spacer(modifier = Modifier.height(8.dp))
        val playersOptions = listOf("5 a side", "6 a side", "7 a side")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            playersOptions.forEach { option ->
                FilterChip(
                    selected = selectedPlayers.contains(option),
                    onClick = {
                        selectedPlayers = if (selectedPlayers.contains(option)) {
                            selectedPlayers - option
                        } else {
                            setOf(option) // only single select for now
                        }
                    },
                    label = { Text(option) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF007AFF),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = {
                val filter = MatchFilters(
                    playersPerSide = selectedPlayers.firstOrNull()?.split(" ")?.firstOrNull()?.toIntOrNull(),
                    
                    gender = selectedGender,
                    date = selectedDate,
                    startTime = selectedTime
                )
                onApply(filter)
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF))
        ) {
            Text("Apply Filter")
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val datetime = Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC)
                        selectedDate = "${datetime.month.name.take(3)} ${datetime.dayOfMonth}, ${datetime.year}"
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterPlaygroundsSheetContent(
    initialFilters: PlaygroundFilters,
    onApply: (PlaygroundFilters) -> Unit,
    onReset: () -> Unit
) {
    var priceRange by remember { 
        val endPrice = 20f
        mutableStateOf(0f..endPrice.coerceAtLeast(10f)) 
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.9f)
            .background(Color.White)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Filter",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            TextButton(onClick = {
                priceRange = 0f..20f
                onReset()
            }) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = Color(0xFF007AFF))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Reset", color = Color(0xFF007AFF))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = {
                val filter = PlaygroundFilters()
                onApply(filter)
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF))
        ) {
            Text("Apply Filter")
        }
    }
}
