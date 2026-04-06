package com.moveup.semicolonltd.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

import kotlinx.coroutines.flow.first

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferencesManager: UserPreferencesManager,
    private val userRepository: com.moveup.semicolonltd.domain.repository.UserRepository
) : ViewModel() {

    // State for Profile Loading (initially)
    private val _isProfileLoading = kotlinx.coroutines.flow.MutableStateFlow(true)
    val isProfileLoading = _isProfileLoading.asStateFlow()

    private val _navigateToOtp = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    val navigateToOtp = _navigateToOtp.asStateFlow()

    private val _isLoading = kotlinx.coroutines.flow.MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _error = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    
    // Check if we need to expose profile data? 
    // For now we just need the email internally, and maybe display name/image if user wants?
    // User requested "call it in first", implying pre-fetching.
    
    private val _userName = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    val userName = _userName.asStateFlow()

    private val _userImage = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    val userImage = _userImage.asStateFlow()

    private val _userBio = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    val userBio = _userBio.asStateFlow()

    private var userEmail: String? = null

    private val _notificationsEnabled = kotlinx.coroutines.flow.MutableStateFlow(false)
    val notificationsEnabled = _notificationsEnabled.asStateFlow()

    private val _userRole = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    val userRole = _userRole.asStateFlow()

    init {
        loadUserProfile()
        loadUserRole()
    }

    private fun loadUserRole() {
        viewModelScope.launch {
            _userRole.value = userPreferencesManager.selectedRole.first()
        }
    }

     fun loadUserProfile() {
        viewModelScope.launch {
            _isProfileLoading.value = true
            val token = userPreferencesManager.authToken.first()
            if (token != null) {
                userRepository.getProfile(token).collect { result ->
                     when(result) {
                         is com.moveup.semicolonltd.core.util.Resource.Success -> {
                             val user = result.data?.data?.user
                             userEmail = user?.email
                             
                             // Set Name (First + Last or name)
                             val fullName = if (!user?.firstName.isNullOrBlank() || !user?.lastName.isNullOrBlank()) {
                                 "${user?.firstName ?: ""} ${user?.lastName ?: ""}".trim()
                             } else {
                                 user?.name ?: "User"
                             }
                             _userName.value = fullName
                             
                             // Set Image and Bio
                             _userImage.value = user?.image
                             _userBio.value = user?.bio
                             
                             // Set Notification Toggle
                             _notificationsEnabled.value = user?.notificationSettings?.toggle == true
                             
                             _isProfileLoading.value = false
                         }
                         is com.moveup.semicolonltd.core.util.Resource.Error -> {
                             _isProfileLoading.value = false
                             // Handle error silently or expose?
                             // For now we just stop loading.
                         }
                         is com.moveup.semicolonltd.core.util.Resource.Loading -> {
                             // _isProfileLoading.value = true
                         }
                     }
                }
            } else {
                _isProfileLoading.value = false
            }
        }
    }
    
    fun toggleNotifications(enabled: Boolean) {
        // Optimistic update
        _notificationsEnabled.value = enabled
        
        viewModelScope.launch {
            val token = userPreferencesManager.authToken.first()
            if (token != null) {
                userRepository.updateNotificationSettings(token, "Toggle", enabled).collect { result ->
                     when(result) {
                         is com.moveup.semicolonltd.core.util.Resource.Success -> {
                             // Success, keep optimistic state
                         }
                         is com.moveup.semicolonltd.core.util.Resource.Error -> {
                             // Revert on error
                             _notificationsEnabled.value = !enabled
                             _error.value = result.message ?: "Failed to update settings"
                         }
                         else -> {}
                     }
                }
            } else {
                 _notificationsEnabled.value = !enabled
                 _error.value = "User not logged in"
            }
        }
    }

    fun resetPassword() {
        viewModelScope.launch {
            if (userEmail != null) {
                sendOtp(userEmail!!)
            } else {
                 // Retry fetching profile if it failed before or wasn't loaded
                 _isLoading.value = true
                 val token = userPreferencesManager.authToken.first()
                 if (token != null) {
                     userRepository.getProfile(token).collect { result ->
                         when(result) {
                             is com.moveup.semicolonltd.core.util.Resource.Success -> {
                                 val email = result.data?.data?.user?.email
                                 if (email != null) {
                                     userEmail = email
                                     sendOtp(email)
                                 } else {
                                     _isLoading.value = false
                                     _error.value = "Email not found"
                                 }
                             }
                             is com.moveup.semicolonltd.core.util.Resource.Error -> {
                                 _isLoading.value = false
                                 _error.value = result.message
                             }
                             else -> {}
                         }
                     }
                 } else {
                     _isLoading.value = false
                     _error.value = "User not logged in"
                 }
            }
        }
    }

    private suspend fun sendOtp(email: String) {
        _isLoading.value = true
        userRepository.forgetPassword(email).collect { otpResult ->
            when(otpResult) {
                is com.moveup.semicolonltd.core.util.Resource.Success -> {
                    _isLoading.value = false
                    _navigateToOtp.value = email
                }
                is com.moveup.semicolonltd.core.util.Resource.Error -> {
                    _isLoading.value = false
                    _error.value = otpResult.message
                }
                is com.moveup.semicolonltd.core.util.Resource.Loading -> {
                    _isLoading.value = true
                }
            }
        }
    }

    fun logout(onLogoutComplete: () -> Unit) {
        viewModelScope.launch {
            userPreferencesManager.clearAllData()
            onLogoutComplete()
        }
    }
    
    fun onOtpNavigationHandled() {
        _navigateToOtp.value = null
    }
}
