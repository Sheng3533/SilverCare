package com.example.silvercareapi.service;

import com.example.silvercareapi.dto.CheckInResponse;
import com.example.silvercareapi.dto.FamilyAlertSettingsRequest;
import com.example.silvercareapi.dto.FamilyMemberDto;
import com.example.silvercareapi.dto.FamilyMemberRequest;
import com.example.silvercareapi.dto.FamilyOverviewItem;
import com.example.silvercareapi.entity.Device;
import com.example.silvercareapi.entity.FamilyRelation;
import com.example.silvercareapi.entity.HealthData;
import com.example.silvercareapi.entity.User;
import com.example.silvercareapi.repository.AlertRepository;
import com.example.silvercareapi.repository.DeviceRepository;
import com.example.silvercareapi.repository.FamilyRelationRepository;
import com.example.silvercareapi.repository.HealthDataRepository;
import com.example.silvercareapi.repository.UserRepository;
import com.example.silvercareapi.utils.CurrentUserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FamilyService {

    private final FamilyRelationRepository familyRelationRepository;
    private final UserRepository userRepository;
    private final HealthDataRepository healthDataRepository;
    private final DeviceRepository deviceRepository;
    private final AlertRepository alertRepository;
    private final CheckInService checkInService;

    public FamilyService(FamilyRelationRepository familyRelationRepository,
                         UserRepository userRepository,
                         HealthDataRepository healthDataRepository,
                         DeviceRepository deviceRepository,
                         AlertRepository alertRepository,
                         CheckInService checkInService) {
        this.familyRelationRepository = familyRelationRepository;
        this.userRepository = userRepository;
        this.healthDataRepository = healthDataRepository;
        this.deviceRepository = deviceRepository;
        this.alertRepository = alertRepository;
        this.checkInService = checkInService;
    }

    public List<FamilyMemberDto> getMyFamilyMembers() {
        Long userId = CurrentUserContext.getUserId();
        if (userId == null) {
            throw new RuntimeException("未登录");
        }
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
        if (user.getRole() == User.Role.CHILD) {
            return familyRelationRepository.findByChildUserId(userId).stream()
                    .map(this::toDto)
                    .collect(Collectors.toList());
        } else {
            return familyRelationRepository.findByElderUserId(userId).stream()
                    .map(this::toDto)
                    .collect(Collectors.toList());
        }
    }

    @Transactional
    public FamilyMemberDto addFamilyMember(FamilyMemberRequest request) {
        Long childUserId = CurrentUserContext.getUserId();
        if (childUserId == null) {
            throw new RuntimeException("未登录");
        }
        User elder = userRepository.findByPhone(request.getElderPhone())
                .orElseThrow(() -> new RuntimeException("老人用户不存在"));
        if (elder.getRole() != User.Role.ELDER) {
            throw new RuntimeException("该用户不是老人角色");
        }
        FamilyRelation relation = new FamilyRelation();
        relation.setChildUserId(childUserId);
        relation.setElderUserId(elder.getId());
        relation.setRelationName(request.getRelationName());
        familyRelationRepository.save(relation);
        return toDto(relation);
    }

    public FamilyMemberDto getFamilyRelation(Long id) {
        FamilyRelation relation = familyRelationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("家人关系不存在"));
        return toDto(relation);
    }

    @Transactional
    public void removeFamilyRelation(Long id) {
        familyRelationRepository.deleteById(id);
    }

    @Transactional
    public FamilyMemberDto updateAlertSettings(Long id, FamilyAlertSettingsRequest request) {
        FamilyRelation relation = familyRelationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("家人关系不存在"));
        if (request.getAlertHeartRate() != null) relation.setAlertHeartRate(request.getAlertHeartRate());
        if (request.getAlertFall() != null) relation.setAlertFall(request.getAlertFall());
        if (request.getAlertOffline() != null) relation.setAlertOffline(request.getAlertOffline());
        if (request.getAlertLowBattery() != null) relation.setAlertLowBattery(request.getAlertLowBattery());
        familyRelationRepository.save(relation);
        return toDto(relation);
    }

    /**
     * 多老人健康总览：子女端首页聚合每位关联老人的最新健康、设备在线、未处理告警、今日平安打卡。
     * 按异常程度（异常健康 + 未处理告警 + 离线 + 今日未打卡）降序，异常置顶。
     */
    public List<FamilyOverviewItem> getOverview() {
        Long childUserId = CurrentUserContext.getUserId();
        if (childUserId == null) {
            throw new RuntimeException("未登录");
        }
        List<FamilyRelation> relations = familyRelationRepository.findByChildUserId(childUserId);
        List<FamilyOverviewItem> items = new ArrayList<>();
        for (FamilyRelation r : relations) {
            Long elderId = r.getElderUserId();
            FamilyOverviewItem item = new FamilyOverviewItem();
            item.setElderUserId(elderId);
            item.setRelationName(r.getRelationName());
            userRepository.findById(elderId).ifPresent(u -> item.setElderName(u.getName()));

            List<HealthData> health = healthDataRepository.findByElderUserIdOrderByRecordedAtDesc(elderId);
            if (!health.isEmpty()) {
                HealthData h = health.get(0);
                item.setHeartRate(h.getHeartRate());
                item.setBloodOxygen(h.getBloodOxygen());
                item.setSteps(h.getSteps());
                item.setLastHealthAt(h.getRecordedAt());
                item.setHasAbnormal(h.getHeartRate() != null && (h.getHeartRate() < 50 || h.getHeartRate() > 110));
            }

            List<Device> devices = deviceRepository.findByElderUserId(elderId);
            item.setDeviceOnline(devices.stream().anyMatch(d -> Boolean.TRUE.equals(d.getIsOnline())));
            item.setUnhandledAlerts((int) alertRepository.countByElderUserIdAndIsHandledFalse(elderId));

            // 今日平安打卡状态（老人未打卡会让该老人排序靠前，便于子女第一时间察觉）
            CheckInResponse checkIn = checkInService.getTodayStatus(elderId);
            item.setCheckInToday(checkIn.getCheckedInToday());
            item.setCheckInStreak(checkIn.getStreakDays());

            items.add(item);
        }
        items.sort((a, b) -> score(b) - score(a));
        return items;
    }

    private int score(FamilyOverviewItem item) {
        int s = 0;
        if (Boolean.TRUE.equals(item.getHasAbnormal())) s += 2;
        if (item.getUnhandledAlerts() != null) s += item.getUnhandledAlerts();
        if (Boolean.FALSE.equals(item.getDeviceOnline())) s += 1;
        if (Boolean.FALSE.equals(item.getCheckInToday())) s += 1;
        return s;
    }

    private FamilyMemberDto toDto(FamilyRelation relation) {
        FamilyMemberDto dto = new FamilyMemberDto();
        dto.setId(relation.getId());
        dto.setChildUserId(relation.getChildUserId());
        dto.setElderUserId(relation.getElderUserId());
        dto.setRelationName(relation.getRelationName());
        dto.setCreatedAt(relation.getCreatedAt());
        userRepository.findById(relation.getElderUserId()).ifPresent(elder -> {
            dto.setElderName(elder.getName());
            dto.setElderPhone(elder.getPhone());
        });
        userRepository.findById(relation.getChildUserId()).ifPresent(child -> {
            dto.setChildName(child.getName());
            dto.setChildPhone(child.getPhone());
        });
        dto.setAlertHeartRate(relation.getAlertHeartRate());
        dto.setAlertFall(relation.getAlertFall());
        dto.setAlertOffline(relation.getAlertOffline());
        dto.setAlertLowBattery(relation.getAlertLowBattery());
        return dto;
    }
}
