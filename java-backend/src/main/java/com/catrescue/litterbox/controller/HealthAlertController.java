package com.catrescue.litterbox.controller;

import com.catrescue.litterbox.entity.HealthAlert;
import com.catrescue.litterbox.service.HealthAlertService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class HealthAlertController {

    private static final Logger log = LoggerFactory.getLogger(HealthAlertController.class);

    private final HealthAlertService alertService;

    public HealthAlertController(HealthAlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    public ResponseEntity<List<HealthAlert>> getAllAlerts() {
        return ResponseEntity.ok(alertService.getAllAlerts());
    }

    @GetMapping("/active")
    public ResponseEntity<List<HealthAlert>> getActiveAlerts() {
        return ResponseEntity.ok(alertService.getActiveAlerts());
    }

    @GetMapping("/cat/{catChipId}")
    public ResponseEntity<List<HealthAlert>> getCatAlerts(@PathVariable String catChipId) {
        return ResponseEntity.ok(alertService.getCatAlerts(catChipId));
    }

    @PostMapping("/{alertId}/acknowledge")
    public ResponseEntity<HealthAlert> acknowledgeAlert(@PathVariable Long alertId) {
        return ResponseEntity.ok(alertService.acknowledgeAlert(alertId));
    }
}
