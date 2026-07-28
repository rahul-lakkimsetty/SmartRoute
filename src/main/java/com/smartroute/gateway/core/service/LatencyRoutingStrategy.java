package com.smartroute.gateway.core.service;

import com.smartroute.gateway.adapters.config.GatewayProperties;
import com.smartroute.gateway.core.ports.LatencyTracker;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class LatencyRoutingStrategy implements RoutingStrategy {

    private final LatencyTracker latencyTracker;

    public LatencyRoutingStrategy(LatencyTracker latencyTracker) {
        this.latencyTracker = latencyTracker;
    }

    @Override
    public List<String> rankCandidates(List<String> candidateIds, GatewayProperties config) {
        List<String> sorted = new ArrayList<>(candidateIds);
        
        sorted.sort((id1, id2) -> {
            long lat1 = latencyTracker.getAverageLatency(id1);
            long lat2 = latencyTracker.getAverageLatency(id2);
            
            // If latency is 0 (meaning no history), we treat it as maximum latency 
            // so we try known fast providers first. Alternatively, we could treat 0 as fast 
            // to encourage exploration of new providers. Let's treat 0 as neutral/fast (0).
            return Long.compare(lat1, lat2);
        });
        
        return sorted;
    }
}
