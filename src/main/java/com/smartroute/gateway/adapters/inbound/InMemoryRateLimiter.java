package com.smartroute.gateway.adapters.inbound;

import com.smartroute.gateway.adapters.config.GatewayProperties;
import com.smartroute.gateway.core.ports.RateLimiter;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryRateLimiter implements RateLimiter {

    private final GatewayProperties config;
    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    public InMemoryRateLimiter(GatewayProperties config) {
        this.config = config;
    }

    @Override
    public boolean isAllowed(String apiKey) {
        // First validate if the API key exists in our config
        if (config.getApiKeys() == null || !config.getApiKeys().contains(apiKey)) {
            return false; // Invalid key
        }

        // Get or create a bucket for this API key
        Bucket bucket = buckets.computeIfAbsent(apiKey, this::createNewBucket);
        
        // Try to consume 1 token
        return bucket.tryConsume(1);
    }

    private Bucket createNewBucket(String apiKey) {
        // Allow 10 requests per minute per API key for the MVP
        Refill refill = Refill.greedy(10, Duration.ofMinutes(1));
        Bandwidth limit = Bandwidth.classic(10, refill);
        return Bucket.builder().addLimit(limit).build();
    }
}
