package com.example.silvercareapi.scheduler;

import com.example.silvercareapi.service.CheckInService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 漏打卡定时巡检：每隔固定时间扫描一次，为「超过设定时点仍未平安打卡」的老人生成 MISSING_CHECKIN 告警。
 * 告警去重由 CheckInService.checkMissingCheckIns 内部处理（同一老人 24 小时内只生成一次）。
 */
@Component
public class CheckInMissedScheduler {

    private static final Logger log = LoggerFactory.getLogger(CheckInMissedScheduler.class);

    private final CheckInService checkInService;

    public CheckInMissedScheduler(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    /** 每 30 分钟巡检一次，判定时点为 21 点（晚上 9 点） */
    @Scheduled(fixedDelay = 30 * 60 * 1000)
    public void scanMissingCheckIns() {
        try {
            int generated = checkInService.checkMissingCheckIns(21);
            if (generated > 0) {
                log.info("打卡巡检：本次生成 {} 条漏打卡告警", generated);
            }
        } catch (Exception e) {
            log.warn("打卡巡检执行失败：{}", e.getMessage());
        }
    }
}
