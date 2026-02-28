package com.example.aicommit.application.port.out;

import com.example.aicommit.domain.ReviewRequest;
import com.example.aicommit.domain.ReviewResponse;

public interface LlmProviderPort {
    ReviewResponse getCodeReview(ReviewRequest request);
}
