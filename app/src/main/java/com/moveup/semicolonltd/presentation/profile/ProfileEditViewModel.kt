package com.moveup.semicolonltd.presentation.profile

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import com.moveup.semicolonltd.domain.model.User
import com.moveup.semicolonltd.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

data class ProfileEditState(
    val isLoading: Boolean = true,
    val user: User? = null,
    val firstName: String = "",
    val lastName: String = "",
    val nickName: String = "",
    val phone: String = "",
    val email: String = "",
    val dateOfBirth: String = "",
    val position: String = "",
    val positionId: String = "",
    val selfRanking: String = "",
    val nationality: String = "",
    val nationalityCode: String = "",
    val location: String = "",
    val bio: String = "",
    val gender: String = "male",
    val profileImage: String? = null,
    val selectedImageUri: android.net.Uri? = null,
    val error: String? = null,
    val successMessage: String? = null,
    val isEditingBio: Boolean = false,
    val fieldErrors: Map<String, String> = emptyMap()
)

data class LocationsState(
    val isLoading: Boolean = false,
    val locations: List<com.moveup.semicolonltd.data.remote.dto.LocationItemDto> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class ProfileEditViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val userPreferencesManager: UserPreferencesManager,
    @ApplicationContext private val context: Context
) : ViewModel() {

    var state by mutableStateOf(ProfileEditState())
        private set
    
    private val _locationsState = MutableStateFlow(LocationsState())
    val locationsState = _locationsState.asStateFlow()
    
    init {
        loadProfile()
        fetchLocations()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            val token = userPreferencesManager.authToken.first()
            if (token.isNullOrEmpty()) {
                state = state.copy(error = "No authentication token found")
                return@launch
            }

            userRepository.getProfile("Bearer $token").collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        state = state.copy(isLoading = true, error = null)
                    }
                    is Resource.Success -> {
                        result.data?.data?.user?.let { userProfile ->
                            state = state.copy(
                                isLoading = false,
                                firstName = userProfile.firstName ?: "",
                                lastName = userProfile.lastName ?: "",
                                nickName = userProfile.nickName ?: "",
                                phone = userProfile.phone ?: "",
                                email = userProfile.email ?: "",
                                dateOfBirth = userProfile.dateOfBirth ?: "",
                                position = userProfile.location?.name ?: "",
                                selfRanking = userProfile.selfRanking ?: "",
                                nationality = userProfile.nationality ?: "",
                                bio = userProfile.bio ?: "",
                                gender = userProfile.gender ?: "male",
                                profileImage = userProfile.image,
                                error = null
                            )
                        }
                    }
                    is Resource.Error -> {
                        state = state.copy(
                            isLoading = false,
                            error = result.message ?: "Failed to load profile"
                        )
                    }
                }
            }
        }
    }

    fun onFirstNameChange(value: String) {
        state = state.copy(firstName = value)
    }

    fun onLastNameChange(value: String) {
        state = state.copy(lastName = value)
    }

    fun onNickNameChange(value: String) {
        state = state.copy(nickName = value)
    }

    fun onBioChange(value: String) {
        state = state.copy(bio = value)
    }

    fun onNationalityChange(name: String, code: String) {
        state = state.copy(nationality = name, nationalityCode = code)
    }

    fun onPositionChange(positionName: String, positionId: String) {
        state = state.copy(position = positionName, positionId = positionId)
    }

    fun onLocationChange(location: String) {
        state = state.copy(location = location)
    }

    fun onDateOfBirthChange(dob: String) {
        state = state.copy(dateOfBirth = dob)
    }

    fun onSelfRankingChange(ranking: Float) {
        state = state.copy(selfRanking = ranking.toInt().toString())
    }

    fun toggleBioEdit() {
        state = state.copy(isEditingBio = !state.isEditingBio)
    }

    fun onImageSelected(uri: android.net.Uri?) {
        state = state.copy(selectedImageUri = uri)
    }

    private fun fetchLocations() {
        viewModelScope.launch {
            _locationsState.value = LocationsState(isLoading = true)
            userRepository.getLocations().collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _locationsState.value = LocationsState(isLoading = true)
                    }
                    is Resource.Success -> {
                        val locationsList = result.data?.data?.data ?: emptyList()
                        _locationsState.value = LocationsState(
                            isLoading = false,
                            locations = locationsList
                        )
                    }
                    is Resource.Error -> {
                        _locationsState.value = LocationsState(
                            isLoading = false,
                            error = result.message ?: "Failed to load positions"
                        )
                    }
                }
            }
        }
    }

    fun saveProfile() {
        viewModelScope.launch {
            val token = userPreferencesManager.authToken.first()
            if (token.isNullOrEmpty()) {
                state = state.copy(error = "No authentication token found")
                return@launch
            }

            // Prepare fields as RequestBody
            val fields = mutableMapOf<String, okhttp3.RequestBody>()
            
            state.firstName.takeIf { it.isNotEmpty() }?.let {
                fields["FirstName"] = it.toRequestBody("text/plain".toMediaTypeOrNull())
            }
            state.lastName.takeIf { it.isNotEmpty() }?.let {
                fields["LastName"] = it.toRequestBody("text/plain".toMediaTypeOrNull())
            }
            state.nickName.takeIf { it.isNotEmpty() }?.let {
                fields["NickName"] = it.toRequestBody("text/plain".toMediaTypeOrNull())
            }
            state.bio.takeIf { it.isNotEmpty() }?.let {
                fields["Bio"] = it.toRequestBody("text/plain".toMediaTypeOrNull())
            }
            state.dateOfBirth.takeIf { it.isNotEmpty() }?.let {
                fields["Date_Of_Birth"] = it.toRequestBody("text/plain".toMediaTypeOrNull())
            }
            state.selfRanking.takeIf { it.isNotEmpty() }?.let {
                fields["self_Ranking"] = it.toRequestBody("text/plain".toMediaTypeOrNull())
            }
            state.gender.takeIf { it.isNotEmpty() }?.let {
                fields["gender"] = it.toRequestBody("text/plain".toMediaTypeOrNull())
            }
            state.nationalityCode.takeIf { it.isNotEmpty() }?.let {
                fields["Nationality"] = it.toRequestBody("text/plain".toMediaTypeOrNull())
            }
            state.positionId.takeIf { it.isNotEmpty() }?.let {
                fields["position_id"] = it.toRequestBody("text/plain".toMediaTypeOrNull())
            }
            state.location.takeIf { it.isNotEmpty() }?.let {
                fields["address"] = it.toRequestBody("text/plain".toMediaTypeOrNull())
            }

            // Prepare image if selected
            val imagePart = state.selectedImageUri?.let { uri ->
                try {
                    val inputStream = context.contentResolver.openInputStream(uri)
                    val bytes = inputStream?.readBytes()
                    inputStream?.close()
                    
                    bytes?.let {
                        val requestBody = it.toRequestBody("image/*".toMediaTypeOrNull())
                        okhttp3.MultipartBody.Part.createFormData(
                            "image",
                            "profile_${System.currentTimeMillis()}.jpg",
                            requestBody
                        )
                    }
                } catch (e: Exception) {
                    null
                }
            }

            userRepository.updateProfile("Bearer $token", fields, imagePart).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        state = state.copy(isLoading = true, error = null, successMessage = null, fieldErrors = emptyMap())
                    }
                    is Resource.Success -> {
                        state = state.copy(
                            isLoading = false,
                            successMessage = "Profile updated successfully!",
                            error = null,
                            isEditingBio = false,
                            selectedImageUri = null
                        )
                        // Refresh profile to get updated image URL
                        loadProfile()
                    }
                    is Resource.Error -> {
                        val fieldErrors = result.data?.error ?: emptyMap()
                        val errorMessage = if (fieldErrors.isNotEmpty()) {
                            fieldErrors.values.first()
                        } else {
                            result.message ?: "Failed to update profile"
                        }
                        state = state.copy(
                            isLoading = false,
                            error = errorMessage,
                            successMessage = null,
                            fieldErrors = fieldErrors
                        )
                    }
                }
            }
        }
    }

    fun clearMessages() {
        state = state.copy(error = null, successMessage = null)
    }
}
