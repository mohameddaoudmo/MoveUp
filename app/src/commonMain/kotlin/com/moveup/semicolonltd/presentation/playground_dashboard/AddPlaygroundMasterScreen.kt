package com.moveup.semicolonltd.presentation.playground_dashboard

import androidx.compose.runtime.*
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.*
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import org.koin.compose.viewmodel.koinViewModel
import com.moveup.semicolonltd.domain.repository.Result
import com.moveup.semicolonltd.presentation.add_playground.AddPlaygroundViewModel
import com.moveup.semicolonltd.presentation.add_playground.PlaygroundFormData
import com.moveup.semicolonltd.presentation.add_playground.Stepper
import com.moveup.semicolonltd.presentation.add_playground.IntroStep
import com.moveup.semicolonltd.presentation.add_playground.Step1BasicInfo
import com.moveup.semicolonltd.presentation.add_playground.Step2Facilities
import com.moveup.semicolonltd.presentation.add_playground.Step3Accessibility
import com.moveup.semicolonltd.presentation.add_playground.Step4Media
import com.moveup.semicolonltd.presentation.add_playground.SuccessStep
import com.moveup.semicolonltd.presentation.add_playground.BrandBlue
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import org.jetbrains.compose.resources.stringResource
import kotlinx.coroutines.launch

/**
 * Dedicated "Add New Playground" screen for Playground Masters.
 * Reuses the same step components from the player flow
 * (Intro → Basic Info → Facilities → Accessibility → Media)
 * but lives under its own navigation route so the flows remain independent.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlaygroundMasterScreen(
    onNavigateBack: () -> Unit,
    navController: NavController? = null,
    onNavigateToMap: () -> Unit = {},
    viewModel: AddPlaygroundViewModel = koinViewModel(),
    playgroundId: String? = null
) {
    LaunchedEffect(playgroundId) {
        viewModel.setPlaygroundId(playgroundId)
    }

    val isEditMode = playgroundId != null

    val context = LocalContext.current
    var currentStep by rememberSaveable { mutableIntStateOf(0) }
    val formData by viewModel.formData.collectAsState()
    val mediaItems by viewModel.mediaItems.collectAsState()
    val submissionState by viewModel.submissionState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Observe map location result passed back via SavedStateHandle
    val savedStateHandle = navController?.currentBackStackEntry?.savedStateHandle
    LaunchedEffect(savedStateHandle) {
        savedStateHandle?.getLiveData<String>("location_result")?.observeForever { result ->
            if (result.isNotEmpty()) {
                viewModel.updateLocation(result)
                savedStateHandle.remove<String>("location_result")
            }
        }
    }

    // Handle API submission result
    LaunchedEffect(submissionState) {
        when (val state = submissionState) {
            is Result.Success -> {
                viewModel.resetSubmissionState()
                currentStep = 5 // Success step
            }
            is Result.Error -> {
                scope.launch {
                    snackbarHostState.showSnackbar(org.jetbrains.compose.resources.getString(Res.string.msg_error_submission, state.exception.message ?: ""))
                }
                viewModel.resetSubmissionState()
            }
            else -> {}
        }
    }

    Scaffold(
        modifier = Modifier.background(Color.White),
        containerColor = Color.White,
        contentColor = Color.White,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (currentStep in 1..4) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                    title = {
                        Text(if (isEditMode) stringResource(Res.string.title_edit_playground) else stringResource(Res.string.title_add_new_playground), color = Color.Black, style = MaterialTheme.typography.titleMedium)
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            if (currentStep > 1) currentStep-- else onNavigateBack()
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.action_back))
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (currentStep in 0..4) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (currentStep > 1) {
                        OutlinedButton(
                            onClick = { currentStep-- },
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(8.dp),
                            enabled = submissionState !is Result.Loading,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandBlue)
                        ) {
                            Text(stringResource(Res.string.action_previous), style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    Button(
                        onClick = {
                            var isValidStep = true
                            when (currentStep) {
                                1 -> {
                                    isValidStep = viewModel.validateStep1()
                                    if (!isValidStep) scope.launch { snackbarHostState.showSnackbar(org.jetbrains.compose.resources.getString(Res.string.msg_check_errors)) }
                                }
                                2 -> {
                                    isValidStep = viewModel.validateStep2()
                                    if (!isValidStep) scope.launch { snackbarHostState.showSnackbar(org.jetbrains.compose.resources.getString(Res.string.msg_select_player_grass)) }
                                }
                                3 -> { /* Accessibility is optional */ }
                                4 -> {
                                    isValidStep = viewModel.validateStep4()
                                    if (!isValidStep) scope.launch { snackbarHostState.showSnackbar(org.jetbrains.compose.resources.getString(Res.string.msg_select_location_prompt)) }
                                }
                            }
                            if (isValidStep) {
                                if (currentStep < 4) currentStep++
                                else viewModel.submitPlayground(formData)
                            }
                        },
                        modifier = Modifier.weight(1f).height(50.dp),
                        enabled = submissionState !is Result.Loading,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        if (submissionState is Result.Loading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            val text = if (currentStep == 4) {
                                if (isEditMode) stringResource(Res.string.action_update) else stringResource(Res.string.action_create_match)
                            } else stringResource(Res.string.action_next)
                            Text(text, style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            if (currentStep in 1..4) {
                Stepper(currentStep) { step ->
                    if (step < currentStep) currentStep = step
                }
            }

            Spacer(modifier = Modifier.height(15.dp))

            Box(modifier = Modifier.weight(1f)) {
                when (currentStep) {
                    0 -> IntroStep(isEditMode = isEditMode, onStart = { currentStep = 1 })
                    1 -> Step1BasicInfo(data = formData, onUpdate = { viewModel.updateFormData(it) })
                    2 -> Step2Facilities(data = formData, onUpdate = { viewModel.updateFormData(it) })
                    3 -> Step3Accessibility(data = formData, onUpdate = { viewModel.updateFormData(it) })
                    4 -> Step4Media(
                        locationName = formData.locationName,
                        locationError = formData.locationError,
                        mediaItems = mediaItems,
                        onAddImage = { viewModel.addImage(it) },
                        onRemoveImage = { viewModel.removeImage(it) },
                        onNavigateToMap = if (isEditMode) null else onNavigateToMap,
                        notes = formData.notes,
                        onNotesChange = { viewModel.updateFormData(formData.copy(notes = it)) }
                    )
                    5 -> SuccessStep(
                        onHome = onNavigateBack,
                        onAddAnother = {
                            currentStep = 0
                            viewModel.updateFormData(PlaygroundFormData())
                        }
                    )
                }
            }
        }
    }
}


