package com.example.silvercareapi.service;

import com.example.silvercareapi.dto.AdherenceResponse;
import com.example.silvercareapi.dto.MedicationLogRequest;
import com.example.silvercareapi.dto.MedicationRequest;
import com.example.silvercareapi.entity.Alert;
import com.example.silvercareapi.entity.Medication;
import com.example.silvercareapi.entity.MedicationLog;
import com.example.silvercareapi.repository.MedicationLogRepository;
import com.example.silvercareapi.repository.MedicationRepository;
import com.example.silvercareapi.repository.UserRepository;
import com.example.silvercareapi.utils.CurrentUserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class MedicationService {

    private final MedicationRepository medicationRepository;
    private final MedicationLogRepository medicationLogRepository;
    private final UserRepository userRepository;
    private final AlertService alertService;

    public MedicationService(MedicationRepository medicationRepository,
                             MedicationLogRepository medicationLogRepository,
                             UserRepository userRepository,
                             AlertService alertService) {
        this.medicationRepository = medicationRepository;
        this.medicationLogRepository = medicationLogRepository;
        this.userRepository = userRepository;
        this.alertService = alertService;
    }

    /**
     * Lenient time parser: accepts "8:00", "08:00", "8:00:00", "08:00:00".
     * LocalTime.parse() requires a 2-digit hour, so "8:00" throws DateTimeParseException.
     */
    private static final DateTimeFormatter TIME_FORMATTER = new DateTimeFormatterBuilder()
            .appendPattern("H:mm")
            .optionalStart()
            .appendPattern(":ss")
            .optionalEnd()
            .toFormatter();

    private LocalTime parseTime(String time) {
        if (time == null || time.isBlank()) {
            return null;
        }
        return LocalTime.parse(time.trim(), TIME_FORMATTER);
    }

    public List<Medication> getMedications(Long userId) {
        if (userId != null) {
            return medicationRepository.findByUserId(userId);
        }
        return medicationRepository.findAll();
    }

    public Medication getMedication(Long id) {
        return medicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用药记录不存在"));
    }

    @Transactional
    public Medication addMedication(MedicationRequest request) {
        Medication medication = new Medication();
        medication.setUserId(request.getUserId());
        medication.setName(request.getName());
        medication.setDose(request.getDose());
        medication.setFrequency(request.getFrequency());
        medication.setIndication(request.getIndication());
        if (request.getReminderTime() != null) {
            medication.setReminderTime(parseTime(request.getReminderTime()));
        }
        if (request.getIsEnabled() != null) {
            medication.setIsEnabled(request.getIsEnabled());
        }
        medication.setRemainingDays(request.getRemainingDays());
        if (request.getRemainingDoses() != null) {
            medication.setRemainingDoses(request.getRemainingDoses());
        }
        if (request.getLowStockThreshold() != null) {
            medication.setLowStockThreshold(request.getLowStockThreshold());
        }
        applyOperator(medication);
        return medicationRepository.save(medication);
    }

    @Transactional
    public Medication updateMedication(Long id, MedicationRequest request) {
        Medication medication = medicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用药记录不存在"));
        if (request.getName() != null) medication.setName(request.getName());
        if (request.getDose() != null) medication.setDose(request.getDose());
        if (request.getFrequency() != null) medication.setFrequency(request.getFrequency());
        if (request.getIndication() != null) medication.setIndication(request.getIndication());
        if (request.getReminderTime() != null) {
            medication.setReminderTime(parseTime(request.getReminderTime()));
        }
        if (request.getIsEnabled() != null) medication.setIsEnabled(request.getIsEnabled());
        if (request.getRemainingDays() != null) medication.setRemainingDays(request.getRemainingDays());
        if (request.getRemainingDoses() != null) medication.setRemainingDoses(request.getRemainingDoses());
        if (request.getLowStockThreshold() != null) medication.setLowStockThreshold(request.getLowStockThreshold());
        applyOperator(medication);
        return medicationRepository.save(medication);
    }

    /** 记录操作人（多家属协同审计） */
    private void applyOperator(Medication medication) {
        Long operator = CurrentUserContext.getUserId();
        medication.setOperatorId(operator);
        if (operator != null) {
            userRepository.findById(operator).ifPresent(u -> medication.setLastModifiedByName(u.getName()));
        }
    }

    @Transactional
    public void deleteMedication(Long id) {
        Medication medication = medicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用药记录不存在"));
        medicationRepository.delete(medication);
    }

    /**
     * 服药打卡。同一药品同一天只保留一条记录（重复打卡会覆盖状态）。
     */
    @Transactional
    public MedicationLog logDose(Long medicationId, MedicationLogRequest request) {
        Medication medication = medicationRepository.findById(medicationId)
                .orElseThrow(() -> new RuntimeException("用药记录不存在"));
        String rawStatus = request.getStatus() == null ? "TAKEN" : request.getStatus().trim().toUpperCase();
        MedicationLog.DoseStatus status;
        try {
            status = MedicationLog.DoseStatus.valueOf(rawStatus);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("状态只能是 TAKEN 或 MISSED");
        }

        LocalDate scheduledDate;
        if (request.getScheduledDate() != null && !request.getScheduledDate().isBlank()) {
            scheduledDate = LocalDate.parse(request.getScheduledDate().trim());
        } else {
            scheduledDate = LocalDate.now();
        }

        MedicationLog log = medicationLogRepository
                .findByMedicationIdAndScheduledDate(medicationId, scheduledDate)
                .orElseGet(() -> {
                    MedicationLog created = new MedicationLog();
                    created.setMedicationId(medicationId);
                    created.setUserId(medication.getUserId());
                    created.setScheduledDate(scheduledDate);
                    return created;
                });
        log.setStatus(status);
        log.setTakenAt(status == MedicationLog.DoseStatus.TAKEN ? LocalDateTime.now() : null);
        MedicationLog saved = medicationLogRepository.save(log);

        // 服药打卡递减剩余药量，低于阈值触发低药量提醒（24h 内不重复推送）
        if (status == MedicationLog.DoseStatus.TAKEN
                && medication.getRemainingDoses() != null
                && medication.getRemainingDoses() > 0) {
            medication.setRemainingDoses(medication.getRemainingDoses() - 1);
            medicationRepository.save(medication);
            Integer threshold = medication.getLowStockThreshold() == null ? 3 : medication.getLowStockThreshold();
            if (medication.getRemainingDoses() <= threshold
                    && !alertService.hasUnhandledAlertSince(medication.getUserId(),
                    Alert.AlertType.LOW_MEDICATION, LocalDateTime.now().minusHours(24))) {
                alertService.createAlertsForElder(medication.getUserId(), Alert.AlertType.LOW_MEDICATION,
                        "药品余量不足", "「" + medication.getName() + "」剩余 " + medication.getRemainingDoses()
                                + " 剂，请及时续方。");
            }
        }
        return saved;
    }

    /** 今日服药记录，前端据此判断哪些药已服 */
    public List<MedicationLog> getTodayLogs(Long userId) {
        LocalDate today = LocalDate.now();
        return medicationLogRepository.findByUserIdAndScheduledDateBetweenOrderByScheduledDateDesc(
                userId, today, today);
    }

    /**
     * 用药依从率统计。以打卡记录为分母：依从率 = 已服 / (已服 + 漏服)。
     * 没有任何打卡记录时依从率为 null（前端显示「—」），不用假的 0% 或 100%。
     */
    public AdherenceResponse getAdherence(Long userId, Integer days) {
        int range = (days == null || days <= 0) ? 7 : days;
        LocalDate today = LocalDate.now();
        LocalDate from = today.minusDays(range - 1L);

        List<MedicationLog> logs = medicationLogRepository
                .findByUserIdAndScheduledDateBetweenOrderByScheduledDateDesc(userId, from, today);

        AdherenceResponse response = new AdherenceResponse();
        int taken = (int) logs.stream().filter(l -> l.getStatus() == MedicationLog.DoseStatus.TAKEN).count();
        int missed = (int) logs.stream().filter(l -> l.getStatus() == MedicationLog.DoseStatus.MISSED).count();
        response.setTakenDoses(taken);
        response.setMissedDoses(missed);
        response.setTotalDoses(taken + missed);
        response.setAdherenceRate(taken + missed == 0 ? null : (taken * 100.0) / (taken + missed));

        // 按日期补齐每一天（没有记录的当天为 0/0）
        Map<LocalDate, AdherenceResponse.DailyAdherence> byDate = new LinkedHashMap<>();
        for (int i = 0; i < range; i++) {
            LocalDate date = from.plusDays(i);
            byDate.put(date, new AdherenceResponse.DailyAdherence(date, 0, 0));
        }
        for (MedicationLog log : logs) {
            AdherenceResponse.DailyAdherence item = byDate.get(log.getScheduledDate());
            if (item == null) {
                continue;
            }
            if (log.getStatus() == MedicationLog.DoseStatus.TAKEN) {
                item.setTaken(item.getTaken() + 1);
            } else {
                item.setMissed(item.getMissed() + 1);
            }
        }
        response.setDaily(new ArrayList<>(byDate.values()));
        return response;
    }
}
