package com.mostafashaban.civilcourt.web.dto;

import com.mostafashaban.civilcourt.domain.Decision;

import java.time.LocalDateTime;

public record DecisionResponse(Long id, String summary, String judge, LocalDateTime decidedAt) {

    public static DecisionResponse from(Decision decision) {
        return new DecisionResponse(decision.getId(), decision.getSummary(),
                decision.getJudge().getUsername(), decision.getDecidedAt());
    }
}
