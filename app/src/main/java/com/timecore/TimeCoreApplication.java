package com.timecore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class TimeCoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(TimeCoreApplication.class, args);
    }
}
