package com.smartroute.gateway.adapters.inbound;

import com.smartroute.gateway.core.domain.ChatRequest;
import com.smartroute.gateway.core.domain.ChatResponse;
import com.smartroute.gateway.core.domain.Choice;
import com.smartroute.gateway.core.domain.Message;
import com.smartroute.gateway.core.domain.Usage;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/mock/v1/chat/completions")
public class MockProviderController {

    @PostMapping("/{modelId}")
    public ChatResponse simulateProvider(@PathVariable String modelId, @RequestBody ChatRequest request) throws InterruptedException {
        // Simulate network/processing latency (50ms to 200ms)
        long latency = 50 + (long) (Math.random() * 150);
        Thread.sleep(latency);

        // Calculate fake tokens based on prompt length
        int promptLength = request.getMessages().stream()
                .mapToInt(m -> m.getContent() != null ? m.getContent().length() : 0)
                .sum();
        int promptTokens = Math.max(1, promptLength / 4);
        int completionTokens = 25; // fixed for mock

        Usage usage = Usage.builder()
                .promptTokens(promptTokens)
                .completionTokens(completionTokens)
                .totalTokens(promptTokens + completionTokens)
                .build();

        Message assistantMessage = Message.builder()
                .role("assistant")
                .content("This is a simulated response from " + modelId)
                .build();

        Choice choice = Choice.builder()
                .index(0)
                .message(assistantMessage)
                .finishReason("stop")
                .build();

        return ChatResponse.builder()
                .id(UUID.randomUUID().toString())
                .object("chat.completion")
                .created(System.currentTimeMillis() / 1000)
                .model(modelId)
                .choices(List.of(choice))
                .usage(usage)
                .build();
    }
}
