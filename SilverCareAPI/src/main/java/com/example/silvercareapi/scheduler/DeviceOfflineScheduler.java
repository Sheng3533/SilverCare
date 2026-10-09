package com.example.silvercareapi.scheduler;

import com.example.silvercareapi.service.DeviceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 设备离线定时巡检：每隔固定时间扫描一次，为超时未上报的设备生成离线告警。
 * 告警去重由 DeviceService.checkDeviceOffline 内部处理（同一设备在去重窗口内只生成一次）。
 */
@Component
public class DeviceOfflineScheduler {

    private static final Logger log = LoggerFactory.getLogger(DeviceOfflineScheduler.class);

    private final DeviceService deviceService;

    public DeviceOfflineScheduler(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    /** 每 15 分钟巡检一次，离线阈值 30 分钟 */
    @Scheduled(fixedDelay = 15 * 60 * 1000)
    public void scanOfflineDevices() {
        try {
            int generated = deviceService.checkDeviceOffline(30);
            if (generated > 0) {
                log.info("离线巡检：本次生成 {} 条设备离线告警", generated);
            }
        } catch (Exception e) {
            log.warn("离线巡检执行失败：{}", e.getMessage());
        }
    }
}
