package com.smartroute.gateway.core.ports;

public interface LatencyTracker {
    /**
     * Records the duration of a successful request for a specific provider.
     *
     * @param providerId The ID of the provider (e.g., mock-openai-gpt4o)
     * @param durationMs The time taken in milliseconds
     */
    void recordLatency(String providerId, long durationMs);

    /**
     * Retrieves the rolling average latency for the specified provider.
     *
     * @param providerId The ID of the provider
     * @return The average latency in milliseconds (or 0 if no history exists)
     */
    long getAverageLatency(String providerId);
}
