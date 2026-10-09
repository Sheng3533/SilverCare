-- ============================================================
-- SilverCare MySQL 数据库初始化脚本
-- 1. 启动 SpringBoot 后会自动建表（ddl-auto=update）
-- 2. data.sql 启动时自动执行，仅当对应表为空时才插入
-- ============================================================

-- 仅当表为空时插入
INSERT INTO users (phone, password, name, role, avatar, created_at)
SELECT * FROM (SELECT '13800138001' AS phone, '123456' AS password, '王秀兰' AS name, 'ELDER' AS role, NULL AS avatar, '2026-03-15 09:00:00' AS created_at) t
WHERE NOT EXISTS (SELECT 1 FROM users WHERE phone = '13800138001');

INSERT INTO users (phone, password, name, role, avatar, created_at)
SELECT * FROM (SELECT '13800138002' AS phone, '123456' AS password, '张明' AS name, 'CHILD' AS role, NULL AS avatar, '2026-03-15 09:05:00' AS created_at) t
WHERE NOT EXISTS (SELECT 1 FROM users WHERE phone = '13800138002');

INSERT INTO users (phone, password, name, role, avatar, created_at)
SELECT * FROM (SELECT '13800138003' AS phone, '123456' AS password, '李大爷' AS name, 'ELDER' AS role, NULL AS avatar, '2026-04-01 10:00:00' AS created_at) t
WHERE NOT EXISTS (SELECT 1 FROM users WHERE phone = '13800138003');

INSERT INTO users (phone, password, name, role, avatar, created_at)
SELECT * FROM (SELECT '13800138004' AS phone, '123456' AS password, '李芳' AS name, 'CHILD' AS role, NULL AS avatar, '2026-04-01 10:05:00' AS created_at) t
WHERE NOT EXISTS (SELECT 1 FROM users WHERE phone = '13800138004');

INSERT INTO elder_profiles (user_id, age, gender, height, weight, blood_type, address, emergency_contact_name, emergency_contact_phone, medical_history, current_medications, allergies)
SELECT 1, 72, '女', 158, 60, 'A', '北京市朝阳区幸福家园3号楼201', '张明', '13800138002', '高血压，轻度骨质疏松', '降压药，钙片', '无'
WHERE NOT EXISTS (SELECT 1 FROM elder_profiles WHERE user_id = 1);

INSERT INTO elder_profiles (user_id, age, gender, height, weight, blood_type, address, emergency_contact_name, emergency_contact_phone, medical_history, current_medications, allergies)
SELECT 3, 75, '男', 170, 65, 'O', '北京市海淀区学院路5号院1栋302', '李芳', '13800138004', '糖尿病，冠心病', '二甲双胍', '青霉素'
WHERE NOT EXISTS (SELECT 1 FROM elder_profiles WHERE user_id = 3);

INSERT INTO family_relations (child_user_id, elder_user_id, relation_name, created_at)
SELECT 2, 1, '妈妈', '2026-03-15 09:10:00'
WHERE NOT EXISTS (SELECT 1 FROM family_relations WHERE child_user_id = 2 AND elder_user_id = 1);

INSERT INTO family_relations (child_user_id, elder_user_id, relation_name, created_at)
SELECT 4, 3, '爸爸', '2026-04-01 10:10:00'
WHERE NOT EXISTS (SELECT 1 FROM family_relations WHERE child_user_id = 4 AND elder_user_id = 3);

INSERT INTO devices (elder_user_id, device_name, device_sn, device_type, battery_level, is_online, firmware_version, bound_at)
SELECT 1, '银龄手环 S1', 'SC20240001', '手环', 85, TRUE, 'v1.2.0', '2024-03-15 09:30:00'
WHERE NOT EXISTS (SELECT 1 FROM devices WHERE device_sn = 'SC20240001');

INSERT INTO devices (elder_user_id, device_name, device_sn, device_type, battery_level, is_online, firmware_version, bound_at)
SELECT 3, '银龄手环 S1', 'SC20240002', '手环', 15, FALSE, 'v1.1.5', '2024-04-01 10:30:00'
WHERE NOT EXISTS (SELECT 1 FROM devices WHERE device_sn = 'SC20240002');

INSERT INTO health_data (elder_user_id, heart_rate, steps, blood_oxygen, sleep_hours, recorded_at)
SELECT 1, 75, 3200, 98, 7.5, '2026-07-17 22:00:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM health_data WHERE elder_user_id = 1 AND recorded_at = '2026-07-17 22:00:00');

