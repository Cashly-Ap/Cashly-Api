package com.cashly.cashly_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CashlyApplication {

    public static void main(String[] args) {
        SpringApplication.run(CashlyApplication.class, args);
    }

}
