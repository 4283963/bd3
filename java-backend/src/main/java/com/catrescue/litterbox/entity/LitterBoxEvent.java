package com.catrescue.litterbox.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "litter_box_events")
public class LitterBoxEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "device_id", nullable = false)
    private String deviceId;

    @Column(name = "device_name")
    private String deviceName;

    @Column(name = "cat_chip_id", nullable = false)
    private String catChipId;

    @Column(name = "cat_name")
    private String catName;

    @Column(name = "enter_time", nullable = false)
    private LocalDateTime enterTime;

    @Column(name = "leave_time", nullable = false)
    private LocalDateTime leaveTime;

    @Column(name = "cat_weight_kg")
    private Double catWeightKg;

    @Column(name = "excreta_weight_g")
    private Double excretaWeightG;

    @Column(name = "duration_sec")
    private Integer durationSec;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public LitterBoxEvent() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
    public String getDeviceName() { return deviceName; }
    public void setDeviceName(String deviceName) { this.deviceName = deviceName; }
    public String getCatChipId() { return catChipId; }
    public void setCatChipId(String catChipId) { this.catChipId = catChipId; }
    public String getCatName() { return catName; }
    public void setCatName(String catName) { this.catName = catName; }
    public LocalDateTime getEnterTime() { return enterTime; }
    public void setEnterTime(LocalDateTime enterTime) { this.enterTime = enterTime; }
    public LocalDateTime getLeaveTime() { return leaveTime; }
    public void setLeaveTime(LocalDateTime leaveTime) { this.leaveTime = leaveTime; }
    public Double getCatWeightKg() { return catWeightKg; }
    public void setCatWeightKg(Double catWeightKg) { this.catWeightKg = catWeightKg; }
    public Double getExcretaWeightG() { return excretaWeightG; }
    public void setExcretaWeightG(Double excretaWeightG) { this.excretaWeightG = excretaWeightG; }
    public Integer getDurationSec() { return durationSec; }
    public void setDurationSec(Integer durationSec) { this.durationSec = durationSec; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
