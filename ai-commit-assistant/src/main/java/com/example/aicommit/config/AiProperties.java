package com.example.aicommit.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "ai.provider.openai")
@Data
public class AiProperties {
    private String apiUrl;
    private String apiKey;
    private String model;
    private int maxTokens;
    private int timeoutSeconds;
}
