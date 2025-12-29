package com.example.moveup.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moveup.data.local.UserPreferencesManager
import com.example.moveup.domain.repository.UserRepository
import com.example.moveup.core.util.Resource
import com.example.moveup.data.remote.dto.AuthResponseDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val userPreferencesManager: UserPreferencesManager,
    private val userRepository: UserRepository
) : ViewModel() {

    // Login State
    private val _loginState = MutableStateFlow<Resource<AuthResponseDto>?>(null)
    val loginState: StateFlow<Resource<AuthResponseDto>?> = _loginState.asStateFlow()

    private val _selectedRole = MutableStateFlow<String?>(null)
    val selectedRole: StateFlow<String?> = _selectedRole.asStateFlow()

    init {
        // Load the saved role immediately
        viewModelScope.launch {
            userPreferencesManager.selectedRole.collect { role ->
                _selectedRole.value = role
            }
        }
            }



    fun resetLoginState() {
        _loginState.value = null
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
             userRepository.login(email, password).collect { result ->
                 if (result is Resource.Success) {
                     result.data?.data?.token?.let { token ->
                         userPreferencesManager.saveAuthToken(token)
                     }
                 }
                 _loginState.value = result
             }
        }
    }
    fun saveRole(role: String) {
        viewModelScope.launch {
            userPreferencesManager.saveSelectedRole(role)
            _selectedRole.value = role
        }
    }
}
