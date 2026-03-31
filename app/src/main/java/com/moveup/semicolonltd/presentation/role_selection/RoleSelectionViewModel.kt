package com.moveup.semicolonltd.presentation.role_selection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.data.local.UserPreferencesManager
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
            userPreferencesManager.selectedRole.collect { roleString ->
                _selectedRole.value = when (roleString?.uppercase()) {
                    "PLAYER" -> UserRole.PLAYER
                    "MANAGER", "PLAYGROUNDMASTER" -> UserRole.MANAGER
                    else -> null
                }
            }
        }
    }

    fun selectRole(role: UserRole) {
        _selectedRole.value = role
        // We still save eagerly, but we will also ensure save on navigation
        viewModelScope.launch {
            userPreferencesManager.saveSelectedRole(role.name)
        }
    }

    fun saveRoleAndNavigate(onNavigate: (String) -> Unit) {
        val role = _selectedRole.value ?: return
        viewModelScope.launch {
            // Force save again and wait for it to complete
            userPreferencesManager.saveSelectedRole(role.name)
            onNavigate(role.name)
        }
    }
}
