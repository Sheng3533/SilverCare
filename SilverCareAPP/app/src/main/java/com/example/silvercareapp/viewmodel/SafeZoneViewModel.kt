package com.example.silvercareapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.silvercareapp.data.model.SafeZone
import com.example.silvercareapp.data.model.SafeZoneRequest
import com.example.silvercareapp.data.repository.SafeZoneRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SafeZoneViewModel : ViewModel() {

    private val repository = SafeZoneRepository()

    private val _safeZones = MutableStateFlow<List<SafeZone>>(emptyList())
    val safeZones: StateFlow<List<SafeZone>> = _safeZones

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess

    private val _deleteSuccess = MutableStateFlow(false)
    val deleteSuccess: StateFlow<Boolean> = _deleteSuccess

    fun loadSafeZones(elderId: Long?) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.getSafeZones(elderId)
                .onSuccess { _safeZones.value = it }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun addSafeZone(request: SafeZoneRequest, elderId: Long?) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            _saveSuccess.value = false
            repository.addSafeZone(request)
                .onSuccess {
                    _saveSuccess.value = true
                    loadSafeZones(elderId)
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun updateSafeZone(id: Long, request: SafeZoneRequest, elderId: Long?) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            _saveSuccess.value = false
            repository.updateSafeZone(id, request)
                .onSuccess {
                    _saveSuccess.value = true
                    loadSafeZones(elderId)
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun deleteSafeZone(id: Long, elderId: Long?) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            _deleteSuccess.value = false
            repository.deleteSafeZone(id)
                .onSuccess {
                    _deleteSuccess.value = true
                    loadSafeZones(elderId)
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun resetSaveSuccess() { _saveSuccess.value = false }
    fun resetDeleteSuccess() { _deleteSuccess.value = false }
    fun clearError() {
        _error.value = null
        _errorMessage.value = null
    }
}
