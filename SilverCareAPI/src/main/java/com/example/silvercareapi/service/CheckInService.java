package com.example.silvercareapi.service;

import com.example.silvercareapi.dto.CheckInResponse;
import com.example.silvercareapi.entity.Alert;
import com.example.silvercareapi.entity.DailyCheckIn;
import com.example.silvercareapi.entity.User;
import com.example.silvercareapi.repository.DailyCheckInRepository;
import com.example.silvercareapi.repository.UserRepository;
import com.example.silvercareapi.service.AlertService;
import com.example.silvercareapi.utils.CurrentUserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 每日平安打卡。同一用户同一天幂等：重复打卡只更新留言，不产生新记录。
 */
@Service
public class CheckInService {

    private final DailyCheckInRepository checkInRepository;
    private final AlertService alertService;
    private final UserRepository userRepository;

    public CheckInService(DailyCheckInRepository checkInRepository,
                          AlertService alertService,
                          UserRepository userRepository) {
        this.checkInRepository = checkInRepository;
        this.alertService = alertService;
        this.userRepository = userRepository;
    }

    /** 当前登录用户打卡 */
    @Transactional
    public CheckInResponse checkIn(String note) {
        Long userId = CurrentUserContext.getUserId();
        if (userId == null) {
            throw new RuntimeException("未登录");
        }
        return checkInFor(userId, note);
    }

    @Transactional
    public CheckInResponse checkInFor(Long userId, String note) {
        LocalDate today = LocalDate.now();
        DailyCheckIn record = checkInRepository.findByUserIdAndCheckInDate(userId, today)
                .orElseGet(() -> {
                    DailyCheckIn fresh = new DailyCheckIn();
                    fresh.setUserId(userId);
                    fresh.setCheckInDate(today);
                    return fresh;
                });
        if (note != null && !note.isBlank()) {
            record.setNote(note.trim());
        }
        checkInRepository.save(record);
        return buildStatus(userId);
    }

    /** 查询今天打卡状态（老人端查自己、子女端查指定老人） */
    public CheckInResponse getTodayStatus(Long userId) {
        if (userId == null) {
            throw new RuntimeException("未指定用户");
        }
        return buildStatus(userId);
    }

    /** 历史打卡记录（按日期倒序） */
    public List<DailyCheckIn> getHistory(Long userId) {
        if (userId == null) {
            throw new RuntimeException("未指定用户");
        }
        return checkInRepository.findByUserIdOrderByCheckInDateDesc(userId);
    }

    /**
     * 漏打卡巡检：当前时间超过 deadlineHour（默认 21 点）仍未打卡的老人，生成 MISSING_CHECKIN 告警。
     * 去重窗口 24 小时（同一老人一天最多一条未处理漏打卡告警），避免刷屏。返回本次新生成告警数。
     */
    @Transactional
    public int checkMissingCheckIns(int deadlineHour) {
        if (deadlineHour < 0 || deadlineHour > 23) {
            deadlineHour = 21;
        }
        if (LocalTime.now().getHour() < deadlineHour) {
            return 0; // 还没到判定时点，不告警
        }
        LocalDate today = LocalDate.now();
        LocalDateTime dedupSince = LocalDateTime.now().minusHours(24);
        List<User> elders = userRepository.findByRole(User.Role.ELDER);
        int generated = 0;
        for (User elder : elders) {
            boolean checkedIn = checkInRepository
                    .findByUserIdAndCheckInDate(elder.getId(), today)
                    .isPresent();
            if (checkedIn) {
                continue;
            }
            if (alertService.hasUnhandledAlertSince(
                    elder.getId(), Alert.AlertType.MISSING_CHECKIN, dedupSince)) {
                continue;
            }
            alertService.createAlertsForElder(elder.getId(), Alert.AlertType.MISSING_CHECKIN,
                    "未按时平安打卡",
                    "老人今日（" + today + "）已超过 " + deadlineHour + " 点仍未打卡报平安，请关注其安全状况。");
            generated++;
        }
        return generated;
    }

    private CheckInResponse buildStatus(Long userId) {
        LocalDate today = LocalDate.now();
        Optional<DailyCheckIn> todayRecord = checkInRepository.findByUserIdAndCheckInDate(userId, today);

        CheckInResponse response = new CheckInResponse();
        response.setCheckedInToday(todayRecord.isPresent());
        todayRecord.ifPresent(r -> {
            response.setCheckInAt(r.getCheckInAt());
            response.setNote(r.getNote());
        });

        List<DailyCheckIn> history = checkInRepository.findByUserIdOrderByCheckInDateDesc(userId);
        if (!history.isEmpty()) {
            response.setLastCheckInDate(history.get(0).getCheckInDate());
        }
        Set<LocalDate> dates = history.stream()
                .map(DailyCheckIn::getCheckInDate)
                .collect(Collectors.toSet());
        response.setStreakDays(calcStreak(dates, today));
        return response;
    }

    /**
     * 连续天数：今天已打卡就从今天往前数；今天还没打就从昨天往前数（不让「今天还没打」把已有连续记录清零）。
     */
    private int calcStreak(Set<LocalDate> dates, LocalDate today) {
        LocalDate cursor = dates.contains(today) ? today : today.minusDays(1);
        int streak = 0;
        while (dates.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }
}
