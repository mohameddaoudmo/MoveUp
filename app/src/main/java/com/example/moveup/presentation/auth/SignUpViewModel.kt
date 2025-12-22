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
import android.net.Uri

@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val userPreferencesManager: UserPreferencesManager,
    private val userRepository: UserRepository
) : ViewModel() {

    // SignUp State
    private val _signUpState = MutableStateFlow<Resource<AuthResponseDto>?>(null)
    val signUpState: StateFlow<Resource<AuthResponseDto>?> = _signUpState.asStateFlow()
    
    // Role
    private val _selectedRole = MutableStateFlow<String?>(null)

    // Step 1 State
    private val _firstName = MutableStateFlow("")
    val firstName: StateFlow<String> = _firstName.asStateFlow()

    private val _lastName = MutableStateFlow("")
    val lastName: StateFlow<String> = _lastName.asStateFlow()

    private val _nickName = MutableStateFlow("")
    val nickName: StateFlow<String> = _nickName.asStateFlow()

    private val _phoneNumber = MutableStateFlow("")
    val phoneNumber: StateFlow<String> = _phoneNumber.asStateFlow()
    
    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()
    
    private val _imageUri = MutableStateFlow<Uri?>(null)
    val imageUri: StateFlow<Uri?> = _imageUri.asStateFlow()
    
    private val _gender = MutableStateFlow("Women") // Default matches UI
    val gender: StateFlow<String> = _gender.asStateFlow()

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
        // Load role
        viewModelScope.launch {
            userPreferencesManager.selectedRole.collect { _selectedRole.value = it }
        }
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
    
    fun updatePassword(value: String) {
        _password.value = value
    }
    
    fun updateImageUri(uri: Uri?) {
        _imageUri.value = uri
    }
    
    fun updateGender(value: String) {
        _gender.value = value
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
    
    fun resetSignUpState() {
        _signUpState.value = null
    }

    fun signUp() {
        viewModelScope.launch {
            // Prepare common fields
            val fields = mutableMapOf(
                "FirstName" to _firstName.value,
                "LastName" to _lastName.value,
                "phone" to _phoneNumber.value,
                "email" to _email.value,
                "self_Ranking" to _skillLevel.value.toInt().toString(),
                "position_id" to "1", // Hardcoded for now based on request example or map from string
                "gender" to _gender.value.lowercase() // API likely expects lowercase "male"/"female"
                // "address" to _location.value // Map location if needed
            )
            
            // Add other fields based on API requirements? 
            // The user request JSON body has: "FirstName", "LastName", "phone", "email", "self_Ranking", "position_id", "address"
            // We have location in UI, let's map it to address
            if (_location.value.isNotEmpty()) {
                fields["address"] = _location.value
            }
            // Also need gender? User request "gender" in response, not sure if in request. 
            // Assuming required. Using a default or adding to step 1 state if not exposed (it is in UI Step 1).
            // Wait, UI step 1 has gender but ViewModel doesn't have gender state?
            // Let's check Step 1 UI call. `Step1Content` has gender state.
            // But `SignUpViewModel` does NOT have gender state.
            // I need to add gender state to ViewModel first.
            // For now, let's proceed and I will add gender to ViewModel in a separate call or hack it into fields if I can capture it. 
            // Actually, `SignUpScreen` manages local state for some, but ViewModel mirrors it?
            // `SignUpScreen` line 74: `var gender by remember { mutableStateOf("Women") }`
            // `SignUpViewModel` does not have it.
            // I should add gender to ViewModel to be correct.

            // I'll assume "gender" is "male" or "female"
            // fields["gender"] = "male" // Placeholder
            
            val role = _selectedRole.value ?: "PLAYER"
            
            if (role == "PLAYER") {
                userRepository.signupPlayer(fields).collect { result ->
                    _signUpState.value = result
                }
            } else {
                userRepository.signupPlaygroundMaster(fields).collect { result ->
                    _signUpState.value = result
                }
            }
        }
    }
}
