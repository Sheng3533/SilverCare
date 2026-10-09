package com.example.silvercareapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.silvercareapp.data.repository.AiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * 健康异常 AI 解读 ViewModel。
 * 管理解读结果、加载态与错误态，供健康详情页展示。
 */
class AiViewModel : ViewModel() {

    private val repository = AiRepository()

    private val _interpretation = MutableStateFlow<String?>(null)
    val interpretation: StateFlow<String?> = _interpretation

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun interpret(type: String?, content: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _interpretation.value = null
            repository.interpret(type, content)
                .onSuccess { _interpretation.value = it }
                .onFailure { _error.value = it.message ?: "AI 解读失败，请稍后重试" }
            _isLoading.value = false
        }
    }

    fun clear() {
        _interpretation.value = null
        _error.value = null
        _isLoading.value = false
    }
}
