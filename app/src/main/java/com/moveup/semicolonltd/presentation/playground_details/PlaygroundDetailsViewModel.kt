package com.moveup.semicolonltd.presentation.playground_details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.domain.model.Playground
import com.moveup.semicolonltd.domain.repository.PlaygroundRepository
import com.moveup.semicolonltd.domain.repository.Result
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
            playgroundRepository.getUpcomingMatches(playgroundId, page).collect { result ->
                // Re-read state to avoid race condition
                val current = _state.value
                if (current is PlaygroundDetailsState.Success) {
                    when (result) {
                        is Result.Loading -> {
                            // Optional
                        }
                        is Result.Success -> {
                            _state.value = current.copy(upcomingMatches = result.data)
                        }
                        is Result.Error -> {
                            val emptyMatches = com.moveup.semicolonltd.domain.model.PaginatedMatches(
                                matches = emptyList(),
                                pagination = com.moveup.semicolonltd.domain.model.Pagination(0, 1, 1, 5, 1, null, null)
                            )
                            _state.value = current.copy(upcomingMatches = emptyMatches)
                        }
                    }
                }
            }
        }
    }

    fun loadReviews(playgroundId: String, page: Int = 1) {
        viewModelScope.launch {
            // Call getReviews with reviewableType = "playground" and reviewableId = playgroundId
            playgroundRepository.getReviews(
                page = page,
                reviewableType = "playground",
                reviewableId = playgroundId
            ).collect { result ->
                // Re-read state to avoid race condition
                val current = _state.value
                if (current is PlaygroundDetailsState.Success) {
                    when (result) {
                         is Result.Loading -> {
                             // Optional: indicate reviews loading
                         }
                         is Result.Success -> {
                             _state.value = current.copy(reviews = result.data)
                         }
                         is Result.Error -> {
                             val emptyReviews = com.moveup.semicolonltd.domain.model.PaginatedReviews(
                                 reviews = emptyList(),
                                 pagination = com.moveup.semicolonltd.domain.model.Pagination(0, 1, 1, 15, 1, null, null)
                             )
                             _state.value = current.copy(reviews = emptyReviews)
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
        val upcomingMatches: com.moveup.semicolonltd.domain.model.PaginatedMatches? = null,
        val reviews: com.moveup.semicolonltd.domain.model.PaginatedReviews? = null
    ) : PlaygroundDetailsState()
    data class Error(val message: String) : PlaygroundDetailsState()
}
