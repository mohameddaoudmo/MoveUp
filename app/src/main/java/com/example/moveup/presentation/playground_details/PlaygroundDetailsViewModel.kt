package com.example.moveup.presentation.playground_details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moveup.domain.model.Playground
import com.example.moveup.domain.repository.PlaygroundRepository
import com.example.moveup.domain.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaygroundDetailsViewModel @Inject constructor(
    private val playgroundRepository: PlaygroundRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow<PlaygroundDetailsState>(PlaygroundDetailsState.Loading)
    val state: StateFlow<PlaygroundDetailsState> = _state.asStateFlow()

    init {
        // Retrieve playground ID from navigation arguments
        val playgroundId = savedStateHandle.get<String>("playgroundId")
        if (playgroundId != null) {
            loadPlaygroundDetails(playgroundId)
        } else {
            _state.value = PlaygroundDetailsState.Error("Playground ID not found")
        }
    }

    fun loadPlaygroundDetails(id: String) {
        viewModelScope.launch {
            playgroundRepository.getPlaygroundDetails(id).collect { result ->
                when (result) {
                    is Result.Loading -> {
                        _state.value = PlaygroundDetailsState.Loading
                    }
                    is Result.Success -> {
                        _state.value = PlaygroundDetailsState.Success(result.data)
                        // Load upcoming matches after successfully loading playground details
                        loadUpcomingMatches(id)
                        // Load reviews after successfully loading playground details
                        loadReviews(id)
                    }
                    is Result.Error -> {
                        _state.value = PlaygroundDetailsState.Error(result.exception.message ?: "Unknown error")
                    }
                }
            }
        }
    }

    fun loadUpcomingMatches(playgroundId: String, page: Int = 1) {
        viewModelScope.launch {
            val currentState = _state.value
            if (currentState is PlaygroundDetailsState.Success) {
                playgroundRepository.getUpcomingMatches(playgroundId, page).collect { result ->
                    when (result) {
                        is Result.Loading -> {
                            // Optional
                        }
                        is Result.Success -> {
                            _state.value = currentState.copy(upcomingMatches = result.data)
                        }
                        is Result.Error -> {
                            // Fail-safe: set empty matches to stop spinner
                            val emptyMatches = com.example.moveup.domain.model.PaginatedMatches(
                                matches = emptyList(),
                                pagination = com.example.moveup.domain.model.Pagination(0, 1, 1, 5, 1, null, null)
                            )
                            _state.value = currentState.copy(upcomingMatches = emptyMatches)
                        }
                    }
                }
            }
        }
    }

    fun loadReviews(playgroundId: String, page: Int = 1) {
        viewModelScope.launch {
            val currentState = _state.value
            if (currentState is PlaygroundDetailsState.Success) {
                // Call getReviews with reviewableType = "playground" and reviewableId = playgroundId
                playgroundRepository.getReviews(
                    page = page,
                    reviewableType = "playground",
                    reviewableId = playgroundId
                ).collect { result ->
                    when (result) {
                         is Result.Loading -> {
                             // Optional: indicate reviews loading
                         }
                         is Result.Success -> {
                             _state.value = currentState.copy(reviews = result.data)
                         }
                         is Result.Error -> {
                             // Handle error - maybe set reviews to empty or specific error state
                             // For now, if it fails, let's at least not leave it null if it's causing infinite loading.
                             // But we can't easily put an empty PaginatedReviews without hacking.
                             // Best approach: If error, maybe we can assume empty reviews to stop spinner?
                             // Or better, let's log it.
                             // But failure fixes: The spinner is shown if reviews == null. 
                             // So if this fails, we must set reviews to something not null.
                             
                             // Let's create an empty result if it fails so the spinner stops.
                             // This is a "fail-safe" for the UI.
                             val emptyReviews = com.example.moveup.domain.model.PaginatedReviews(
                                 reviews = emptyList(),
                                 pagination = com.example.moveup.domain.model.Pagination(0, 1, 1, 15, 1, null, null)
                             )
                             _state.value = currentState.copy(reviews = emptyReviews)
                         }
                    }
                }
            }
        }
    }
}

sealed class PlaygroundDetailsState {
    object Loading : PlaygroundDetailsState()
    data class Success(
        val playground: Playground,
        val upcomingMatches: com.example.moveup.domain.model.PaginatedMatches? = null,
        val reviews: com.example.moveup.domain.model.PaginatedReviews? = null
    ) : PlaygroundDetailsState()
    data class Error(val message: String) : PlaygroundDetailsState()
}
