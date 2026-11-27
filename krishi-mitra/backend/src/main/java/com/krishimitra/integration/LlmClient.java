package com.krishimitra.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.krishimitra.common.ExternalServiceException;
import com.krishimitra.common.HttpSupport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Map;

/** Claude (Anthropic Messages API) via plain REST. The API key never leaves the server. */
@Component
@Slf4j
public class LlmClient {
    private final RestClient http;
    private final String apiKey;
    private final String model;

    public LlmClient(@Value("${krishi.anthropic.base-url}") String baseUrl,
                     @Value("${krishi.anthropic.api-key:}") String apiKey,
                     @Value("${krishi.anthropic.model}") String model) {
        this.http = HttpSupport.client(baseUrl, Duration.ofSeconds(45));
        this.apiKey = apiKey;
        this.model = model;
    }

    public boolean configured() { return !apiKey.isBlank(); }

    public String complete(String system, String user, int maxTokens) {
        return call(Map.of("model", model, "max_tokens", maxTokens, "system", system,
                "messages", List.of(Map.of("role", "user", "content", user))));
    }

    public String completeWithImage(String system, String user, byte[] image, String mediaType, int maxTokens) {
        Map<String, Object> img = Map.of("type", "image", "source",
                Map.of("type", "base64", "media_type", mediaType, "data", Base64.getEncoder().encodeToString(image)));
        Map<String, Object> txt = Map.of("type", "text", "text", user);
        return call(Map.of("model", model, "max_tokens", maxTokens, "system", system,
                "messages", List.of(Map.of("role", "user", "content", List.of(img, txt)))));
    }

    private String call(Map<String, Object> body) {
        if (!configured()) throw new ExternalServiceException("Claude", "AI service is not configured (ANTHROPIC_API_KEY missing).");
        try {
            JsonNode n = http.post().uri("/v1/messages")
                    .header("x-api-key", apiKey).header("anthropic-version", "2023-06-01")
                    .contentType(MediaType.APPLICATION_JSON).body(body).retrieve().body(JsonNode.class);
            StringBuilder sb = new StringBuilder();
            if (n != null) for (JsonNode c : n.path("content")) if ("text".equals(c.path("type").asText())) sb.append(c.path("text").asText());
            if (sb.isEmpty()) throw new ExternalServiceException("Claude", "AI service returned an empty answer.");
            return sb.toString().trim();
        } catch (RestClientResponseException e) {
            log.warn("Claude HTTP {}", e.getStatusCode().value());
            throw new ExternalServiceException("Claude", "AI service error (HTTP " + e.getStatusCode().value() + ").");
        } catch (RestClientException e) {
            throw new ExternalServiceException("Claude", "AI service is unreachable.");
        }
    }
}
