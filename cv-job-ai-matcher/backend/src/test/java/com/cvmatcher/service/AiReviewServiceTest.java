package com.cvmatcher.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.cvmatcher.client.OllamaClient;
import com.cvmatcher.exception.AiReviewException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

class AiReviewServiceTest {

    @Test
    void validJson() {
        OllamaClient client = mock(OllamaClient.class);

        when(client.generateReview(anyString()))
                .thenReturn("""
                        {
                          "overallScore": 90,
                          "matchedSkills": [],
                          "missingSkills": [],
                          "strengths": [],
                          "weaknesses": [],
                          "experienceMatch": "x",
                          "educationMatch": "y",
                          "recommendation": "ok",
                          "aiExplanation": "exp"
                        }
                        """);

        AiReviewService service = new AiReviewService(client, new ObjectMapper());

        assertEquals(90, service.review("cv", "job").overallScore());
    }

    @Test
    void invalidJsonThrowsAiReviewException() {
        OllamaClient client = mock(OllamaClient.class);

        when(client.generateReview(anyString()))
                .thenReturn("bad");

        AiReviewService service = new AiReviewService(client, new ObjectMapper());

        assertThrows(AiReviewException.class, () -> service.review("cv", "job"));
    }

    @Test
    void scoreAboveOneHundredThrowsAiReviewException() {
        OllamaClient client = mock(OllamaClient.class);

        when(client.generateReview(anyString()))
                .thenReturn("""
                        {
                          "overallScore": 101,
                          "matchedSkills": [],
                          "missingSkills": [],
                          "strengths": [],
                          "weaknesses": [],
                          "experienceMatch": "x",
                          "educationMatch": "y",
                          "recommendation": "ok",
                          "aiExplanation": "exp"
                        }
                        """);

        AiReviewService service = new AiReviewService(client, new ObjectMapper());

        assertThrows(AiReviewException.class, () -> service.review("cv", "job"));
    }

    @Test
    void blankRecommendationThrowsAiReviewException() {
        OllamaClient client = mock(OllamaClient.class);

        when(client.generateReview(anyString()))
                .thenReturn("""
                        {
                          "overallScore": 90,
                          "matchedSkills": [],
                          "missingSkills": [],
                          "strengths": [],
                          "weaknesses": [],
                          "experienceMatch": "x",
                          "educationMatch": "y",
                          "recommendation": "",
                          "aiExplanation": "exp"
                        }
                        """);

        AiReviewService service = new AiReviewService(client, new ObjectMapper());

        assertThrows(AiReviewException.class, () -> service.review("cv", "job"));
    }
}