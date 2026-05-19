package com.cvmatcher.dto.response; 

public record ReviewerFeedbackResponse(
    Long id,
    Long matchReportId,
    Long reviewerId,
    Integer reviewerScore,
    String reviewerNotes,
    com.cvmatcher.enums.ReviewerDecision decision,
    java.time.LocalDateTime createdAt
) {
    
}