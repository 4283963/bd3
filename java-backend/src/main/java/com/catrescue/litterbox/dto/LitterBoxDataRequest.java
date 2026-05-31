package com.catrescue.litterbox.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class LitterBoxDataRequest {
    @NotBlank(message = "设备ID不能为空")
    private String deviceId;

    private String deviceName;

    @NotBlank(message = "猫咪芯片ID不能为空")
    private String catChipId;

    private String catName;

    @NotNull(message = "进入时间不能为空")
    private LocalDateTime enterTime;

    @NotNull(message = "离开时间不能为空")
    private LocalDateTime leaveTime;

    private Double catWeightKg;

    private Double excretaWeightG;

    private Integer durationSec;

    public LitterBoxDataRequest() {}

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
}
