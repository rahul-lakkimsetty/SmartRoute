package com.smartroute.gateway.adapters.outbound;

import com.smartroute.gateway.core.domain.ChatRequest;
import com.smartroute.gateway.core.domain.ChatResponse;
import com.smartroute.gateway.core.ports.ProviderClient;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class OpenAiProviderClient implements ProviderClient {

    private final RestClient restClient;

    public OpenAiProviderClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    @Override
    public ChatResponse callProvider(String providerId, ChatRequest request, String targetUrl, int timeoutMs) {
        // We configure a custom request factory per request to enforce the strict timeout
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(1000); // Strict 1 second connection timeout
        requestFactory.setReadTimeout(timeoutMs);

        RestClient scopedClient = restClient.mutate()
                .requestFactory(requestFactory)
                .build();

        return scopedClient.post()
                .uri(targetUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(ChatResponse.class);
    }
}
