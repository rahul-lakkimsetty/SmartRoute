package com.smartroute.gateway.core.service;

import com.smartroute.gateway.adapters.config.GatewayProperties;
import com.smartroute.gateway.adapters.config.ProviderProperties;
import com.smartroute.gateway.core.domain.ChatRequest;
import com.smartroute.gateway.core.domain.ChatResponse;
import com.smartroute.gateway.core.ports.LatencyTracker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoutingEngineTest {

    @Mock private LatencyTracker latencyTracker;
    @Mock private ProviderExecutor providerExecutor;
    @Mock private CostRoutingStrategy costStrategy;
    @Mock private LatencyRoutingStrategy latencyStrategy;

    private GatewayProperties config;
    private RoutingEngine routingEngine;

    @BeforeEach
    void setUp() {
        config = new GatewayProperties();
        config.setTiers(Map.of("speed-tier", List.of("providerA", "providerB")));
        
        ProviderProperties propA = new ProviderProperties();
        propA.setUrl("urlA");
        propA.setTimeoutMs(1000);
        
        ProviderProperties propB = new ProviderProperties();
        propB.setUrl("urlB");
        propB.setTimeoutMs(2000);
        
        config.setProviders(Map.of("providerA", propA, "providerB", propB));

        routingEngine = new RoutingEngine(
                latencyTracker, providerExecutor, costStrategy, latencyStrategy, config
        );
    }

    @Test
    void testRouteSuccessfully() {
        ChatRequest request = ChatRequest.builder().model("speed-tier").build();
        ChatResponse expectedResponse = ChatResponse.builder().model("providerA").build();

        when(latencyStrategy.rankCandidates(any(), eq(config)))
                .thenReturn(List.of("providerA", "providerB"));
        
        when(providerExecutor.execute(eq("providerA"), eq(request), eq("urlA"), eq(1000)))
                .thenReturn(expectedResponse);

        ChatResponse actualResponse = routingEngine.route("dummy-key", request);

        assertEquals("providerA", actualResponse.getModel());
        verify(providerExecutor, times(1)).execute(anyString(), any(), anyString(), anyInt());
        verify(latencyTracker, times(1)).recordLatency(eq("providerA"), any(Long.class));
    }

    @Test
    void testRouteFailoverOnException() {
        ChatRequest request = ChatRequest.builder().model("speed-tier").build();
        ChatResponse fallbackResponse = ChatResponse.builder().model("providerB").build();

        when(latencyStrategy.rankCandidates(any(), eq(config)))
                .thenReturn(List.of("providerA", "providerB"));
        
        // First provider fails
        when(providerExecutor.execute(eq("providerA"), eq(request), eq("urlA"), eq(1000)))
                .thenThrow(new RuntimeException("Simulated Timeout"));
                
        // Second provider succeeds
        when(providerExecutor.execute(eq("providerB"), eq(request), eq("urlB"), eq(2000)))
                .thenReturn(fallbackResponse);

        ChatResponse actualResponse = routingEngine.route("dummy-key", request);

        assertEquals("providerB", actualResponse.getModel());
        // Verify it tried both
        verify(providerExecutor, times(2)).execute(anyString(), any(), anyString(), anyInt());
        // Verify latency was only recorded for the successful call (providerB)
        verify(latencyTracker, times(1)).recordLatency(eq("providerB"), any(Long.class));
    }

    @Test
    void testRouteThrowsExceptionWhenAllProvidersFail() {
        ChatRequest request = ChatRequest.builder().model("speed-tier").build();

        when(latencyStrategy.rankCandidates(any(), eq(config)))
                .thenReturn(List.of("providerA", "providerB"));
        
        when(providerExecutor.execute(anyString(), any(), anyString(), anyInt()))
                .thenThrow(new RuntimeException("Simulated Failure"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            routingEngine.route("dummy-key", request);
        });

        assertEquals("503 Service Unavailable: All downstream providers failed.", exception.getMessage());
    }
}
