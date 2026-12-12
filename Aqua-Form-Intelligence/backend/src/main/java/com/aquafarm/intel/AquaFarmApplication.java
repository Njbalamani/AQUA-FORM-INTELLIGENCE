package com.aquafarm.intel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AquaFarmApplication {
    public static void main(String[] args) {
        SpringApplication.run(AquaFarmApplication.class, args);
    }
}
