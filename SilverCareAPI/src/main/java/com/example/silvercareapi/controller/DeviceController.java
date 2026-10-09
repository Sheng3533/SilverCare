package com.example.silvercareapi.controller;

import com.example.silvercareapi.dto.ApiResponse;
import com.example.silvercareapi.dto.DeviceRequest;
import com.example.silvercareapi.dto.DeviceSettingsRequest;
import com.example.silvercareapi.dto.DeviceStatusRequest;
import com.example.silvercareapi.dto.FirmwareInfoResponse;
import com.example.silvercareapi.dto.LocationRequest;
import com.example.silvercareapi.entity.Device;
import com.example.silvercareapi.service.DeviceService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @GetMapping
    public ApiResponse<List<Device>> getDevices(@RequestParam(required = false) Long elderId) {
        return ApiResponse.success(deviceService.getDevices(elderId));
    }

    @GetMapping("/{id}")
    public ApiResponse<Device> getDevice(@PathVariable Long id) {
        return ApiResponse.success(deviceService.getDevice(id));
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Device> updateDeviceStatus(@PathVariable Long id, @RequestBody DeviceStatusRequest request) {
        return ApiResponse.success(deviceService.updateDeviceStatus(id, request));
    }

    @PostMapping
    public ApiResponse<Device> bindDevice(@Valid @RequestBody DeviceRequest request) {
        return ApiResponse.success(deviceService.bindDevice(request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> unbindDevice(@PathVariable Long id) {
        deviceService.unbindDevice(id);
        return ApiResponse.success();
    }

    @PutMapping("/{id}/replace")
    public ApiResponse<Device> replaceDevice(@PathVariable Long id, @Valid @RequestBody DeviceRequest request) {
        return ApiResponse.success(deviceService.replaceDevice(id, request));
    }

    @GetMapping("/{id}/firmware")
    public ApiResponse<FirmwareInfoResponse> checkFirmware(@PathVariable Long id) {
        return ApiResponse.success(deviceService.checkFirmware(id));
    }

    @PutMapping("/{id}/firmware")
    public ApiResponse<Device> updateFirmware(@PathVariable Long id, @RequestBody DeviceStatusRequest request) {
        return ApiResponse.success(deviceService.updateFirmware(id, request.getFirmwareVersion()));
    }

    @PostMapping("/{id}/restart")
    public ApiResponse<Void> restartDevice(@PathVariable Long id) {
        deviceService.restartDevice(id);
        return ApiResponse.success();
    }

    @PutMapping("/{id}/settings")
    public ApiResponse<Device> updateDeviceSettings(@PathVariable Long id, @RequestBody DeviceSettingsRequest request) {
        return ApiResponse.success(deviceService.updateDeviceSettings(id, request));
    }

    /** 跌倒事件上报（由手环/设备网关调用） */
    @PostMapping("/{id}/fall")
    public ApiResponse<Void> reportFall(@PathVariable Long id) {
        deviceService.reportFall(id);
        return ApiResponse.success();
    }

    /** 位置上报（由手环 GPS 上报，自动触发电子围栏检测） */
    @PutMapping("/{id}/location")
    public ApiResponse<Device> updateLocation(@PathVariable Long id, @RequestBody LocationRequest request) {
        return ApiResponse.success(deviceService.updateLocation(id, request.getLatitude(), request.getLongitude()));
    }

    /** 离线巡检：为超时未上报的设备生成离线告警，返回本次新生成告警数（可由定时任务或手动触发） */
    @PostMapping("/offline/check")
    public ApiResponse<Integer> checkDeviceOffline(@RequestParam(defaultValue = "30") int thresholdMinutes) {
        return ApiResponse.success(deviceService.checkDeviceOffline(thresholdMinutes));
    }
}
