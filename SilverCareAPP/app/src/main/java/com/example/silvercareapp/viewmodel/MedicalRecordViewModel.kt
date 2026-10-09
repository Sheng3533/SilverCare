package com.example.silvercareapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.silvercareapp.data.model.MedicalRecord
import com.example.silvercareapp.data.model.MedicalRecordRequest
import com.example.silvercareapp.data.repository.MedicalRecordRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MedicalRecordViewModel : ViewModel() {

    private val repository = MedicalRecordRepository()

    private val _records = MutableStateFlow<List<MedicalRecord>>(emptyList())
    val records: StateFlow<List<MedicalRecord>> = _records

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess

    fun loadRecords(elderId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            repository.getRecords(elderId)
                .onSuccess { _records.value = it }
                .onFailure { _errorMessage.value = it.message }
            _isLoading.value = false
        }
    }

    fun createRecord(request: MedicalRecordRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            repository.createRecord(request)
                .onSuccess {
                    _saveSuccess.value = true
                    loadRecords(request.elderUserId)
                }
                .onFailure { _errorMessage.value = it.message }
            _isLoading.value = false
        }
    }

    fun updateRecord(id: Long, request: MedicalRecordRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            repository.updateRecord(id, request)
                .onSuccess {
                    _saveSuccess.value = true
                    loadRecords(request.elderUserId)
                }
                .onFailure { _errorMessage.value = it.message }
            _isLoading.value = false
        }
    }

    fun deleteRecord(id: Long, elderId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            repository.deleteRecord(id)
                .onSuccess { loadRecords(elderId) }
                .onFailure { _errorMessage.value = it.message }
            _isLoading.value = false
        }
    }

    fun resetSaveSuccess() {
        _saveSuccess.value = false
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
