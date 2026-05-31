package com.catrescue.litterbox.dto;

public class VibrationCommand {
    private String command;
    private String deviceId;
    private int intensity;
    private int durationMs;
    private String message;

    public VibrationCommand() {}

    public VibrationCommand(String command, String deviceId, int intensity, int durationMs, String message) {
        this.command = command;
        this.deviceId = deviceId;
        this.intensity = intensity;
        this.durationMs = durationMs;
        this.message = message;
    }

    public String getCommand() { return command; }
    public void setCommand(String command) { this.command = command; }
    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
    public int getIntensity() { return intensity; }
    public void setIntensity(int intensity) { this.intensity = intensity; }
    public int getDurationMs() { return durationMs; }
    public void setDurationMs(int durationMs) { this.durationMs = durationMs; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
