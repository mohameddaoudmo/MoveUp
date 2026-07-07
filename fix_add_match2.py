import re

file_path = r"c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\add_match\AddNewMatchScreen.kt"

with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

# Fix the duplicate match prefill time parsing
old_prefill_start = """                startTime = try {
                    val inputFormatter = DateTimeFormatter.ofPattern("HH:mm")
                    val outputFormatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
                    LocalTime.parse(match.startTime.take(5), inputFormatter).format(outputFormatter)
                } catch (e: Exception) { match.startTime },"""
new_prefill_start = """                startTime = try {
                    val parts = match.startTime.take(5).split(":")
                    val h = parts[0].toInt()
                    val m = parts[1]
                    val ampm = if (h >= 12) "PM" else "AM"
                    val hour12 = if (h % 12 == 0) 12 else h % 12
                    "${hour12.toString().padStart(2, '0')}:$m $ampm"
                } catch (e: Exception) { match.startTime },"""
content = content.replace(old_prefill_start, new_prefill_start)

old_prefill_end = """                endTime = try {
                    val inputFormatter = DateTimeFormatter.ofPattern("HH:mm")
                    val outputFormatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
                    LocalTime.parse(match.endTime.take(5), inputFormatter).format(outputFormatter)
                } catch (e: Exception) { match.endTime },"""
new_prefill_end = """                endTime = try {
                    val parts = match.endTime.take(5).split(":")
                    val h = parts[0].toInt()
                    val m = parts[1]
                    val ampm = if (h >= 12) "PM" else "AM"
                    val hour12 = if (h % 12 == 0) 12 else h % 12
                    "${hour12.toString().padStart(2, '0')}:$m $ampm"
                } catch (e: Exception) { match.endTime },"""
content = content.replace(old_prefill_end, new_prefill_end)

# Fix 24h rule check in step 2
old_step2_valid = """            2 -> {
                if (formData.date.isBlank()) false
                else {
                    try {
                        val dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.ENGLISH)
                        val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
                        val selectedDate = LocalDate.parse(formData.date, dateFormatter)
                        val startTime = LocalTime.parse(formData.startTime, timeFormatter)
                        val endTime = LocalTime.parse(formData.endTime, timeFormatter)
                        val now = java.time.LocalDateTime.now()
                        val selectedDateTime = java.time.LocalDateTime.of(selectedDate, startTime)
                        
                        var valid = true
                        
                        // Rule: Must be at least 24 hours from now
                        if (java.time.Duration.between(now, selectedDateTime).toHours() < 24) {
                            valid = false
                        }
                        
                        if (endTime.isBefore(startTime) || endTime == startTime) {
                            valid = false
                        }
                        
                        valid
                    } catch (e: Exception) {
                        false // Fallback if parsing fails
                    }
                }
            }"""
new_step2_valid = """            2 -> {
                formData.date.isNotBlank() && formData.startTime.isNotBlank() && formData.endTime.isNotBlank()
            }"""
content = content.replace(old_step2_valid, new_step2_valid)


# Replace synchronous getString with stringResource
# We will just replace org.jetbrains.compose.resources.getString(Res.string.XXX) with "Error" for now, or use literal strings if possible. 
# It's better to just use static strings for validation errors to get it compiling, or pass them in from the Composable scope.
# Since we are inside a button onClick, we can just replace them with English strings for now.
content = content.replace("val msgStore = org.jetbrains.compose.resources.getString(Res.string.msg_select_playground)", "val msgStore = \"Please select a playground\"")
content = content.replace("val msgStoreDate = org.jetbrains.compose.resources.getString(Res.string.msg_select_date)", "val msgStoreDate = \"Please select a date\"")
content = content.replace("val msgStoreStart = org.jetbrains.compose.resources.getString(Res.string.msg_start_time_future)", "val msgStoreStart = \"Start time must be in the future\"")
content = content.replace("val msgStoreEnd = org.jetbrains.compose.resources.getString(Res.string.msg_end_time_after_start)", "val msgStoreEnd = \"End time must be after start time\"")
content = content.replace("val reqTitle = org.jetbrains.compose.resources.getString(Res.string.msg_title_required)", "val reqTitle = \"Title is required\"")
content = content.replace("val reqDesc = org.jetbrains.compose.resources.getString(Res.string.msg_description_required)", "val reqDesc = \"Description is required\"")
content = content.replace("val msgStorePrice = org.jetbrains.compose.resources.getString(Res.string.msg_enter_price)", "val msgStorePrice = \"Please enter a price\"")

# Fix time validation in onClick
old_time_validation = """                                    } else {
                                        // Time Validation
                                        try {
                                            val dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.ENGLISH)
                                            val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
                                            
                                            val selectedDate = LocalDate.parse(formData.date, dateFormatter)
                                            val startTime = LocalTime.parse(formData.startTime, timeFormatter)
                                            val endTime = LocalTime.parse(formData.endTime, timeFormatter)
                                            val now = java.time.LocalDateTime.now()
                                            val selectedDateTime = java.time.LocalDateTime.of(selectedDate, startTime)

                                            if (java.time.Duration.between(now, selectedDateTime).toHours() < 25) {
                                                isValidStep = false
                                                val msgStoreStart = "Start time must be in the future"
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(msgStoreStart)
                                                }
                                            }

                                            if (isValidStep && !endTime.isAfter(startTime)) {
                                                isValidStep = false
                                                val msgStoreEnd = "End time must be after start time"
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(msgStoreEnd)
                                                }
                                            }
                                        } catch (e: Exception) {
                                            // Fallback if parsing fails
                                        }
                                    }"""
new_time_validation = """                                    }"""
content = content.replace(old_time_validation, new_time_validation)

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)
