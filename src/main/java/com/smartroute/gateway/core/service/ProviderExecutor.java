package com.smartroute.gateway.core.service;

import com.smartroute.gateway.core.domain.ChatRequest;
import com.smartroute.gateway.core.domain.ChatResponse;
import com.smartroute.gateway.core.ports.ProviderClient;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ProviderExecutor {
    private static final Logger log = LoggerFactory.getLogger(ProviderExecutor.class);
    private final ProviderClient providerClient;

    public ProviderExecutor(ProviderClient providerClient) {
        this.providerClient = providerClient;
    }

    @Retry(name = "provider-retry")
    @CircuitBreaker(name = "provider-circuit-breaker")
    public ChatResponse execute(String providerId, ChatRequest request, String targetUrl, int timeoutMs) {
        log.info("Executing call to provider: {} at {}", providerId, targetUrl);
        return providerClient.callProvider(providerId, request, targetUrl, timeoutMs);
    }
}
