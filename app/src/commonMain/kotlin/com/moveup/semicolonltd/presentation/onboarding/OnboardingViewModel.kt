package com.moveup.semicolonltd.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import org.koin.android.annotation.KoinViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

@KoinViewModel
class OnboardingViewModel constructor(
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {

    val isOnboardingCompleted: StateFlow<Boolean> = 
        userPreferencesManager.isOnboardingCompleted.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    fun completeOnboarding() {
        viewModelScope.launch {
            userPreferencesManager.saveOnboardingCompleted(true)
        }
    }
}
