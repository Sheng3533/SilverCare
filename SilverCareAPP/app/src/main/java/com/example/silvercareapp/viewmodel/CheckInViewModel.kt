package com.example.silvercareapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.silvercareapp.data.model.CheckInStatus
import com.example.silvercareapp.data.repository.CheckInRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CheckInViewModel : ViewModel() {

    private val repository = CheckInRepository()

    private val _today = MutableStateFlow<CheckInStatus?>(null)
    val today: StateFlow<CheckInStatus?> = _today

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _checkInSuccess = MutableStateFlow(false)
    val checkInSuccess: StateFlow<Boolean> = _checkInSuccess

    /** 老人端：加载自己的今日打卡状态 */
    fun loadMyToday() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            repository.getMyToday()
                .onSuccess { _today.value = it }
                .onFailure { _errorMessage.value = it.message }
            _isLoading.value = false
        }
    }

    /** 子女端：加载指定老人的今日打卡状态 */
    fun loadToday(userId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            repository.getToday(userId)
                .onSuccess { _today.value = it }
                .onFailure { _errorMessage.value = it.message }
            _isLoading.value = false
        }
    }

    /** 一键报平安 */
    fun checkIn(note: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            repository.checkIn(note)
                .onSuccess {
                    _today.value = it
                    _checkInSuccess.value = true
                }
                .onFailure { _errorMessage.value = it.message }
            _isLoading.value = false
        }
    }

    fun resetCheckInSuccess() {
        _checkInSuccess.value = false
    }
}
