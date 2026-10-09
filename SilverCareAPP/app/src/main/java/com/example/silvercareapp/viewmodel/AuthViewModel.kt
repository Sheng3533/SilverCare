package com.example.silvercareapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.silvercareapp.data.api.RetrofitClient
import com.example.silvercareapp.data.model.ElderProfile
import com.example.silvercareapp.data.model.ElderProfileRequest
import com.example.silvercareapp.data.model.User
import com.example.silvercareapp.data.network.SessionManager
import com.example.silvercareapp.data.repository.AuthRepository
import com.example.silvercareapp.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()
    private val profileRepository = ProfileRepository()

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    private val _elderProfile = MutableStateFlow<ElderProfile?>(null)
    val elderProfile: StateFlow<ElderProfile?> = _elderProfile

    private val _profileUpdateSuccess = MutableStateFlow(false)
    val profileUpdateSuccess: StateFlow<Boolean> = _profileUpdateSuccess

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _loginSuccess = MutableStateFlow(false)
    val loginSuccess: StateFlow<Boolean> = _loginSuccess

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun setErrorMessage(message: String?) {
        _errorMessage.value = message
    }

    fun login(phone: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            _loginSuccess.value = false
            repository.login(phone, password)
                .onSuccess {
                    _user.value = it
                    _isLoggedIn.value = true
                    _loginSuccess.value = true
                    RetrofitClient.currentUserId = it.userId
                    SessionManager.saveSession(it.userId, it.phone, it.name, it.role)
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun register(
        phone: String,
        password: String,
        name: String,
        role: String,
        gender: String = "",
        age: String = "",
        height: String = "",
        weight: String = "",
        bloodType: String = "",
        medicalHistory: String = "",
        currentMedications: String = "",
        allergies: String = "",
        emergencyContactName: String = "",
        emergencyContactPhone: String = "",
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.register(
                phone, password, name, role,
                gender, age, height, weight, bloodType,
                medicalHistory, currentMedications, allergies,
                emergencyContactName, emergencyContactPhone,
            )
                .onSuccess {
                    _user.value = it
                    _isLoggedIn.value = true
                    RetrofitClient.currentUserId = it.userId
                    SessionManager.saveSession(it.userId, it.phone, it.name, it.role)
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun getCurrentUser() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            repository.getCurrentUser()
                .onSuccess {
                    _user.value = it
                    _isLoggedIn.value = true
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                    _isLoggedIn.value = false
                }
            _isLoading.value = false
        }
    }

    fun logout() {
        _user.value = null
        _isLoggedIn.value = false
        _loginSuccess.value = false
        _error.value = null
        RetrofitClient.currentUserId = -1
        SessionManager.clearSession()
    }

    fun restoreSession() {
        if (SessionManager.isSessionValid()) {
            val userId = SessionManager.getUserId()
            val phone = SessionManager.getPhone()
            val name = SessionManager.getName()
            val role = SessionManager.getRole()
            if (userId != null && phone != null && name != null && role != null) {
                _user.value = User(
                    id = userId,
                    userId = userId,
                    phone = phone,
                    name = name,
                    role = role,
                    avatar = null,
                    token = null
                )
                _isLoggedIn.value = true
                RetrofitClient.currentUserId = userId
            }
        }
    }

    fun consumeLoginSuccess() {
        _loginSuccess.value = false
    }

    private val _updateSuccess = MutableStateFlow(false)
    val updateSuccess: StateFlow<Boolean> = _updateSuccess

    fun updateUser(name: String, phone: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            _updateSuccess.value = false
            val userId = _user.value?.userId ?: return@launch
            repository.updateUser(userId, name, phone)
                .onSuccess {
                    _user.value = it
                    _updateSuccess.value = true
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun resetUpdateSuccess() {
        _updateSuccess.value = false
    }

    fun loadElderProfile(userId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            profileRepository.getElderProfile(userId)
                .onSuccess {
                    _elderProfile.value = it
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun updateElderProfile(request: ElderProfileRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            _profileUpdateSuccess.value = false
            val userId = _user.value?.userId ?: return@launch
            profileRepository.updateElderProfile(userId, request)
                .onSuccess {
                    _elderProfile.value = it
                    _profileUpdateSuccess.value = true
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun resetProfileUpdateSuccess() {
        _profileUpdateSuccess.value = false
    }
}
