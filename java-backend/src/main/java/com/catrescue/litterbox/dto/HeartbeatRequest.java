package com.catrescue.litterbox.dto;

import jakarta.validation.constraints.NotBlank;

public class HeartbeatRequest {
    @NotBlank(message = "设备ID不能为空")
    private String deviceId;

    private String deviceName;
    private String catChipId;
    private String catName;
    private String enterTime;
    private Integer durationSec;

    public HeartbeatRequest() {}

    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
    public String getDeviceName() { return deviceName; }
    public void setDeviceName(String deviceName) { this.deviceName = deviceName; }
    public String getCatChipId() { return catChipId; }
    public void setCatChipId(String catChipId) { this.catChipId = catChipId; }
    public String getCatName() { return catName; }
    public void setCatName(String catName) { this.catName = catName; }
    public String getEnterTime() { return enterTime; }
    public void setEnterTime(String enterTime) { this.enterTime = enterTime; }
    public Integer getDurationSec() { return durationSec; }
    public void setDurationSec(Integer durationSec) { this.durationSec = durationSec; }
}
