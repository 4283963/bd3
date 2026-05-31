package com.catrescue.litterbox.controller;

import com.catrescue.litterbox.dto.*;
import com.catrescue.litterbox.entity.LitterBoxEvent;
import com.catrescue.litterbox.entity.LitterBoxOccupancy;
import com.catrescue.litterbox.service.LitterBoxEventService;
import com.catrescue.litterbox.service.OccupancyService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/litter-box")
public class LitterBoxController {

    private static final Logger log = LoggerFactory.getLogger(LitterBoxController.class);

    private final LitterBoxEventService eventService;
    private final OccupancyService occupancyService;

    public LitterBoxController(LitterBoxEventService eventService, OccupancyService occupancyService) {
        this.eventService = eventService;
        this.occupancyService = occupancyService;
    }

    @PostMapping("/data")
    public ResponseEntity<LitterBoxEvent> receiveData(@Valid @RequestBody LitterBoxDataRequest request) {
        log.info("收到猫砂盆数据: deviceId={}, catChipId={}", request.getDeviceId(), request.getCatChipId());
        LitterBoxEvent event = eventService.processEvent(request);
        occupancyService.handleCatLeave(request.getDeviceId());
        return ResponseEntity.ok(event);
    }

    @PostMapping("/enter")
    public ResponseEntity<String> receiveEnterNotification(@Valid @RequestBody EnterNotificationRequest request) {
        log.info("收到猫咪进入通知: deviceId={}, catName={}", request.getDeviceId(), request.getCatName());
        occupancyService.handleEnterNotification(request);
        return ResponseEntity.ok("ok");
    }

    @PostMapping("/heartbeat")
    public ResponseEntity<String> receiveHeartbeat(@Valid @RequestBody HeartbeatRequest request) {
        occupancyService.handleHeartbeat(request);
        return ResponseEntity.ok("ok");
    }

    @GetMapping("/events")
    public ResponseEntity<List<LitterBoxEvent>> getRecentEvents(
            @RequestParam(defaultValue = "24") int hours) {
        return ResponseEntity.ok(eventService.getRecentEvents(hours));
    }

    @GetMapping("/events/cat/{catChipId}")
    public ResponseEntity<List<LitterBoxEvent>> getCatEvents(@PathVariable String catChipId) {
        return ResponseEntity.ok(eventService.getCatEvents(catChipId));
    }

    @GetMapping("/stats/daily/{catChipId}")
    public ResponseEntity<List<DailyStats>> getDailyStats(
            @PathVariable String catChipId,
            @RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(eventService.getDailyStats(catChipId, days));
    }

    @GetMapping("/report/weekly")
    public ResponseEntity<WeeklyHealthReport> getWeeklyHealthReport() {
        log.info("生成本周猫咪健康报表");
        WeeklyHealthReport report = eventService.getWeeklyHealthReport();
        return ResponseEntity.ok(report);
    }

    @GetMapping("/occupancy")
    public ResponseEntity<List<LitterBoxOccupancy>> getOccupancyStatus() {
        return ResponseEntity.ok(occupancyService.getAllOccupancies());
    }
}
