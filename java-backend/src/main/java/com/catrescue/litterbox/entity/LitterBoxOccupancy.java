package com.catrescue.litterbox.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "litter_box_occupancy")
public class LitterBoxOccupancy {
    @Id
    @Column(name = "device_id", nullable = false, unique = true)
    private String deviceId;

    @Column(name = "device_name")
    private String deviceName;

    @Column(name = "cat_chip_id")
    private String catChipId;

    @Column(name = "cat_name")
    private String catName;

    @Column(name = "enter_time")
    private LocalDateTime enterTime;

    @Column(name = "cat_weight_kg")
    private Double catWeightKg;

    @Column(name = "is_occupied")
    private Boolean isOccupied = false;

    @Column(name = "last_heartbeat")
    private LocalDateTime lastHeartbeat;

    @Column(name = "loitering_notified")
    private Boolean loiteringNotified = false;

    @Column(name = "vibration_sent")
    private Boolean vibrationSent = false;

    public LitterBoxOccupancy() {}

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
    public Double getCatWeightKg() { return catWeightKg; }
    public void setCatWeightKg(Double catWeightKg) { this.catWeightKg = catWeightKg; }
    public Boolean getIsOccupied() { return isOccupied; }
    public void setIsOccupied(Boolean isOccupied) { this.isOccupied = isOccupied; }
    public LocalDateTime getLastHeartbeat() { return lastHeartbeat; }
    public void setLastHeartbeat(LocalDateTime lastHeartbeat) { this.lastHeartbeat = lastHeartbeat; }
    public Boolean getLoiteringNotified() { return loiteringNotified; }
    public void setLoiteringNotified(Boolean loiteringNotified) { this.loiteringNotified = loiteringNotified; }
    public Boolean getVibrationSent() { return vibrationSent; }
    public void setVibrationSent(Boolean vibrationSent) { this.vibrationSent = vibrationSent; }
}
