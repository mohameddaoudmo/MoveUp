package com.moveup.semicolonltd.presentation.sport_selection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.moveup.semicolonltd.domain.model.Category
import com.moveup.semicolonltd.domain.repository.CategoryRepository
import com.moveup.semicolonltd.core.util.Resource

@HiltViewModel
class PickSportViewModel @Inject constructor(
    private val userPreferencesManager: UserPreferencesManager,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _selectedSport = MutableStateFlow("")
    val selectedSport: StateFlow<String> = _selectedSport.asStateFlow()

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        // Load saved sport selection
        viewModelScope.launch {
            userPreferencesManager.selectedSport.collect { sport ->
                _selectedSport.value = sport
            }
        }
        fetchCategories()
    }

    private fun fetchCategories() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                when (val result = categoryRepository.getCategories()) {
                    is Resource.Success -> {
                        _categories.value = result.data ?: emptyList()
                        _error.value = null
                    }
                    is Resource.Error -> {
                        _error.value = result.message
                    }
                    is Resource.Loading -> {
                        _isLoading.value = true
                    }
                }
            } catch (e: Exception) {
                _error.value = e.localizedMessage
            } finally {
                _isLoading.value = false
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
