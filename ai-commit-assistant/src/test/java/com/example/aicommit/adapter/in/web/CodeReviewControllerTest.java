package com.example.aicommit.adapter.in.web;

import com.example.aicommit.application.port.in.AnalyzeCodeUseCase;
import com.example.aicommit.domain.ReviewRequest;
import com.example.aicommit.domain.ReviewResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CodeReviewController.class)
class CodeReviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AnalyzeCodeUseCase analyzeCodeUseCase;

    @Test
    void reviewCode_ReturnsOk() throws Exception {
        ReviewRequest request = ReviewRequest.builder().diffContent("diff --git a/file b/file").build();
        ReviewResponse response = ReviewResponse.builder()
                .commitMessage("feat: updated file")
                .prDescription("PR Description")
                .reviewSuggestions(List.of("Looks good"))
                .riskFlags(List.of())
                .build();

        when(analyzeCodeUseCase.analyze(any(ReviewRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/review")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.commitMessage").value("feat: updated file"))
                .andExpect(jsonPath("$.prDescription").value("PR Description"))
                .andExpect(jsonPath("$.reviewSuggestions[0]").value("Looks good"));
    }
}
