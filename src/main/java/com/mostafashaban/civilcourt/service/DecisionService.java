package com.mostafashaban.civilcourt.service;

import com.mostafashaban.civilcourt.domain.AppUser;
import com.mostafashaban.civilcourt.domain.CaseStatus;
import com.mostafashaban.civilcourt.domain.CourtCase;
import com.mostafashaban.civilcourt.domain.Decision;
import com.mostafashaban.civilcourt.repository.CourtCaseRepository;
import com.mostafashaban.civilcourt.repository.DecisionRepository;
import com.mostafashaban.civilcourt.web.dto.DecisionRequest;
import com.mostafashaban.civilcourt.web.dto.DecisionResponse;
import com.mostafashaban.civilcourt.web.error.ConflictException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/** Only the judge the case is assigned to can record its decision. */
@Service
public class DecisionService {

    private final DecisionRepository decisionRepository;
    private final CourtCaseRepository caseRepository;
    private final CaseService caseService;
    private final AuditService auditService;
    private final CurrentUserService currentUserService;

    public DecisionService(DecisionRepository decisionRepository,
                           CourtCaseRepository caseRepository,
                           CaseService caseService,
                           AuditService auditService,
                           CurrentUserService currentUserService) {
        this.decisionRepository = decisionRepository;
        this.caseRepository = caseRepository;
        this.caseService = caseService;
        this.auditService = auditService;
        this.currentUserService = currentUserService;
    }

    @PreAuthorize("hasRole('JUDGE')")
    @Transactional
    public DecisionResponse record(Long caseId, DecisionRequest request) {
        CourtCase courtCase = caseService.requireCase(caseId);
        AppUser judge = currentUserService.get();

        if (courtCase.getAssignedJudge() == null
                || !courtCase.getAssignedJudge().getId().equals(judge.getId())) {
            throw new AccessDeniedException("This case is not assigned to you");
        }
        if (decisionRepository.existsByCourtCaseId(caseId)) {
            throw new ConflictException("Case " + courtCase.getCaseNumber() + " already has a decision");
        }
        if (courtCase.getStatus() == CaseStatus.CLOSED) {
            throw new ConflictException("Case " + courtCase.getCaseNumber() + " is closed");
        }

        Decision decision = decisionRepository.save(new Decision(courtCase, judge,
                request.summary().trim(), LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS)));

        courtCase.setStatus(CaseStatus.DECIDED);
        caseRepository.save(courtCase);

        auditService.record("DECISION_RECORDED", "CASE", courtCase.getId(),
                "Decision recorded by " + judge.getUsername());

        return DecisionResponse.from(decision);
    }
}
