package com.mostafashaban.civilcourt.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * A citizen files a case for themselves. A clerk may also name the judge up front.
 */
public record CreateCaseRequest(
        @NotBlank(message = "subject is required")
        @Size(max = 200, message = "subject must be at most 200 characters")
        String subject,

        @NotBlank(message = "plaintiffName is required")
        @Size(max = 120, message = "plaintiffName must be at most 120 characters")
        String plaintiffName,

        @NotBlank(message = "defendantName is required")
        @Size(max = 120, message = "defendantName must be at most 120 characters")
        String defendantName,

        Long assignedJudgeId) {
}
