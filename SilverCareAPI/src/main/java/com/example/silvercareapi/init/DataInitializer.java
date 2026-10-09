package com.example.silvercareapi.init;

import com.example.silvercareapi.entity.*;
import com.example.silvercareapi.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ElderProfileRepository elderProfileRepository;
    private final FamilyRelationRepository familyRelationRepository;
    private final DeviceRepository deviceRepository;
    private final HealthDataRepository healthDataRepository;
    private final AlertRepository alertRepository;
    private final MessageRepository messageRepository;

    public DataInitializer(UserRepository userRepository,
                           ElderProfileRepository elderProfileRepository,
                           FamilyRelationRepository familyRelationRepository,
                           DeviceRepository deviceRepository,
                           HealthDataRepository healthDataRepository,
                           AlertRepository alertRepository,
                           MessageRepository messageRepository) {
        this.userRepository = userRepository;
        this.elderProfileRepository = elderProfileRepository;
        this.familyRelationRepository = familyRelationRepository;
        this.deviceRepository = deviceRepository;
        this.healthDataRepository = healthDataRepository;
        this.alertRepository = alertRepository;
        this.messageRepository = messageRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // 种子数据改由 data.sql 自动执行；此处仅在数据为空时兜底
        if (userRepository.count() > 0) {
            return;
        }

        // 老人用户：王秀兰
        User elder = new User();
        elder.setPhone("13800138001");
        elder.setPassword("123456");
        elder.setName("王秀兰");
        elder.setRole(User.Role.ELDER);
        elder.setCreatedAt(LocalDateTime.now());
        userRepository.save(elder);

        // 子女用户：张明
        User child = new User();
        child.setPhone("13800138002");
        child.setPassword("123456");
        child.setName("张明");
        child.setRole(User.Role.CHILD);
        child.setCreatedAt(LocalDateTime.now());
        userRepository.save(child);

        // 老人档案
        ElderProfile profile = new ElderProfile();
        profile.setUserId(elder.getId());
        profile.setAge(72);
        profile.setGender("女");
        profile.setHeight(158);
        profile.setWeight(60);
        profile.setBloodType("A");
        profile.setAddress("北京市朝阳区幸福家园 3 号楼 201");
        profile.setEmergencyContactName("张明");
        profile.setEmergencyContactPhone("13800138002");
        profile.setMedicalHistory("高血压，轻度骨质疏松");
        profile.setCurrentMedications("降压药，钙片");
        profile.setAllergies("无");
        elderProfileRepository.save(profile);

        // 家人关系：张明守护王秀兰
        FamilyRelation relation = new FamilyRelation();
        relation.setChildUserId(child.getId());
        relation.setElderUserId(elder.getId());
        relation.setRelationName("妈妈");
        relation.setCreatedAt(LocalDateTime.now());
        familyRelationRepository.save(relation);

        // 设备：银龄手环 S1
        Device device = new Device();
        device.setElderUserId(elder.getId());
        device.setDeviceName("银龄手环 S1");
        device.setDeviceSn("SC20240001");
        device.setDeviceType("手环");
        device.setBatteryLevel(85);
        device.setIsOnline(true);
        device.setFirmwareVersion("v1.2.0");
        device.setBoundAt(LocalDateTime.now());
        deviceRepository.save(device);

        // 健康数据
        HealthData hd1 = new HealthData();
        hd1.setElderUserId(elder.getId());
        hd1.setHeartRate(78);
        hd1.setSteps(3200);
        hd1.setBloodOxygen(98);
        hd1.setSleepHours(7.5);
        hd1.setRecordedAt(LocalDateTime.now().minusDays(1));
        healthDataRepository.save(hd1);

        HealthData hd2 = new HealthData();
        hd2.setElderUserId(elder.getId());
        hd2.setHeartRate(82);
        hd2.setSteps(4500);
        hd2.setBloodOxygen(97);
        hd2.setSleepHours(6.5);
        hd2.setRecordedAt(LocalDateTime.now());
        healthDataRepository.save(hd2);

        // 告警数据
        Alert alert1 = new Alert();
        alert1.setElderUserId(elder.getId());
        alert1.setChildUserId(child.getId());
        alert1.setAlertType(Alert.AlertType.HEART_RATE);
        alert1.setTitle("心率异常提醒");
        alert1.setContent("王秀兰的心率持续高于 100 bpm，请注意观察。");
        alert1.setIsRead(false);
        alert1.setIsHandled(false);
        alert1.setCreatedAt(LocalDateTime.now().minusDays(2));
        alertRepository.save(alert1);

        Alert alert2 = new Alert();
        alert2.setElderUserId(elder.getId());
        alert2.setChildUserId(child.getId());
        alert2.setAlertType(Alert.AlertType.LOW_BATTERY);
        alert2.setTitle("设备电量低");
        alert2.setContent("银龄手环 S1 电量低于 20%，请及时充电。");
        alert2.setIsRead(true);
        alert2.setIsHandled(false);
        alert2.setCreatedAt(LocalDateTime.now().minusDays(1));
        alertRepository.save(alert2);

        Alert alert3 = new Alert();
        alert3.setElderUserId(elder.getId());
        alert3.setChildUserId(child.getId());
        alert3.setAlertType(Alert.AlertType.SOS);
        alert3.setTitle("紧急求助");
        alert3.setContent("王秀兰触发了 SOS 紧急求助按钮，请立即联系确认安全。");
        alert3.setIsRead(false);
        alert3.setIsHandled(false);
        alert3.setCreatedAt(LocalDateTime.now());
        alertRepository.save(alert3);

        // 消息数据
        Message msg1 = new Message();
        msg1.setFromUserId(child.getId());
        msg1.setToUserId(elder.getId());
        msg1.setContent("妈，今天记得吃药。");
        msg1.setType(Message.MessageType.TEXT);
        msg1.setIsRead(true);
        msg1.setCreatedAt(LocalDateTime.now().minusHours(5));
        messageRepository.save(msg1);

        Message msg2 = new Message();
        msg2.setFromUserId(elder.getId());
        msg2.setToUserId(child.getId());
        msg2.setContent("知道了，已经吃了。");
        msg2.setType(Message.MessageType.TEXT);
        msg2.setIsRead(false);
        msg2.setCreatedAt(LocalDateTime.now().minusHours(4));
        messageRepository.save(msg2);
    }
}
