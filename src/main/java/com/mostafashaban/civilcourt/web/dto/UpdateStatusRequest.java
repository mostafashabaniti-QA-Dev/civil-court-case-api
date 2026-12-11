package com.mostafashaban.civilcourt.web.dto;

import com.mostafashaban.civilcourt.domain.CaseStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(@NotNull(message = "status is required") CaseStatus status) {
}
