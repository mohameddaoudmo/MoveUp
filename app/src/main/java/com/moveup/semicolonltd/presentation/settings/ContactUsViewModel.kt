package com.moveup.semicolonltd.presentation.settings

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.data.remote.dto.ContactUsRequestDto
import com.moveup.semicolonltd.domain.repository.ContactRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactUsViewModel @Inject constructor(
    private val contactRepository: ContactRepository,
    private val settingsRepository: com.moveup.semicolonltd.domain.repository.SettingsRepository
) : ViewModel() {

    private val _state = mutableStateOf<ContactUsState>(ContactUsState())
    val state: State<ContactUsState> = _state

    init {
        fetchSettings()
    }

    private fun fetchSettings() {
        viewModelScope.launch {
            when (val result = settingsRepository.getSettings()) {
                is Resource.Success -> {
                    val settings = result.data?.data?.data ?: emptyList()
                    val socialLinks = settings.filter { 
                        it.type == "contacts" || it.key == "email" || it.key == "phone" || it.key == "map_key" // map_key used as placeholder for address or similar if needed
                    }.map { setting ->
                        SocialMediaLink(
                            id = setting.id,
                            key = setting.key,
                            value = setting.value.toString(),
                            image = setting.image
                        )
                    }
                    // Extract specific contact info
                    val email = settings.find { it.key == "email" }?.value.toString()
                    val phone = settings.find { it.key == "phone" }?.value.toString()
                    val address = "Reizerstraat 45, Amsterdam" // Placeholder or fetch if available

                    _state.value = _state.value.copy(
                        socialLinks = socialLinks,
                        contactInfo = ContactInfo(email, phone, address)
                    )
                }
                is Resource.Error -> {
                    // Handle error silently or show message, for now we just keep default/empty
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun onEvent(event: ContactUsEvent) {
        when (event) {
            is ContactUsEvent.Submit -> {
                sendContactUs(event.name, event.email, event.message)
            }
            is ContactUsEvent.DismissSuccess -> {
                _state.value = _state.value.copy(successMessage = null)
            }
            is ContactUsEvent.DismissError -> {
                _state.value = _state.value.copy(error = null)
            }
        }
    }

    private fun sendContactUs(name: String, email: String, message: String) {
        if (name.isBlank() || email.isBlank() || message.isBlank()) {
            _state.value = _state.value.copy(error = "Please fill in all fields")
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, successMessage = null)
            
            val request = ContactUsRequestDto(name, email, message)
            
            when (val result = contactRepository.sendContactUs(request)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        successMessage = "Message sent successfully!"
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = result.message ?: "An unexpected error occurred"
                    )
                }
                is Resource.Loading -> {
                     _state.value = _state.value.copy(isLoading = true)
                }
            }
        }
    }
}

data class ContactUsState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val socialLinks: List<SocialMediaLink> = emptyList(),
    val contactInfo: ContactInfo = ContactInfo("", "", "")
)

data class SocialMediaLink(
    val id: Int,
    val key: String,
    val value: String,
    val image: String?
)

data class ContactInfo(
    val email: String,
    val phone: String,
    val address: String
)

sealed class ContactUsEvent {
    data class Submit(val name: String, val email: String, val message: String) : ContactUsEvent()
    object DismissSuccess : ContactUsEvent()
    object DismissError : ContactUsEvent()
}
