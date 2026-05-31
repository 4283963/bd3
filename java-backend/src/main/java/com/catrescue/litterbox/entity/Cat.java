package com.catrescue.litterbox.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "cats")
public class Cat {
    @Id
    @Column(name = "chip_id", nullable = false, unique = true)
    private String chipId;

    @Column(nullable = false)
    private String name;

    @Column
    private Double weight;

    @Column
    private String breed;

    @Column(name = "estimated_age_months")
    private Integer estimatedAgeMonths;

    @Column(name = "health_status")
    private String healthStatus = "HEALTHY";

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated = LocalDateTime.now();

    public Cat() {}

    public Cat(String chipId, String name, Double weight, String breed, Integer estimatedAgeMonths, String healthStatus, LocalDateTime createdAt, LocalDateTime lastUpdated) {
        this.chipId = chipId;
        this.name = name;
        this.weight = weight;
        this.breed = breed;
        this.estimatedAgeMonths = estimatedAgeMonths;
        this.healthStatus = healthStatus;
        this.createdAt = createdAt;
        this.lastUpdated = lastUpdated;
    }

    public String getChipId() { return chipId; }
    public void setChipId(String chipId) { this.chipId = chipId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }
    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }
    public Integer getEstimatedAgeMonths() { return estimatedAgeMonths; }
    public void setEstimatedAgeMonths(Integer estimatedAgeMonths) { this.estimatedAgeMonths = estimatedAgeMonths; }
    public String getHealthStatus() { return healthStatus; }
    public void setHealthStatus(String healthStatus) { this.healthStatus = healthStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
}
