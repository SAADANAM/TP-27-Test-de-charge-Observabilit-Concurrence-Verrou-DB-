package com.example.pricingservice.web;

import org.springframework.web.bind.annotation.*;

import java.util.concurrent.ThreadLocalRandom;

/**
 * REST Controller providing pricing information.
 * Simulates random failures for resilience testing.
 */
@RestController
@RequestMapping("/api/prices")
public class PricingController {

    @GetMapping("/{bookId}")
    public double price(@PathVariable long bookId,
            @RequestParam(name = "fail", defaultValue = "false") boolean shouldFail) {

        if (shouldFail) {
            throw new IllegalStateException("Pricing down (forced)");
        }

        // Simulate random failure with 30% probability
        if (ThreadLocalRandom.current().nextInt(100) < 30) {
            throw new IllegalStateException("Random failure");
        }

        return 50.0 + (bookId % 10) * 5.0;
    }
}
