package com.example.silvercareapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.silvercareapp.data.model.Alert
import com.example.silvercareapp.data.remote.SseManager
import com.example.silvercareapp.data.repository.AlertRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AlertViewModel : ViewModel() {

    private val repository = AlertRepository()

    private val _alerts = MutableStateFlow<List<Alert>>(emptyList())
    val alerts: StateFlow<List<Alert>> = _alerts

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _sseConnected = MutableStateFlow(false)
    val sseConnected: StateFlow<Boolean> = _sseConnected

    /**
     * 订阅 SSE 实时推送，将新告警插入列表、将状态变更（已读/已处理）同步到对应条目。
     * 幂等：重复调用只建立一次收集协程。
     */
    fun connectSse() {
        if (_sseConnected.value) return
        _sseConnected.value = true
        viewModelScope.launch {
            SseManager.events.collect { event ->
                val incoming = event.alert
                if (incoming.id == 0L) return@collect
                val current = _alerts.value.toMutableList()
                val idx = current.indexOfFirst { it.id == incoming.id }
                when (event.type) {
                    "alert" -> {
                        if (idx >= 0) current[idx] = incoming else current.add(0, incoming)
                        _alerts.value = current
                    }
                    "alert-update" -> {
                        if (idx >= 0) current[idx] = incoming
                        _alerts.value = current
                    }
                }
            }
        }
    }

    fun loadAlerts() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.getAlerts()
                .onSuccess {
                    _alerts.value = it
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun markAlertRead(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.markAlertRead(id)
                .onSuccess {
                    loadAlerts()
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun markAlertHandled(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.markAlertHandled(id)
                .onSuccess {
                    loadAlerts()
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun createAlert(
        elderUserId: Long,
        childUserId: Long?,
        alertType: String,
        title: String,
        content: String?
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.createAlert(elderUserId, childUserId, alertType, title, content)
                .onSuccess {
                    loadAlerts()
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
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            val unreadAlerts = _alerts.value.filter { !it.isRead }
            var hasError = false
            for (alert in unreadAlerts) {
                repository.markAlertRead(alert.id)
                    .onFailure { hasError = true; _error.value = it.message; _errorMessage.value = it.message }
            }
            if (!hasError) {
                loadAlerts()
            }
            _isLoading.value = false
        }
    }

    fun clearError() {
        _error.value = null
        _errorMessage.value = null
    }
}
