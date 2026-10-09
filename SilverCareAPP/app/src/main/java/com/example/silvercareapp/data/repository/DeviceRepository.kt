package com.example.silvercareapp.data.repository

import com.example.silvercareapp.data.api.RetrofitClient
import com.example.silvercareapp.data.model.Device
import com.example.silvercareapp.data.model.DeviceRequest
import com.example.silvercareapp.data.model.DeviceSettingsRequest
import com.example.silvercareapp.data.model.DeviceStatusRequest
import com.example.silvercareapp.data.model.FirmwareInfo
import com.example.silvercareapp.data.model.HealthData
import com.example.silvercareapp.data.model.HealthDataRequest
import com.example.silvercareapp.data.model.LocationRequest

class DeviceRepository {

    suspend fun getDevices(elderId: Long? = null): Result<List<Device>> {
        return try {
            val response = RetrofitClient.api.getDevices(elderId)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getDevice(id: Long): Result<Device> {
        return try {
            val response = RetrofitClient.api.getDevice(id)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun bindDevice(
        elderUserId: Long,
        deviceName: String,
        deviceSn: String,
        deviceType: String,
        batteryLevel: Int? = null,
        isOnline: Boolean? = null,
        firmwareVersion: String? = null
    ): Result<Device> {
        return try {
            val request = DeviceRequest(
                elderUserId = elderUserId,
                deviceName = deviceName,
                deviceSn = deviceSn,
                deviceType = deviceType,
                batteryLevel = batteryLevel,
                isOnline = isOnline,
                firmwareVersion = firmwareVersion
            )
            val response = RetrofitClient.api.bindDevice(request)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun unbindDevice(id: Long): Result<Unit> {
        return try {
            val response = RetrofitClient.api.unbindDevice(id)
            if (response.code == 200) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun replaceDevice(
        oldDeviceId: Long,
        deviceName: String,
        deviceSn: String,
        deviceType: String,
        batteryLevel: Int? = null,
        isOnline: Boolean? = null,
        firmwareVersion: String? = null
    ): Result<Device> {
        return try {
            val request = DeviceRequest(
                elderUserId = 0,
                deviceName = deviceName,
                deviceSn = deviceSn,
                deviceType = deviceType,
                batteryLevel = batteryLevel,
                isOnline = isOnline,
                firmwareVersion = firmwareVersion
            )
            val response = RetrofitClient.api.replaceDevice(oldDeviceId, request)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun checkFirmware(id: Long): Result<FirmwareInfo> {
        return try {
            val response = RetrofitClient.api.checkFirmware(id)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateFirmware(id: Long, version: String): Result<Device> {
        return try {
            val request = DeviceStatusRequest(firmwareVersion = version)
            val response = RetrofitClient.api.updateFirmware(id, request)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restartDevice(id: Long): Result<Unit> {
        return try {
            val response = RetrofitClient.api.restartDevice(id)
            if (response.code == 200) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateDeviceSettings(id: Long, request: DeviceSettingsRequest): Result<Device> {
        return try {
            val response = RetrofitClient.api.updateDeviceSettings(id, request)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun reportFall(id: Long): Result<Unit> {
        return try {
            val response = RetrofitClient.api.reportFall(id)
            if (response.code == 200) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateLocation(id: Long, latitude: Double, longitude: Double): Result<Device> {
        return try {
            val response = RetrofitClient.api.updateLocation(id, LocationRequest(latitude, longitude))
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** 模拟手环上报一帧健康数据（deviceId 由后端解析归属老人） */
    suspend fun deviceReport(deviceId: Long, request: HealthDataRequest): Result<HealthData> {
        return try {
            val response = RetrofitClient.api.deviceReport(deviceId, request)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
