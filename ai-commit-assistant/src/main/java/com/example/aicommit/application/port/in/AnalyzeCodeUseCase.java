package com.example.aicommit.application.port.in;

import com.example.aicommit.domain.ReviewRequest;
import com.example.aicommit.domain.ReviewResponse;

public interface AnalyzeCodeUseCase {
    ReviewResponse analyze(ReviewRequest request);
}
