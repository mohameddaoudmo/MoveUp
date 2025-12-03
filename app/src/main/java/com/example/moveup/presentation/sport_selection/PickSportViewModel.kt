package com.example.moveup.presentation.sport_selection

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
class PickSportViewModel @Inject constructor(
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {

    private val _selectedSport = MutableStateFlow("")
    val selectedSport: StateFlow<String> = _selectedSport.asStateFlow()

    init {
        // Load saved sport selection
        viewModelScope.launch {
            userPreferencesManager.selectedSport.collect { sport ->
                _selectedSport.value = sport
            }
        }
    }

    fun selectSport(sportId: String) {
        _selectedSport.value = sportId
        // Save to DataStore
        viewModelScope.launch {
            userPreferencesManager.saveSelectedSport(sportId)
        }
    }
}
