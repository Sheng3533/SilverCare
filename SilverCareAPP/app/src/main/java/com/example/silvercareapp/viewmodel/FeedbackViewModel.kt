package com.example.silvercareapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.silvercareapp.data.model.Feedback
import com.example.silvercareapp.data.repository.FeedbackRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FeedbackViewModel : ViewModel() {

    private val repository = FeedbackRepository()

    private val _feedbacks = MutableStateFlow<List<Feedback>>(emptyList())
    val feedbacks: StateFlow<List<Feedback>> = _feedbacks

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting

    private val _submitSuccess = MutableStateFlow(false)
    val submitSuccess: StateFlow<Boolean> = _submitSuccess

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun loadMyFeedbacks() {
        viewModelScope.launch {
            repository.getMyFeedbacks()
                .onSuccess { _feedbacks.value = it }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
        }
    }

    fun submitFeedback(content: String, contact: String? = null) {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) {
            _error.value = "请输入反馈内容"
            _errorMessage.value = "请输入反馈内容"
            return
        }
        viewModelScope.launch {
            _isSubmitting.value = true
            _error.value = null
            _errorMessage.value = null
            repository.submitFeedback(trimmed, contact?.trim()?.takeIf { it.isNotEmpty() })
                .onSuccess {
                    _submitSuccess.value = true
                    _feedbacks.value = listOf(it) + _feedbacks.value
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isSubmitting.value = false
        }
    }

    fun resetSubmitSuccess() {
        _submitSuccess.value = false
    }

    fun clearError() {
        _error.value = null
        _errorMessage.value = null
    }
}
