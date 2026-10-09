package com.example.silvercareapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.silvercareapp.data.model.Message
import com.example.silvercareapp.data.repository.MessageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MessageViewModel : ViewModel() {

    private val repository = MessageRepository()

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun loadMessages() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.getMessages()
                .onSuccess {
                    _messages.value = it
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun markAllRead() {
        viewModelScope.launch {
            _messages.value = _messages.value.map { it.copy(isRead = true) }
            _messages.value.forEach { msg ->
                repository.markMessageRead(msg.id)
            }
        }
    }

    fun sendMessage(toUserId: Long, content: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.sendMessage(toUserId, content)
                .onSuccess {
                    loadMessages()
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun markMessageRead(messageId: Long) {
        viewModelScope.launch {
            _error.value = null
            _errorMessage.value = null
            repository.markMessageRead(messageId)
                .onSuccess {
                    // 标记成功后刷新消息列表
                    loadMessages()
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
        }
    }

    fun clearError() {
        _error.value = null
        _errorMessage.value = null
    }
}
