package com.example.aicommit.application.service;

import com.example.aicommit.application.port.out.LlmProviderPort;
import com.example.aicommit.domain.ReviewRequest;
import com.example.aicommit.domain.ReviewResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CodeReviewServiceTest {

    @Mock
    private LlmProviderPort llmProviderPort;

    @InjectMocks
    private CodeReviewService codeReviewService;

    private ReviewRequest sampleRequest;
    private ReviewResponse sampleResponse;

    @BeforeEach
    void setUp() {
        sampleRequest = ReviewRequest.builder()
                .diffContent("diff --git a/test.txt b/test.txt\n+added line")
                .build();

        sampleResponse = ReviewResponse.builder()
                .commitMessage("feat: add lines")
                .prDescription("PR changes.")
                .reviewSuggestions(List.of("Looks good."))
                .riskFlags(List.of())
                .build();
    }

    @Test
    void analyze_ValidRequest_ReturnsResponse() {
        // Arrange
        when(llmProviderPort.getCodeReview(any(ReviewRequest.class))).thenReturn(sampleResponse);

        // Act
        ReviewResponse result = codeReviewService.analyze(sampleRequest);

        // Assert
        assertNotNull(result);
        assertEquals("feat: add lines", result.getCommitMessage());
        verify(llmProviderPort).getCodeReview(sampleRequest);
    }

    @Test
    void analyze_NullDiffContent_ThrowsException() {
        // Arrange
        ReviewRequest request = ReviewRequest.builder().build();

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            codeReviewService.analyze(request);
        });

        assertEquals("Diff content cannot be empty", exception.getMessage());
        verifyNoInteractions(llmProviderPort);
    }

    @Test
    void analyze_EmptyDiffContent_ThrowsException() {
        // Arrange
        ReviewRequest request = ReviewRequest.builder().diffContent("   ").build();

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            codeReviewService.analyze(request);
        });

        assertEquals("Diff content cannot be empty", exception.getMessage());
        verifyNoInteractions(llmProviderPort);
    }
}
