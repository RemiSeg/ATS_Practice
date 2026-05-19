package com.cvmatcher.client;

import com.cvmatcher.config.OpenAiConfig;
import com.cvmatcher.exception.AiReviewException;
import com.cvmatcher.util.TextCleaner;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class OpenAiClient {
    private static final Logger log = LoggerFactory.getLogger(OpenAiClient.class);
    private final OpenAiConfig openAiConfig;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public OpenAiClient(OpenAiConfig openAiConfig, ObjectMapper objectMapper) {
        this.openAiConfig = openAiConfig;
        this.objectMapper = objectMapper;
        this.restClient = RestClient.builder().baseUrl("https://api.openai.com/v1").build();
    }

    public String generateReview(String prompt) {
        if (TextCleaner.isBlank(openAiConfig.getApiKey())) throw new AiReviewException("OpenAI API key is missing");
        try {
            log.info("OpenAI request started");
            String body = objectMapper.createObjectNode()
                    .put("model", openAiConfig.getModel())
                    .put("temperature", 0.1)
                    .set("messages", objectMapper.createArrayNode().add(
                            objectMapper.createObjectNode().put("role", "user").put("content", prompt)
                    )).toString();
            String response = restClient.post().uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + openAiConfig.getApiKey())
                    .body(body)
                    .retrieve().body(String.class);
            JsonNode root = objectMapper.readTree(response);
            String content = root.path("choices").path(0).path("message").path("content").asText(null);
            if (TextCleaner.isBlank(content)) throw new AiReviewException("OpenAI returned empty content");
            log.info("OpenAI request completed");
            return content;
        } catch (IOException | RuntimeException ex) {
            if (ex instanceof AiReviewException e) throw e;
            throw new AiReviewException("OpenAI request failed", ex);
        }
    }
}
