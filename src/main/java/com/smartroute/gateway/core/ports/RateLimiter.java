package com.smartroute.gateway.core.ports;

public interface RateLimiter {
    /**
     * Checks if the given API key is allowed to make a request based on current limits.
     *
     * @param apiKey The client's API key.
     * @return true if allowed, false if rate limit exceeded.
     */
    boolean isAllowed(String apiKey);
}
