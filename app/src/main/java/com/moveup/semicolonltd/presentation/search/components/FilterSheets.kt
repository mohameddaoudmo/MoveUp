package com.moveup.semicolonltd.presentation.search.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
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
// CompactTimeInputScreen is now in TimePickerComponents.kt in the same package
import com.maxkeppeker.sheets.core.models.base.rememberUseCaseState
import com.maxkeppeler.sheets.calendar.CalendarDialog
import com.maxkeppeler.sheets.calendar.models.CalendarConfig
import com.maxkeppeler.sheets.calendar.models.CalendarSelection
import com.maxkeppeler.sheets.calendar.models.CalendarStyle
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.moveup.semicolonltd.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterMatchesSheetContent(
    initialFilters: MatchFilters,
    onApply: (MatchFilters) -> Unit,
    onReset: () -> Unit
) {
    // State initialization
    var selectedPlayers by remember { 
        mutableStateOf(initialFilters.playersPerSide?.let { setOf("$it a side") } ?: emptySet()) 
    }
    var priceRange by remember { 
        val endPrice = initialFilters.price?.toFloatOrNull() ?: 20f
        mutableStateOf(0f..endPrice.coerceAtLeast(10f)) 
    }
    var selectedGender by remember { mutableStateOf(initialFilters.gender ?: "Male") }

    // Date and Time State
    val calendarState = rememberUseCaseState()
    val dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy")
    var selectedDate by remember { 
        mutableStateOf<LocalDate?>(
             initialFilters.date?.let { 
                 try { LocalDate.parse(it, dateFormatter) } catch (e: Exception) { null } 
             }
        ) 
    }
    var startTime by remember { mutableStateOf(initialFilters.startTime ?: "--:-- --") }
    var endTime by remember { mutableStateOf(initialFilters.endTime ?: "--:-- --") }
    

    // Helper function to handle time updates from "--:-- --" state
    fun updateTimeOrInitialize(currentTime: String, updateLogic: () -> String): String {
        return if (currentTime == "--:-- --") {
            "01:00 AM"
        } else {
            updateLogic()
        }
    }



    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.title_filters_matches), modifier = Modifier.align(Alignment.Center), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF003366))
            Icon(
                Icons.Default.Refresh, 
                contentDescription = stringResource(R.string.action_reset), 
                tint = AppBlue, 
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .clickable { 
                        // Reset all local state
                        selectedPlayers = emptySet()
                        priceRange = 0f..20f
                        selectedGender = "Male"
                        selectedDate = null
                        startTime = "--:-- --"
                        endTime = "--:-- --"
                        onReset()
                    }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Date Picker
        SectionTitle(stringResource(R.string.label_match_date))
        OutlinedTextField(
            value = selectedDate?.format(dateFormatter) ?: stringResource(R.string.placeholder_select_date),
            onValueChange = {},
            readOnly = true,
            leadingIcon = {
                Icon(
                    painter = painterResource(R.drawable.clip_path_group__9_), // Assuming this resource exists as in AddNewMatch
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            },
            trailingIcon = { Icon(Icons.Default.KeyboardArrowDown, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { calendarState.show() },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = Color.Black,
                disabledBorderColor = Color.LightGray.copy(alpha = 0.5f),
                disabledLeadingIconColor = AppBlue,
                disabledTrailingIconColor = Color.Gray
            ),
            enabled = false
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Start Time
        SectionTitle(stringResource(R.string.label_start_time))
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
             // Logic extracted from AddNewMatchScreen for incrementing
             val parts = startTime.split(" ")
             val timeParts = parts.getOrNull(0)?.split(":")
             val currentHour = timeParts?.getOrNull(0)?.toIntOrNull() ?: 12
             val currentMinute = timeParts?.getOrNull(1)?.toIntOrNull() ?: 0
             val period = parts.getOrNull(1) ?: "PM"

             CompactTimeInputScreen(
                time = startTime,
                onTimeChange = { startTime = it },
                onHourIncrement = {
                    val newHour = if (currentHour >= 12) 1 else currentHour + 1
                    startTime = "${newHour.toString().padStart(2, '0')}:${currentMinute.toString().padStart(2, '0')} $period"
                },
                onHourDecrement = {
                    val newHour = if (currentHour <= 1) 12 else currentHour - 1
                    startTime = "${newHour.toString().padStart(2, '0')}:${currentMinute.toString().padStart(2, '0')} $period"
                },
                onMinuteIncrement = {
                    val newMinute = (currentMinute + 5) % 60
                    startTime = "${currentHour.toString().padStart(2, '0')}:${newMinute.toString().padStart(2, '0')} $period"
                },
                onMinuteDecrement = {
                    val newMinute = if (currentMinute < 5) 55 else currentMinute - 5
                    startTime = "${currentHour.toString().padStart(2, '0')}:${newMinute.toString().padStart(2, '0')} $period"
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        
        // End Time
        SectionTitle(stringResource(R.string.label_end_time))
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
             val parts = endTime.split(" ")
             val timeParts = parts.getOrNull(0)?.split(":")
             val currentHour = timeParts?.getOrNull(0)?.toIntOrNull() ?: 12
             val currentMinute = timeParts?.getOrNull(1)?.toIntOrNull() ?: 0
             val period = parts.getOrNull(1) ?: "PM"

             CompactTimeInputScreen(
                time = endTime,
                onTimeChange = { endTime = it },
                onHourIncrement = {
                    val newHour = if (currentHour >= 12) 1 else currentHour + 1
                    endTime = "${newHour.toString().padStart(2, '0')}:${currentMinute.toString().padStart(2, '0')} $period"
                },
                onHourDecrement = {
                    val newHour = if (currentHour <= 1) 12 else currentHour - 1
                    endTime = "${newHour.toString().padStart(2, '0')}:${currentMinute.toString().padStart(2, '0')} $period"
                },
                onMinuteIncrement = {
                    val newMinute = (currentMinute + 5) % 60
                    endTime = "${currentHour.toString().padStart(2, '0')}:${newMinute.toString().padStart(2, '0')} $period"
                },
                onMinuteDecrement = {
                    val newMinute = if (currentMinute < 5) 55 else currentMinute - 5
                    endTime = "${currentHour.toString().padStart(2, '0')}:${newMinute.toString().padStart(2, '0')} $period"
                }
            )
        }
        
        Divider(modifier = Modifier.padding(vertical = 16.dp), color = LightGray)

        SectionTitle(stringResource(R.string.label_players_per_side))
        MultiSelectChipGroup(
            options = listOf("5", "7", "9", "11").map { stringResource(R.string.format_a_side, it) },
            selectedOptions = selectedPlayers,
            onOptionToggled = { option ->
                // Multi-select behavior
                selectedPlayers = if (selectedPlayers.contains(option)) {
                    selectedPlayers - option
                } else {
                    selectedPlayers + option
                }
            }
        )

        SectionTitle(stringResource(R.string.label_price_range))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = "$${priceRange.start.toInt()}",
                color = Color(0xFF717D8A),
                fontSize = 24.sp
            )
            Text(
                text = "$${priceRange.endInclusive.toInt()}",
                color = Color(0xFF717D8A),
                fontSize = 24.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        RangeSlider(
            value = priceRange,
            onValueChange = { priceRange = it },
            valueRange = 0f..500f,
            modifier = Modifier.fillMaxWidth(),
            startThumb = {
                SliderThumb(color = AppBlue)
            },
            endThumb = {
                SliderThumb(color = AppBlue)
            },
            track = { sliderState ->
                SliderDefaults.Track(
                    rangeSliderState = sliderState,
                    modifier = Modifier.height(6.dp),
                    colors = SliderDefaults.colors(
                        activeTrackColor = AppBlue,
                        inactiveTrackColor = Color(0xFFD1E4FF)
                    )
                )
            }
        )

        // City filter removed

        SectionTitle(stringResource(R.string.label_gender))
        Row {
            RadioButton(selected = selectedGender == "Male", onClick = { selectedGender = "Male" }, colors = RadioButtonDefaults.colors(selectedColor = AppBlue))
            Text(stringResource(R.string.gender_male), modifier = Modifier.align(Alignment.CenterVertically))
            Spacer(modifier = Modifier.width(20.dp))
            RadioButton(selected = selectedGender == "Female", onClick = { selectedGender = "Female" }, colors = RadioButtonDefaults.colors(selectedColor = AppBlue))
            Text(stringResource(R.string.gender_female), modifier = Modifier.align(Alignment.CenterVertically))
        }
        Row {
            RadioButton(selected = selectedGender == "Co-ed", onClick = { selectedGender = "Co-ed" }, colors = RadioButtonDefaults.colors(selectedColor = AppBlue))
            Text(stringResource(R.string.gender_co_ed), modifier = Modifier.align(Alignment.CenterVertically))
        }

        Button(
            onClick = {
                  val players = selectedPlayers.firstOrNull()?.filter { it.isDigit() }?.toIntOrNull()
                  onApply(initialFilters.copy(
                      playersPerSide = players,
                      price = priceRange.endInclusive.toInt().toString(),
                      startTime = startTime,
                      endTime = endTime,
                      gender = selectedGender,
                      date = selectedDate?.format(dateFormatter)
                  ))
            },
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp).height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AppBlue),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(stringResource(R.string.action_apply_filters), fontSize = 18.sp)
        }
        
        // Calendar Dialog
        MaterialTheme(
            colorScheme = MaterialTheme.colorScheme.copy(
                primary = AppBlue,
                onPrimary = Color.White,
                surface = Color.White,
                onSurface = Color.Black
            )
        ) {
            CalendarDialog(
                state = calendarState,
                config = CalendarConfig(
                    yearSelection = true,
                    monthSelection = true,
                    style = CalendarStyle.MONTH,
                    boundary = LocalDate.now()..LocalDate.now().plusYears(1)
                ),
                selection = CalendarSelection.Date { date ->
                    selectedDate = date
                }
            )
        }
    }
}

@Composable
fun FilterPlaygroundsSheetContent(
    initialFilters: PlaygroundFilters,
    onApply: (PlaygroundFilters) -> Unit,
    onReset: () -> Unit
) {
    var name by remember { mutableStateOf(initialFilters.query ?: "") }
    // Address and City variables removed
    var selectedNearby by remember { mutableStateOf(initialFilters.radius?.let { setOf(it) } ?: setOf("1km")) }
    var selectedPlayers by remember { 
        mutableStateOf(initialFilters.playersPerSide?.let { setOf("$it a side") } ?: setOf("5 a side")) 
    }
    var isPublic by remember { mutableStateOf(initialFilters.accessibility == "Public access" || initialFilters.accessibility == null) }
    
    // Initialize grass type from filters if possible, or empty
    var selectedGrassType by remember { mutableStateOf(initialFilters.surfaceType?.let { setOf(it) } ?: emptySet()) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.title_filters_playgrounds), modifier = Modifier.align(Alignment.Center), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF003366))
            Box(modifier = Modifier.size(48.dp).align(Alignment.CenterEnd).clickable {
                // Reset local state
                name = ""
                selectedNearby = setOf("1km")
                selectedPlayers = setOf("5 a side")
                isPublic = false // Default or whatever initial is, likely false or true depending on requirements. 
                // Wait, initial logic was: initialFilters.accessibility == "Public access" || initialFilters.accessibility == null (so true default).
                // Let's reset to Default (true/Public) if that's the standard.
                isPublic = true 
                selectedGrassType = emptySet()
                onReset()
            }, contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Default.Refresh, 
                    contentDescription = stringResource(R.string.action_reset), 
                    tint = AppBlue
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionTitle(stringResource(R.string.label_nearby))
        MultiSelectChipGroup(
            options = listOf("1", "4", "8", "12", "16", "20").map { stringResource(R.string.format_distance_km, it.toFloat()) }, 
            selectedOptions = selectedNearby,
            onOptionToggled = { option ->
                // Single selection behavior
                selectedNearby = setOf(option)
            }
        )

        SectionTitle(stringResource(R.string.label_players_per_side))
        MultiSelectChipGroup(
            options = listOf("5", "7", "9", "11").map { stringResource(R.string.format_a_side, it) },
            selectedOptions = selectedPlayers,
            onOptionToggled = { option ->
                // Multi-select behavior
                selectedPlayers = if (selectedPlayers.contains(option)) {
                    selectedPlayers - option
                } else {
                    selectedPlayers + option
                }
            }
        )

        SectionTitle(stringResource(R.string.label_grass_type))
        MultiSelectChipGroup(
            options = listOf(
                stringResource(R.string.grass_artificial),
                stringResource(R.string.grass_natural),
                stringResource(R.string.facility_sports_hall)
            ),
            selectedOptions = selectedGrassType,
            onOptionToggled = { option ->
                 // Multi-select behavior for types
                selectedGrassType = if (selectedGrassType.contains(option)) {
                    selectedGrassType - option
                } else {
                    selectedGrassType + option
                }
            }
        )

        SectionTitle(stringResource(R.string.label_accessibility_general))
        Row(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = isPublic, onClick = { isPublic = true }, colors = RadioButtonDefaults.colors(selectedColor = AppBlue))
                Text(stringResource(R.string.label_public_access))
            }
            Spacer(modifier = Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = !isPublic, onClick = { isPublic = false }, colors = RadioButtonDefaults.colors(selectedColor = AppBlue))
                Text(stringResource(R.string.label_private))
            }
        }

        Button(
            onClick = {
                val players = selectedPlayers.firstOrNull()?.filter { it.isDigit() }?.toIntOrNull()
                onApply(initialFilters.copy(
                    query = name.ifBlank { null },
                    address = null, // Removed field
                    city = null,    // Removed field
                    accessibility = if (isPublic) "Public access" else "Private",
                    radius = selectedNearby.firstOrNull(),
                    surfaceType = selectedGrassType.joinToString(","), // Passing comma separated if multi, or single
                    playersPerSide = players
                ))
            },
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp).height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AppBlue),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(stringResource(R.string.action_apply_filters), fontSize = 18.sp)
        }
    }
}