INSERT INTO health_data (elder_user_id, heart_rate, steps, blood_oxygen, sleep_hours, recorded_at)
SELECT 1, 78, 4500, 97, 8.0, '2026-07-18 22:00:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM health_data WHERE elder_user_id = 1 AND recorded_at = '2026-07-18 22:00:00');

INSERT INTO health_data (elder_user_id, heart_rate, steps, blood_oxygen, sleep_hours, recorded_at)
SELECT 1, 82, 5100, 96, 6.5, '2026-07-19 22:00:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM health_data WHERE elder_user_id = 1 AND recorded_at = '2026-07-19 22:00:00');

INSERT INTO health_data (elder_user_id, heart_rate, steps, blood_oxygen, sleep_hours, recorded_at)
SELECT 1, 95, 2800, 94, 5.5, '2026-07-20 22:00:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM health_data WHERE elder_user_id = 1 AND recorded_at = '2026-07-20 22:00:00');

INSERT INTO health_data (elder_user_id, heart_rate, steps, blood_oxygen, sleep_hours, recorded_at)
SELECT 1, 80, 3800, 97, 7.0, '2026-07-21 22:00:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM health_data WHERE elder_user_id = 1 AND recorded_at = '2026-07-21 22:00:00');

INSERT INTO health_data (elder_user_id, heart_rate, steps, blood_oxygen, sleep_hours, recorded_at)
SELECT 1, 76, 4200, 98, 7.5, '2026-07-22 22:00:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM health_data WHERE elder_user_id = 1 AND recorded_at = '2026-07-22 22:00:00');

INSERT INTO health_data (elder_user_id, heart_rate, steps, blood_oxygen, sleep_hours, recorded_at)
SELECT 1, 82, 4500, 97, 6.5, '2026-07-23 08:00:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM health_data WHERE elder_user_id = 1 AND recorded_at = '2026-07-23 08:00:00');

INSERT INTO health_data (elder_user_id, heart_rate, steps, blood_oxygen, sleep_hours, recorded_at)
SELECT 3, 85, 1500, 95, 6.0, '2026-07-21 22:00:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM health_data WHERE elder_user_id = 3 AND recorded_at = '2026-07-21 22:00:00');

INSERT INTO health_data (elder_user_id, heart_rate, steps, blood_oxygen, sleep_hours, recorded_at)
SELECT 3, 90, 1200, 93, 5.0, '2026-07-22 22:00:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM health_data WHERE elder_user_id = 3 AND recorded_at = '2026-07-22 22:00:00');

INSERT INTO health_data (elder_user_id, heart_rate, steps, blood_oxygen, sleep_hours, recorded_at)
SELECT 3, 88, 1800, 94, 5.5, '2026-07-23 08:00:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM health_data WHERE elder_user_id = 3 AND recorded_at = '2026-07-23 08:00:00');

INSERT INTO alerts (elder_user_id, child_user_id, alert_type, title, content, is_read, is_handled, created_at)
SELECT 1, 2, 'HEART_RATE', '心率异常提醒', '王秀兰的心率持续高于 100 bpm，请注意观察。', FALSE, FALSE, '2026-07-21 14:30:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM alerts WHERE elder_user_id = 1 AND title = '心率异常提醒' AND created_at = '2026-07-21 14:30:00');

INSERT INTO alerts (elder_user_id, child_user_id, alert_type, title, content, is_read, is_handled, created_at)
SELECT 1, 2, 'LOW_BATTERY', '设备电量低', '银龄手环 S1 电量低于 20%，请及时充电。', TRUE, FALSE, '2026-07-22 09:15:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM alerts WHERE elder_user_id = 1 AND title = '设备电量低' AND created_at = '2026-07-22 09:15:00');

INSERT INTO alerts (elder_user_id, child_user_id, alert_type, title, content, is_read, is_handled, created_at)
SELECT 1, 2, 'SOS', '紧急求助', '王秀兰触发了 SOS 紧急求助按钮，请立即联系确认安全。', FALSE, FALSE, '2026-07-23 10:00:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM alerts WHERE elder_user_id = 1 AND title = '紧急求助' AND created_at = '2026-07-23 10:00:00');

INSERT INTO alerts (elder_user_id, child_user_id, alert_type, title, content, is_read, is_handled, created_at)
SELECT 1, 2, 'WEEKLY_REPORT', '健康周报已生成', '王秀兰本周健康周报已生成，点击查看详情。', TRUE, TRUE, '2026-07-22 08:00:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM alerts WHERE elder_user_id = 1 AND title = '健康周报已生成' AND created_at = '2026-07-22 08:00:00');

