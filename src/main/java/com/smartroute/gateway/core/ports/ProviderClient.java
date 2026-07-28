package com.smartroute.gateway.core.ports;

import com.smartroute.gateway.core.domain.ChatRequest;
import com.smartroute.gateway.core.domain.ChatResponse;

public interface ProviderClient {
    /**
     * Executes the HTTP call to the downstream AI provider.
     *
     * @param providerId The ID of the provider (for logging/metrics)
     * @param request    The client's chat request
     * @param targetUrl  The endpoint URL of the provider
     * @param timeoutMs  The read timeout constraint
     * @return The response from the AI model
     */
    ChatResponse callProvider(String providerId, ChatRequest request, String targetUrl, int timeoutMs);
}
