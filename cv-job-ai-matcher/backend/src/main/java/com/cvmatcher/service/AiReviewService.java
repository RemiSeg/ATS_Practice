package com.cvmatcher.service;

import com.cvmatcher.client.OllamaClient;
import com.cvmatcher.dto.response.AiReviewResponse;
import com.cvmatcher.exception.AiReviewException;
import com.cvmatcher.util.TextCleaner;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AiReviewService {

    private static final Logger log = LoggerFactory.getLogger(AiReviewService.class);

    private final OllamaClient ollamaClient;
    private final ObjectMapper objectMapper;

    public AiReviewService(OllamaClient ollamaClient, ObjectMapper objectMapper) {
        this.ollamaClient = ollamaClient;
        this.objectMapper = objectMapper;
    }

    public AiReviewResponse review(String cvText, String jobDescriptionText) {
        if (TextCleaner.isBlank(cvText) || TextCleaner.isBlank(jobDescriptionText)) {
            throw new AiReviewException("CV and job description text are required");
        }

        log.info("AI review started");

        String prompt = buildPrompt(cvText, jobDescriptionText);
        String rawResponse = cleanRawJson(ollamaClient.generateReview(prompt));

        try {
            AiReviewResponse response = objectMapper.readValue(rawResponse, AiReviewResponse.class);
            validate(response);
            log.info("AI review completed. score={}", response.overallScore());
            return response;
        } catch (JsonProcessingException ex) {
            throw new AiReviewException("Unable to parse AI response", ex);
        }
    }

    

    private String buildPrompt(String cvText, String jobDescriptionText) {
        String safeCvText = cvText.length() > 3000
            ? cvText.substring(0, 3000)
            : cvText;

        String safeJobText = jobDescriptionText.length() > 1500
            ? jobDescriptionText.substring(0, 1500)
            : jobDescriptionText;

        return """
                You are an AI assistant helping a human reviewer compare a candidate CV against a job description.

                Important:
                - You are advisory only.
                - You do not make hiring decisions.
                - A human reviewer makes the final decision.

                Return ONLY valid JSON with this exact structure:
                {
                "overallScore": 85,
                "matchedSkills": ["Java", "Spring Boot", "PostgreSQL"],
                "missingSkills": ["AWS"],
                "strengths": ["Strong backend experience"],
                "weaknesses": ["Limited cloud infrastructure evidence"],
                "experienceMatch": "Short explanation of experience fit.",
                "educationMatch": "Short explanation of education fit.",
                "recommendation": "NEEDS_REVIEW",
                "aiExplanation": "Clear explanation for the reviewer."
                }

                Use an overallScore from 0 to 100.
                recommendation must be one of:
                - APPROVED
                - REJECTED
                - NEEDS_REVIEW

                Candidate CV:
                """
                + safeCvText
                + """

                Job Description:
                """
                + safeJobText;
    }

    private String cleanRawJson(String rawResponse) {
        if (TextCleaner.isBlank(rawResponse)) {
            throw new AiReviewException("AI response was empty");
        }

        return rawResponse
                .replace("```json", "")
                .replace("```", "")
                .trim();
    }

    private void validate(AiReviewResponse response) {
        if (response == null) {
            throw new AiReviewException("AI response was empty");
        }

        if (response.overallScore() == null || response.overallScore() < 0 || response.overallScore() > 100) {
            throw new AiReviewException("AI score must be between 0 and 100");
        }

        if (response.matchedSkills() == null
                || response.missingSkills() == null
                || response.strengths() == null
                || response.weaknesses() == null) {
            throw new AiReviewException("AI response list fields cannot be null");
        }

        if (TextCleaner.isBlank(response.recommendation())) {
            throw new AiReviewException("AI recommendation is required");
        }

        if (TextCleaner.isBlank(response.aiExplanation())) {
            throw new AiReviewException("AI explanation is required");
        }
    }
}