package com.smartroute.gateway.core.service;

import com.smartroute.gateway.adapters.config.GatewayProperties;
import com.smartroute.gateway.adapters.config.ProviderProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class CostRoutingStrategy implements RoutingStrategy {

    @Override
    public List<String> rankCandidates(List<String> candidateIds, GatewayProperties config) {
        List<String> sorted = new ArrayList<>(candidateIds);
        
        sorted.sort((id1, id2) -> {
            ProviderProperties p1 = config.getProviders().get(id1);
            ProviderProperties p2 = config.getProviders().get(id2);
            
            // For simplicity, we compare the sum of input and output costs per 1k tokens
            double cost1 = p1 != null ? (p1.getCostPer1kInputTokens() + p1.getCostPer1kOutputTokens()) : Double.MAX_VALUE;
            double cost2 = p2 != null ? (p2.getCostPer1kInputTokens() + p2.getCostPer1kOutputTokens()) : Double.MAX_VALUE;
            
            return Double.compare(cost1, cost2);
        });
        
        return sorted;
    }
}
