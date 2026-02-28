package com.example.aicommit.adapter.out.llm;

import com.example.aicommit.config.AiProperties;
import com.example.aicommit.domain.ReviewRequest;
import com.example.aicommit.domain.ReviewResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OpenAiClientAdapterTest {

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private WebClient.RequestBodySpec requestBodySpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @Mock
    private AiProperties aiProperties;

    @InjectMocks
    private OpenAiClientAdapter adapter;

    @BeforeEach
    void setUp() {
        when(aiProperties.getModel()).thenReturn("gpt-3.5-turbo");
        when(aiProperties.getMaxTokens()).thenReturn(500);
    }

    @Test
    @SuppressWarnings("unchecked")
    void getCodeReview_ValidRequest_Success() {
        // Arrange Mock WebClient Fluent API
        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.bodyValue(anyMap())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);

        Map<String, Object> mockResponse = new HashMap<>();
        // In the adapter, we mapped the simplified pseudo response, so we just return an empty map since 
        // parseResponse in the target class uses a static builder for demonstration.
        when(responseSpec.bodyToMono(Map.class)).thenReturn(Mono.just(mockResponse));

        ReviewRequest request = ReviewRequest.builder().diffContent("test").build();

        // Act
        ReviewResponse response = adapter.getCodeReview(request);

        // Assert
        assertNotNull(response);
        assertEquals("feat: add core logic implementation", response.getCommitMessage());
        assertEquals("This PR adds the core logic for the new feature.", response.getPrDescription());
        assertEquals(2, response.getReviewSuggestions().size());
        assertEquals(2, response.getRiskFlags().size());
    }
}
