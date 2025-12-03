package com.example.moveup.presentation.auth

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
class SignUpViewModel @Inject constructor(
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {

    // Step 1 State
    private val _firstName = MutableStateFlow("")
    val firstName: StateFlow<String> = _firstName.asStateFlow()

    private val _lastName = MutableStateFlow("")
    val lastName: StateFlow<String> = _lastName.asStateFlow()

    private val _nickName = MutableStateFlow("")
    val nickName: StateFlow<String> = _nickName.asStateFlow()

    private val _phoneNumber = MutableStateFlow("")
    val phoneNumber: StateFlow<String> = _phoneNumber.asStateFlow()

    // Step 2 State
    private val _skillLevel = MutableStateFlow(1f)
    val skillLevel: StateFlow<Float> = _skillLevel.asStateFlow()

    // Step 3 State
    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _dateOfBirth = MutableStateFlow("")
    val dateOfBirth: StateFlow<String> = _dateOfBirth.asStateFlow()

    private val _position = MutableStateFlow("")
    val position: StateFlow<String> = _position.asStateFlow()

    private val _location = MutableStateFlow("")
    val location: StateFlow<String> = _location.asStateFlow()

    init {
        // Load saved data
        loadSavedData()
    }

    private fun loadSavedData() {
        viewModelScope.launch {
            userPreferencesManager.firstName.collect { _firstName.value = it }
        }
        viewModelScope.launch {
            userPreferencesManager.lastName.collect { _lastName.value = it }
        }
        viewModelScope.launch {
            userPreferencesManager.nickName.collect { _nickName.value = it }
        }
        viewModelScope.launch {
            userPreferencesManager.phoneNumber.collect { _phoneNumber.value = it }
        }
        viewModelScope.launch {
            userPreferencesManager.skillLevel.collect { _skillLevel.value = it }
        }
        viewModelScope.launch {
            userPreferencesManager.email.collect { _email.value = it }
        }
        viewModelScope.launch {
            userPreferencesManager.dateOfBirth.collect { _dateOfBirth.value = it }
        }
        viewModelScope.launch {
            userPreferencesManager.position.collect { _position.value = it }
        }
        viewModelScope.launch {
            userPreferencesManager.location.collect { _location.value = it }
        }
    }

    // Update methods for Step 1
    fun updateFirstName(value: String) {
        _firstName.value = value
    }

    fun updateLastName(value: String) {
        _lastName.value = value
    }

    fun updateNickName(value: String) {
        _nickName.value = value
    }

    fun updatePhoneNumber(value: String) {
        _phoneNumber.value = value
    }

    // Save Step 1
    fun saveStep1() {
        viewModelScope.launch {
            userPreferencesManager.saveSignUpStep1(
                firstName = _firstName.value,
                lastName = _lastName.value,
                nickName = _nickName.value,
                phoneNumber = _phoneNumber.value
            )
        }
    }

    // Update method for Step 2
    fun updateSkillLevel(value: Float) {
        _skillLevel.value = value
    }

    // Save Step 2
    fun saveStep2() {
        viewModelScope.launch {
            userPreferencesManager.saveSignUpStep2(skillLevel = _skillLevel.value)
        }
    }

    // Update methods for Step 3
    fun updateEmail(value: String) {
        _email.value = value
    }

    fun updateDateOfBirth(value: String) {
        _dateOfBirth.value = value
    }

    fun updatePosition(value: String) {
        _position.value = value
    }

    fun updateLocation(value: String) {
        _location.value = value
    }

    // Save Step 3
    fun saveStep3() {
        viewModelScope.launch {
            userPreferencesManager.saveSignUpStep3(
                email = _email.value,
                dob = _dateOfBirth.value,
                position = _position.value,
                location = _location.value
            )
        }
    }
}