INSERT INTO alerts (elder_user_id, child_user_id, alert_type, title, content, is_read, is_handled, created_at)
SELECT 3, 4, 'HEART_RATE', '心率异常提醒', '李大爷的心率达到 110 bpm，超出正常范围。', FALSE, FALSE, '2026-07-23 09:30:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM alerts WHERE elder_user_id = 3 AND title = '心率异常提醒' AND created_at = '2026-07-23 09:30:00');

INSERT INTO alerts (elder_user_id, child_user_id, alert_type, title, content, is_read, is_handled, created_at)
SELECT 3, 4, 'DEVICE_OFFLINE', '设备离线', '银龄手环 S1 已离线超过 1 小时，请检查设备状态。', FALSE, FALSE, '2026-07-23 07:00:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM alerts WHERE elder_user_id = 3 AND title = '设备离线' AND created_at = '2026-07-23 07:00:00');

INSERT INTO alerts (elder_user_id, child_user_id, alert_type, title, content, is_read, is_handled, created_at)
SELECT 1, 2, 'FALL', '跌倒告警', '检测到王秀兰可能发生跌倒，请立即确认。', FALSE, FALSE, '2026-07-23 11:20:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM alerts WHERE elder_user_id = 1 AND title = '跌倒告警' AND created_at = '2026-07-23 11:20:00');

INSERT INTO messages (from_user_id, to_user_id, content, type, is_read, created_at)
SELECT 2, 1, '妈，今天记得吃药。', 'TEXT', TRUE, '2026-07-23 06:00:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM messages WHERE from_user_id = 2 AND to_user_id = 1 AND created_at = '2026-07-23 06:00:00');

INSERT INTO messages (from_user_id, to_user_id, content, type, is_read, created_at)
SELECT 2, 1, '血压药是饭后半小时吃。', 'TEXT', TRUE, '2026-07-23 06:01:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM messages WHERE from_user_id = 2 AND to_user_id = 1 AND created_at = '2026-07-23 06:01:00');

INSERT INTO messages (from_user_id, to_user_id, content, type, is_read, created_at)
SELECT 1, 2, '知道了，已经吃了。', 'TEXT', TRUE, '2026-07-23 07:00:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM messages WHERE from_user_id = 1 AND to_user_id = 2 AND created_at = '2026-07-23 07:00:00');

INSERT INTO messages (from_user_id, to_user_id, content, type, is_read, created_at)
SELECT 1, 2, '今天天气好，我去公园散步了。', 'TEXT', FALSE, '2026-07-23 09:30:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM messages WHERE from_user_id = 1 AND to_user_id = 2 AND created_at = '2026-07-23 09:30:00');

INSERT INTO messages (from_user_id, to_user_id, content, type, is_read, created_at)
SELECT 2, 1, '好的妈，注意安全，别走太远。', 'TEXT', FALSE, '2026-07-23 09:35:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM messages WHERE from_user_id = 2 AND to_user_id = 1 AND created_at = '2026-07-23 09:35:00');

INSERT INTO messages (from_user_id, to_user_id, content, type, is_read, created_at)
SELECT 4, 3, '爸，记得测血糖。', 'TEXT', TRUE, '2026-07-23 07:30:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM messages WHERE from_user_id = 4 AND to_user_id = 3 AND created_at = '2026-07-23 07:30:00');

INSERT INTO messages (from_user_id, to_user_id, content, type, is_read, created_at)
SELECT 4, 3, '药我给您放桌上了。', 'TEXT', FALSE, '2026-07-23 08:00:00' FROM dual
WHERE NOT EXISTS (SELECT 1 FROM messages WHERE from_user_id = 4 AND to_user_id = 3 AND created_at = '2026-07-23 08:00:00');

-- Medications 初始化数据
INSERT INTO medications (user_id, name, dose, frequency, indication, reminder_time, is_enabled, remaining_days, created_at)
SELECT 1, '降压药', '1片', '每日2次（08:00 / 15:00）', '高血压', '08:00:00', true, 15, NOW()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM medications WHERE user_id = 1 AND name = '降压药');

INSERT INTO medications (user_id, name, dose, frequency, indication, reminder_time, is_enabled, remaining_days, created_at)
SELECT 1, '钙片', '1粒', '每日1次（08:00）', '骨质疏松', '08:00:00', true, 30, NOW()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM medications WHERE user_id = 1 AND name = '钙片');

INSERT INTO medications (user_id, name, dose, frequency, indication, reminder_time, is_enabled, remaining_days, created_at)
SELECT 1, '安神药', '2片', '每日1次（20:00）', '助眠', '20:00:00', false, 20, NOW()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM medications WHERE user_id = 1 AND name = '安神药');
