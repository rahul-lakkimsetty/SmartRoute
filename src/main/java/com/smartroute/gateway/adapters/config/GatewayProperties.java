package com.smartroute.gateway.adapters.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@Data
@Configuration
@ConfigurationProperties(prefix = "gateway")
public class GatewayProperties {
    
    private List<String> apiKeys;
    
    // Maps a tier name (e.g. "speed-tier") to a list of provider IDs in priority order
    private Map<String, List<String>> tiers;
    
    // Maps a provider ID to its specific configurations
    private Map<String, ProviderProperties> providers;
}
