package com.example.silvercareapi.service;

import com.example.silvercareapi.dto.DeviceRequest;
import com.example.silvercareapi.dto.DeviceSettingsRequest;
import com.example.silvercareapi.dto.DeviceStatusRequest;
import com.example.silvercareapi.dto.FirmwareInfoResponse;
import com.example.silvercareapi.entity.Alert;
import com.example.silvercareapi.entity.Device;
import com.example.silvercareapi.entity.SafeZone;
import com.example.silvercareapi.repository.AlertRepository;
import com.example.silvercareapi.repository.DeviceRepository;
import com.example.silvercareapi.repository.SafeZoneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final SafeZoneRepository safeZoneRepository;
    private final AlertRepository alertRepository;
    private final AlertService alertService;

    public DeviceService(DeviceRepository deviceRepository, SafeZoneRepository safeZoneRepository,
                         AlertRepository alertRepository, AlertService alertService) {
        this.deviceRepository = deviceRepository;
        this.safeZoneRepository = safeZoneRepository;
        this.alertRepository = alertRepository;
        this.alertService = alertService;
    }

    // 服务端固件最新版本（演示用，真实环境应从固件发布表读取）
    private static final String LATEST_FIRMWARE_VERSION = "v2.4.0";
    private static final String LATEST_FIRMWARE_SIZE = "25.6MB";
    private static final String LATEST_FIRMWARE_DATE = "2024-07-20";
    private static final String LATEST_FIRMWARE_DESC = "修复已知问题，优化心率监测精度";

    public List<Device> getDevices(Long elderUserId) {
        if (elderUserId != null) {
            return deviceRepository.findByElderUserId(elderUserId);
        }
        return deviceRepository.findAll();
    }

    public Device getDevice(Long id) {
        return deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("设备不存在"));
    }

    @Transactional
    public Device bindDevice(DeviceRequest request) {
        if (deviceRepository.findByDeviceSn(request.getDeviceSn()).isPresent()) {
            throw new RuntimeException("设备序列号已存在");
        }
        Device device = new Device();
        device.setElderUserId(request.getElderUserId());
        device.setDeviceName(request.getDeviceName());
        device.setDeviceSn(request.getDeviceSn());
        device.setDeviceType(request.getDeviceType());
        device.setBatteryLevel(request.getBatteryLevel());
        device.setIsOnline(request.getIsOnline());
        device.setFirmwareVersion(request.getFirmwareVersion());
        return deviceRepository.save(device);
    }

    @Transactional
    public void unbindDevice(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("设备不存在"));
        deviceRepository.delete(device);
    }

    @Transactional
    public Device updateDeviceStatus(Long id, DeviceStatusRequest request) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("设备不存在"));
        if (request.getBatteryLevel() != null) {
            device.setBatteryLevel(request.getBatteryLevel());
        }
        if (request.getIsOnline() != null) {
            device.setIsOnline(request.getIsOnline());
        }
        if (request.getFirmwareVersion() != null) {
            device.setFirmwareVersion(request.getFirmwareVersion());
        }
        device.setLastSeen(LocalDateTime.now());
        return deviceRepository.save(device);
    }

    @Transactional
    public Device replaceDevice(Long oldDeviceId, DeviceRequest request) {
        Device oldDevice = deviceRepository.findById(oldDeviceId)
                .orElseThrow(() -> new RuntimeException("旧设备不存在"));

        Long elderUserId = oldDevice.getElderUserId();

        if (deviceRepository.findByDeviceSn(request.getDeviceSn()).isPresent()) {
            throw new RuntimeException("设备序列号已存在");
        }

        deviceRepository.delete(oldDevice);

        Device newDevice = new Device();
        newDevice.setElderUserId(elderUserId);
        newDevice.setDeviceName(request.getDeviceName());
        newDevice.setDeviceSn(request.getDeviceSn());
        newDevice.setDeviceType(request.getDeviceType());
        newDevice.setBatteryLevel(request.getBatteryLevel());
        newDevice.setIsOnline(request.getIsOnline());
        newDevice.setFirmwareVersion(request.getFirmwareVersion());
        return deviceRepository.save(newDevice);
    }

    public FirmwareInfoResponse checkFirmware(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("设备不存在"));
        String current = device.getFirmwareVersion();

        FirmwareInfoResponse response = new FirmwareInfoResponse();
        response.setCurrentVersion(current == null || current.isBlank() ? "未知" : current);
        response.setLatestVersion(LATEST_FIRMWARE_VERSION);
        response.setUpdateSize(LATEST_FIRMWARE_SIZE);
        response.setReleaseDate(LATEST_FIRMWARE_DATE);
        response.setDescription(LATEST_FIRMWARE_DESC);
        response.setUpdateAvailable(current != null && !current.equals(LATEST_FIRMWARE_VERSION));
        return response;
    }

    @Transactional
    public Device updateFirmware(Long id, String version) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("设备不存在"));
        device.setFirmwareVersion(version);
        device.setLastSeen(LocalDateTime.now());
        return deviceRepository.save(device);
    }

    // 远程重启：演示环境无真实设备，此处作为指令下发（返回成功即代表指令已受理）。
    // 真实环境应向设备网关推送重启指令，并由设备心跳回填在线状态。
    public void restartDevice(Long id) {
        deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("设备不存在"));
    }

    @Transactional
    public Device updateDeviceSettings(Long id, DeviceSettingsRequest request) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("设备不存在"));
        if (request.getHeartRateMonitor() != null) device.setHeartRateMonitor(request.getHeartRateMonitor());
        if (request.getFallDetection() != null) device.setFallDetection(request.getFallDetection());
        if (request.getSleepMonitor() != null) device.setSleepMonitor(request.getSleepMonitor());
        if (request.getGpsLocation() != null) device.setGpsLocation(request.getGpsLocation());
        if (request.getSosCall() != null) device.setSosCall(request.getSosCall());
        if (request.getCallAlert() != null) device.setCallAlert(request.getCallAlert());
        if (request.getMedicationVibration() != null) device.setMedicationVibration(request.getMedicationVibration());
        if (request.getRaiseToWake() != null) device.setRaiseToWake(request.getRaiseToWake());
        if (request.getFallSensitivity() != null) device.setFallSensitivity(request.getFallSensitivity());
        return deviceRepository.save(device);
    }

    /** 跌倒事件上报（由手环/设备网关调用），为老人及家属生成 FALL 告警 */
    @Transactional
    public void reportFall(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("设备不存在"));
        alertService.createAlertsForElder(device.getElderUserId(), Alert.AlertType.FALL,
                "跌倒警报", "手环检测到老人可能跌倒，请尽快确认老人安全。");
    }

    /** 位置上报（由手环 GPS 上报），自动触发电子围栏越界检测 */
    @Transactional
    public Device updateLocation(Long id, Double latitude, Double longitude) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("设备不存在"));
        device.setLatitude(latitude);
        device.setLongitude(longitude);
        device.setLastLocationAt(LocalDateTime.now());
        device.setLastSeen(LocalDateTime.now());
        Device saved = deviceRepository.save(device);

        List<SafeZone> zones = safeZoneRepository.findByElderUserId(device.getElderUserId());
        for (SafeZone zone : zones) {
            if (!Boolean.TRUE.equals(zone.getEnabled())
                    || zone.getLatitude() == null || zone.getLongitude() == null) {
                continue;
            }
            double dist = haversine(latitude, longitude, zone.getLatitude(), zone.getLongitude());
            if (dist > zone.getRadiusMeters()) {
                LocalDateTime since = LocalDateTime.now().minusMinutes(10);
                if (alertRepository
                        .findByElderUserIdAndAlertTypeAndIsHandledFalseAndCreatedAtAfter(
                                device.getElderUserId(), Alert.AlertType.GEOFENCE, since)
                        .isEmpty()) {
                    alertService.createAlertsForElder(device.getElderUserId(), Alert.AlertType.GEOFENCE,
                            "离开安全区域", "老人离开了「" + (zone.getName() == null ? "安全区域" : zone.getName())
                                    + "」范围，请关注其安全。");
                }
                break;
            }
        }
        return saved;
    }

    /**
     * 离线巡检：扫描所有设备，对「离线标记 或 超过阈值时间无心跳」的设备生成 DEVICE_OFFLINE 告警。
     * 同一设备在去重窗口内已有未处理离线告警则跳过，避免刷屏。返回本次新生成的告警数量。
     */
    @Transactional
    public int checkDeviceOffline(int thresholdMinutes) {
        if (thresholdMinutes <= 0) {
            thresholdMinutes = 30;
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime threshold = now.minusMinutes(thresholdMinutes);
        // 去重窗口独立于离线判定阈值：同一设备离线告警 1 小时内只推送一次，避免刷屏
        LocalDateTime dedupSince = now.minusMinutes(60);
        List<Device> all = deviceRepository.findAll();
        int generated = 0;
        for (Device device : all) {
            boolean offline = !Boolean.TRUE.equals(device.getIsOnline())
                    || device.getLastSeen() == null
                    || device.getLastSeen().isBefore(threshold);
            if (offline && !alertService.hasUnhandledAlertSince(
                    device.getElderUserId(), Alert.AlertType.DEVICE_OFFLINE, dedupSince)) {
                alertService.createAlertsForElder(device.getElderUserId(), Alert.AlertType.DEVICE_OFFLINE,
                        "设备离线提醒", "「" + (device.getDeviceName() == null ? "手环" : device.getDeviceName())
                                + "」已超过 " + thresholdMinutes + " 分钟未上报数据，请确认设备状态。");
                generated++;
            }
        }
        return generated;
    }

    /** Haversine 距离计算（米） */
    private static double haversine(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371000;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
