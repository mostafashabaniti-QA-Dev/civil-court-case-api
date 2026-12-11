package com.mostafashaban.civilcourt.service;

import com.mostafashaban.civilcourt.domain.AppUser;
import com.mostafashaban.civilcourt.domain.CaseStatus;
import com.mostafashaban.civilcourt.domain.CourtCase;
import com.mostafashaban.civilcourt.domain.Role;
import com.mostafashaban.civilcourt.repository.AppUserRepository;
import com.mostafashaban.civilcourt.repository.AuditLogRepository;
import com.mostafashaban.civilcourt.repository.CourtCaseRepository;
import com.mostafashaban.civilcourt.repository.DecisionRepository;
import com.mostafashaban.civilcourt.repository.HearingRepository;
import com.mostafashaban.civilcourt.web.dto.AuditEntryResponse;
import com.mostafashaban.civilcourt.web.dto.CaseDetailResponse;
import com.mostafashaban.civilcourt.web.dto.CaseSummaryResponse;
import com.mostafashaban.civilcourt.web.dto.CreateCaseRequest;
import com.mostafashaban.civilcourt.web.dto.DecisionResponse;
import com.mostafashaban.civilcourt.web.dto.HearingResponse;
import com.mostafashaban.civilcourt.web.error.ConflictException;
import com.mostafashaban.civilcourt.web.error.ResourceNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.Year;
import java.util.List;

/** Case filing, reading, status changes and judge assignment, with the access rules. */
@Service
public class CaseService {

    private final CourtCaseRepository caseRepository;
    private final HearingRepository hearingRepository;
    private final DecisionRepository decisionRepository;
    private final AppUserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    private final AuditService auditService;
    private final CurrentUserService currentUserService;

    public CaseService(CourtCaseRepository caseRepository,
                       HearingRepository hearingRepository,
                       DecisionRepository decisionRepository,
                       AppUserRepository userRepository,
                       AuditLogRepository auditLogRepository,
                       AuditService auditService,
                       CurrentUserService currentUserService) {
        this.caseRepository = caseRepository;
        this.hearingRepository = hearingRepository;
        this.decisionRepository = decisionRepository;
        this.userRepository = userRepository;
        this.auditLogRepository = auditLogRepository;
        this.auditService = auditService;
        this.currentUserService = currentUserService;
    }

