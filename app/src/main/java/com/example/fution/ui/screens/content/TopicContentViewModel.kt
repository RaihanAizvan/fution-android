package com.example.fution.ui.screens.content

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fution.network.NetworkModule
import com.example.fution.network.models.SubjectWithTopics
import com.example.fution.network.models.TopicContentResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface TopicContentUiState {
    object Loading : TopicContentUiState
    data class Success(val content: TopicContentResponse) : TopicContentUiState
    data class Error(val message: String) : TopicContentUiState
}

class TopicContentViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<TopicContentUiState>(TopicContentUiState.Loading)
    val uiState: StateFlow<TopicContentUiState> = _uiState.asStateFlow()

    private val _subjectTopics = MutableStateFlow<SubjectWithTopics?>(null)
    val subjectTopics: StateFlow<SubjectWithTopics?> = _subjectTopics.asStateFlow()

    fun loadContent(topicSlug: String) {
        viewModelScope.launch {
            _uiState.value = TopicContentUiState.Loading
            try {
                val result = NetworkModule.apiService.getTopicContent(topicSlug)
                _uiState.value = TopicContentUiState.Success(result)
            } catch (e: Exception) {
                _uiState.value = TopicContentUiState.Error(e.message ?: "Failed to load topic content")
            }
        }
    }

    fun loadSubjectTopics(subjectSlug: String) {
        viewModelScope.launch {
            try {
                _subjectTopics.value = NetworkModule.apiService.getSubjectTopics(subjectSlug)
            } catch (_: Exception) {
                _subjectTopics.value = null
            }
        }
    }
}
