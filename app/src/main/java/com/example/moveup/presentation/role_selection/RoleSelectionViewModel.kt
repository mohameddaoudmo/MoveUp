package com.example.moveup.presentation.role_selection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moveup.data.local.UserPreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoleSelectionViewModel @Inject constructor(
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {

    private val _selectedRole = MutableStateFlow<UserRole?>(null)
    val selectedRole: StateFlow<UserRole?> = _selectedRole.asStateFlow()

    init {
        // Load saved role selection
        viewModelScope.launch {
            userPreferencesManager.selectedRole.collect { role ->
                _selectedRole.value = when (role) {
                    "PLAYER" -> UserRole.PLAYER
                    "MANAGER" -> UserRole.MANAGER
                    else -> null
                }
            }
        }
    }

    fun selectRole(role: UserRole) {
        _selectedRole.value = role
        // Save to DataStore
        viewModelScope.launch {
            userPreferencesManager.saveSelectedRole(role.name)
        }
    }
}
