package com.cvmatcher.dto.response; 

public record JobDescriptionResponse(
    Long id,
    Long createdByUserId,
    String title,
    String company,
    String descriptionText,
    java.time.LocalDateTime createdAt
) {
    
}