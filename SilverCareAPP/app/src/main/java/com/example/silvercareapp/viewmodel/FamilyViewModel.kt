package com.example.silvercareapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.silvercareapp.data.model.FamilyAlertSettingsRequest
import com.example.silvercareapp.data.model.FamilyMember
import com.example.silvercareapp.data.model.FamilyOverviewItem
import com.example.silvercareapp.data.repository.FamilyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FamilyViewModel : ViewModel() {

    private val repository = FamilyRepository()

    private val _familyMembers = MutableStateFlow<List<FamilyMember>>(emptyList())
    val familyMembers: StateFlow<List<FamilyMember>> = _familyMembers

    private val _overview = MutableStateFlow<List<FamilyOverviewItem>>(emptyList())
    val overview: StateFlow<List<FamilyOverviewItem>> = _overview

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun loadFamilyMembers() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.getFamilyMembers()
                .onSuccess {
                    _familyMembers.value = it
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun addFamilyMember(elderPhone: String, relationName: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.addFamilyMember(elderPhone, relationName)
                .onSuccess {
                    _addSuccess.value = true
                    loadFamilyMembers()
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    private val _addSuccess = MutableStateFlow(false)
    val addSuccess: StateFlow<Boolean> = _addSuccess

    fun resetAddSuccess() {
        _addSuccess.value = false
    }

    fun clearError() {
        _error.value = null
        _errorMessage.value = null
    }

    fun loadOverview() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.getOverview()
                .onSuccess {
                    _overview.value = it
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun updateAlertSettings(id: Long, request: FamilyAlertSettingsRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.updateAlertSettings(id, request)
                .onSuccess { updated ->
                    _familyMembers.value = _familyMembers.value.map { if (it.id == updated.id) updated else it }
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun removeFamilyMember(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.removeFamilyMember(id)
                .onSuccess {
                    loadFamilyMembers()
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }
}
