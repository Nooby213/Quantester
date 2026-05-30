package com.quantester;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class QuantesterApplication {
    public static void main(String[] args) {
        SpringApplication.run(QuantesterApplication.class, args);
    }
}
