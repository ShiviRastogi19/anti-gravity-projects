package com.example.aicommit.adapter.in.web;

import com.example.aicommit.application.port.in.AnalyzeCodeUseCase;
import com.example.aicommit.domain.ReviewRequest;
import com.example.aicommit.domain.ReviewResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/review")
@RequiredArgsConstructor
public class CodeReviewController {

    private final AnalyzeCodeUseCase analyzeCodeUseCase;

    @PostMapping
    public ResponseEntity<ReviewResponse> reviewCode(@RequestBody ReviewRequest request) {
        ReviewResponse response = analyzeCodeUseCase.analyze(request);
        return ResponseEntity.ok(response);
    }
}
