package com.curipatavip.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class CuripataVipAppApplication {
    public static void main(String[] args) {
        SpringApplication.run(CuripataVipAppApplication.class, args);
    }
}