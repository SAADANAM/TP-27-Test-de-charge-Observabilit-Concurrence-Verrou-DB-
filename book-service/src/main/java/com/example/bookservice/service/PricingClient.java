package com.example.bookservice.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * Client component for communicating with the Pricing Service.
 * Uses Resilience4j for retry and circuit breaker patterns.
 */
@Component
public class PricingClient {

    private final RestTemplate restTemplate;
    private final String serviceBaseUrl;

    public PricingClient(RestTemplate restTemplate,
            @Value("${pricing.base-url}") String serviceBaseUrl) {
        this.restTemplate = restTemplate;
        this.serviceBaseUrl = serviceBaseUrl;
    }

    @Retry(name = "pricing")
    @CircuitBreaker(name = "pricing", fallbackMethod = "fallbackPrice")
    public double getPrice(long bookId) {
        String requestUrl = serviceBaseUrl + "/api/prices/" + bookId;
        Double priceValue = restTemplate.getForObject(requestUrl, Double.class);
        return priceValue == null ? 0.0 : priceValue;
    }

    /**
     * Fallback method invoked when the pricing service is unavailable.
     * Method signature requires same parameters plus Throwable.
     */
    public double fallbackPrice(long bookId, Throwable throwable) {
        return 0.0;
    }
}
