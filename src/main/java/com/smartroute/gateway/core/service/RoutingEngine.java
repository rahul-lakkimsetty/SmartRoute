package com.smartroute.gateway.core.service;

import com.smartroute.gateway.adapters.config.GatewayProperties;
import com.smartroute.gateway.core.domain.ChatRequest;
import com.smartroute.gateway.core.domain.ChatResponse;
import com.smartroute.gateway.core.ports.LatencyTracker;
import com.smartroute.gateway.core.ports.ProviderClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoutingEngine {
    private static final Logger log = LoggerFactory.getLogger(RoutingEngine.class);

    private final LatencyTracker latencyTracker;
    private final ProviderExecutor providerExecutor;
    private final CostRoutingStrategy costStrategy;
    private final LatencyRoutingStrategy latencyStrategy;
    private final GatewayProperties config;

    public RoutingEngine(LatencyTracker latencyTracker, 
                         ProviderExecutor providerExecutor, 
                         CostRoutingStrategy costStrategy, 
                         LatencyRoutingStrategy latencyStrategy, 
                         GatewayProperties config) {
        this.latencyTracker = latencyTracker;
        this.providerExecutor = providerExecutor;
        this.costStrategy = costStrategy;
        this.latencyStrategy = latencyStrategy;
        this.config = config;
    }

    public ChatResponse route(String apiKey, ChatRequest request) {
        // Rate limiting is temporarily bypassed until Phase 4 implementation
        
        String tier = request.getModel();
        List<String> candidates = config.getTiers().get(tier);
        if (candidates == null || candidates.isEmpty()) {
            throw new IllegalArgumentException("Unknown routing tier: " + tier);
        }

        RoutingStrategy strategy = getStrategyForTier(tier);
        List<String> rankedCandidates = strategy.rankCandidates(candidates, config);

        // Resilience4j handles retries and circuit breaking inside ProviderExecutor
        for (String providerId : rankedCandidates) {
            try {
                long startTime = System.currentTimeMillis();
                
                String targetUrl = config.getProviders().get(providerId).getUrl();
                int timeoutMs = config.getProviders().get(providerId).getTimeoutMs();
                
                ChatResponse response = providerExecutor.execute(providerId, request, targetUrl, timeoutMs);
                
                long duration = System.currentTimeMillis() - startTime;
                latencyTracker.recordLatency(providerId, duration);
                
                log.info("Successfully routed to {} in {} ms", providerId, duration);
                return response;
                
            } catch (Exception e) {
                log.warn("Provider {} failed with error: {}. Trying next fallback.", providerId, e.getMessage());
            }
        }
        
        throw new RuntimeException("503 Service Unavailable: All downstream providers failed.");
    }

    private RoutingStrategy getStrategyForTier(String tier) {
        if ("speed-tier".equalsIgnoreCase(tier)) {
            return latencyStrategy;
        }
        return costStrategy; // Default to cost for economy-tier
    }
}
