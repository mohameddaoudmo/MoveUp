package com.moveup.semicolonltd.presentation.add_playground

import android.app.Application
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.domain.repository.PlaygroundRepository
import com.moveup.semicolonltd.domain.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import javax.inject.Inject

data class MediaItem(
    val id: String = UUID.randomUUID().toString(),
    val uri: Uri? = null,
    val remoteUrl: String? = null,
    val tempPath: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AddPlaygroundViewModel @Inject constructor(
    private val repository: PlaygroundRepository,
    private val userPreferencesManager: com.moveup.semicolonltd.data.local.UserPreferencesManager,
    private val application: Application
) : ViewModel() {

    private val _mediaItems = MutableStateFlow<List<MediaItem>>(emptyList())
    val mediaItems = _mediaItems.asStateFlow()

    private val _playgroundId = MutableStateFlow<String?>(null)
    val playgroundId = _playgroundId.asStateFlow()

    private val _formData = MutableStateFlow(PlaygroundFormData())
    val formData = _formData.asStateFlow()

    fun setPlaygroundId(id: String?) {
        _playgroundId.value = id
        if (id != null) {
            loadPlaygroundDetails(id)
        }
    }

    private fun loadPlaygroundDetails(id: String) = viewModelScope.launch {
        repository.getPlaygroundDetails(id).collect { result ->
            if (result is Result.Success) {
                val p = result.data
                val playersStr = p.slots.map { 
                    when(it) {
                        "5" -> "5 a side"
                        "7" -> "7 a side"
                        "9" -> "9 a side"
                        "11" -> "11 a side"
                        "13" -> "13 a side"
                        else -> "$it a side"
                    }
                }.toSet()
                
                val accessibilityFeatures = mutableMapOf<String, Boolean>()
                accessibilityFeatures["Parking"] = p.disabilityParking
                accessibilityFeatures["Finding & Reaching Entrance"] = p.disabilityFindingAndReachingTheEntrance
                accessibilityFeatures["Activity Areas"] = p.disabilityActivityAreas
                accessibilityFeatures["Social Areas"] = p.disabilitySocialAreas
                accessibilityFeatures["Spectator Areas"] = p.disabilitySpectatorAreas
                accessibilityFeatures["Reception Area"] = p.disabilityReceptionArea
                accessibilityFeatures["Changing Facilities"] = p.disabilityChangingFacilities
                accessibilityFeatures["Toilets"] = p.disabilityToilets
                accessibilityFeatures["Doorways"] = p.disabilityDoorways
                accessibilityFeatures["Emergency Exits"] = p.disabilityEmergencyExits

                _formData.value = PlaygroundFormData(
                    name = p.name,
                    owner = p.owner,
                    address = p.address,
                    city = p.city,
                    phone = p.telephone,
                    email = p.email,
                    selectedPlayers = playersStr,
                    grassType = p.grassType,
                    accessType = if (p.accessibility == 0) "Public" else "Private", 
                    accessibilityFeatures = accessibilityFeatures,
                    locationName = p.address,
                    locationAddress = p.address,
                    locationLatitude = p.latitude.toDoubleOrNull(),
                    locationLongitude = p.longitude.toDoubleOrNull(),
                    notes = p.about ?: ""
                )
                
                // Add existing media
                val existingMedia = p.media.map { 
                    MediaItem(
                        id = it.id.toString(),
                        remoteUrl = it.url,
                        isLoading = false
                    )
                }
                _mediaItems.value = existingMedia
            }
        }
    }

    fun updateFormData(newData: PlaygroundFormData) {
        _formData.value = newData
    }

    fun validateStep1(): Boolean {
        val currentData = _formData.value
        var isValid = true
        var nameError: String? = null
        var ownerError: String? = null
        var addressError: String? = null
        var cityError: String? = null
        var phoneError: String? = null
        var emailError: String? = null

        if (currentData.name.isBlank()) {
            nameError = "Playground Name is required"
            isValid = false
        }
        if (currentData.owner.isBlank()) {
            ownerError = "Owner Name is required"
            isValid = false
        }
        if (currentData.address.isBlank()) {
            addressError = "Address is required"
            isValid = false
        }
        if (currentData.city.isBlank()) {
            cityError = "City is required"
            isValid = false
        }
        // City validation restored
        if (currentData.phone.isBlank()) {
            phoneError = "Phone Number is required"
            isValid = false
        }
        if (currentData.email.isBlank()) {
            emailError = "Email is required"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(currentData.email).matches()) {
            emailError = "Invalid Email Address"
            isValid = false
        }

        _formData.value = currentData.copy(
            nameError = nameError,
            ownerError = ownerError,
            addressError = addressError,
            cityError = cityError,
            phoneError = phoneError,
            emailError = emailError
        )
        return isValid
    }

    fun validateStep2(): Boolean {
        val currentData = _formData.value
        var isValid = true
        var grassError: String? = null
        var playersError: String? = null

        if (currentData.selectedPlayers.isEmpty()) {
            playersError = "Please select number of players"
            isValid = false
        }
        if (currentData.grassType.isBlank()) {
            grassError = "Please select grass type"
            isValid = false
        }

        _formData.value = currentData.copy(
            grassError = grassError,
            playersError = playersError
        )
        return isValid
    }

    fun validateStep4(): Boolean {
        val currentData = _formData.value
        var isValid = true
        var locationError: String? = null

        if (currentData.locationName.isBlank()) {
            locationError = "Location is required"
            isValid = false
        }

        _formData.value = currentData.copy(
            locationError = locationError
        )
        return isValid
    }

    fun updateLocation(locationString: String) {
        // Assuming locationString format is "Name, Address" or just "Address" or handled by map result
        // For now, let's just use it as locationName or Address
        // Ideally map result is structured or just a string
        _formData.value = _formData.value.copy(
            locationName = locationString,
            locationAddress = locationString // Simplified for now
        )
    }

    fun addImage(uri: Uri) {
        val newItem = MediaItem(uri = uri, isLoading = true)
        _mediaItems.update { it + newItem }
        uploadImage(newItem, uri)
    }

    fun removeImage(item: MediaItem) {
        _mediaItems.update { it - item }
    }

    private fun uploadImage(item: MediaItem, uri: Uri) = viewModelScope.launch {
        try {
            val file = withContext(Dispatchers.IO) {
                uriToFile(uri)
            }

            if (file != null) {
                when (val result = repository.uploadMedia(file)) {
                    is Result.Success -> {
                        updateItemInList(item.id) {
                            it.copy(
                                isLoading = false, 
                                remoteUrl = result.data.data.url, 
                                tempPath = result.data.data.tempPath,
                                error = null
                            )
                        }
                    }
                    is Result.Error -> {
                        updateItemInList(item.id) {
                            it.copy(isLoading = false, error = result.exception.message ?: "Unknown error")
                        }
                    }
                    else -> {} // Loading state already set
                }
            } else {
                updateItemInList(item.id) {
                    it.copy(isLoading = false, error = "Failed to process file")
                }
            }
        } catch (e: Exception) {
            updateItemInList(item.id) {
                it.copy(isLoading = false, error = e.message ?: "Unknown error")
            }
        }
    }

    private fun updateItemInList(id: String, update: (MediaItem) -> MediaItem) {
        _mediaItems.update { list ->
            list.map { if (it.id == id) update(it) else it }
        }
    }

    private fun uriToFile(uri: Uri): File? {
        return try {
            val contentResolver = application.contentResolver
            val inputStream = contentResolver.openInputStream(uri) ?: return null
            val file = File.createTempFile("upload_${System.currentTimeMillis()}", ".jpg", application.cacheDir)
            FileOutputStream(file).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private val _submissionState = MutableStateFlow<Result<Unit>?>(null)
    val submissionState = _submissionState.asStateFlow()

    fun resetSubmissionState() {
        _submissionState.value = null
    }

    fun submitPlayground(data: PlaygroundFormData) {
        viewModelScope.launch {
            _submissionState.value = Result.Loading
            try {
                val token = userPreferencesManager.authToken.first()
                if (token.isNullOrEmpty()) {
                    _submissionState.value = Result.Error(Exception("Authentication required"))
                    return@launch
                }

                val params = mutableMapOf<String, okhttp3.RequestBody>()
                
                fun createPart(value: String): okhttp3.RequestBody {
                    return okhttp3.RequestBody.create("text/plain".toMediaTypeOrNull(), value)
                }

                params["name"] = createPart(data.name)
                params["owner"] = createPart(data.owner)
                params["address"] = createPart(data.address)
                params["city"] = createPart(data.city)
                params["telephone"] = createPart(data.phone)
                params["email"] = createPart(data.email)
                params["grass_type"] = createPart(data.grassType)
                // params["access_type"] = createPart(data.accessType) // "Public" or "Private"
                // Assuming accessType maps to accessibility field in API or vice versa?
                // API screenshot shows 'accessibility' -> "Public access". 
                // data.accessType has "Public" or "Private".
                params["accessibility"] = createPart(if (data.accessType == "Public") "0" else "1")
                
                // Hardcoded or inferred fields
                params["Category_ID"] = createPart("3") // As per screenshot
                params["status"] = createPart("active")
                params["About"] = createPart(if (data.notes.isNotBlank()) data.notes else data.name)
                
                // Disability Features
                val disabilityMap = mapOf(
                    "Parking" to "disability_parking",
                    "Finding & Reaching Entrance" to "disability_finding_and_reaching_the_entrance",
                    "Activity Areas" to "disability_activity_areas",
                    "Social Areas" to "disability_social_areas",
                    "Spectator Areas" to "disability_spectator_areas",
                    "Reception Area" to "disability_reception_area",
                    "Changing Facilities" to "disability_changing_facilities",
                    "Toilets" to "disability_toilets",
                    "Doorways" to "disability_doorways",
                    "Emergency Exits" to "disability_emergency_exits"
                )
                
                disabilityMap.forEach { (uiKey, apiKey) ->
                    val isChecked = data.accessibilityFeatures[uiKey] == true
                    params[apiKey] = createPart(if (isChecked) "1" else "0")
                }
                
                // Slots
                data.selectedPlayers.forEachIndexed { index, playerStr ->
                     val num = playerStr.split(" ").firstOrNull() ?: "5"
                     params["slots[$index]"] = createPart(num)
                }
                
                // Lat/Lng
                params["latitude"] = createPart(data.locationLatitude?.toString() ?: "46.14") 
                params["longitude"] = createPart(data.locationLongitude?.toString() ?: "40.55")

                // Retained IDs (Existing images to keep)
                val existingImages = _mediaItems.value.filter { it.remoteUrl != null && it.tempPath == null }
                if (existingImages.isEmpty()) {
                    params["retained_id[0]"] = createPart("0")
                } else {
                    existingImages.forEachIndexed { index, item ->
                        params["retained_id[$index]"] = createPart(item.id)
                    }
                }

                // Temp Files (New uploads)
                val newUploads = _mediaItems.value.mapNotNull { it.tempPath }
                newUploads.forEachIndexed { index, path ->
                    params["temp_files[$index]"] = createPart(path)
                }
                
                val result = if (_playgroundId.value == null) {
                    repository.createPlayground(token, params)
                } else {
                    repository.updatePlayground(token, _playgroundId.value!!, params)
                }
                
                if (result is Result.Success) {
                    _submissionState.value = Result.Success(Unit)
                } else if (result is Result.Error) {
                    _submissionState.value = Result.Error(result.exception)
                }
            } catch (e: Exception) {
                _submissionState.value = Result.Error(e)
            }
        }
    }
}
