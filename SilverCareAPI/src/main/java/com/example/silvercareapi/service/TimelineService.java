package com.example.silvercareapi.service;

import com.example.silvercareapi.dto.TimelineItemResponse;
import com.example.silvercareapi.entity.Alert;
import com.example.silvercareapi.entity.Device;
import com.example.silvercareapi.entity.HealthData;
import com.example.silvercareapi.entity.Medication;
import com.example.silvercareapi.entity.MedicationLog;
import com.example.silvercareapi.repository.AlertRepository;
import com.example.silvercareapi.repository.DeviceRepository;
import com.example.silvercareapi.repository.HealthDataRepository;
import com.example.silvercareapi.repository.MedicationLogRepository;
import com.example.silvercareapi.repository.MedicationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 家人动态时间线：把告警、健康异常、服药打卡、设备事件聚合成一条按时间倒序的流。
 */
@Service
public class TimelineService {

    private final AlertRepository alertRepository;
    private final HealthDataRepository healthDataRepository;
    private final MedicationLogRepository medicationLogRepository;
    private final MedicationRepository medicationRepository;
    private final DeviceRepository deviceRepository;

    public TimelineService(AlertRepository alertRepository,
                           HealthDataRepository healthDataRepository,
                           MedicationLogRepository medicationLogRepository,
                           MedicationRepository medicationRepository,
                           DeviceRepository deviceRepository) {
        this.alertRepository = alertRepository;
        this.healthDataRepository = healthDataRepository;
        this.medicationLogRepository = medicationLogRepository;
        this.medicationRepository = medicationRepository;
        this.deviceRepository = deviceRepository;
    }

    public List<TimelineItemResponse> getTimeline(Long elderUserId, Integer limit) {
        int max = (limit == null || limit <= 0) ? 20 : limit;
        List<TimelineItemResponse> items = new ArrayList<>();

        // 1. 告警
        for (Alert alert : alertRepository.findByElderUserIdOrderByCreatedAtDesc(elderUserId)) {
            String level = switch (alert.getAlertType() == null ? Alert.AlertType.WEEKLY_REPORT : alert.getAlertType()) {
                case SOS, FALL -> "DANGER";
                case HEART_RATE, DEVICE_OFFLINE, LOW_BATTERY -> "WARNING";
                default -> "INFO";
            };
            items.add(new TimelineItemResponse(
                    "ALERT",
                    alert.getTitle(),
                    alert.getContent(),
                    alert.getCreatedAt(),
                    level
            ));
        }

        // 2. 健康数据中的异常项
        for (HealthData data : healthDataRepository.findByElderUserIdOrderByRecordedAtDesc(elderUserId)) {
            LocalDateTime time = data.getRecordedAt();
            Integer hr = data.getHeartRate();
            if (hr != null && (hr < 60 || hr > 100)) {
                items.add(new TimelineItemResponse(
                        "HEALTH",
                        "心率" + (hr > 100 ? "偏高" : "偏低"),
                        "实测 " + hr + " bpm（正常范围 60-100）",
                        time,
                        "WARNING"
                ));
            }
            Integer spo2 = data.getBloodOxygen();
            if (spo2 != null && spo2 < 95) {
                items.add(new TimelineItemResponse(
                        "HEALTH",
                        "血氧偏低",
                        "实测 " + spo2 + "%（正常应不低于 95%）",
                        time,
                        "WARNING"
                ));
            }
            Integer high = data.getBloodPressureHigh();
            Integer low = data.getBloodPressureLow();
            if ((high != null && high >= 140) || (low != null && low >= 90)) {
                items.add(new TimelineItemResponse(
                        "HEALTH",
                        "血压偏高",
                        "实测 " + (high == null ? "--" : high) + "/" + (low == null ? "--" : low) + " mmHg",
                        time,
                        "WARNING"
                ));
            }
            Double glucose = data.getBloodGlucose();
            if (glucose != null && (glucose > 7.0 || glucose < 3.9)) {
                items.add(new TimelineItemResponse(
                        "HEALTH",
                        "血糖" + (glucose > 7.0 ? "偏高" : "偏低"),
                        "实测 " + glucose + " mmol/L",
                        time,
                        "WARNING"
                ));
            }
        }

        // 3. 服药打卡
        List<Medication> meds = medicationRepository.findByUserId(elderUserId);
        for (Medication med : meds) {
            if (med.getId() == null) {
                continue;
            }
            for (MedicationLog log : medicationLogRepository.findByMedicationIdOrderByScheduledDateDesc(med.getId())) {
                boolean taken = log.getStatus() == MedicationLog.DoseStatus.TAKEN;
                LocalDateTime time = taken && log.getTakenAt() != null ? log.getTakenAt() : log.getCreatedAt();
                items.add(new TimelineItemResponse(
                        "MEDICATION",
                        (taken ? "已服用 " : "漏服 ") + med.getName(),
                        "计划日期 " + log.getScheduledDate(),
                        time,
                        taken ? "INFO" : "WARNING"
                ));
            }
        }

        // 4. 设备绑定/离线
        for (Device device : deviceRepository.findByElderUserId(elderUserId)) {
            if (device.getBoundAt() != null) {
                items.add(new TimelineItemResponse(
                        "DEVICE",
                        "绑定" + (device.getDeviceType() == null ? "设备" : device.getDeviceType()),
                        device.getDeviceName() + "（" + device.getDeviceSn() + "）",
                        device.getBoundAt(),
                        "INFO"
                ));
            }
            if (Boolean.FALSE.equals(device.getIsOnline())) {
                // 离线是"当前状态"，用最近一次可确认的时间（绑定时间）作为参考点
                if (device.getBoundAt() != null) {
                    items.add(new TimelineItemResponse(
                            "DEVICE",
                            "设备当前离线",
                            device.getDeviceName() + " 未连接，请检查设备网络与电量",
                            device.getBoundAt(),
                            "WARNING"
                    ));
                }
            }
        }

        return items.stream()
                .filter(i -> i.getTime() != null)
                .sorted(Comparator.comparing(TimelineItemResponse::getTime).reversed())
                .limit(max)
                .collect(java.util.stream.Collectors.toList());
    }
}