    @PreAuthorize("hasAnyRole('CITIZEN','COURT_CLERK')")
    @Transactional
    public CaseDetailResponse createCase(CreateCaseRequest request) {
        AppUser actor = currentUserService.get();

        AppUser judge = null;
        if (request.assignedJudgeId() != null) {
            if (actor.getRole() != Role.COURT_CLERK) {
                throw new IllegalArgumentException("Only a court clerk can assign a judge at filing");
            }
            judge = requireJudge(request.assignedJudgeId());
        }

        Long sequenceValue = caseRepository.nextCaseNumberValue();
        String caseNumber = String.format("CC-%d-%06d", Year.now().getValue(), sequenceValue);

        CourtCase courtCase = new CourtCase(caseNumber, request.subject().trim(),
                request.plaintiffName().trim(), request.defendantName().trim(),
                CaseStatus.SUBMITTED, actor, LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        courtCase.setAssignedJudge(judge);

        CourtCase saved = caseRepository.save(courtCase);
        auditService.record("CASE_CREATED", "CASE", saved.getId(),
                "Case " + caseNumber + " filed by " + actor.getUsername());

        return toDetail(saved);
    }

    @PreAuthorize("isAuthenticated()")
    @Transactional(readOnly = true)
    public List<CaseSummaryResponse> listCases() {
        AppUser actor = currentUserService.get();
        List<CourtCase> cases = switch (actor.getRole()) {
            case CITIZEN -> caseRepository.findByCreatedByIdOrderByCreatedAtDesc(actor.getId());
            case JUDGE -> caseRepository.findByAssignedJudgeIdOrderByCreatedAtDesc(actor.getId());
            case COURT_CLERK, ADMIN -> caseRepository.findAllByOrderByCreatedAtDesc();
        };
        return cases.stream().map(CaseSummaryResponse::from).toList();
    }

    @PreAuthorize("isAuthenticated()")
    @Transactional(readOnly = true)
    public CaseDetailResponse getCase(Long caseId) {
        AppUser actor = currentUserService.get();
        CourtCase courtCase = requireCase(caseId);
        assertCanRead(actor, courtCase);
        return toDetail(courtCase);
    }

    @PreAuthorize("hasRole('COURT_CLERK')")
    @Transactional
    public CaseDetailResponse updateStatus(Long caseId, CaseStatus newStatus) {
        CourtCase courtCase = requireCase(caseId);

        if (newStatus == CaseStatus.DECIDED) {
            throw new ConflictException("A case becomes DECIDED when the assigned judge records a decision");
        }
        if (courtCase.getStatus() == newStatus) {
            throw new ConflictException("Case " + courtCase.getCaseNumber() + " is already " + newStatus);
        }
        if (courtCase.getStatus() == CaseStatus.CLOSED) {
            throw new ConflictException("Case " + courtCase.getCaseNumber() + " is closed");
        }

        CaseStatus previous = courtCase.getStatus();
        courtCase.setStatus(newStatus);
        caseRepository.save(courtCase);
        auditService.record("CASE_STATUS_CHANGED", "CASE", courtCase.getId(),
                "Status " + previous + " -> " + newStatus);

        return toDetail(courtCase);
    }

    @PreAuthorize("hasRole('COURT_CLERK')")
    @Transactional
    public CaseDetailResponse assignJudge(Long caseId, Long judgeId) {
        CourtCase courtCase = requireCase(caseId);
        if (courtCase.getStatus() == CaseStatus.DECIDED || courtCase.getStatus() == CaseStatus.CLOSED) {
            throw new ConflictException("Case " + courtCase.getCaseNumber() + " is finished and cannot be reassigned");
        }

        AppUser judge = requireJudge(judgeId);
        courtCase.setAssignedJudge(judge);
        caseRepository.save(courtCase);
        auditService.record("JUDGE_ASSIGNED", "CASE", courtCase.getId(),
                "Assigned to judge " + judge.getUsername());

        return toDetail(courtCase);
    }

    @PreAuthorize("hasAnyRole('COURT_CLERK','ADMIN')")
    @Transactional(readOnly = true)
    public List<AuditEntryResponse> caseAudit(Long caseId) {
        requireCase(caseId);
        return auditLogRepository.findByEntityTypeAndEntityIdOrderByCreatedAtAsc("CASE", caseId)
                .stream()
                .map(AuditEntryResponse::from)
                .toList();
    }

    /** Used by the hearing and decision services. */
    @Transactional(readOnly = true)
    public CourtCase requireCase(Long caseId) {
        return caseRepository.findById(caseId)
                .orElseThrow(() -> new ResourceNotFoundException("Case " + caseId + " not found"));
    }

    /** Used by the hearing and decision services. */
    public void assertCanRead(AppUser actor, CourtCase courtCase) {
        boolean allowed = switch (actor.getRole()) {
            case ADMIN, COURT_CLERK -> true;
            case CITIZEN -> courtCase.getCreatedBy().getId().equals(actor.getId());
            case JUDGE -> courtCase.getAssignedJudge() != null
                    && courtCase.getAssignedJudge().getId().equals(actor.getId());
        };
        if (!allowed) {
            throw new AccessDeniedException("You are not allowed to access case " + courtCase.getCaseNumber());
        }
    }

    public CaseDetailResponse toDetail(CourtCase courtCase) {
        List<HearingResponse> hearings = hearingRepository
                .findByCourtCaseIdOrderByHearingDateAsc(courtCase.getId())
                .stream()
                .map(HearingResponse::from)
                .toList();

        DecisionResponse decision = decisionRepository.findByCourtCaseId(courtCase.getId())
                .map(DecisionResponse::from)
                .orElse(null);

        return CaseDetailResponse.from(courtCase, hearings, decision);
    }

    private AppUser requireJudge(Long judgeId) {
        AppUser user = userRepository.findById(judgeId)
                .orElseThrow(() -> new ResourceNotFoundException("User " + judgeId + " not found"));
        if (user.getRole() != Role.JUDGE) {
            throw new IllegalArgumentException("User " + user.getUsername() + " is not a judge");
        }
        if (!user.isEnabled()) {
            throw new IllegalArgumentException("Judge " + user.getUsername() + " is disabled");
        }
        return user;
    }
}
