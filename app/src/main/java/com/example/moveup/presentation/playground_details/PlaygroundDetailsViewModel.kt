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
                    }
                    is Result.Error -> {
                        _state.value = PlaygroundDetailsState.Error(result.exception.message ?: "Unknown error")
                    }
                }
            }
        }
    }
}

sealed class PlaygroundDetailsState {
    object Loading : PlaygroundDetailsState()
    data class Success(val playground: Playground) : PlaygroundDetailsState()
    data class Error(val message: String) : PlaygroundDetailsState()
}
