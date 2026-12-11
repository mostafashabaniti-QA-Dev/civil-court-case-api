package com.mostafashaban.civilcourt.web.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record ScheduleHearingRequest(
        @NotNull(message = "hearingDate is required")
        @Future(message = "hearingDate must be in the future")
        LocalDateTime hearingDate,

        @NotBlank(message = "courtroom is required")
        @Size(max = 60, message = "courtroom must be at most 60 characters")
        String courtroom,

        @Size(max = 500, message = "notes must be at most 500 characters")
        String notes) {
}
