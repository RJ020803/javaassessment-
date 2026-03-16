package com.example.githubaccessreport;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class GitHubConfig {

    @Value("${github.token:}")
    private String token;

    @Bean
    public WebClient webClient() {
        // Temporarily allow dummy token for demo
        // if (!StringUtils.hasText(token) || "DUMMY_TOKEN".equals(token)) {
        //     throw new IllegalStateException("GitHub token is not configured. " +
        //             "Set the environment variable GITHUB_TOKEN or `github.token` in application.properties.");
        // }

        return WebClient.builder()
                .baseUrl("https://api.github.com")
                .defaultHeader("Authorization", "token " + (StringUtils.hasText(token) ? token : "DUMMY_TOKEN"))
                .defaultHeader("Accept", "application/vnd.github.v3+json")
                .build();
    }
}