package com.mostafashaban.civilcourt.web.dto;

import jakarta.validation.constraints.NotNull;

public record AssignJudgeRequest(@NotNull(message = "judgeId is required") Long judgeId) {
}
