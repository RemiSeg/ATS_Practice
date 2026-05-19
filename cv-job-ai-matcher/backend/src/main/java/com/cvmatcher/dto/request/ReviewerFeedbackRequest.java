package com.cvmatcher.dto.request;

import com.cvmatcher.enums.ReviewerDecision;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ReviewerFeedbackRequest(
        @NotNull Long reviewerId,
        @Min(0) @Max(100) Integer reviewerScore,
        String reviewerNotes,
        @NotNull ReviewerDecision decision
) {
}
