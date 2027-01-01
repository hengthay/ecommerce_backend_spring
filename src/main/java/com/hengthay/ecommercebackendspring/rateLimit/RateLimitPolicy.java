package com.hengthay.ecommercebackendspring.rateLimit;

import org.springframework.http.HttpMethod;

import java.time.Duration;

// Define the rules of access to endpoints
public enum RateLimitPolicy {

    LOGIN(
            HttpMethod.POST,
            "/api/auth/login",
            5,
            Duration.ofMinutes(1)
    ),

    REFRESH_TOKEN(
            HttpMethod.POST,
            "/api/auth/refresh",
            10,
            Duration.ofMinutes(1)
    ),

    REGISTER(
            HttpMethod.POST,
            "/api/users",
            5,
            Duration.ofMinutes(1)
    ),

    CHECKOUT(
            HttpMethod.POST,
            "/api/checkout",
            15,
            Duration.ofMinutes(1)
    ),

    HEALTHCHECK(
            HttpMethod.GET,
            "/api/auth/health-check",
            120,
            Duration.ofMinutes(1)
    ),

    ME(
            HttpMethod.GET,
            "/api/auth/me",
            120,
            Duration.ofMinutes(1)
    ),

    GENERAL(
            null,
            null,
            100,
            Duration.ofMinutes(1)
    );

    private final HttpMethod method;
    private final String endpoint;
    private final long capacity;
    private final Duration refillDuration;

    RateLimitPolicy(
            HttpMethod method,
            String endpoint,
            long capacity,
            Duration refillDuration
    ) {
        this.method = method;
        this.endpoint = endpoint;
        this.capacity = capacity;
        this.refillDuration = refillDuration;
    }

    public HttpMethod getMethod() {
        return method;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public long getCapacity() {
        return capacity;
    }

    public Duration getRefillDuration() {
        return refillDuration;
    }
}
