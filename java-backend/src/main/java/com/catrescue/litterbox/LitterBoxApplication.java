package com.catrescue.litterbox;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LitterBoxApplication {
    public static void main(String[] args) {
        SpringApplication.run(LitterBoxApplication.class, args);
    }
}
