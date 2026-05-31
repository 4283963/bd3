package com.catrescue.litterbox.service;

import com.catrescue.litterbox.entity.Cat;
import com.catrescue.litterbox.repository.CatRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final CatRepository catRepository;

    public DataInitializer(CatRepository catRepository) {
        this.catRepository = catRepository;
    }

    @Override
    public void run(String... args) {
        if (catRepository.count() == 0) {
            log.info("初始化猫咪数据...");

            Cat orange = new Cat("CHIP-001", "橘子", 4.5, "橘猫", 24, "HEALTHY", LocalDateTime.now(), LocalDateTime.now());
            Cat snowball = new Cat("CHIP-002", "雪球", 3.8, "白猫", 18, "HEALTHY", LocalDateTime.now(), LocalDateTime.now());
            Cat blackbean = new Cat("CHIP-003", "黑豆", 5.2, "黑猫", 36, "HEALTHY", LocalDateTime.now(), LocalDateTime.now());
            Cat flower = new Cat("CHIP-004", "花花", 3.5, "三花猫", 12, "HEALTHY", LocalDateTime.now(), LocalDateTime.now());
            Cat yellow = new Cat("CHIP-005", "小黄", 4.0, "黄狸花", 20, "HEALTHY", LocalDateTime.now(), LocalDateTime.now());

            catRepository.saveAll(Arrays.asList(orange, snowball, blackbean, flower, yellow));
            log.info("初始化完成，共创建 {} 只猫咪", catRepository.count());
        }
    }
}
