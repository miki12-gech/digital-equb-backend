package com.miki.digitalequb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling; // አዲስ የተጨመረ

@SpringBootApplication
@EnableScheduling // ይህ ሲስተሙ በራሱ ስራዎችን እንዲሰራ ይፈቅድለታል
public class DigitalEqubApplication {

    public static void main(String[] args) {
        SpringApplication.run(DigitalEqubApplication.class, args);
    }
}