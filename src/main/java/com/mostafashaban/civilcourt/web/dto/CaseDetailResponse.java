package com.mostafashaban.civilcourt.web.dto;

import com.mostafashaban.civilcourt.domain.CaseStatus;
import com.mostafashaban.civilcourt.domain.CourtCase;

import java.time.LocalDateTime;
import java.util.List;

public record CaseDetailResponse(Long id, String caseNumber, String subject, String plaintiffName,
                                 String defendantName, CaseStatus status, String assignedJudge,
                                 String filedBy, LocalDateTime createdAt, LocalDateTime updatedAt,
                                 List<HearingResponse> hearings, DecisionResponse decision) {

    public static CaseDetailResponse from(CourtCase courtCase, List<HearingResponse> hearings,
                                          DecisionResponse decision) {
        return new CaseDetailResponse(
                courtCase.getId(),
                courtCase.getCaseNumber(),
                courtCase.getSubject(),
                courtCase.getPlaintiffName(),
                courtCase.getDefendantName(),
                courtCase.getStatus(),
                courtCase.getAssignedJudge() == null ? null : courtCase.getAssignedJudge().getUsername(),
                courtCase.getCreatedBy().getUsername(),
                courtCase.getCreatedAt(),
                courtCase.getUpdatedAt(),
                hearings,
                decision);
    }
}
