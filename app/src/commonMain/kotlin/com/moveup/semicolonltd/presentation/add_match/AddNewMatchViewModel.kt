package com.moveup.semicolonltd.presentation.add_match

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.domain.model.Playground
import com.moveup.semicolonltd.domain.repository.PlaygroundRepository
import com.moveup.semicolonltd.domain.repository.Result
import com.moveup.semicolonltd.presentation.home.UiState
import com.moveup.semicolonltd.util.GlobalErrorManager
import com.moveup.semicolonltd.util.LocationHelper
import org.koin.android.annotation.KoinViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

import com.moveup.semicolonltd.data.remote.api.ApiService

@KoinViewModel
class AddNewMatchViewModel constructor(
    private val playgroundRepository: PlaygroundRepository,
    private val matchRepository: com.moveup.semicolonltd.domain.repository.MatchRepository,
    private val userPreferencesManager: com.moveup.semicolonltd.data.local.UserPreferencesManager,
    private val locationHelper: LocationHelper,
    private val globalErrorManager: GlobalErrorManager,
    private val apiService: ApiService,
    private val settingsRepository: com.moveup.semicolonltd.domain.repository.SettingsRepository
) : ViewModel() {

    private val _nearbyPlaygroundsState = MutableStateFlow<UiState<List<Playground>>>(UiState.Loading)
    val nearbyPlaygroundsState: StateFlow<UiState<List<Playground>>> = _nearbyPlaygroundsState.asStateFlow()

    // Loading = still fetching, Active = ready, Pending = submitted but not verified,
    // Incomplete = missing fields, NotConnected = never started
    private val _stripeGateState = MutableStateFlow<StripeGateState>(StripeGateState.Loading)
    val stripeGateState: StateFlow<StripeGateState> = _stripeGateState.asStateFlow()

    // null = idle, "" = loading, "https://..." = ready, "ERROR:..." = failure
    private val _loginLinkUrl = MutableStateFlow<String?>(null)
    val loginLinkUrl: StateFlow<String?> = _loginLinkUrl.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        loadNearbyPlaygrounds()
        loadStripeConnectStatus()
        loadPlatformFees()
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            loadNearbyPlaygrounds()
            loadStripeConnectStatus()
            loadPlatformFees()
            kotlinx.coroutines.delay(1000)
            _isRefreshing.value = false
        }
    }

    private val _feeRate = MutableStateFlow(0.037) // Default 3.7% fallback
    val feeRate: StateFlow<Double> = _feeRate.asStateFlow()

     fun loadPlatformFees() {
        viewModelScope.launch {
            when (val result = settingsRepository.getSettings()) {
                is com.moveup.semicolonltd.core.util.Resource.Success -> {
                    // Find the setting with key "fees"
                    val feeItem = result.data?.data?.data?.find { it.key == "fees" }
                    if (feeItem != null && feeItem.value != null) {
                        try {
                            val feeVal = feeItem.value.toString().toDouble()
                            _feeRate.value = feeVal
                        } catch (e: Exception) {
                            // Keep default
                        }
                    }
                }
                is com.moveup.semicolonltd.core.util.Resource.Error -> {
                    // Keep default 3.7%
                }
                else -> {}
            }
        }
    }

    fun loadStripeConnectStatus() {
        viewModelScope.launch {
            _stripeGateState.value = StripeGateState.Loading
            try {
                val token = userPreferencesManager.authToken.first()
                if (token.isNullOrEmpty()) { _stripeGateState.value = StripeGateState.NotConnected; return@launch }
                val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
                val response = apiService.getStripeConnectStatus(formattedToken)
                val data = response.data
                _stripeGateState.value = if (data == null) {
                    StripeGateState.NotConnected
                } else {
                    when {
                        data.status == "active" && data.chargesEnabled == true && data.payoutsEnabled == true ->
                            StripeGateState.Active
                        data.status == "pending" ->
                            StripeGateState.Pending
                        data.status == "incomplete" ->
                            StripeGateState.Incomplete(data.requirements ?: emptyList())
                        else -> StripeGateState.NotConnected
                    }
                }
            } catch (e: Exception) {
                _stripeGateState.value = StripeGateState.NotConnected
            }
        }
    }

    fun fetchManageAccountUrl() {
        if (_loginLinkUrl.value == "") return
        viewModelScope.launch {
            _loginLinkUrl.value = ""
            try {
                val token = userPreferencesManager.authToken.first()
                if (token.isNullOrEmpty()) { _loginLinkUrl.value = "ERROR:Auth required"; return@launch }
                val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
                // Reuse onboarding link to redirect user to complete Stripe setup
                val response = apiService.getStripeOnboardingLink(formattedToken)
                _loginLinkUrl.value = response.data?.url ?: "ERROR:No URL returned"
            } catch (e: Exception) {
                _loginLinkUrl.value = "ERROR:${e.message ?: "Failed"}"
            }
        }
    }

    fun clearManageAccountUrl() { _loginLinkUrl.value = null }

    // null = idle, "" = loading, "https://..." = ready to open, "ERROR:..." = failure
    private val _onboardingUrl = MutableStateFlow<String?>(null)
    val onboardingUrl: StateFlow<String?> = _onboardingUrl.asStateFlow()

    fun fetchOnboardingUrl() {
        if (_onboardingUrl.value == "") return // already loading
        viewModelScope.launch {
            _onboardingUrl.value = "" // loading sentinel
            try {
                val token = userPreferencesManager.authToken.first()
                if (token.isNullOrEmpty()) {
                    _onboardingUrl.value = "ERROR:Authentication required"
                    return@launch
                }
                val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
                val response = apiService.getStripeOnboardingLink(formattedToken)
                _onboardingUrl.value = response.data?.url ?: "ERROR:No URL returned"
            } catch (e: Exception) {
                _onboardingUrl.value = "ERROR:${e.message ?: "Failed to get onboarding link"}"
            }
        }
    }

    fun clearOnboardingUrl() {
        _onboardingUrl.value = null
    }

    fun loadNearbyPlaygrounds() {
        viewModelScope.launch {
            // Priority: saved profile coords (from login/profile API) → GPS → default
            val savedLat = userPreferencesManager.userLatitude.firstOrNull()
            val savedLng = userPreferencesManager.userLongitude.firstOrNull()

            val location = if (savedLat != null && savedLng != null) {
                com.moveup.semicolonltd.util.LocationCoordinates(savedLat, savedLng)
            } else if (locationHelper.hasLocationPermission()) {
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

    private val _searchPlaygroundsState = MutableStateFlow<UiState<com.moveup.semicolonltd.domain.model.PaginatedPlaygrounds>>(UiState.Loading)
    val searchPlaygroundsState: StateFlow<UiState<com.moveup.semicolonltd.domain.model.PaginatedPlaygrounds>> = _searchPlaygroundsState.asStateFlow()

    fun searchPlaygrounds(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _searchPlaygroundsState.value = UiState.Loading
            playgroundRepository.searchPlaygrounds(
                query = query,
                page = 1,
                limit = 10
            ).collect { result ->
                when (result) {
                    is Result.Loading -> _searchPlaygroundsState.value = UiState.Loading
                    is Result.Success -> _searchPlaygroundsState.value = UiState.Success(result.data)
                    is Result.Error -> _searchPlaygroundsState.value = UiState.Error(result.exception.message ?: "Unknown error")
                }
            }
        }
    }

    private val _selectedPlaygroundDetails = MutableStateFlow<UiState<com.moveup.semicolonltd.domain.model.Playground>?>(null)
    val selectedPlaygroundDetails: StateFlow<UiState<com.moveup.semicolonltd.domain.model.Playground>?> = _selectedPlaygroundDetails.asStateFlow()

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
    private val _createMatchState = MutableStateFlow<UiState<com.moveup.semicolonltd.domain.model.Match>?>(null)
    val createMatchState: StateFlow<UiState<com.moveup.semicolonltd.domain.model.Match>?> = _createMatchState.asStateFlow()

    private val _duplicateMatchState = MutableStateFlow<com.moveup.semicolonltd.domain.model.Match?>(null)
    val duplicateMatchState: StateFlow<com.moveup.semicolonltd.domain.model.Match?> = _duplicateMatchState.asStateFlow()

    fun loadMatchForDuplication(id: String) {
        viewModelScope.launch {
            matchRepository.getMatchById(id).collect { result ->
                if (result is Result.Success) {
                    _duplicateMatchState.value = result.data
                }
            }
        }
    }

    fun clearDuplicateMatchState() {
        _duplicateMatchState.value = null
    }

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
            // Input examples: "08:30 PM", "12:00 AM"
            val parts = timeStr.trim().split(" ")
            val hhmm = parts[0].split(":")
            val hour = hhmm[0].toInt()
            val minute = hhmm.getOrNull(1) ?: "00"
            val ampm = parts.getOrNull(1)?.uppercase() ?: "AM"
            val hour24 = when {
                ampm == "AM" && hour == 12 -> 0
                ampm == "PM" && hour != 12 -> hour + 12
                else -> hour
            }
            "${hour24.toString().padStart(2, '0')}:$minute"
        } catch (e: Exception) {
            timeStr
        }
    }

    private fun formatDateForApi(dateStr: String): String {
        // Input: "Jan 05, 2025" -> Output: "2025-01-05"
        return try {
            val months = mapOf(
                "Jan" to 1, "Feb" to 2, "Mar" to 3, "Apr" to 4,
                "May" to 5, "Jun" to 6, "Jul" to 7, "Aug" to 8,
                "Sep" to 9, "Oct" to 10, "Nov" to 11, "Dec" to 12
            )
            val cleaned = dateStr.replace(",", "").trim()
            val parts = cleaned.split(" ")
            val month = months[parts[0]] ?: return dateStr
            val day = parts[1].toInt()
            val year = parts[2]
            "$year-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"
        } catch (e: Exception) {
            dateStr
        }
    }
}

// ── Stripe gate state used for step 0 of AddNewMatch ──────────────────────────
sealed class StripeGateState {
    object Loading      : StripeGateState()
    object Active       : StripeGateState()   // All checks pass → proceed to step 1
    object Pending      : StripeGateState()   // Stripe submitted, awaiting verification
    data class Incomplete(val requirements: List<String>) : StripeGateState() // Missing fields
    object NotConnected : StripeGateState()   // Never started Stripe onboarding
}

