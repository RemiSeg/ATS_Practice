package com.cvmatcher.dto.response; 

public record AuthResponse(
    Long userId,
    String username,
    com.cvmatcher.enums.UserRole role,
    String message
) {
    
}
