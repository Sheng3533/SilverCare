package com.example.silvercareapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.silvercareapp.data.model.HealthData
import com.example.silvercareapp.data.model.WeeklyReport
import com.example.silvercareapp.data.repository.HealthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HealthViewModel : ViewModel() {

    private val repository = HealthRepository()

    private val _latestHealth = MutableStateFlow<HealthData?>(null)
    val latestHealth: StateFlow<HealthData?> = _latestHealth

    private val _healthHistory = MutableStateFlow<List<HealthData>>(emptyList())
    val healthHistory: StateFlow<List<HealthData>> = _healthHistory

    /** 健康周报（后端按自然周聚合） */
    private val _weeklyReport = MutableStateFlow<WeeklyReport?>(null)
    val weeklyReport: StateFlow<WeeklyReport?> = _weeklyReport

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun loadLatestHealth(elderId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.getLatestHealth(elderId)
                .onSuccess {
                    _latestHealth.value = it
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun loadHealthHistory(elderId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.getHealthHistory(elderId)
                .onSuccess {
                    _healthHistory.value = it
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun loadWeeklyReport(elderId: Long) {
        viewModelScope.launch {
            repository.getWeeklyReport(elderId)
                .onSuccess { _weeklyReport.value = it }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
        }
    }

    fun recordHealth(
        elderUserId: Long,
        heartRate: Int?,
        steps: Int?,
        bloodOxygen: Int?,
        sleepHours: Double?,
        bloodPressureHigh: Int? = null,
        bloodPressureLow: Int? = null,
        bloodGlucose: Double? = null
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.recordHealth(
                elderUserId,
                heartRate,
                steps,
                bloodOxygen,
                sleepHours,
                bloodPressureHigh,
                bloodPressureLow,
                bloodGlucose
            )
                .onSuccess {
                    _latestHealth.value = it
                    loadHealthHistory(elderUserId)
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun clearError() {
        _error.value = null
        _errorMessage.value = null
    }
}
