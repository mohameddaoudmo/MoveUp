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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class AddNewMatchViewModel @Inject constructor(
    private val playgroundRepository: PlaygroundRepository,
    private val matchRepository: com.example.moveup.domain.repository.MatchRepository,
    private val userPreferencesManager: com.example.moveup.data.local.UserPreferencesManager,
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
        if (query.isBlank()) return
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
                    is Result.Loading -> _searchPlaygroundsState.value = UiState.Loading
                    is Result.Success -> _searchPlaygroundsState.value = UiState.Success(result.data)
                    is Result.Error -> _searchPlaygroundsState.value = UiState.Error(result.exception.message ?: "Unknown error")
                }
            }
        }
    }

    private val _selectedPlaygroundDetails = MutableStateFlow<UiState<com.example.moveup.domain.model.Playground>?>(null)
    val selectedPlaygroundDetails: StateFlow<UiState<com.example.moveup.domain.model.Playground>?> = _selectedPlaygroundDetails.asStateFlow()

    fun fetchPlaygroundDetails(id: String) {
        viewModelScope.launch {
            _selectedPlaygroundDetails.value = UiState.Loading
            playgroundRepository.getPlaygroundDetails(id).collect { result ->
                when (result) {
                    is Result.Loading -> _selectedPlaygroundDetails.value = UiState.Loading
                    is Result.Success -> _selectedPlaygroundDetails.value = UiState.Success(result.data)
                    is Result.Error -> _selectedPlaygroundDetails.value = UiState.Error(result.exception.message ?: "Failed to fetch details")
                }
            }
        }
    }

    // Match creation state
    private val _createMatchState = MutableStateFlow<UiState<com.example.moveup.domain.model.Match>?>(null)
    val createMatchState: StateFlow<UiState<com.example.moveup.domain.model.Match>?> = _createMatchState.asStateFlow()

    fun createMatch(
        playgroundId: String,
        date: String,
        playersPerSide: Int,
        startTime: String,
        endTime: String,
        price: String,
        currency: String,
        gender: String,
        name: String,
        paidOnline: Int = 0,
        refund: Int = 0,
        about: String
    ) {
        viewModelScope.launch {
            _createMatchState.value = UiState.Loading
            
            // Get token from preferences
            val token = userPreferencesManager.authToken.first()
            
            if (token.isNullOrEmpty()) {
                _createMatchState.value = UiState.Error("Authentication required")
                return@launch
            }

            // Format date and time for API
            val apiDate = formatDateForApi(date)
            val apiStartTime = formatTimeForApi(startTime)
            val apiEndTime = formatTimeForApi(endTime)
            
            matchRepository.createMatch(
                token = token,
                playgroundId = playgroundId,
                date = apiDate,
                playersPerSide = playersPerSide,
                startTime = apiStartTime,
                endTime = apiEndTime,
                price = price,
                currency = currency,
                gender = gender,
                name = name,
                paidOnline = paidOnline,
                refund = refund,
                about = about
            ).collect { result ->
                when (result) {
                    is Result.Loading -> {
                        _createMatchState.value = UiState.Loading
                    }
                    is Result.Success -> {
                        _createMatchState.value = UiState.Success(result.data)
                    }
                    is Result.Error -> {
                        val msg = result.exception.message ?: "Failed to create match"
                        _createMatchState.value = UiState.Error(msg)
                    }
                }
            }
        }
    }

    fun resetCreateMatchState() {
        _createMatchState.value = null
    }

    private fun formatTimeForApi(timeStr: String): String {
        return try {
            val inputFormatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
            val time = LocalTime.parse(timeStr, inputFormatter)
            // Use H.mm to match user's example "3.00" and "21.00"
            val outputFormatter = DateTimeFormatter.ofPattern("H.mm")
            time.format(outputFormatter)
        } catch (e: Exception) {
            timeStr
        }
    }

    private fun formatDateForApi(dateStr: String): String {
        return try {
            val inputFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.ENGLISH)
            val date = LocalDate.parse(dateStr, inputFormatter)
            val outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            date.format(outputFormatter)
        } catch (e: Exception) {
            dateStr
        }
    }
}
