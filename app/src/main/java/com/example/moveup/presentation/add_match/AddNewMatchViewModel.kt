package com.example.moveup.presentation.add_match

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moveup.domain.model.Playground
import com.example.moveup.domain.repository.PlaygroundRepository
import com.example.moveup.domain.repository.Result
import com.example.moveup.presentation.home.UiState
import com.example.moveup.util.GlobalErrorManager
import com.example.moveup.util.LocationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddNewMatchViewModel @Inject constructor(
    private val playgroundRepository: PlaygroundRepository,
    private val locationHelper: LocationHelper,
    private val globalErrorManager: GlobalErrorManager
) : ViewModel() {

    private val _nearbyPlaygroundsState = MutableStateFlow<UiState<List<Playground>>>(UiState.Loading)
    val nearbyPlaygroundsState: StateFlow<UiState<List<Playground>>> = _nearbyPlaygroundsState.asStateFlow()

    init {
        loadNearbyPlaygrounds()
    }

    fun loadNearbyPlaygrounds() {
        viewModelScope.launch {
            // Get real location or fallback to default
            val location = if (locationHelper.hasLocationPermission()) {
                locationHelper.getCurrentLocation() ?: locationHelper.getDefaultLocation()
            } else {
                locationHelper.getDefaultLocation()
            }

            playgroundRepository.getNearbyPlaygrounds(location.latitude, location.longitude, limit = 10)
                .collect { result ->
                    when (result) {
                        is Result.Loading -> {
                            _nearbyPlaygroundsState.value = UiState.Loading
                        }
                        is Result.Success -> {
                            _nearbyPlaygroundsState.value = UiState.Success(result.data)
                        }
                        is Result.Error -> {
                            val msg = result.exception.message ?: "Unknown error occurred"
                            _nearbyPlaygroundsState.value = UiState.Error(msg)
                            // globalErrorManager.showApiError { loadNearbyPlaygrounds() } // Optional: Do not disrupt UI flow for list
                        }
                    }
                }
        }
    }

    private val _searchPlaygroundsState = MutableStateFlow<UiState<com.example.moveup.domain.model.PaginatedPlaygrounds>>(UiState.Loading)
    val searchPlaygroundsState: StateFlow<UiState<com.example.moveup.domain.model.PaginatedPlaygrounds>> = _searchPlaygroundsState.asStateFlow()

    fun searchPlaygrounds(query: String) {
        if (query.isBlank()) {
           // Optionally clear results or show default
           // _searchPlaygroundsState.value = UiState.Success(emptyList()) // Or keep previous state
           return
        }

        viewModelScope.launch {
            _searchPlaygroundsState.value = UiState.Loading
            playgroundRepository.getAllPlaygrounds(
                page = 1,
                limit = 5,
                filters = com.example.moveup.domain.repository.PlaygroundFilters(
                    query = query,
                    accessibility = "Public access",
                    sortOrder = "asc"
                )
            ).collect { result ->
                when (result) {
                    is Result.Loading -> {
                        _searchPlaygroundsState.value = UiState.Loading
                    }
                    is Result.Success -> {
                        _searchPlaygroundsState.value = UiState.Success(result.data)
                    }
                    is Result.Error -> {
                         val msg = result.exception.message ?: "Unknown error occurred"
                        _searchPlaygroundsState.value = UiState.Error(msg)
                    }
                }
            }
        }
    }
}
