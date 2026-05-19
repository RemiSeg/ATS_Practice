package com.cvmatcher.dto.request;

import com.cvmatcher.enums.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(max = 100) String username,
        @NotBlank @Size(min = 6, max = 255) String password,
        @NotNull UserRole role
) {
}
