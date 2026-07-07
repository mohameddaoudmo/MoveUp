package com.moveup.semicolonltd.presentation.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import org.koin.android.annotation.KoinViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@KoinViewModel
class LanguageViewModel constructor(
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {

    var selectedLanguage by mutableStateOf("English (US)")
        private set

    init {
        loadSavedLanguage()
    }

    private fun loadSavedLanguage() {
        viewModelScope.launch {
            val savedLanguageCode = userPreferencesManager.language.first()
            selectedLanguage = when (savedLanguageCode) {
                "ar" -> "Arabic"
                else -> "English (US)"
            }
        }
    }

    fun selectLanguage(language: String) {
        selectedLanguage = language
        val languageCode = when (language) {
            "Arabic" -> "ar"
            else -> "en"
        }
        
        viewModelScope.launch {
            // Save to DataStore
            userPreferencesManager.saveLanguage(languageCode)
            
            // Apply locale change KMP-safely
            com.moveup.semicolonltd.util.changeAppLanguage(languageCode)
        }
    }
}
