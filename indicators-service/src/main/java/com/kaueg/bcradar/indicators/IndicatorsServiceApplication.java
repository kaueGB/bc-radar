package com.kaueg.bcradar.indicators;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class IndicatorsServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(IndicatorsServiceApplication.class, args);
    }
}
