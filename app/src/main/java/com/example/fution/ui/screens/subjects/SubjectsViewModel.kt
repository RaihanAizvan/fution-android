package com.example.fution.ui.screens.subjects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fution.network.NetworkModule
import com.example.fution.network.models.Subject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SubjectsUiState {
    object Loading : SubjectsUiState()
    data class Success(val subjects: List<Subject>) : SubjectsUiState()
    data class Error(val message: String) : SubjectsUiState()
}

class SubjectsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<SubjectsUiState>(SubjectsUiState.Loading)
    val uiState: StateFlow<SubjectsUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var allSubjects: List<Subject> = emptyList()

    init {
        loadSubjects()
    }

    fun loadSubjects() {
        viewModelScope.launch {
            _uiState.value = SubjectsUiState.Loading
            try {
                // Fetching from the network
                val subjects = NetworkModule.apiService.getSubjects()
                allSubjects = subjects.filter { it.isActive }.sortedBy { it.orderIndex }
                filterSubjects(_searchQuery.value)
            } catch (e: Exception) {
                _uiState.value = SubjectsUiState.Error(e.message ?: "An unknown error occurred")
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        filterSubjects(query)
    }

    private fun filterSubjects(query: String) {
        if (query.isBlank()) {
            _uiState.value = SubjectsUiState.Success(allSubjects)
            return
        }

        val filteredList = allSubjects.filter { subject ->
            subject.title.contains(query, ignoreCase = true) ||
            subject.slug.contains(query, ignoreCase = true)
        }
        _uiState.value = SubjectsUiState.Success(filteredList)
    }
}
