package com.smartroute.gateway.adapters.inbound;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartroute.gateway.adapters.config.GatewayProperties;
import com.smartroute.gateway.core.ports.RateLimiter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
public class ApiKeyAuthorizationFilter extends OncePerRequestFilter {

    private final RateLimiter rateLimiter;
    private final GatewayProperties config;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ApiKeyAuthorizationFilter(RateLimiter rateLimiter, GatewayProperties config) {
        this.rateLimiter = rateLimiter;
        this.config = config;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Only secure the main gateway API endpoints
        if (!request.getRequestURI().startsWith("/v1/")) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            rejectRequest(response, HttpStatus.UNAUTHORIZED, "Missing or invalid Authorization header");
            return;
        }

        String apiKey = authHeader.replace("Bearer ", "").trim();

        // Check if key exists in config
        if (config.getApiKeys() == null || !config.getApiKeys().contains(apiKey)) {
            rejectRequest(response, HttpStatus.UNAUTHORIZED, "Invalid API Key");
            return;
        }

        // Check Rate Limiter
        if (!rateLimiter.isAllowed(apiKey)) {
            rejectRequest(response, HttpStatus.TOO_MANY_REQUESTS, "Rate limit exceeded (Max 10 requests per minute)");
            return;
        }

        // Proceed if authorized and not rate limited
        filterChain.doFilter(request, response);
    }

    private void rejectRequest(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        
        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("error", message);
        errorDetails.put("status", status.value());
        
        response.getWriter().write(objectMapper.writeValueAsString(errorDetails));
    }
}
