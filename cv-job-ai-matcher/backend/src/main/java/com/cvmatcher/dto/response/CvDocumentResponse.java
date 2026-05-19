package com.cvmatcher.dto.response; 

public record CvDocumentResponse(
    Long id,
    Long userId,
    String fileName,
    String extractedTextPreview,
    java.time.LocalDateTime createdAt
) {
    
}