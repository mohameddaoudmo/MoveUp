package com.moveup.semicolonltd.presentation.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import com.maxkeppeker.sheets.core.models.base.rememberUseCaseState
import com.maxkeppeler.sheets.calendar.CalendarDialog
import com.maxkeppeler.sheets.calendar.models.CalendarConfig
import com.maxkeppeler.sheets.calendar.models.CalendarSelection
import java.time.format.DateTimeFormatter
import com.moveup.semicolonltd.R

@Composable
fun ProfileInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit = {},
    trailingIcon: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    readOnly: Boolean = true,
    error: String? = null
) {
    Column(modifier = modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            trailingIcon = trailingIcon,
            readOnly = readOnly,
            isError = error != null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.LightGray,
                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                focusedTextColor = Color.DarkGray,
                unfocusedTextColor = Color.DarkGray,
                errorBorderColor = MaterialTheme.colorScheme.error,
                errorLabelColor = MaterialTheme.colorScheme.error
            ),
            singleLine = true
        )
        if (error != null) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerProfileEditScreen(
    onNavigateBack: () -> Unit,
    onNavigateToMap: () -> Unit,
    navController: androidx.navigation.NavController? = null,
    viewModel: ProfileEditViewModel = hiltViewModel()
) {
    val state = viewModel.state
    
    // Show snackbar for messages
    val snackbarHostState = remember { SnackbarHostState() }
    
    LaunchedEffect(state.error, state.successMessage) {
        state.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
        state.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    // Observe Location Result from Map Screen
    val savedStateHandle = navController?.currentBackStackEntry?.savedStateHandle
    LaunchedEffect(savedStateHandle) {
        savedStateHandle?.getLiveData<String>("location_result")?.observeForever { result ->
            if (result.isNotEmpty()) {
                viewModel.onLocationChange(result)
                savedStateHandle.remove<String>("location_result")
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.edit_profile_title), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.settings_back_desc))
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.toggleBioEdit() }) {
                        Text(
                            text = if (state.isEditingBio) stringResource(R.string.action_cancel) else stringResource(R.string.action_edit_bio),
                            color = Color(0xFF007AFF),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (state.isLoading && state.firstName.isEmpty()) {
            Box(modifier = Modifier.padding(padding)) {
                ProfileEditShimmer()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // --- Profile Header ---
                Spacer(modifier = Modifier.height(10.dp))
                
                // Profile Image Upload (Using same component as signup)
                ProfileImageUpload(
                    initialImageUri = state.selectedImageUri,
                    currentImageUrl = state.profileImage,
                    onImageSelected = { viewModel.onImageSelected(it) }
                )

                Text(
                    text = "${state.firstName} ${state.lastName}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 16.dp)
                )

                // Bio Section with Edit Mode
                if (state.isEditingBio) {
                    OutlinedTextField(
                        value = state.bio,
                        onValueChange = { viewModel.onBioChange(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp, horizontal = 20.dp)
                            .heightIn(min = 100.dp),
                        placeholder = { Text(stringResource(R.string.hint_bio)) },
                        maxLines = 5,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF007AFF),
                            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f)
                        )
                    )
                } else {
                    Text(
                        text = state.bio.ifEmpty { stringResource(R.string.no_bio_available) },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (state.bio.isEmpty()) Color.Gray.copy(alpha = 0.6f) else Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 20.dp)
                    )
                }

                // Colorful Underline Indicator
                Row(modifier = Modifier.width(80.dp).height(3.dp)) {
                    Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFF007AFF)))
                    Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFFFFC107)))
                }

                Spacer(modifier = Modifier.height(24.dp))

                // --- Form Fields ---
                ProfileInputField(
                    label = stringResource(R.string.label_first_name),
                    value = state.firstName,
                    onValueChange = { viewModel.onFirstNameChange(it) },
                    readOnly = false,
                    error = state.fieldErrors["FirstName"]
                )
                ProfileInputField(
                    label = stringResource(R.string.label_last_name),
                    value = state.lastName,
                    onValueChange = { viewModel.onLastNameChange(it) },
                    readOnly = false,
                    error = state.fieldErrors["LastName"]
                )
                ProfileInputField(
                    label = stringResource(R.string.label_nick_name),
                    value = state.nickName,
                    onValueChange = { viewModel.onNickNameChange(it) },
                    readOnly = false,
                    error = state.fieldErrors["NickName"]
                )
                ProfileInputField(label = stringResource(R.string.label_phone), value = state.phone, error = state.fieldErrors["Phone"])
                ProfileInputField(label = stringResource(R.string.label_email), value = state.email, error = state.fieldErrors["Email"])
                
                // Date Picker Field
                val calendarState = rememberUseCaseState()

                CalendarDialog(
                    state = calendarState,
                    config = CalendarConfig(
                        yearSelection = true,
                        monthSelection = true,
                        style = com.maxkeppeler.sheets.calendar.models.CalendarStyle.MONTH,
                        boundary = java.time.LocalDate.of(1960, 1, 1)..java.time.LocalDate.of(2020, 12, 31)
                    ),
                    selection = CalendarSelection.Date { date ->
                        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                        viewModel.onDateOfBirthChange(date.format(formatter))
                    }
                )
                
                LabeledReadOnlyField(
                     label = stringResource(R.string.label_dob), 
                     value = state.dateOfBirth.ifEmpty { stringResource(R.string.date_format_placeholder) }, 
                     leadingContent = { Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color.Gray) }, 
                     error = state.fieldErrors["Date_Of_Birth"]
                ) {
                    calendarState.show()
                }

                // Nationality with flag and picker
                var showNationalityPicker by remember { mutableStateOf(false) }
                
                LabeledReadOnlyField(
                    label = stringResource(R.string.label_nationality),
                    value = state.nationality.ifEmpty { stringResource(R.string.hint_select_nationality) },
                    trailingContent = { 
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color.Gray) 
                    },
                    leadingContent = if (state.nationalityCode.isNotEmpty()) {
                        {
                            val context = androidx.compose.ui.platform.LocalContext.current
                            coil.compose.SubcomposeAsyncImage(
                                model = coil.request.ImageRequest.Builder(context)
                                    .data("https://flagcdn.com/${state.nationalityCode.lowercase()}.svg")
                                    .decoderFactory(coil.decode.SvgDecoder.Factory())
                                    .crossfade(true)
                                    .build(),
                                contentDescription = stringResource(R.string.content_desc_flag),
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop,
                                loading = {
                                    com.moveup.semicolonltd.presentation.common.ShimmerBox(
                                        modifier = Modifier.fillMaxSize()
                                    )
                                },
                                error = {
                                    Icon(
                                        imageVector = Icons.Default.Flag,
                                        contentDescription = stringResource(R.string.content_desc_no_flag),
                                        tint = Color.Gray.copy(alpha = 0.5f)
                                    )
                                }
                            )
                        }
                    } else null,
                    onClick = { showNationalityPicker = true }
                )

                if (showNationalityPicker) {
                    com.moveup.semicolonltd.presentation.auth.components.CountryPickerBottomSheet(
                        onDismiss = { showNationalityPicker = false },
                        showDialCode = false,
                        onCountrySelected = { country ->
                            viewModel.onNationalityChange(country.name, country.code)
                            showNationalityPicker = false
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Location field
                LabeledReadOnlyField(
                    label = stringResource(R.string.label_location),
                    value = state.location.ifEmpty { stringResource(R.string.hint_select_location) },
                    trailingContent = {
                        Icon(
                            painter = painterResource(id = R.drawable.location),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    onClick = onNavigateToMap
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Position selector with bottom sheet
                var showPositionSheet by remember { mutableStateOf(false) }
                val sheetState = androidx.compose.material3.rememberModalBottomSheetState()
                val locationsState by viewModel.locationsState.collectAsState()
                
                LabeledReadOnlyField(
                    label = stringResource(R.string.label_position),
                    value = state.position.ifEmpty { stringResource(R.string.hint_select_position) },
                    trailingContent = { 
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color.Gray) 
                    },
                    onClick = { showPositionSheet = true }
                )

                if (showPositionSheet) {
                    ModalBottomSheet(
                        onDismissRequest = { showPositionSheet = false },
                        sheetState = sheetState,
                        containerColor = Color.White
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.title_select_position),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            
                            if (locationsState.isLoading) {
                                Text(stringResource(R.string.loading_positions), modifier = Modifier.padding(16.dp))
                            } else if (locationsState.locations.isEmpty()) {
                                Text(stringResource(R.string.no_positions), modifier = Modifier.padding(16.dp))
                            } else {
                                androidx.compose.foundation.lazy.LazyColumn {
                                    items(locationsState.locations.size) { index ->
                                        val loc = locationsState.locations[index]
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    viewModel.onPositionChange(loc.name, loc.id.toString())
                                                    showPositionSheet = false
                                                }
                                                .padding(vertical = 12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(text = loc.name, style = MaterialTheme.typography.bodyLarge)
                                        }
                                        HorizontalDivider(color = Color.LightGray.copy(alpha=0.5f))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(32.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Self-Ranking selector with bottom sheet
                var showRankingSheet by remember { mutableStateOf(false) }
                val rankingSheetState = androidx.compose.material3.rememberModalBottomSheetState()
                
                LabeledReadOnlyField(
                    label = stringResource(R.string.label_self_ranking),
                    value = if (state.selfRanking.isNotEmpty()) stringResource(R.string.skill_level_format, state.selfRanking.toIntOrNull() ?: 0) else stringResource(R.string.hint_select_skill),
                    trailingContent = { 
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color.Gray) 
                    },
                    onClick = { showRankingSheet = true }
                )

                if (showRankingSheet) {
                    ModalBottomSheet(
                        onDismissRequest = { showRankingSheet = false },
                        sheetState = rankingSheetState,
                        containerColor = Color.White
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.title_select_skill),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            
                            androidx.compose.foundation.lazy.LazyColumn {
                                items(10) { index ->
                                    val level = index + 1
                                    val levelLabel = when (level) {
                                        in 1..3 -> stringResource(R.string.skill_level_casual)
                                        in 4..7 -> stringResource(R.string.skill_level_amateur)
                                        else -> stringResource(R.string.skill_level_pro)
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                viewModel.onSelfRankingChange(level.toFloat())
                                                showRankingSheet = false
                                            }
                                            .padding(vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = "${stringResource(R.string.skill_level_format, level)} - $levelLabel", style = MaterialTheme.typography.bodyLarge)
                                        if (state.selfRanking == level.toString()) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected",
                                                tint = Color(0xFF007AFF)
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = Color.LightGray.copy(alpha=0.5f))
                                }
                            }
                            Spacer(modifier = Modifier.height(32.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Gender Selector
                Text(
                    text = stringResource(R.string.label_gender),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp)
                )
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = state.gender == "male", onClick = {})
                    Text(stringResource(R.string.gender_male))
                    Spacer(modifier = Modifier.width(100.dp))
                    RadioButton(selected = state.gender == "female", onClick = {})
                    Text(stringResource(R.string.gender_female))
                }

                // --- Save Button ---
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = { viewModel.saveProfile() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF)),
                    enabled = !state.isLoading
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.action_save_updates), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun ProfileImageUpload(
    initialImageUri: android.net.Uri?,
    currentImageUrl: String?,
    onImageSelected: (android.net.Uri?) -> Unit
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        onImageSelected(uri)
    }

    Box(
        contentAlignment = Alignment.BottomEnd,
        modifier = Modifier
    ) {
        // Determine which image to show (prioritize selected URI over current URL)
        if (initialImageUri != null) {
            // Show selected image from gallery
            Image(
                painter = rememberAsyncImagePainter(initialImageUri),
                contentDescription = stringResource(R.string.content_desc_profile_pic),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .border(2.dp, Color(0xFF007AFF).copy(alpha = 0.5f), CircleShape)
                    .clickable { launcher.launch("image/*") }
            )
        } else if (currentImageUrl != null) {
            // Show current profile image from API
            AsyncImage(
                model = currentImageUrl,
                contentDescription = stringResource(R.string.content_desc_profile_pic),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .border(2.dp, Color(0xFF007AFF).copy(alpha = 0.5f), CircleShape)
                    .clickable { launcher.launch("image/*") }
            )
        } else {
            // Show default placeholder
            Image(
                painter = painterResource(id = R.drawable.profileofplayer),
                contentDescription = stringResource(R.string.content_desc_profile_pic),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .border(2.dp, Color(0xFF007AFF).copy(alpha = 0.5f), CircleShape)
                    .clickable { launcher.launch("image/*") }
            )
        }

        // The Camera Icon Badge (Yellow icon matching signup)
        Box(
            modifier = Modifier
                .offset(x = (-4).dp, y = (-4).dp)
                .size(36.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFD740))
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = stringResource(R.string.content_desc_edit_photo),
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun LabeledReadOnlyField(
    label: String,
    value: String,
    trailingContent: (@Composable () -> Unit)? = null,
    error: String? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            trailingIcon = trailingContent,
            leadingIcon = leadingContent,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() },
            enabled = false,
            shape = RoundedCornerShape(12.dp),
            isError = error != null,
            colors = OutlinedTextFieldDefaults.colors(
                disabledContainerColor = Color.White,
                disabledBorderColor = Color.LightGray.copy(alpha = 0.5f),
                disabledTextColor = Color.Black,
                errorBorderColor = MaterialTheme.colorScheme.error
            )
        )
        if (error != null) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
