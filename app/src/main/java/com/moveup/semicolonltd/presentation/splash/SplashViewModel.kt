package com.moveup.semicolonltd.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {

    sealed class SplashEvent {
        object NavigateToOnboarding : SplashEvent()
        object NavigateToLogin : SplashEvent()
        object NavigateToPlayerHome : SplashEvent()
        data class NavigateToManagerHome(val isGuest: Boolean = false) : SplashEvent() // Assuming manager home might need params later
         data class NavigateToHome(val role: String) : SplashEvent()
    }

    private val _savedLanguage = MutableStateFlow("en")
    val savedLanguage: StateFlow<String> = _savedLanguage.asStateFlow()

    private val _uiEvent = Channel<SplashEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    fun checkAuthState() {
        viewModelScope.launch {
            // Load saved language first
            val lang = userPreferencesManager.language.first()
            _savedLanguage.value = lang

            val token = userPreferencesManager.authToken.first()
            val role = userPreferencesManager.selectedRole.first()
            val onBoarding = userPreferencesManager.isOnboardingCompleted.first()

            // Priority 1: Check if user is logged in (has token)
            if (token != null && token.isNotEmpty()) {
                // Token exists, check role and navigate to appropriate home
                when (role) {
                    "PLAYER" -> _uiEvent.send(SplashEvent.NavigateToPlayerHome)
                    "MANAGER", "PLAYGROUNDMASTER" -> _uiEvent.send(SplashEvent.NavigateToManagerHome())
                    else -> {
                        // If token exists but no role (edge case), go to role selection or login
                        // For now, we'll navigate to login to be safe
                        _uiEvent.send(SplashEvent.NavigateToLogin)
                    }
                }
            } 
            // Priority 2: Check if onboarding is completed
            else if (!onBoarding) {
                 _uiEvent.send(SplashEvent.NavigateToOnboarding)
            } 
            // Priority 3: No token and onboarding done -> Login screen
            else {
                 _uiEvent.send(SplashEvent.NavigateToLogin)
            }
        }
    }
}
