package com.mostafashaban.civilcourt.service;

import com.mostafashaban.civilcourt.domain.AppUser;
import com.mostafashaban.civilcourt.domain.CaseStatus;
import com.mostafashaban.civilcourt.domain.CourtCase;
import com.mostafashaban.civilcourt.domain.Hearing;
import com.mostafashaban.civilcourt.repository.CourtCaseRepository;
import com.mostafashaban.civilcourt.repository.HearingRepository;
import com.mostafashaban.civilcourt.web.dto.HearingResponse;
import com.mostafashaban.civilcourt.web.dto.ScheduleHearingRequest;
import com.mostafashaban.civilcourt.web.error.ConflictException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/** A court clerk schedules hearings. */
@Service
public class HearingService {

    private final HearingRepository hearingRepository;
    private final CourtCaseRepository caseRepository;
    private final CaseService caseService;
    private final AuditService auditService;
    private final CurrentUserService currentUserService;

    public HearingService(HearingRepository hearingRepository,
                          CourtCaseRepository caseRepository,
                          CaseService caseService,
                          AuditService auditService,
                          CurrentUserService currentUserService) {
        this.hearingRepository = hearingRepository;
        this.caseRepository = caseRepository;
        this.caseService = caseService;
        this.auditService = auditService;
        this.currentUserService = currentUserService;
    }

    @PreAuthorize("hasRole('COURT_CLERK')")
    @Transactional
    public HearingResponse schedule(Long caseId, ScheduleHearingRequest request) {
        CourtCase courtCase = caseService.requireCase(caseId);

        if (courtCase.getStatus() == CaseStatus.DECIDED || courtCase.getStatus() == CaseStatus.CLOSED) {
            throw new ConflictException("Case " + courtCase.getCaseNumber() + " is finished, no new hearing can be scheduled");
        }

        AppUser clerk = currentUserService.get();
        Hearing hearing = hearingRepository.save(new Hearing(courtCase, request.hearingDate(),
                request.courtroom().trim(), request.notes(), clerk, LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS)));

        if (courtCase.getStatus() == CaseStatus.SUBMITTED) {
            courtCase.setStatus(CaseStatus.SCHEDULED);
            caseRepository.save(courtCase);
        }

        auditService.record("HEARING_SCHEDULED", "CASE", courtCase.getId(),
                "Hearing on " + request.hearingDate() + " in " + request.courtroom().trim());

        return HearingResponse.from(hearing);
    }
}
