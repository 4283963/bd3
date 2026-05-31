package com.catrescue.litterbox.repository;

import com.catrescue.litterbox.entity.LitterBoxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LitterBoxEventRepository extends JpaRepository<LitterBoxEvent, Long> {
    List<LitterBoxEvent> findByCatChipIdOrderByEnterTimeDesc(String catChipId);

    @Query("SELECT e FROM LitterBoxEvent e WHERE e.catChipId = :catChipId AND e.enterTime >= :startTime ORDER BY e.enterTime DESC")
    List<LitterBoxEvent> findByCatChipIdAndEnterTimeAfter(
            @Param("catChipId") String catChipId,
            @Param("startTime") LocalDateTime startTime);

    @Query("SELECT e FROM LitterBoxEvent e WHERE e.enterTime >= :startTime ORDER BY e.enterTime DESC")
    List<LitterBoxEvent> findAllByEnterTimeAfter(@Param("startTime") LocalDateTime startTime);

    @Query("SELECT e FROM LitterBoxEvent e WHERE e.catChipId = :catChipId AND e.excretaWeightG = 0 AND e.enterTime >= :startTime ORDER BY e.enterTime DESC")
    List<LitterBoxEvent> findZeroExcretaEvents(
            @Param("catChipId") String catChipId,
            @Param("startTime") LocalDateTime startTime);
}
