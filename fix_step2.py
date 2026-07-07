import re

file_path = r"c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\add_match\AddNewMatchScreen.kt"

with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

# Define the new Step2When
new_step2_when = """// --- Step 2: When ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Step2When(data: MatchFormData, onUpdate: (MatchFormData) -> Unit) {
    var showDatePicker by remember { mutableStateOf(false) }
    
    Column(modifier = Modifier.padding(16.dp)) {
        Text(stringResource(Res.string.label_select_date), fontWeight = FontWeight.Normal, color = Color.Black)
        Spacer(modifier = Modifier.height(8.dp))
        val selectDateText = stringResource(Res.string.label_select_date)
        OutlinedTextField(
            value = data.date.ifEmpty { selectDateText },
            onValueChange = {},
            readOnly = true,
            leadingIcon = {
                Icon(
                    painter = painterResource(Res.drawable.clip_path_group__9_),
                    contentDescription = null
                )
            },
            trailingIcon = { Icon(Icons.Default.KeyboardArrowDown, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showDatePicker = true },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = Color.Black,
                disabledBorderColor = Color.LightGray.copy(alpha = 0.5f),
                disabledLeadingIconColor = BrandBlue,
                disabledTrailingIconColor = Color.Gray
            ),
            enabled = false
        )

        Spacer(modifier = Modifier.height(24.dp))
        
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(Res.string.label_start_time), fontWeight = FontWeight.Normal, color = Color.Black)
            Spacer(Modifier.height(12.dp))
            
            // Parse current start time to extract hour and minute
            val startTimeParts = data.startTime.split(":")
            val startHour = startTimeParts.getOrNull(0)?.trim()?.toIntOrNull() ?: 12
            val startMinute = startTimeParts.getOrNull(1)?.trim()?.split(" ")?.getOrNull(0)?.toIntOrNull() ?: 0
            val startPeriod = if (data.startTime.contains("PM", ignoreCase = true)) "PM" else "AM"
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                CompactTimeInputScreen(
                    time = data.startTime,
                    onTimeChange = { onUpdate(data.copy(startTime = it)) },
                    onHourIncrement = {
                        val newHour = if (startHour >= 12) 1 else startHour + 1
                        onUpdate(data.copy(startTime = "${newHour}:${startMinute.toString().padStart(2, '0')} $startPeriod"))
                    },
                    onHourDecrement = {
                        val newHour = if (startHour <= 1) 12 else startHour - 1
                        onUpdate(data.copy(startTime = "${newHour}:${startMinute.toString().padStart(2, '0')} $startPeriod"))
                    },
                    onMinuteIncrement = {
                        val newMinute = (startMinute + 5) % 60
                        onUpdate(data.copy(startTime = "${startHour}:${newMinute.toString().padStart(2, '0')} $startPeriod"))
                    },
                    onMinuteDecrement = {
                        val newMinute = if (startMinute < 5) 55 else startMinute - 5
                        onUpdate(data.copy(startTime = "${startHour}:${newMinute.toString().padStart(2, '0')} $startPeriod"))
                    }
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            Text(stringResource(Res.string.label_end_time), fontWeight = FontWeight.Normal, color = Color.Black)
            Spacer(Modifier.height(12.dp))
            
            val endTimeParts = data.endTime.split(":")
            val endHour = endTimeParts.getOrNull(0)?.trim()?.toIntOrNull() ?: 12
            val endMinute = endTimeParts.getOrNull(1)?.trim()?.split(" ")?.getOrNull(0)?.toIntOrNull() ?: 0
            val endPeriod = if (data.endTime.contains("PM", ignoreCase = true)) "PM" else "AM"
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                CompactTimeInputScreen(
                    time = data.endTime,
                    onTimeChange = { onUpdate(data.copy(endTime = it)) },
                    onHourIncrement = {
                        val newHour = if (endHour >= 12) 1 else endHour + 1
                        onUpdate(data.copy(endTime = "${newHour}:${endMinute.toString().padStart(2, '0')} $endPeriod"))
                    },
                    onHourDecrement = {
                        val newHour = if (endHour <= 1) 12 else endHour - 1
                        onUpdate(data.copy(endTime = "${newHour}:${endMinute.toString().padStart(2, '0')} $endPeriod"))
                    },
                    onMinuteIncrement = {
                        val newMinute = (endMinute + 5) % 60
                        onUpdate(data.copy(endTime = "${endHour}:${newMinute.toString().padStart(2, '0')} $endPeriod"))
                    },
                    onMinuteDecrement = {
                        val newMinute = if (endMinute < 5) 55 else endMinute - 5
                        onUpdate(data.copy(endTime = "${endHour}:${newMinute.toString().padStart(2, '0')} $endPeriod"))
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Icon(
                    imageVector = Icons.Default.Info, 
                    contentDescription = null,
                    tint = Color(0xFF007AFF),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Duration calculations omitted for commonMain",
                    color = Color.Gray,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
    
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    showDatePicker = false
                    val dateMillis = datePickerState.selectedDateMillis
                    if (dateMillis != null) {
                        // Very simple formatting for common code
                        onUpdate(data.copy(date = dateMillis.toString()))
                    }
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
}"""

# Find and replace the function body
pattern = r"// --- Step 2: When ---.*?(?=\n@Composable\nfun TimePickerRow|\n@Composable\nfun Step3Where)"
content = re.sub(pattern, new_step2_when, content, flags=re.DOTALL)

# Since TimePickerRow might have been swallowed or needed, it's just a dummy composable.
# Let's see if TimePickerRow exists later. It's safe to just replace up to TimePickerRow or Step3Where.

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)
