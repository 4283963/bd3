package com.catrescue.litterbox.service;

import com.catrescue.litterbox.dto.DailyStats;
import com.catrescue.litterbox.dto.LitterBoxDataRequest;
import com.catrescue.litterbox.dto.WeeklyHealthReport;
import com.catrescue.litterbox.entity.Cat;
import com.catrescue.litterbox.entity.HealthAlert;
import com.catrescue.litterbox.entity.LitterBoxEvent;
import com.catrescue.litterbox.repository.CatRepository;
import com.catrescue.litterbox.repository.HealthAlertRepository;
import com.catrescue.litterbox.repository.LitterBoxEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

@Service
public class LitterBoxEventService {

    private static final Logger log = LoggerFactory.getLogger(LitterBoxEventService.class);

    private final LitterBoxEventRepository eventRepository;
    private final CatRepository catRepository;
    private final HealthAlertRepository alertRepository;
    private final SimpMessagingTemplate messagingTemplate;

    private static final int ZERO_EXCRETA_THRESHOLD = 3;
    private static final int TIME_WINDOW_HOURS = 24;

    private final Map<String, ReentrantLock> catLocks = new java.util.concurrent.ConcurrentHashMap<>();

    public LitterBoxEventService(LitterBoxEventRepository eventRepository,
                                  CatRepository catRepository,
                                  HealthAlertRepository alertRepository,
                                  SimpMessagingTemplate messagingTemplate) {
        this.eventRepository = eventRepository;
        this.catRepository = catRepository;
        this.alertRepository = alertRepository;
        this.messagingTemplate = messagingTemplate;
    }

    private ReentrantLock getCatLock(String chipId) {
        return catLocks.computeIfAbsent(chipId, k -> new ReentrantLock());
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public LitterBoxEvent processEvent(LitterBoxDataRequest request) {
        String chipId = request.getCatChipId();
        ReentrantLock lock = getCatLock(chipId);
        lock.lock();
        try {
            return doProcessEvent(request);
        } finally {
            lock.unlock();
        }
    }

    private LitterBoxEvent doProcessEvent(LitterBoxDataRequest request) {
        log.info("处理猫砂盆数据: 猫咪={}, 芯片ID={}", request.getCatName(), request.getCatChipId());

        Cat cat = catRepository.findByChipId(request.getCatChipId())
                .orElseGet(() -> {
                    Cat newCat = new Cat();
                    newCat.setChipId(request.getCatChipId());
                    newCat.setName(request.getCatName() != null ? request.getCatName() : "未知猫咪");
                    newCat.setWeight(request.getCatWeightKg());
                    newCat.setHealthStatus("HEALTHY");
                    return catRepository.save(newCat);
                });

        if (request.getCatWeightKg() != null) {
            cat.setWeight(request.getCatWeightKg());
            cat.setLastUpdated(LocalDateTime.now());
            catRepository.save(cat);
        }

        LitterBoxEvent event = new LitterBoxEvent();
        event.setDeviceId(request.getDeviceId());
        event.setDeviceName(request.getDeviceName());
        event.setCatChipId(request.getCatChipId());
        event.setCatName(request.getCatName());
        event.setEnterTime(request.getEnterTime());
        event.setLeaveTime(request.getLeaveTime());
        event.setCatWeightKg(request.getCatWeightKg());
        event.setExcretaWeightG(request.getExcretaWeightG());
        event.setDurationSec(request.getDurationSec());

        event = eventRepository.save(event);

        checkHealthStatus(cat);

        messagingTemplate.convertAndSend("/topic/events", event);
        log.info("事件已通过WebSocket推送");

        return event;
    }

    private void checkHealthStatus(Cat cat) {
        LocalDateTime startTime = LocalDateTime.now().minusHours(TIME_WINDOW_HOURS);
        List<LitterBoxEvent> zeroExcretaEvents = eventRepository.findZeroExcretaEvents(cat.getChipId(), startTime);

        log.info("猫咪 {} 过去{}小时内零排泄次数: {}", cat.getName(), TIME_WINDOW_HOURS, zeroExcretaEvents.size());

        if (zeroExcretaEvents.size() >= ZERO_EXCRETA_THRESHOLD) {
            boolean hasActiveAlert = alertRepository.existsByCatChipIdAndAlertTypeAndIsAcknowledgedFalse(
                    cat.getChipId(), "URINARY_RETENTION");

            if (!hasActiveAlert) {
                HealthAlert alert = new HealthAlert();
                alert.setCatChipId(cat.getChipId());
                alert.setCatName(cat.getName());
                alert.setAlertType("URINARY_RETENTION");
                alert.setMessage(String.format("猫咪 %s 在过去24小时内进入猫砂盆%d次但没有排泄，可能尿闭！",
                        cat.getName(), zeroExcretaEvents.size()));
                alert.setSeverity("CRITICAL");
                alert.setIsAcknowledged(false);
                alertRepository.save(alert);

                cat.setHealthStatus("SICK");
                catRepository.save(cat);

                messagingTemplate.convertAndSend("/topic/alerts", alert);
                log.warn("健康警报已触发: 猫咪 {} 可能尿闭", cat.getName());
            }
        }
    }

    @Transactional(readOnly = true)
    public List<LitterBoxEvent> getRecentEvents(int hours) {
        LocalDateTime startTime = LocalDateTime.now().minusHours(hours);
        return eventRepository.findAllByEnterTimeAfter(startTime);
    }

    @Transactional(readOnly = true)
    public List<LitterBoxEvent> getCatEvents(String catChipId) {
        return eventRepository.findByCatChipIdOrderByEnterTimeDesc(catChipId);
    }

    @Transactional(readOnly = true)
    public List<DailyStats> getDailyStats(String catChipId, int days) {
        LocalDateTime startTime = LocalDateTime.now().minusDays(days);
        List<LitterBoxEvent> events = eventRepository.findByCatChipIdAndEnterTimeAfter(catChipId, startTime);

        Map<LocalDate, List<LitterBoxEvent>> groupedByDate = events.stream()
                .collect(Collectors.groupingBy(e -> e.getEnterTime().toLocalDate()));

        List<DailyStats> stats = new ArrayList<>();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            List<LitterBoxEvent> dayEvents = groupedByDate.getOrDefault(date, Collections.emptyList());

            DailyStats dayStat = new DailyStats();
            dayStat.setDate(date);
            dayStat.setVisitCount(dayEvents.size());
            dayStat.setTotalExcretaG(dayEvents.stream()
                    .mapToDouble(e -> e.getExcretaWeightG() != null ? e.getExcretaWeightG() : 0)
                    .sum());
            dayStat.setAvgDurationSec(dayEvents.stream()
                    .mapToInt(e -> e.getDurationSec() != null ? e.getDurationSec() : 0)
                    .average()
                    .orElse(0));

            stats.add(dayStat);
        }

        return stats;
    }

