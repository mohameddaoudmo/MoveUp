package com.moveup.semicolonltd.presentation.auth

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import com.moveup.semicolonltd.domain.repository.UserRepository
import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.data.remote.dto.AuthResponseDto
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val userPreferencesManager: UserPreferencesManager,
    private val userRepository: UserRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    // Login State
    private val _loginState = MutableStateFlow<Resource<AuthResponseDto>?>(null)
    val loginState: StateFlow<Resource<AuthResponseDto>?> = _loginState.asStateFlow()

    private val _selectedRole = MutableStateFlow<String?>(null)
    val selectedRole: StateFlow<String?> = _selectedRole.asStateFlow()

    private val _showRoleMismatchDialog = MutableStateFlow(false)
    val showRoleMismatchDialog: StateFlow<Boolean> = _showRoleMismatchDialog.asStateFlow()

    private val _actualRole = MutableStateFlow<String?>(null)
    val actualRole: StateFlow<String?> = _actualRole.asStateFlow()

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

    fun resetRoleMismatch() {
        _showRoleMismatchDialog.value = false
        _actualRole.value = null
    }

    fun triggerRoleMismatch(actualRole: String) {
        _showRoleMismatchDialog.value = true
        _actualRole.value = actualRole
        // Clean up any token that might have been saved prematurely in some flows
        viewModelScope.launch {
            userPreferencesManager.clearAuthToken()
        }
    }

    @SuppressLint("HardwareIds")
    fun login(email: String, password: String) {
        viewModelScope.launch {
            // Fetch FCM token
            val fcmToken = try {
                FirebaseMessaging.getInstance().token.await()
            } catch (e: Exception) {
                null
            }

            // Get device UUID (Android ID)
            val deviceUuid = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ANDROID_ID
            )

            userRepository.login(
                email = email,
                password = password,
                deviceToken = fcmToken,
                uuid = deviceUuid
            ).collect { result ->
                 if (result is Resource.Success) {
                     result.data?.data?.let { authData ->
                         authData.token?.let { token ->
                             userPreferencesManager.saveAuthToken(token)
                         }
                         userPreferencesManager.saveUserId(authData.user.id.toString())

                         // Save user location from login response for use in nearby APIs
                         val lat = authData.user.latitude?.toDoubleOrNull()
                         val lng = authData.user.longitude?.toDoubleOrNull()
                         if (lat != null && lng != null) {
                             userPreferencesManager.saveUserLocation(lat, lng)
                         }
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

