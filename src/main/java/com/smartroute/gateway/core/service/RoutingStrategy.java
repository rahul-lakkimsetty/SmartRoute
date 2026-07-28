package com.smartroute.gateway.core.service;

import com.smartroute.gateway.adapters.config.GatewayProperties;
import java.util.List;

public interface RoutingStrategy {
    /**
     * Ranks a list of candidate provider IDs from best (index 0) to worst based on the strategy.
     *
     * @param candidateIds List of available providers for a tier.
     * @param config       The global gateway configuration.
     * @return Sorted list of provider IDs.
     */
    List<String> rankCandidates(List<String> candidateIds, GatewayProperties config);
}
