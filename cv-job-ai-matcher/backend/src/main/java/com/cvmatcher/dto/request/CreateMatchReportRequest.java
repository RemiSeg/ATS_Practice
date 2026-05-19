package com.cvmatcher.dto.request;

import jakarta.validation.constraints.NotNull;

public record CreateMatchReportRequest(
        @NotNull Long userId,
        @NotNull Long cvDocumentId,
        @NotNull Long jobDescriptionId
) {
}
