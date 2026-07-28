package com.smartroute.gateway.adapters.inbound;

import com.smartroute.gateway.core.domain.ChatRequest;
import com.smartroute.gateway.core.domain.ChatResponse;
import com.smartroute.gateway.core.service.RoutingEngine;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/chat/completions")
public class GatewayController {

    private final RoutingEngine routingEngine;

    public GatewayController(RoutingEngine routingEngine) {
        this.routingEngine = routingEngine;
    }

    @PostMapping
    public ResponseEntity<ChatResponse> routeChatRequest(
            @RequestHeader(value = "Authorization", defaultValue = "Bearer default-key") String authorization,
            @RequestBody ChatRequest request) {
        
        // Extract API key from "Bearer {key}"
        String apiKey = authorization.replace("Bearer ", "").trim();
        
        // Hand off to the core routing engine
        ChatResponse response = routingEngine.route(apiKey, request);
        
        return ResponseEntity.ok(response);
    }
}
