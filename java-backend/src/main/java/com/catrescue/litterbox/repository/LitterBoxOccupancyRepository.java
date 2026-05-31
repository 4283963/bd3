package com.catrescue.litterbox.repository;

import com.catrescue.litterbox.entity.LitterBoxOccupancy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LitterBoxOccupancyRepository extends JpaRepository<LitterBoxOccupancy, String> {
    List<LitterBoxOccupancy> findByIsOccupiedTrue();
}
