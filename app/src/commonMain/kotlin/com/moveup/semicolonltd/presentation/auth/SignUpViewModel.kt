package com.moveup.semicolonltd.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import com.moveup.semicolonltd.domain.repository.UserRepository
import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.data.remote.dto.AuthResponseDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class SignUpViewModel constructor(
    private val userPreferencesManager: UserPreferencesManager,
    private val userRepository: UserRepository,
    private val categoryRepository: com.moveup.semicolonltd.domain.repository.CategoryRepository
) : ViewModel() {

    // SignUp State
    private val _signUpState = MutableStateFlow<Resource<AuthResponseDto>?>(null)
    val signUpState: StateFlow<Resource<AuthResponseDto>?> = _signUpState.asStateFlow()

    private val _validationState = MutableStateFlow<Resource<com.moveup.semicolonltd.data.remote.dto.ValidateResponseDto>?>(null)
    val validationState: StateFlow<Resource<com.moveup.semicolonltd.data.remote.dto.ValidateResponseDto>?> = _validationState.asStateFlow()
    
    // Role
    private val _selectedRole = MutableStateFlow<String?>(null)
    val selectedRole: StateFlow<String?> = _selectedRole.asStateFlow()

    // Step 1 State
    private val _firstName = MutableStateFlow("")
    val firstName: StateFlow<String> = _firstName.asStateFlow()

    private val _lastName = MutableStateFlow("")
    val lastName: StateFlow<String> = _lastName.asStateFlow()

    private val _nickName = MutableStateFlow("")
    val nickName: StateFlow<String> = _nickName.asStateFlow()

    private val _phoneNumber = MutableStateFlow("")
    val phoneNumber: StateFlow<String> = _phoneNumber.asStateFlow()
    
    private val _phoneCountryCode = MutableStateFlow("+20") // Phone dial code like +20
    val phoneCountryCode: StateFlow<String> = _phoneCountryCode.asStateFlow()
    
    private val _nationality = MutableStateFlow("")
    val nationality: StateFlow<String> = _nationality.asStateFlow()

    private val _countryCode = MutableStateFlow("")
    val countryCode: StateFlow<String> = _countryCode.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()
    
    private val _imageBytes = MutableStateFlow<ByteArray?>(null)
    val imageBytes: StateFlow<ByteArray?> = _imageBytes.asStateFlow()
    
    private val _gender = MutableStateFlow("Women") // Default matches UI
    val gender: StateFlow<String> = _gender.asStateFlow()

    // Validation Errors - Step 1
    private val _firstNameError = MutableStateFlow<String?>(null)
    val firstNameError: StateFlow<String?> = _firstNameError.asStateFlow()

    private val _lastNameError = MutableStateFlow<String?>(null)
    val lastNameError: StateFlow<String?> = _lastNameError.asStateFlow()

    private val _nickNameError = MutableStateFlow<String?>(null)
    val nickNameError: StateFlow<String?> = _nickNameError.asStateFlow()

    private val _phoneError = MutableStateFlow<String?>(null)
    val phoneError: StateFlow<String?> = _phoneError.asStateFlow()

    private val _nationalityError = MutableStateFlow<String?>(null)
    val nationalityError: StateFlow<String?> = _nationalityError.asStateFlow()

    private val _genderError = MutableStateFlow<String?>(null)
    val genderError: StateFlow<String?> = _genderError.asStateFlow()


    // Step 2 State (Sport Selection)
    private val _selectedSport = MutableStateFlow("")
    val selectedSport: StateFlow<String> = _selectedSport.asStateFlow()

    private val _skillLevelError = MutableStateFlow<String?>(null)
    val skillLevelError: StateFlow<String?> = _skillLevelError.asStateFlow()

    private val _imageError = MutableStateFlow<String?>(null)
    val imageError: StateFlow<String?> = _imageError.asStateFlow()

    private val _categories = MutableStateFlow<List<com.moveup.semicolonltd.domain.model.Category>>(emptyList())
    val categories: StateFlow<List<com.moveup.semicolonltd.domain.model.Category>> = _categories.asStateFlow()

    // Step 3 State (Was Step 2)
    private val _skillLevel = MutableStateFlow(1f)
    val skillLevel: StateFlow<Float> = _skillLevel.asStateFlow()

    // Step 3 State
    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _dateOfBirth = MutableStateFlow("")
    val dateOfBirth: StateFlow<String> = _dateOfBirth.asStateFlow()

    private val _position = MutableStateFlow("")
    val position: StateFlow<String> = _position.asStateFlow()
    
    private val _selectedPositionId = MutableStateFlow<Int?>(null)
    
    // Locations List
    private val _locations = MutableStateFlow<List<com.moveup.semicolonltd.data.remote.dto.LocationItemDto>>(emptyList())
    val locations: StateFlow<List<com.moveup.semicolonltd.data.remote.dto.LocationItemDto>> = _locations.asStateFlow()

    private val _location = MutableStateFlow("")
    val location: StateFlow<String> = _location.asStateFlow()

    // Validation Errors - Step 3 (Details)
    private val _emailError = MutableStateFlow<String?>(null)
    val emailError: StateFlow<String?> = _emailError.asStateFlow()

    // Playground Master States
    private val _playgroundName = MutableStateFlow("")
    val playgroundName: StateFlow<String> = _playgroundName.asStateFlow()

    private val _playgroundLocation = MutableStateFlow("")
    val playgroundLocation: StateFlow<String> = _playgroundLocation.asStateFlow()

    private val _playgroundPhone = MutableStateFlow("")
    val playgroundPhone: StateFlow<String> = _playgroundPhone.asStateFlow()

    private val _playgroundPhoneCountryCode = MutableStateFlow("+20")
    val playgroundPhoneCountryCode: StateFlow<String> = _playgroundPhoneCountryCode.asStateFlow()

    private val _playgroundNameError = MutableStateFlow<String?>(null)
    val playgroundNameError: StateFlow<String?> = _playgroundNameError.asStateFlow()

    private val _playgroundLocationError = MutableStateFlow<String?>(null)
    val playgroundLocationError: StateFlow<String?> = _playgroundLocationError.asStateFlow()

    private val _playgroundPhoneError = MutableStateFlow<String?>(null)
    val playgroundPhoneError: StateFlow<String?> = _playgroundPhoneError.asStateFlow()

    private val _passwordError = MutableStateFlow<String?>(null)
    val passwordError: StateFlow<String?> = _passwordError.asStateFlow()

    private val _dobError = MutableStateFlow<String?>(null)
    val dobError: StateFlow<String?> = _dobError.asStateFlow()

    private val _positionError = MutableStateFlow<String?>(null)
    val positionError: StateFlow<String?> = _positionError.asStateFlow()
    
    private val _locationError = MutableStateFlow<String?>(null)
    val locationError: StateFlow<String?> = _locationError.asStateFlow()


    init {
        // Load saved data
        loadSavedData()
        // Load role
        viewModelScope.launch {
            userPreferencesManager.selectedRole.collect { _selectedRole.value = it }
        }
        // Fetch locations
        fetchLocations()
        // Fetch Categories
        fetchCategories()
    }
    
    private fun fetchCategories() {
        viewModelScope.launch {
            val result = categoryRepository.getCategories()
            if (result is Resource.Success) {
                _categories.value = result.data ?: emptyList()
                // Set default sport if needed
                if (_categories.value.isNotEmpty() && _selectedSport.value.isEmpty()) {
                    _selectedSport.value = _categories.value.first().id.toString()
                }
            }
        }
    }

    private fun fetchLocations() {
        viewModelScope.launch {
            userRepository.getLocations().collect { result ->
                if (result is Resource.Success) {
                    val list = result.data?.data?.data ?: emptyList()
                    _locations.value = list
                    
                    // Restore ID from saved name if possible
                    val currentName = _position.value
                    if (currentName.isNotEmpty() && _selectedPositionId.value == null) {
                        val match = list.find { it.name == currentName }
                        if (match != null) {
                            _selectedPositionId.value = match.id
                        }
                    }
                }
                // Handle error/loading if needed, but for now just populating list
            }
        }
    }

    private fun loadSavedData() {
        // ... (existing loadSavedData calls)
        // Add loading for saved position if needed, but mostly we start fresh or rely on string
        // If we want to persist ID, we need to save it. For now, we only persist string "position".
        // We will just rely on user selecting again if app restarts or mapping back if names match.
        // I will keep existing loading logic for text fields.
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
            userPreferencesManager.nationality.collect { _nationality.value = it }
        }
        viewModelScope.launch {
            userPreferencesManager.countryCode.collect { _countryCode.value = it }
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
        _firstNameError.value = null
    }

    fun updateLastName(value: String) {
        _lastName.value = value
        _lastNameError.value = null
    }

    fun updateNickName(value: String) {
        _nickName.value = value
        _nickNameError.value = null // Optional but good practice
    }

    fun updatePhoneNumber(value: String) {
        _phoneNumber.value = value
        _phoneError.value = null
    }
    
    fun updatePhoneCountryCode(dialCode: String) {
        _phoneCountryCode.value = dialCode
    }

    fun updateNationality(name: String, code: String) {
        _nationality.value = name
        _countryCode.value = code
    }
    
    fun updatePassword(value: String) {
        _password.value = value
        _passwordError.value = null
    }
    
    fun updateImageBytes(bytes: ByteArray?) {
        _imageBytes.value = bytes
    }
    
    // Update method for Step 2
    fun updateGender(value: String) {
        _gender.value = value
    }

    // Update methods for Playground Master Info (Step 3)
    fun updatePlaygroundName(value: String) {
        _playgroundName.value = value
        _playgroundNameError.value = null
    }

    fun updatePlaygroundLocation(value: String) {
        _playgroundLocation.value = value
        _playgroundLocationError.value = null
    }

    fun updatePlaygroundPhone(value: String) {
        _playgroundPhone.value = value
        _playgroundPhoneError.value = null
    }

    fun updatePlaygroundPhoneCountryCode(code: String) {
        _playgroundPhoneCountryCode.value = code
    }

    fun validatePlaygroundStep(): Boolean {
        var isValid = true
        if (_playgroundName.value.isBlank()) {
            _playgroundNameError.value = "Playground Name is required"
            isValid = false
        }
        if (_playgroundLocation.value.isBlank()) {
            _playgroundLocationError.value = "Playground Location is required"
            isValid = false
        }
        if (_playgroundPhone.value.isBlank()) {
            _playgroundPhoneError.value = "Playground Phone is required"
            isValid = false
        } else if (_playgroundPhone.value.length < 8) {
            _playgroundPhoneError.value = "Invalid phone number"
            isValid = false
        }
        return isValid
    }

    // Validate Step 1
    fun validateStep1(): Boolean {
        var isValid = true
        
        if (_firstName.value.isBlank()) {
            _firstNameError.value = "First Name is required"
            isValid = false
        }
        
        if (_lastName.value.isBlank()) {
            _lastNameError.value = "Last Name is required"
            isValid = false
        }
        
        if (_phoneNumber.value.isBlank()) {
            _phoneError.value = "Phone Number is required"
            isValid = false
        }
        
        if (_nickName.value.isBlank()) {
            _nickNameError.value = "Nick Name is required"
            isValid = false
        }

        if (_nationality.value.isEmpty()) {
            _nationalityError.value = "Nationality is required"
            isValid = false
        }
        
        return isValid
    }

    // Save Step 1
    fun saveStep1() {
        viewModelScope.launch {
            userPreferencesManager.saveSignUpStep1(
                firstName = _firstName.value,
                lastName = _lastName.value,
                nickName = _nickName.value,
                phoneNumber = _phoneNumber.value,
                nationality = _nationality.value,
                countryCode = _countryCode.value
            )
        }
    }

    // Update method for Step 2
    fun updateSkillLevel(value: Float) {
        _skillLevel.value = value
    }

    // Save Step 2
    fun saveStep2() {
        // Save sport if needed (not persisted in preferences in this simplified flow yet, but can be)
    }

    // Update methods for Sport Selection
    fun updateSelectedSport(sportId: String) {
        _selectedSport.value = sportId
    }

    // Update methods for Step 3
    fun updateEmail(value: String) {
        _email.value = value
        _emailError.value = null
    }

    fun updateDateOfBirth(value: String) {
        _dateOfBirth.value = value
        _dobError.value = null
    }

    fun updatePosition(value: String, id: Int?) {
        _position.value = value
        _selectedPositionId.value = id
        _positionError.value = null
    }

    fun updateLocation(value: String) {
        _location.value = value
        _locationError.value = null
    }

    // Validate Step 3
    fun validateStep3(): Boolean {
        var isValid = true
        
        val emailRegex = "[a-zA-Z0-9._-]+@[a-z0-9.-]+\\.[a-z]{2,}".toRegex()
        if (_email.value.isBlank()) {
            _emailError.value = "Email is required"
            isValid = false
        } else if (!emailRegex.matches(_email.value)) {
             _emailError.value = "Invalid email address"
             isValid = false
        }

        if (_password.value.isBlank()) {
            _passwordError.value = "Password is required"
            isValid = false
        } else if (_password.value.length < 8) {
             _passwordError.value = "Password must be at least 8 characters"
             isValid = false
        }
        
        if (_dateOfBirth.value.isBlank()) {
            _dobError.value = "Date of Birth is required"
            isValid = false
        } else {
             // Validate Year Range 1960-2020
             val year = _dateOfBirth.value.take(4).toIntOrNull()
             if (year == null || year !in 1960..2020) {
                 _dobError.value = "Year must be between 1960 and 2020"
                 isValid = false
             }
        }
        
        if (_position.value.isBlank()) {
            _positionError.value = "Position is required"
            isValid = false
        }
        
        if (_location.value.isBlank()) {
            _locationError.value = "Location is required"
            isValid = false
        }
        
        return isValid
    }

    fun validateManagerStep1(): Boolean {
        var isValid = true
        
        val emailRegex = "[a-zA-Z0-9._-]+@[a-z0-9.-]+\\.[a-z]{2,}".toRegex()
        if (_email.value.isBlank()) {
            _emailError.value = "Email is required"
            isValid = false
        } else if (!emailRegex.matches(_email.value)) {
             _emailError.value = "Invalid email address"
             isValid = false
        }

        if (_password.value.isBlank()) {
            _passwordError.value = "Password is required"
            isValid = false
        } else if (_password.value.length < 8) {
             _passwordError.value = "Password must be at least 8 characters"
             isValid = false
        }

        if (_firstName.value.isBlank()) {
            _firstNameError.value = "First Name is required"
            isValid = false
        }

        if (_lastName.value.isBlank()) {
            _lastNameError.value = "Last Name is required"
            isValid = false
        }

        if (_phoneNumber.value.isBlank()) {
            _phoneError.value = "Phone Number is required"
            isValid = false
        }

        if (_nationality.value.isEmpty()) {
            _nationalityError.value = "Nationality is required"
            isValid = false
        }

        if (_dateOfBirth.value.isBlank()) {
            _dobError.value = "Date of Birth is required"
            isValid = false
        } else {
             val year = _dateOfBirth.value.take(4).toIntOrNull()
             if (year == null || year !in 1960..2020) {
                 _dobError.value = "Year must be between 1960 and 2020"
                 isValid = false
             }
        }
        
        return isValid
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
    
    
    fun setApiError(fieldName: String, errorMessage: String) {
        when (fieldName.lowercase().trim()) {
            "email", "e-mail" -> _emailError.value = errorMessage
            "phone", "phone_number", "phone_no" -> _phoneError.value = errorMessage
            "firstname", "first_name" -> _firstNameError.value = errorMessage
            "lastname", "last_name" -> _lastNameError.value = errorMessage
            "password", "pass" -> _passwordError.value = errorMessage
            "date_of_birth", "dob", "birth_date" -> _dobError.value = errorMessage
            "position_id", "position", "preferred_position" -> _positionError.value = errorMessage
            "address", "location" -> _locationError.value = errorMessage
            "nickname", "nick_name" -> _nickNameError.value = errorMessage
            "gender" -> _genderError.value = errorMessage
            "self_ranking", "selfranking", "skill_level" -> _skillLevelError.value = errorMessage
            "image", "profile_image" -> _imageError.value = errorMessage
            "playground_name", "name" -> _playgroundNameError.value = errorMessage
            "playground_location" -> _playgroundLocationError.value = errorMessage
            "playground_phone" -> _playgroundPhoneError.value = errorMessage
        }
    }

    fun clearAllErrors() {
        _firstNameError.value = null
        _lastNameError.value = null
        _nickNameError.value = null
        _phoneError.value = null
        _genderError.value = null
        _skillLevelError.value = null
        _imageError.value = null
        _emailError.value = null
        _passwordError.value = null
        _dobError.value = null
        _positionError.value = null
        _locationError.value = null
        _nationalityError.value = null
        _playgroundNameError.value = null
        _playgroundLocationError.value = null
        _playgroundPhoneError.value = null
    }
    
    fun resetSignUpState() {
        _signUpState.value = null
    }

    fun resetValidationState() {
        _validationState.value = null
    }

    fun validateStep(step: Int) {
        viewModelScope.launch {
            clearAllErrors()
            val role = _selectedRole.value ?: "PLAYER"
            val request = when {
                role == "PLAYER" && step == 1 -> com.moveup.semicolonltd.data.remote.dto.ValidateRequestDto(
                    phone = _phoneNumber.value,
                    nickName = _nickName.value
                )
                role == "PLAYER" && step == 2 -> com.moveup.semicolonltd.data.remote.dto.ValidateRequestDto(
                    email = _email.value
                )
                role == "MANAGER" && step == 1 -> com.moveup.semicolonltd.data.remote.dto.ValidateRequestDto(
                    email = _email.value,
                    phone = _phoneNumber.value
                )
                else -> null
            }

            if (request != null) {
                userRepository.validateRequest(request).collect { result ->
                    _validationState.value = result
                    if (result is Resource.Error) {
                        result.data?.error?.forEach { (field, messages) ->
                            val cleanMsg = when (messages) {
                                is List<*> -> messages.firstOrNull()?.toString() ?: "Unknown error"
                                else -> messages.toString()
                            }
                            setApiError(field, cleanMsg)
                        }
                    }
                }
            } else {
                // If no validation required for this step, just emit success to allow continuation
                _validationState.value = Resource.Success(
                    com.moveup.semicolonltd.data.remote.dto.ValidateResponseDto(200, "Local Validation Success", kotlinx.serialization.json.JsonPrimitive(true))
                )
            }
        }
    }

    fun signUp() {
        viewModelScope.launch {
            clearAllErrors()
            // Prepare common fields as plain String map (Ktor multipart handles encoding)
            val fields = mutableMapOf<String, String>()

            fields["FirstName"] = _firstName.value
            fields["LastName"] = _lastName.value
            fields["phone"] = _phoneNumber.value
            if (_phoneCountryCode.value.isNotEmpty()) fields["CountryCode"] = _phoneCountryCode.value
            if (_countryCode.value.isNotEmpty()) fields["Nationality"] = _countryCode.value
            fields["email"] = _email.value
            fields["self_Ranking"] = _skillLevel.value.toInt().toString()
            fields["position_id"] = _selectedPositionId.value?.toString() ?: "1"
            if (_selectedSport.value.isNotEmpty()) fields["category_id"] = _selectedSport.value
            fields["gender"] = if (_gender.value.equals("Men", ignoreCase = true)) "male" else "female"
            if (_location.value.isNotEmpty()) fields["address"] = _location.value
            if (_nickName.value.isNotEmpty()) fields["NickName"] = _nickName.value
            if (_dateOfBirth.value.isNotEmpty()) fields["Date_Of_Birth"] = _dateOfBirth.value
            if (_password.value.isNotEmpty()) fields["password"] = _password.value
            fields["longitude"] = "0.0"
            fields["latitude"] = "0.0"

            val imageData = _imageBytes.value
            val imageFilename = if (imageData != null) "profile_${kotlinx.datetime.Clock.System.now().toEpochMilliseconds()}.jpg" else null

            val role = _selectedRole.value ?: "PLAYER"

            if (role == "PLAYER" || role == "Player") {
                userRepository.signupPlayer(fields, imageData, imageFilename).collect { result ->
                    _signUpState.value = result
                }
            } else {
                if (_playgroundName.value.isNotEmpty()) fields["playground_name"] = _playgroundName.value
                if (_playgroundLocation.value.isNotEmpty()) fields["playground_address"] = _playgroundLocation.value
                if (_playgroundPhone.value.isNotEmpty()) fields["playground_telephone"] = _playgroundPhone.value
                fields["playground_latitude"] = "0.0"
                fields["playground_longitude"] = "0.0"

                userRepository.signupPlaygroundMaster(fields, imageData, imageFilename).collect { result ->
                   _signUpState.value = result
                }
            }
        }
    }
}

