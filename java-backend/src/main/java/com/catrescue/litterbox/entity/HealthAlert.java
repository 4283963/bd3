package com.catrescue.litterbox.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "health_alerts")
public class HealthAlert {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cat_chip_id", nullable = false)
    private String catChipId;

    @Column(name = "cat_name")
    private String catName;

    @Column(nullable = false)
    private String alertType;

    @Column
    private String message;

    @Column
    private String severity = "WARNING";

    @Column(name = "is_acknowledged")
    private Boolean isAcknowledged = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public HealthAlert() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCatChipId() { return catChipId; }
    public void setCatChipId(String catChipId) { this.catChipId = catChipId; }
    public String getCatName() { return catName; }
    public void setCatName(String catName) { this.catName = catName; }
    public String getAlertType() { return alertType; }
    public void setAlertType(String alertType) { this.alertType = alertType; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    public Boolean getIsAcknowledged() { return isAcknowledged; }
    public void setIsAcknowledged(Boolean isAcknowledged) { this.isAcknowledged = isAcknowledged; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
