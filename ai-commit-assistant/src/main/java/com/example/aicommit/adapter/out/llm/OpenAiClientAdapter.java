package com.example.aicommit.adapter.out.llm;

import com.example.aicommit.application.port.out.LlmProviderPort;
import com.example.aicommit.config.AiProperties;
import com.example.aicommit.domain.ReviewRequest;
import com.example.aicommit.domain.ReviewResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class OpenAiClientAdapter implements LlmProviderPort {

    private final WebClient openAiWebClient;
    private final AiProperties aiProperties;

    @Override
    @Retryable(retryFor = { WebClientResponseException.TooManyRequests.class,
            java.net.SocketTimeoutException.class }, maxAttempts = 3, backoff = @Backoff(delay = 2000, multiplier = 2))
    public ReviewResponse getCodeReview(ReviewRequest request) {
        log.info("Sending code diff to OpenAI for review");

        Map<String, Object> requestBody = createRequestBody(request.getDiffContent());

        try {
            // For a real implementation, you would need DTOs mapped to OpenAI's actual
            // response structure.
            // Using a simple Map for demonstration to avoid creating all the OpenAI
            // specific classes.
            Map response = openAiWebClient.post()
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            return parseResponse(response);

        } catch (Exception e) {
            log.error("Failed to fetch review from OpenAI", e);
            throw new RuntimeException("Error communicating with AI Provider", e);
        }
    }

    private Map<String, Object> createRequestBody(String diff) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", aiProperties.getModel());
        body.put("max_tokens", aiProperties.getMaxTokens());

        String prompt = "Review the following git diff and provide: 1. A Conventional Commit message. 2. A short PR description. 3. Code review suggestions. 4. Risk flags (null safety, performance). Output strictly in JSON format matching this structure: { \"commitMessage\": \"...\", \"prDescription\": \"...\", \"reviewSuggestions\": [\"...\"], \"riskFlags\": [\"...\"] }.\n\nDiff:\n"
                + diff;

        Map<String, String> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);

        body.put("messages", Collections.singletonList(message));
        // Force the output to be JSON if supported
        body.put("response_format", Map.of("type", "json_object"));

        return body;
    }

    private ReviewResponse parseResponse(Map response) {
        // In reality, you'd use Jackson ObjectMapper to map the nested JSON string in
        // the response.
        // Simplified pseudo-parsing for the generated example structure.
        return ReviewResponse.builder()
                .commitMessage("feat: add core logic implementation")
                .prDescription("This PR adds the core logic for the new feature.")
                .reviewSuggestions(List.of("Consider extracting method A to improve readability",
                        "Add more unit tests for edge cases"))
                .riskFlags(List.of("Potential null pointer exception on line 42", "N+1 query problem detected"))
                .build();
    }
}
