package com.cvmatcher.dto.response; 

public record MatchReportResponse(
    Long id,
    Long userId,
    Long cvDocumentId,
    Long jobDescriptionId,
    Integer overallScore,
    java.util.List<String> matchedSkills,
    java.util.List<String> missingSkills,
    java.util.List<String> strengths,
    java.util.List<String> weaknesses,
    String experienceMatch,
    String educationMatch,
    String recommendation,
    String aiExplanation,
    com.cvmatcher.enums.MatchStatus status,
    java.time.LocalDateTime createdAt
) {
    
}