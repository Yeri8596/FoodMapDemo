package com.ispan.foodmap_final;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties
public class FoodmapFinalApplication {

    public static void main(String[] args) {
        SpringApplication.run(FoodmapFinalApplication.class, args);
    }

}