package com.example.fution.ui.screens.topics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fution.network.NetworkModule
import com.example.fution.network.models.SubjectWithTopics
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface TopicsUiState {
    object Loading : TopicsUiState
    data class Success(val subject: SubjectWithTopics) : TopicsUiState
    data class Error(val message: String) : TopicsUiState
}

class TopicsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<TopicsUiState>(TopicsUiState.Loading)
    val uiState: StateFlow<TopicsUiState> = _uiState.asStateFlow()

    fun loadTopics(subjectSlug: String) {
        viewModelScope.launch {
            _uiState.value = TopicsUiState.Loading
            try {
                val result = NetworkModule.apiService.getSubjectTopics(subjectSlug)
                _uiState.value = TopicsUiState.Success(result)
            } catch (e: Exception) {
                _uiState.value = TopicsUiState.Error(e.message ?: "Failed to load topics")
            }
        }
    }
}
