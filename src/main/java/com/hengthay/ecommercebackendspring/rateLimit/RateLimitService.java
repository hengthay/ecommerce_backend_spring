package com.hengthay.ecommercebackendspring.rateLimit;

import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class RateLimitService {

    // To store whole bucket
    private final ConcurrentMap<String, Bucket> buckets =
            new ConcurrentHashMap<>();

    public ConsumptionProbe consume(
            String clientIp,
            RateLimitPolicy policy
    ) {
        // Each client and policy has its own bucket
        String key = clientIp + ":" + policy.name();

        // Create a bucket if it does not already exist
        Bucket bucket = buckets.computeIfAbsent(
                key,
                k -> createBucket(policy)
        );

        // Consume one token for the incoming request
        return bucket.tryConsumeAndReturnRemaining(1);
    }

    // Create bucket and set the capacity of it
    private Bucket createBucket(RateLimitPolicy policy) {
        return Bucket.builder()
                .addLimit(limit ->
                        limit.capacity(policy.getCapacity())
                                .refillGreedy(
                                        policy.getCapacity(),
                                        policy.getRefillDuration()
                                )
                ).build();
    }
}
