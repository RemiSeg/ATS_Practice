package com.cvmatcher.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateJobDescriptionRequest(
        @NotNull Long userId,
        @NotBlank String title,
        @NotBlank String company,
        @NotBlank String descriptionText
) {
}
