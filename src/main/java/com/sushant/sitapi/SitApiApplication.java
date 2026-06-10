package com.sushant.sitapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the SIT API Round application.
 * Exposes POST /bfhl as per the BFHL API specification.
 */
@SpringBootApplication
public class SitApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(SitApiApplication.class, args);
    }
}
