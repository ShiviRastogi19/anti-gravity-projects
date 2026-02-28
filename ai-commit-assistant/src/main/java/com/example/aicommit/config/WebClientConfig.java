package com.example.aicommit.config;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;

@Configuration
@RequiredArgsConstructor
public class WebClientConfig {

    private final AiProperties aiProperties;

    @Bean
    public WebClient openAiWebClient(WebClient.Builder webClientBuilder) {
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, aiProperties.getTimeoutSeconds() * 1000)
                .responseTimeout(Duration.ofSeconds(aiProperties.getTimeoutSeconds()))
                .doOnConnected(conn -> conn.addHandlerLast(new ReadTimeoutHandler(aiProperties.getTimeoutSeconds()))
                        .addHandlerLast(new WriteTimeoutHandler(aiProperties.getTimeoutSeconds())));

        return webClientBuilder
                .baseUrl(aiProperties.getApiUrl())
                .defaultHeader("Authorization", "Bearer " + aiProperties.getApiKey())
                .defaultHeader("Content-Type", "application/json")
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }
}
