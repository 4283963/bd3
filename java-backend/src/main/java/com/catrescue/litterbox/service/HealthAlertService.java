package com.catrescue.litterbox.service;

import com.catrescue.litterbox.entity.HealthAlert;
import com.catrescue.litterbox.repository.HealthAlertRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HealthAlertService {

    private static final Logger log = LoggerFactory.getLogger(HealthAlertService.class);

    private final HealthAlertRepository alertRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public HealthAlertService(HealthAlertRepository alertRepository, SimpMessagingTemplate messagingTemplate) {
        this.alertRepository = alertRepository;
        this.messagingTemplate = messagingTemplate;
    }

    public List<HealthAlert> getActiveAlerts() {
        return alertRepository.findByIsAcknowledgedFalseOrderByCreatedAtDesc();
    }

    public List<HealthAlert> getCatAlerts(String catChipId) {
        return alertRepository.findByCatChipIdOrderByCreatedAtDesc(catChipId);
    }

    public HealthAlert acknowledgeAlert(Long alertId) {
        return alertRepository.findById(alertId)
                .map(alert -> {
                    alert.setIsAcknowledged(true);
                    HealthAlert saved = alertRepository.save(alert);
                    messagingTemplate.convertAndSend("/topic/alerts/acknowledged", saved);
                    return saved;
                })
                .orElseThrow(() -> new RuntimeException("警报不存在: " + alertId));
    }

    public List<HealthAlert> getAllAlerts() {
        return alertRepository.findAll();
    }
}
