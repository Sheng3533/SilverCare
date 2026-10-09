package com.example.silvercareapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.silvercareapp.data.model.Device
import com.example.silvercareapp.data.model.DeviceSettingsRequest
import com.example.silvercareapp.data.model.FirmwareInfo
import com.example.silvercareapp.data.model.HealthDataRequest
import com.example.silvercareapp.data.repository.DeviceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DeviceViewModel : ViewModel() {

    private val repository = DeviceRepository()

    private val _devices = MutableStateFlow<List<Device>>(emptyList())
    val devices: StateFlow<List<Device>> = _devices

    private val _selectedDevice = MutableStateFlow<Device?>(null)
    val selectedDevice: StateFlow<Device?> = _selectedDevice

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun loadDevices(elderId: Long? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.getDevices(elderId)
                .onSuccess {
                    _devices.value = it
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun loadDevice(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.getDevice(id)
                .onSuccess {
                    _selectedDevice.value = it
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    private val _bindSuccess = MutableStateFlow(false)
    val bindSuccess: StateFlow<Boolean> = _bindSuccess

    fun bindDevice(elderUserId: Long, deviceName: String, deviceSn: String, deviceType: String = "手环", batteryLevel: Int? = null, isOnline: Boolean? = null, firmwareVersion: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            _bindSuccess.value = false
            repository.bindDevice(elderUserId, deviceName, deviceSn, deviceType, batteryLevel, isOnline, firmwareVersion)
                .onSuccess {
                    _bindSuccess.value = true
                    loadDevices(elderUserId)
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun resetBindSuccess() {
        _bindSuccess.value = false
    }

    private val _unbindSuccess = MutableStateFlow(false)
    val unbindSuccess: StateFlow<Boolean> = _unbindSuccess

    fun unbindDevice(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.unbindDevice(id)
                .onSuccess {
                    _unbindSuccess.value = true
                    loadDevices()
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun resetUnbindSuccess() {
        _unbindSuccess.value = false
    }

    fun clearError() {
        _error.value = null
        _errorMessage.value = null
    }

    private val _replaceSuccess = MutableStateFlow(false)
    val replaceSuccess: StateFlow<Boolean> = _replaceSuccess

    fun replaceDevice(oldDeviceId: Long, deviceName: String, deviceSn: String, deviceType: String = "手环", batteryLevel: Int? = null, isOnline: Boolean? = null, firmwareVersion: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            _replaceSuccess.value = false
            repository.replaceDevice(oldDeviceId, deviceName, deviceSn, deviceType, batteryLevel, isOnline, firmwareVersion)
                .onSuccess {
                    _replaceSuccess.value = true
                    _selectedDevice.value = it
                }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun resetReplaceSuccess() {
        _replaceSuccess.value = false
    }

    private val _firmwareInfo = MutableStateFlow<FirmwareInfo?>(null)
    val firmwareInfo: StateFlow<FirmwareInfo?> = _firmwareInfo

    fun checkFirmware(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.checkFirmware(id)
                .onSuccess { _firmwareInfo.value = it }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun clearFirmwareInfo() {
        _firmwareInfo.value = null
    }

    fun updateFirmware(id: Long, version: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.updateFirmware(id, version)
                .onSuccess { _selectedDevice.value = it }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    private val _restartSuccess = MutableStateFlow(false)
    val restartSuccess: StateFlow<Boolean> = _restartSuccess

    fun restartDevice(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            _restartSuccess.value = false
            repository.restartDevice(id)
                .onSuccess { _restartSuccess.value = true }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun resetRestartSuccess() {
        _restartSuccess.value = false
    }

    fun updateDeviceSettings(id: Long, request: DeviceSettingsRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.updateDeviceSettings(id, request)
                .onSuccess { _selectedDevice.value = it }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    private val _fallReported = MutableStateFlow(false)
    val fallReported: StateFlow<Boolean> = _fallReported

    fun reportFall(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            _fallReported.value = false
            repository.reportFall(id)
                .onSuccess { _fallReported.value = true }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun resetFallReported() { _fallReported.value = false }

    fun reportLocation(id: Long, latitude: Double, longitude: Double) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            repository.updateLocation(id, latitude, longitude)
                .onSuccess { _selectedDevice.value = it }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    private val _reportSuccess = MutableStateFlow(false)
    val reportSuccess: StateFlow<Boolean> = _reportSuccess

    /** 模拟手环上报一帧健康数据 */
    fun reportDeviceData(deviceId: Long, request: HealthDataRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _errorMessage.value = null
            _reportSuccess.value = false
            repository.deviceReport(deviceId, request)
                .onSuccess { _reportSuccess.value = true }
                .onFailure {
                    _error.value = it.message
                    _errorMessage.value = it.message
                }
            _isLoading.value = false
        }
    }

    fun resetReportSuccess() { _reportSuccess.value = false }
}