    @Transactional(readOnly = true)
    public WeeklyHealthReport getWeeklyHealthReport() {
        List<Cat> allCats = catRepository.findAll();
        LocalDateTime startTime = LocalDateTime.now().minusDays(7);
        List<LitterBoxEvent> allEvents = eventRepository.findAllByEnterTimeAfter(startTime);
        List<HealthAlert> activeAlerts = alertRepository.findByIsAcknowledgedFalseOrderByCreatedAtDesc();

        Map<String, List<LitterBoxEvent>> eventsByCat = allEvents.stream()
                .collect(Collectors.groupingBy(LitterBoxEvent::getCatChipId));

        List<WeeklyHealthReport.CatWeeklyStats> catStatsList = new ArrayList<>();
        for (Cat cat : allCats) {
            List<LitterBoxEvent> catEvents = eventsByCat.getOrDefault(cat.getChipId(), Collections.emptyList());

            Map<LocalDate, List<LitterBoxEvent>> groupedByDate = catEvents.stream()
                    .collect(Collectors.groupingBy(e -> e.getEnterTime().toLocalDate()));

            List<DailyStats> dailyStats = new ArrayList<>();
            for (int i = 6; i >= 0; i--) {
                LocalDate date = LocalDate.now().minusDays(i);
                List<LitterBoxEvent> dayEvents = groupedByDate.getOrDefault(date, Collections.emptyList());

                DailyStats dayStat = new DailyStats();
                dayStat.setDate(date);
                dayStat.setVisitCount(dayEvents.size());
                dayStat.setTotalExcretaG(dayEvents.stream()
                        .mapToDouble(e -> e.getExcretaWeightG() != null ? e.getExcretaWeightG() : 0)
                        .sum());
                dayStat.setAvgDurationSec(dayEvents.stream()
                        .mapToInt(e -> e.getDurationSec() != null ? e.getDurationSec() : 0)
                        .average()
                        .orElse(0));
                dailyStats.add(dayStat);
            }

            long zeroExcretaCount = catEvents.stream()
                    .filter(e -> e.getExcretaWeightG() != null && e.getExcretaWeightG() == 0)
                    .count();

            List<HealthAlert> catAlerts = activeAlerts.stream()
                    .filter(a -> a.getCatChipId().equals(cat.getChipId()))
                    .collect(Collectors.toList());

            WeeklyHealthReport.CatWeeklyStats catStats = new WeeklyHealthReport.CatWeeklyStats();
            catStats.setChipId(cat.getChipId());
            catStats.setName(cat.getName());
            catStats.setBreed(cat.getBreed());
            catStats.setWeight(cat.getWeight());
            catStats.setHealthStatus(cat.getHealthStatus());
            catStats.setTotalVisits(catEvents.size());
            catStats.setZeroExcretaCount(zeroExcretaCount);
            catStats.setDailyStats(dailyStats);
            catStats.setAlerts(catAlerts);
            catStatsList.add(catStats);
        }

        WeeklyHealthReport report = new WeeklyHealthReport();
        report.setGeneratedAt(LocalDateTime.now());
        report.setTotalCats(allCats.size());
        report.setHealthyCats((int) allCats.stream().filter(c -> "HEALTHY".equals(c.getHealthStatus())).count());
        report.setSickCats((int) allCats.stream().filter(c -> "SICK".equals(c.getHealthStatus())).count());
        report.setActiveAlerts(activeAlerts.size());
        report.setCatStats(catStatsList);
        return report;
    }
}
