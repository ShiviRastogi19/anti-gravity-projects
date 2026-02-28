package com.example.aicommit.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResponse {
    private String commitMessage;
    private String prDescription;
    private List<String> reviewSuggestions;
    private List<String> riskFlags;
}
