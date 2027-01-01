package com.hengthay.ecommercebackendspring.rateLimit;

import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class RateLimitConfig {

    // To set which policy should apply on endpoints
    public RateLimitPolicy getPolicy(String method, String endpoint) {

        return Arrays.stream(
                RateLimitPolicy.values())
                .filter(policy -> policy != RateLimitPolicy.GENERAL)
                .filter(policy ->
                        policy.getMethod().name().equalsIgnoreCase(method))
                .filter(policy ->
                        policy.getEndpoint().equals(endpoint))
                .findFirst()
                .orElse(RateLimitPolicy.GENERAL);
    }
}
