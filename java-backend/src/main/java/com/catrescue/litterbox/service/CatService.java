package com.catrescue.litterbox.service;

import com.catrescue.litterbox.entity.Cat;
import com.catrescue.litterbox.repository.CatRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CatService {

    private static final Logger log = LoggerFactory.getLogger(CatService.class);

    private final CatRepository catRepository;

    public CatService(CatRepository catRepository) {
        this.catRepository = catRepository;
    }

    public List<Cat> getAllCats() {
        return catRepository.findAll();
    }

    public Optional<Cat> getCatByChipId(String chipId) {
        return catRepository.findByChipId(chipId);
    }

    public Cat saveCat(Cat cat) {
        cat.setLastUpdated(LocalDateTime.now());
        return catRepository.save(cat);
    }

    public void deleteCat(String chipId) {
        catRepository.deleteById(chipId);
    }

    public Cat updateCatHealthStatus(String chipId, String status) {
        return catRepository.findByChipId(chipId)
                .map(cat -> {
                    cat.setHealthStatus(status);
                    cat.setLastUpdated(LocalDateTime.now());
                    return catRepository.save(cat);
                })
                .orElseThrow(() -> new RuntimeException("猫咪不存在: " + chipId));
    }
}
