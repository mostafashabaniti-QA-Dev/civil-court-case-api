package com.mostafashaban.civilcourt.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DecisionRequest(
        @NotBlank(message = "summary is required")
        @Size(min = 10, max = 2000, message = "summary must be between 10 and 2000 characters")
        String summary) {
}
