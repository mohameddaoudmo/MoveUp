package com.moveup.semicolonltd.presentation.profile


import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.moveup.semicolonltd.util.rememberImagePickerLauncher
import com.moveup.semicolonltd.util.formatWith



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
    viewModel: ProfileEditViewModel = koinViewModel()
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
        if (savedStateHandle != null) {
            savedStateHandle.getStateFlow("location_result", "").collect { result ->
                if (result.isNotEmpty()) {
                    viewModel.onLocationChange(result)
                    savedStateHandle["location_result"] = ""
                }
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.edit_profile_title), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(Res.string.settings_back_desc))
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.toggleBioEdit() }) {
                        Text(
                            text = if (state.isEditingBio) stringResource(Res.string.action_cancel) else stringResource(Res.string.action_edit_bio),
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
                    initialImageBytes = state.selectedImageBytes,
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
                        placeholder = { Text(stringResource(Res.string.hint_bio)) },
                        maxLines = 5,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF007AFF),
                            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f)
                        )
                    )
                } else {
                    Text(
                        text = state.bio.ifEmpty { stringResource(Res.string.no_bio_available) },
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
                    label = stringResource(Res.string.label_first_name),
                    value = state.firstName,
                    onValueChange = { viewModel.onFirstNameChange(it) },
                    readOnly = false,
                    error = state.fieldErrors["FirstName"]
                )
                ProfileInputField(
                    label = stringResource(Res.string.label_last_name),
                    value = state.lastName,
                    onValueChange = { viewModel.onLastNameChange(it) },
                    readOnly = false,
                    error = state.fieldErrors["LastName"]
                )
                ProfileInputField(
                    label = stringResource(Res.string.label_nick_name),
                    value = state.nickName,
                    onValueChange = { viewModel.onNickNameChange(it) },
                    readOnly = false,
                    error = state.fieldErrors["NickName"]
                )
                ProfileInputField(label = stringResource(Res.string.label_phone), value = state.phone, error = state.fieldErrors["Phone"])
                ProfileInputField(label = stringResource(Res.string.label_email), value = state.email, error = state.fieldErrors["Email"])
                
                // Date Picker Field
                ProfileInputField(
                    label = stringResource(Res.string.label_dob),
                    value = state.dateOfBirth,
                    error = state.fieldErrors["Date_Of_Birth"],
                    onValueChange = { viewModel.onDateOfBirthChange(it) }
                )

                // Nationality with flag and picker
                var showNationalityPicker by remember { mutableStateOf(false) }
                
                LabeledReadOnlyField(
                    label = stringResource(Res.string.label_nationality),
                    value = state.nationality.ifEmpty { stringResource(Res.string.hint_select_nationality) },
                    trailingContent = { 
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color.Gray) 
                    },
                    leadingContent = if (state.nationalityCode.isNotEmpty()) {
                        {
                            val flagUrl = "https://flagcdn.com/w320/${state.nationalityCode.lowercase()}.png"
                            AsyncImage(model = flagUrl, contentDescription = "Flag", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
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
                    label = stringResource(Res.string.label_location),
                    value = state.location.ifEmpty { stringResource(Res.string.hint_select_location) },
                    trailingContent = {
                        Icon(
                            painter = painterResource( Res.drawable.location),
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
                    label = stringResource(Res.string.label_position),
                    value = state.position.ifEmpty { stringResource(Res.string.hint_select_position) },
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
                                text = stringResource(Res.string.title_select_position),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            
                            if (locationsState.isLoading) {
                                Text(stringResource(Res.string.loading_positions), modifier = Modifier.padding(16.dp))
                            } else if (locationsState.locations.isEmpty()) {
                                Text(stringResource(Res.string.no_positions), modifier = Modifier.padding(16.dp))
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
                    label = stringResource(Res.string.label_self_ranking),
                    value = if (state.selfRanking.isNotEmpty()) stringResource(Res.string.skill_level_format).formatWith(state.selfRanking.toIntOrNull() ?: 0) else stringResource(Res.string.hint_select_skill),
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
                                text = stringResource(Res.string.title_select_skill),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            
                            androidx.compose.foundation.lazy.LazyColumn {
                                items(10) { index ->
                                    val level = index + 1
                                    val levelLabel = when (level) {
                                        in 1..3 -> stringResource(Res.string.skill_level_casual)
                                        in 4..7 -> stringResource(Res.string.skill_level_amateur)
                                        else -> stringResource(Res.string.skill_level_pro)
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
                                        Text(text = "${stringResource(Res.string.skill_level_format).formatWith(level)} - $levelLabel", style = MaterialTheme.typography.bodyLarge)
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
                    text = stringResource(Res.string.label_gender),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp)
                )
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = state.gender == "male", onClick = {})
                    Text(stringResource(Res.string.gender_male))
                    Spacer(modifier = Modifier.width(100.dp))
                    RadioButton(selected = state.gender == "female", onClick = {})
                    Text(stringResource(Res.string.gender_female))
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
                        Text(stringResource(Res.string.action_save_updates), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun ProfileImageUpload(initialImageBytes: ByteArray?, currentImageUrl: String?, onImageSelected: (ByteArray?) -> Unit) {
    val imageLauncher = rememberImagePickerLauncher { bytes ->
        onImageSelected(bytes)
    }

    Box(
        contentAlignment = Alignment.BottomEnd,
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        val painter = when {
            initialImageBytes != null -> {
                // Selected local image bytes
                rememberAsyncImagePainter(model = initialImageBytes)
            }
            !currentImageUrl.isNullOrBlank() && currentImageUrl != "http://move-up.gostcode.com/public/placeholders/user.png" -> {
                // Current profile image URL
                rememberAsyncImagePainter(model = currentImageUrl)
            }
            else -> {
                // Placeholder
                painterResource(Res.drawable.profileofplayer)
            }
        }

        Image(
            painter = painter,
            contentDescription = stringResource(Res.string.desc_profile_picture),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape)
                .border(2.dp, Color(0xFF007AFF).copy(alpha = 0.5f), CircleShape)
                .clickable { imageLauncher() }
        )

        // The Camera Icon Badge
        Box(
            modifier = Modifier
                .offset(x = (-4).dp, y = (-4).dp)
                .size(36.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFD740))
                .border(2.dp, Color.White, CircleShape)
                .clickable { imageLauncher() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = stringResource(Res.string.action_edit_photo),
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



