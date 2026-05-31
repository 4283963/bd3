package com.catrescue.litterbox.dto;

import java.time.LocalDate;

public class DailyStats {
    private LocalDate date;
    private Integer visitCount;
    private Double totalExcretaG;
    private Double avgDurationSec;

    public DailyStats() {}

    public DailyStats(LocalDate date, Integer visitCount, Double totalExcretaG, Double avgDurationSec) {
        this.date = date;
        this.visitCount = visitCount;
        this.totalExcretaG = totalExcretaG;
        this.avgDurationSec = avgDurationSec;
    }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public Integer getVisitCount() { return visitCount; }
    public void setVisitCount(Integer visitCount) { this.visitCount = visitCount; }
    public Double getTotalExcretaG() { return totalExcretaG; }
    public void setTotalExcretaG(Double totalExcretaG) { this.totalExcretaG = totalExcretaG; }
    public Double getAvgDurationSec() { return avgDurationSec; }
    public void setAvgDurationSec(Double avgDurationSec) { this.avgDurationSec = avgDurationSec; }
}
