package com.smartroute.gateway.adapters.outbound.memory;

import com.smartroute.gateway.core.ports.LatencyTracker;
import org.springframework.stereotype.Component;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryLatencyTracker implements LatencyTracker {

    private static final int WINDOW_SIZE = 50;
    private final ConcurrentHashMap<String, ProviderStats> statsMap = new ConcurrentHashMap<>();

    @Override
    public void recordLatency(String providerId, long durationMs) {
        statsMap.computeIfAbsent(providerId, k -> new ProviderStats()).addLatency(durationMs);
    }

    @Override
    public long getAverageLatency(String providerId) {
        ProviderStats stats = statsMap.get(providerId);
        return stats != null ? stats.getAverage() : 0;
    }

    // Inner class to handle synchronization for the sliding window queue
    private static class ProviderStats {
        private final Queue<Long> history = new LinkedList<>();
        private long sum = 0;

        public synchronized void addLatency(long durationMs) {
            history.add(durationMs);
            sum += durationMs;
            if (history.size() > WINDOW_SIZE) {
                sum -= history.poll(); // Remove oldest
            }
        }

        public synchronized long getAverage() {
            if (history.isEmpty()) return 0;
            return sum / history.size();
        }
    }
}
