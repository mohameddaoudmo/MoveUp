package com.moveup.semicolonltd.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InfoViewModel @Inject constructor(
    private val repository: SettingsRepository
) : ViewModel() {

    private val _contentState = MutableStateFlow<InfoContentState>(InfoContentState.Loading)
    val contentState = _contentState.asStateFlow()

    fun loadContent(pageType: String) {
        viewModelScope.launch {
            _contentState.value = InfoContentState.Loading
            val result = when (pageType.lowercase()) {
                "policy" -> repository.getPolicy()
                "terms" -> repository.getTerms()
                "about" -> repository.getAbout()
                else -> Resource.Error("Unknown page type")
            }

            when (result) {
                is Resource.Success -> {
                    val pageData = result.data?.data?.page ?: result.data?.data?.data
                    if (pageData != null) {
                        _contentState.value = InfoContentState.Success(
                            title = pageData.title,
                            content = pageData.content,
                            image = pageData.image
                        )
                    } else {
                        _contentState.value = InfoContentState.Error("No data available")
                    }
                }
                is Resource.Error -> {
                    _contentState.value = InfoContentState.Error(result.message ?: "Failed to load content")
                }
                is Resource.Loading -> {
                    _contentState.value = InfoContentState.Loading
                }
            }
        }
    }
}

sealed class InfoContentState {
    object Loading : InfoContentState()
    data class Success(val title: String, val content: String, val image: String) : InfoContentState()
    data class Error(val message: String) : InfoContentState()
}
