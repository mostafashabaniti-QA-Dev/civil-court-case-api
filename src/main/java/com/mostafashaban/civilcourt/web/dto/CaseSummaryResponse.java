package com.mostafashaban.civilcourt.web.dto;

import com.mostafashaban.civilcourt.domain.CaseStatus;
import com.mostafashaban.civilcourt.domain.CourtCase;

import java.time.LocalDateTime;

public record CaseSummaryResponse(Long id, String caseNumber, String subject, String plaintiffName,
                                  String defendantName, CaseStatus status, String assignedJudge,
                                  LocalDateTime createdAt) {

    public static CaseSummaryResponse from(CourtCase courtCase) {
        return new CaseSummaryResponse(
                courtCase.getId(),
                courtCase.getCaseNumber(),
                courtCase.getSubject(),
                courtCase.getPlaintiffName(),
                courtCase.getDefendantName(),
                courtCase.getStatus(),
                courtCase.getAssignedJudge() == null ? null : courtCase.getAssignedJudge().getUsername(),
                courtCase.getCreatedAt());
    }
}
