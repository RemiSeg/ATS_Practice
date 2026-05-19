package com.cvmatcher.client;

import com.cvmatcher.config.OllamaConfig;
import com.cvmatcher.exception.AiReviewException;
import com.cvmatcher.util.TextCleaner;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class OllamaClient {

    private static final Logger log = LoggerFactory.getLogger(OllamaClient.class);

    private final OllamaConfig config;
    private final RestClient restClient;

    public OllamaClient(OllamaConfig config, RestClient.Builder restClientBuilder) {
        this.config = config;
        this.restClient = restClientBuilder.build();
    }

    public String generateReview(String prompt) {
        if (TextCleaner.isBlank(config.getBaseUrl())) {
            throw new AiReviewException("Ollama base URL is not configured");
        }

        if (TextCleaner.isBlank(config.getModel())) {
            throw new AiReviewException("Ollama model is not configured");
        }

        Map<String, Object> requestBody = Map.of(
                "model", config.getModel(),
                "prompt", prompt,
                "stream", false,
                "format", "json",
                "options", Map.of(
                        "temperature", 0.1,
                        "num_predict", 500,
                        "num_ctx", 2048,
                        "stop", List.of()
                )
        );

        try {
            log.info("Ollama request started. model={}", config.getModel());

            OllamaGenerateResponse response = restClient.post()
                    .uri(config.getBaseUrl() + "/api/generate")
                    .body(requestBody)
                    .retrieve()
                    .body(OllamaGenerateResponse.class);

            if (response == null || TextCleaner.isBlank(response.response())) {
                throw new AiReviewException("Ollama returned an empty response");
            }

            log.info("Ollama request completed. model={}", config.getModel());

            return response.response();
        } catch (RestClientException ex) {
            throw new AiReviewException("Ollama request failed", ex);
        }
    }

    private record OllamaGenerateResponse(
            String model,
            String response,
            boolean done
    ) {
    }
}