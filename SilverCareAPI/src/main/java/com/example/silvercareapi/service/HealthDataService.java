package com.example.silvercareapi.service;

import com.example.silvercareapi.dto.HealthDataRequest;
import com.example.silvercareapi.dto.WeeklyReportResponse;
import com.example.silvercareapi.entity.Alert;
import com.example.silvercareapi.entity.HealthData;
import com.example.silvercareapi.repository.HealthDataRepository;
import com.example.silvercareapi.service.AlertService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class HealthDataService {

    /** 同一指标告警的去重窗口：窗口内已存在未处理告警则不再重复推送 */
    private static final Duration ALERT_DEDUP_WINDOW = Duration.ofHours(6);

    private final HealthDataRepository healthDataRepository;
    private final AlertService alertService;

    public HealthDataService(HealthDataRepository healthDataRepository, AlertService alertService) {
        this.healthDataRepository = healthDataRepository;
        this.alertService = alertService;
    }

    @Transactional
    public HealthData recordHealthData(Long elderUserId, HealthDataRequest request) {
        HealthData data = new HealthData();
        data.setElderUserId(elderUserId);
        data.setHeartRate(request.getHeartRate());
        data.setSteps(request.getSteps());
        data.setBloodOxygen(request.getBloodOxygen());
        data.setSleepHours(request.getSleepHours());
        data.setBloodPressureHigh(request.getBloodPressureHigh());
        data.setBloodPressureLow(request.getBloodPressureLow());
        data.setBloodGlucose(request.getBloodGlucose());
        HealthData saved = healthDataRepository.save(data);
        evaluateThresholds(elderUserId, saved);
        return saved;
    }

    /**
     * 录入健康数据后，按常见临床阈值判断是否需要生成告警。
     * 各指标独立判定；同一指标在去重窗口内已有未处理告警则跳过，避免频繁打扰。
     */
    private void evaluateThresholds(Long elderUserId, HealthData data) {
        List<AlertSpec> specs = new ArrayList<>();

        if (data.getHeartRate() != null && (data.getHeartRate() < 50 || data.getHeartRate() > 120)) {
            specs.add(new AlertSpec(Alert.AlertType.HEART_RATE, "心率异常",
                    "心率 " + data.getHeartRate() + " 次/分，超出正常范围（50–120）。"));
        }
        if (data.getBloodPressureHigh() != null && data.getBloodPressureLow() != null
                && (data.getBloodPressureHigh() > 140 || data.getBloodPressureLow() > 90)) {
            specs.add(new AlertSpec(Alert.AlertType.BLOOD_PRESSURE, "血压异常",
                    "血压 " + data.getBloodPressureHigh() + "/" + data.getBloodPressureLow()
                            + " mmHg，超出正常范围（<140/90）。"));
        }
        if (data.getBloodOxygen() != null && data.getBloodOxygen() < 90) {
            specs.add(new AlertSpec(Alert.AlertType.BLOOD_OXYGEN, "血氧偏低",
                    "血氧 " + data.getBloodOxygen() + "%，低于正常阈值（90%）。"));
        }
        if (data.getBloodGlucose() != null && (data.getBloodGlucose() > 7.0 || data.getBloodGlucose() < 3.9)) {
            specs.add(new AlertSpec(Alert.AlertType.BLOOD_GLUCOSE, "血糖异常",
                    "血糖 " + data.getBloodGlucose() + " mmol/L，超出正常范围（3.9–7.0）。"));
        }

        LocalDateTime since = LocalDateTime.now().minus(ALERT_DEDUP_WINDOW);
        for (AlertSpec spec : specs) {
            if (!alertService.hasUnhandledAlertSince(elderUserId, spec.type, since)) {
                alertService.createAlertsForElder(elderUserId, spec.type, spec.title, spec.content);
            }
        }
    }

    private static class AlertSpec {
        final Alert.AlertType type;
        final String title;
        final String content;

        AlertSpec(Alert.AlertType type, String title, String content) {
            this.type = type;
            this.title = title;
            this.content = content;
        }
    }

    public List<HealthData> getHealthHistory(Long elderUserId) {
        return healthDataRepository.findByElderUserIdOrderByRecordedAtDesc(elderUserId);
    }

    public HealthData getLatestHealthData(Long elderUserId) {
        List<HealthData> list = healthDataRepository.findByElderUserIdOrderByRecordedAtDesc(elderUserId);
        if (list.isEmpty()) {
            throw new RuntimeException("暂无健康数据");
        }
        return list.get(0);
    }

    /**
     * 健康周报：按自然周（周一至周日）聚合该老人的健康数据。
     */
    public WeeklyReportResponse getWeeklyReport(Long elderUserId) {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEnd = weekStart.plusDays(6);
        LocalDateTime from = weekStart.atStartOfDay();
        LocalDateTime to = weekEnd.plusDays(1).atStartOfDay();

        List<HealthData> all = healthDataRepository.findByElderUserIdOrderByRecordedAtDesc(elderUserId);
        List<HealthData> weekData = all.stream()
                .filter(d -> d.getRecordedAt() != null
                        && !d.getRecordedAt().isBefore(from)
                        && d.getRecordedAt().isBefore(to))
                .collect(Collectors.toList());

        WeeklyReportResponse report = new WeeklyReportResponse();
        report.setWeekStart(weekStart.toString());
        report.setWeekEnd(weekEnd.toString());
        report.setHasData(!weekData.isEmpty());
        report.setTotalRecords(weekData.size());
        report.setRecordDays((int) weekData.stream()
                .map(d -> d.getRecordedAt().toLocalDate())
                .distinct()
                .count());

        List<Integer> heartRates = weekData.stream().map(HealthData::getHeartRate).filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (!heartRates.isEmpty()) {
            report.setAvgHeartRate((int) Math.round(heartRates.stream().mapToInt(Integer::intValue).average().orElse(0)));
            report.setMaxHeartRate(heartRates.stream().mapToInt(Integer::intValue).max().orElse(0));
            report.setMinHeartRate(heartRates.stream().mapToInt(Integer::intValue).min().orElse(0));
            report.setAnomalyCount((int) heartRates.stream().filter(hr -> hr < 60 || hr > 100).count());
        } else {
            report.setAnomalyCount(0);
        }

        List<Integer> stepsList = weekData.stream().map(HealthData::getSteps).filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (!stepsList.isEmpty()) {
            long total = stepsList.stream().mapToLong(Integer::longValue).sum();
            report.setTotalSteps(total);
            report.setAvgSteps((int) Math.round(stepsList.stream().mapToInt(Integer::intValue).average().orElse(0)));
        }

        report.setAvgBloodOxygen(avgInt(weekData.stream().map(HealthData::getBloodOxygen).filter(Objects::nonNull)
                .collect(Collectors.toList())));
        report.setAvgSleepHours(round1(weekData.stream().map(HealthData::getSleepHours).filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue).average().orElse(Double.NaN)));
        report.setAvgBloodPressureHigh(avgInt(weekData.stream().map(HealthData::getBloodPressureHigh).filter(Objects::nonNull)
                .collect(Collectors.toList())));
        report.setAvgBloodPressureLow(avgInt(weekData.stream().map(HealthData::getBloodPressureLow).filter(Objects::nonNull)
                .collect(Collectors.toList())));
        report.setAvgBloodGlucose(round1(weekData.stream().map(HealthData::getBloodGlucose).filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue).average().orElse(Double.NaN)));
        return report;
    }

    private Integer avgInt(List<Integer> values) {
        if (values.isEmpty()) {
            return null;
        }
        return (int) Math.round(values.stream().mapToInt(Integer::intValue).average().orElse(0));
    }

    private Double round1(double value) {
        if (Double.isNaN(value)) {
            return null;
        }
        return Math.round(value * 10.0) / 10.0;
    }
}
