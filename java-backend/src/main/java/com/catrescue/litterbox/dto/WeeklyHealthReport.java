package com.catrescue.litterbox.dto;

import com.catrescue.litterbox.entity.HealthAlert;

import java.time.LocalDateTime;
import java.util.List;

public class WeeklyHealthReport {
    private LocalDateTime generatedAt;
    private int totalCats;
    private int healthyCats;
    private int sickCats;
    private int activeAlerts;
    private List<CatWeeklyStats> catStats;

    public WeeklyHealthReport() {}

    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }
    public int getTotalCats() { return totalCats; }
    public void setTotalCats(int totalCats) { this.totalCats = totalCats; }
    public int getHealthyCats() { return healthyCats; }
    public void setHealthyCats(int healthyCats) { this.healthyCats = healthyCats; }
    public int getSickCats() { return sickCats; }
    public void setSickCats(int sickCats) { this.sickCats = sickCats; }
    public int getActiveAlerts() { return activeAlerts; }
    public void setActiveAlerts(int activeAlerts) { this.activeAlerts = activeAlerts; }
    public List<CatWeeklyStats> getCatStats() { return catStats; }
    public void setCatStats(List<CatWeeklyStats> catStats) { this.catStats = catStats; }

    public static class CatWeeklyStats {
        private String chipId;
        private String name;
        private String breed;
        private Double weight;
        private String healthStatus;
        private int totalVisits;
        private long zeroExcretaCount;
        private List<DailyStats> dailyStats;
        private List<HealthAlert> alerts;

        public CatWeeklyStats() {}

        public String getChipId() { return chipId; }
        public void setChipId(String chipId) { this.chipId = chipId; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getBreed() { return breed; }
        public void setBreed(String breed) { this.breed = breed; }
        public Double getWeight() { return weight; }
        public void setWeight(Double weight) { this.weight = weight; }
        public String getHealthStatus() { return healthStatus; }
        public void setHealthStatus(String healthStatus) { this.healthStatus = healthStatus; }
        public int getTotalVisits() { return totalVisits; }
        public void setTotalVisits(int totalVisits) { this.totalVisits = totalVisits; }
        public long getZeroExcretaCount() { return zeroExcretaCount; }
        public void setZeroExcretaCount(long zeroExcretaCount) { this.zeroExcretaCount = zeroExcretaCount; }
        public List<DailyStats> getDailyStats() { return dailyStats; }
        public void setDailyStats(List<DailyStats> dailyStats) { this.dailyStats = dailyStats; }
        public List<HealthAlert> getAlerts() { return alerts; }
        public void setAlerts(List<HealthAlert> alerts) { this.alerts = alerts; }
    }
}
