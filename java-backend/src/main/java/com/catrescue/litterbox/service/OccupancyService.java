package com.catrescue.litterbox.service;

import com.catrescue.litterbox.dto.EnterNotificationRequest;
import com.catrescue.litterbox.dto.HeartbeatRequest;
import com.catrescue.litterbox.dto.VibrationCommand;
import com.catrescue.litterbox.entity.LitterBoxOccupancy;
import com.catrescue.litterbox.repository.LitterBoxOccupancyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class OccupancyService {

    private static final Logger log = LoggerFactory.getLogger(OccupancyService.class);

    private final LitterBoxOccupancyRepository occupancyRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final RestTemplate restTemplate;

    @Value("${loitering.threshold-seconds:300}")
    private int loiteringThresholdSeconds;

    @Value("${loitering.vibration.intensity:3}")
    private int vibrationIntensity;

    @Value("${loitering.vibration.duration-ms:2000}")
    private int vibrationDurationMs;

    private final Map<String, String> deviceEndpoints = new java.util.concurrent.ConcurrentHashMap<>();

    public OccupancyService(LitterBoxOccupancyRepository occupancyRepository,
                            SimpMessagingTemplate messagingTemplate) {
        this.occupancyRepository = occupancyRepository;
        this.messagingTemplate = messagingTemplate;
        this.restTemplate = new RestTemplate();
    }

    public void registerDevice(String deviceId, String endpoint) {
        deviceEndpoints.put(deviceId, endpoint);
    }

    @Transactional
    public void handleEnterNotification(EnterNotificationRequest request) {
        log.info("猫咪进入通知: 设备={}, 猫咪={}", request.getDeviceId(), request.getCatName());

        LitterBoxOccupancy occupancy = occupancyRepository.findById(request.getDeviceId())
                .orElseGet(() -> {
                    LitterBoxOccupancy newOccupancy = new LitterBoxOccupancy();
                    newOccupancy.setDeviceId(request.getDeviceId());
                    return newOccupancy;
                });

        occupancy.setDeviceName(request.getDeviceName());
        occupancy.setCatChipId(request.getCatChipId());
        occupancy.setCatName(request.getCatName());
        occupancy.setEnterTime(request.getEnterTime());
        occupancy.setCatWeightKg(request.getCatWeightKg());
        occupancy.setIsOccupied(true);
        occupancy.setLastHeartbeat(LocalDateTime.now());
        occupancy.setLoiteringNotified(false);
        occupancy.setVibrationSent(false);

        occupancyRepository.save(occupancy);

        messagingTemplate.convertAndSend("/topic/occupancy", occupancy);
    }

    @Transactional
    public void handleHeartbeat(HeartbeatRequest request) {
        log.debug("心跳: 设备={}, 猫咪={}, 停留={}s", request.getDeviceId(), request.getCatName(), request.getDurationSec());

        occupancyRepository.findById(request.getDeviceId()).ifPresent(occupancy -> {
            if (occupancy.getIsOccupied()) {
                occupancy.setLastHeartbeat(LocalDateTime.now());
                occupancyRepository.save(occupancy);
            }
        });
    }

    @Transactional
    public void handleCatLeave(String deviceId) {
        log.info("猫咪离开: 设备={}", deviceId);

        occupancyRepository.findById(deviceId).ifPresent(occupancy -> {
            occupancy.setIsOccupied(false);
            occupancy.setCatChipId(null);
            occupancy.setCatName(null);
            occupancy.setEnterTime(null);
            occupancy.setLoiteringNotified(false);
            occupancy.setVibrationSent(false);
            occupancyRepository.save(occupancy);

            messagingTemplate.convertAndSend("/topic/occupancy", occupancy);
        });
    }

    @Transactional(readOnly = true)
    public List<LitterBoxOccupancy> getAllOccupancies() {
        return occupancyRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<LitterBoxOccupancy> getOccupiedBoxes() {
        return occupancyRepository.findByIsOccupiedTrue();
    }

    public void checkLoiteringCats() {
        List<LitterBoxOccupancy> occupiedBoxes = occupancyRepository.findByIsOccupiedTrue();
        LocalDateTime now = LocalDateTime.now();

        for (LitterBoxOccupancy occupancy : occupiedBoxes) {
            if (occupancy.getEnterTime() == null) continue;

            long durationSec = Duration.between(occupancy.getEnterTime(), now).getSeconds();

            if (durationSec >= loiteringThresholdSeconds && !occupancy.getLoiteringNotified()) {
                log.warn("🚨 猫咪 [{}] 在猫砂盆 [{}] 赖了 {} 秒（超过 {} 秒阈值），标记为赖着不走！",
                        occupancy.getCatName(), occupancy.getDeviceName(), durationSec, loiteringThresholdSeconds);

                occupancy.setLoiteringNotified(true);
                occupancyRepository.save(occupancy);

                Map<String, Object> loiteringEvent = Map.of(
                        "type", "LOITERING",
                        "deviceId", occupancy.getDeviceId(),
                        "deviceName", occupancy.getDeviceName() != null ? occupancy.getDeviceName() : "",
                        "catChipId", occupancy.getCatChipId() != null ? occupancy.getCatChipId() : "",
                        "catName", occupancy.getCatName() != null ? occupancy.getCatName() : "",
                        "durationSec", durationSec,
                        "message", String.format("猫咪 %s 在猫砂盆里赖了 %d 分钟不走，正在发送震动提醒...",
                                occupancy.getCatName(), durationSec / 60)
                );
                messagingTemplate.convertAndSend("/topic/loitering", loiteringEvent);

                sendVibrationCommand(occupancy);
            }
        }
    }

    private void sendVibrationCommand(LitterBoxOccupancy occupancy) {
        if (occupancy.getVibrationSent()) {
            return;
        }

        String endpoint = deviceEndpoints.getOrDefault(occupancy.getDeviceId(),
                "http://localhost:9090/api/command/vibrate");

        VibrationCommand command = new VibrationCommand(
                "VIBRATE",
                occupancy.getDeviceId(),
                vibrationIntensity,
                vibrationDurationMs,
                String.format("温柔提醒：%s 该出来啦～", occupancy.getCatName())
        );

        try {
            log.info("向设备 [{}] 发送震动指令: 强度={}, 持续={}ms", occupancy.getDeviceId(), vibrationIntensity, vibrationDurationMs);
            restTemplate.postForObject(endpoint, command, String.class);

            occupancy.setVibrationSent(true);
            occupancyRepository.save(occupancy);

            log.info("震动指令已发送成功 - 猫咪: {}", occupancy.getCatName());
        } catch (Exception e) {
            log.error("发送震动指令失败: {}", e.getMessage());
        }
    }
}
