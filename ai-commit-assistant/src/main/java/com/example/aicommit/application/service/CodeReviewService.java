package com.example.aicommit.application.service;

import com.example.aicommit.application.port.in.AnalyzeCodeUseCase;
import com.example.aicommit.application.port.out.LlmProviderPort;
import com.example.aicommit.domain.ReviewRequest;
import com.example.aicommit.domain.ReviewResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CodeReviewService implements AnalyzeCodeUseCase {

    private final LlmProviderPort llmProviderPort;

    @Override
    public ReviewResponse analyze(ReviewRequest request) {
        log.info("Starting code review analysis for diff content length: {}",
                request.getDiffContent() != null ? request.getDiffContent().length() : 0);

        if (request.getDiffContent() == null || request.getDiffContent().trim().isEmpty()) {
            throw new IllegalArgumentException("Diff content cannot be empty");
        }

        // Delegate to the AI provider port to fetch the review
        ReviewResponse response = llmProviderPort.getCodeReview(request);

        log.info("Code review analysis completed successfully");
        return response;
    }
}
