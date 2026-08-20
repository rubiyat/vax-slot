package com.vaxslot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class VaxslotApplication {

    public static void main(String[] args) {
        SpringApplication.run(VaxslotApplication.class, args);
    }
}
