package com.catrescue.litterbox.repository;

import com.catrescue.litterbox.entity.HealthAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HealthAlertRepository extends JpaRepository<HealthAlert, Long> {
    List<HealthAlert> findByIsAcknowledgedFalseOrderByCreatedAtDesc();
    List<HealthAlert> findByCatChipIdOrderByCreatedAtDesc(String catChipId);

    boolean existsByCatChipIdAndAlertTypeAndIsAcknowledgedFalse(String catChipId, String alertType);
}
