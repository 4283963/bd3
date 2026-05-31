package com.catrescue.litterbox.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class LoiteringDetectionScheduler {

    private static final Logger log = LoggerFactory.getLogger(LoiteringDetectionScheduler.class);

    private final OccupancyService occupancyService;

    public LoiteringDetectionScheduler(OccupancyService occupancyService) {
        this.occupancyService = occupancyService;
    }

    @Scheduled(fixedRate = 30000)
    public void detectLoiteringCats() {
        log.debug("定时检测赖着不走的猫咪...");
        occupancyService.checkLoiteringCats();
    }
}
