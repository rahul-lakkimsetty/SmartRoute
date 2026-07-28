package com.smartroute.gateway.adapters.config;

import lombok.Data;

@Data
public class ProviderProperties {
    private String url;
    private int timeoutMs;
    private double costPer1kInputTokens;
    private double costPer1kOutputTokens;
}
