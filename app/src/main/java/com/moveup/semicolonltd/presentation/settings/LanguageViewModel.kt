package com.moveup.semicolonltd.presentation.settings

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class LanguageViewModel @Inject constructor(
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

    fun selectLanguage(language: String, context: Context) {
        selectedLanguage = language
        val languageCode = when (language) {
            "Arabic" -> "ar"
            else -> "en"
        }
        
        viewModelScope.launch {
            // Save to DataStore
            userPreferencesManager.saveLanguage(languageCode)
            
            // Apply locale change
            setLocale(context, languageCode)
        }
    }

    private fun setLocale(context: Context, languageCode: String) {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)

        val resources = context.resources
        val configuration = Configuration(resources.configuration)
        configuration.setLocale(locale)

        @Suppress("DEPRECATION")
        resources.updateConfiguration(configuration, resources.displayMetrics)

        // Recreate activity to apply changes
        context.findActivity()?.recreate()
    }

    private fun Context.findActivity(): Activity? {
        var context = this
        while (context is ContextWrapper) {
            if (context is Activity) return context
            context = context.baseContext
        }
        return null
    }
}
