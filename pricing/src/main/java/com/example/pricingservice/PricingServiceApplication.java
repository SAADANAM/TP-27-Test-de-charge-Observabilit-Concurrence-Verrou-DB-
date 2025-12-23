package com.example.pricingservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Pricing Service.
 * Bootstraps the Spring Application context.
 */
@SpringBootApplication
public class PricingServiceApplication {

    public static void main(String[] arguments) {
        SpringApplication.run(PricingServiceApplication.class, arguments);
    }

}
