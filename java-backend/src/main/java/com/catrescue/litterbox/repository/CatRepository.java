package com.catrescue.litterbox.repository;

import com.catrescue.litterbox.entity.Cat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CatRepository extends JpaRepository<Cat, String> {
    Optional<Cat> findByChipId(String chipId);
}
