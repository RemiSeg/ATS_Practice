package com.cvmatcher.dto.response; 

public record AiReviewResponse(
    Integer overallScore,
    java.util.List<String> matchedSkills,
    java.util.List<String> missingSkills,
    java.util.List<String> strengths,
    java.util.List<String> weaknesses,
    String experienceMatch,
    String educationMatch,
    String recommendation,
    String aiExplanation
) {
    
}