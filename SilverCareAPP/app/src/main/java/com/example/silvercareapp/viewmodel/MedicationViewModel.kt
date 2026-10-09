package com.example.silvercareapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.silvercareapp.data.model.AdherenceStats
import com.example.silvercareapp.data.model.Medication
import com.example.silvercareapp.data.model.MedicationLog
import com.example.silvercareapp.data.model.MedicationRequest
import com.example.silvercareapp.data.repository.MedicationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MedicationViewModel : ViewModel() {

    private val repository = MedicationRepository()

    private val _medications = MutableStateFlow<List<Medication>>(emptyList())
    val medications: StateFlow<List<Medication>> = _medications

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _addSuccess = MutableStateFlow(false)
    val addSuccess: StateFlow<Boolean> = _addSuccess

    private val _updateSuccess = MutableStateFlow(false)
    val updateSuccess: StateFlow<Boolean> = _updateSuccess

    /** 今日服药打卡记录 */
    private val _todayLogs = MutableStateFlow<List<MedicationLog>>(emptyList())
    val todayLogs: StateFlow<List<MedicationLog>> = _todayLogs

    /** 用药依从率统计（近 N 天） */
    private val _adherence = MutableStateFlow<AdherenceStats?>(null)
    val adherence: StateFlow<AdherenceStats?> = _adherence

    fun loadMedications(userId: Long?) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.getMedications(userId)
                .onSuccess {
                    _medications.value = it
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun addMedication(request: MedicationRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.addMedication(request)
                .onSuccess {
                    _addSuccess.value = true
                    loadMedications(request.userId)
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun deleteMedication(id: Long, userId: Long?) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.deleteMedication(id)
                .onSuccess {
                    loadMedications(userId)
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun updateMedication(id: Long, request: MedicationRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            _updateSuccess.value = false
            repository.updateMedication(id, request)
                .onSuccess {
                    _updateSuccess.value = true
                    loadMedications(request.userId)
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun loadTodayLogs(userId: Long?) {
        viewModelScope.launch {
            repository.getTodayLogs(userId)
                .onSuccess { _todayLogs.value = it }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
        }
    }

    fun loadAdherence(userId: Long?, days: Int = 7) {
        viewModelScope.launch {
            repository.getAdherence(userId, days)
                .onSuccess { _adherence.value = it }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
        }
    }

    /** 服药打卡：TAKEN 已服 / MISSED 漏服 */
    fun logDose(userId: Long?, medicationId: Long, status: String) {
        viewModelScope.launch {
            repository.logDose(medicationId, status)
                .onSuccess {
                    loadTodayLogs(userId)
                    loadAdherence(userId)
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
        }
    }

    fun resetAddSuccess() {
        _addSuccess.value = false
    }

    fun resetUpdateSuccess() {
        _updateSuccess.value = false
    }

    fun clearError() {
        _error.value = null
        _errorMessage.value = null
    }
}
