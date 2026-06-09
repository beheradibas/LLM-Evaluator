package org.proxyeval.llm;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

public abstract class RealLlmClient implements LlmClient {
    private final RestClient restClient;
    private final String model;
    private final int maxTokens;

    protected RealLlmClient(String baseUrl, String apiKey, String model, int maxTokens) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
        this.model = model;
        this.maxTokens = maxTokens;
    }

    @Override
    public String answer(String query) {
        Map<String, Object> body = Map.of(
                "model", model,
                "messages", List.of(Map.of("role", "user", "content", query)),
                "max_tokens", maxTokens
        );
        JsonNode response = restClient.post()
                .uri("/v1/chat/completions")
                .body(body)
                .retrieve()
                .body(JsonNode.class);
        if (response == null) {
            throw new IllegalStateException("LLM returned an empty response");
        }
        return response.path("choices").path(0).path("message").path("content").asText();
    }
}
