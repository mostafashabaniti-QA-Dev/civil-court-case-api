package com.mostafashaban.civilcourt.web;

import com.mostafashaban.civilcourt.service.CaseService;
import com.mostafashaban.civilcourt.service.DecisionService;
import com.mostafashaban.civilcourt.service.HearingService;
import com.mostafashaban.civilcourt.web.dto.AssignJudgeRequest;
import com.mostafashaban.civilcourt.web.dto.AuditEntryResponse;
import com.mostafashaban.civilcourt.web.dto.CaseDetailResponse;
import com.mostafashaban.civilcourt.web.dto.CaseSummaryResponse;
import com.mostafashaban.civilcourt.web.dto.CreateCaseRequest;
import com.mostafashaban.civilcourt.web.dto.DecisionRequest;
import com.mostafashaban.civilcourt.web.dto.DecisionResponse;
import com.mostafashaban.civilcourt.web.dto.HearingResponse;
import com.mostafashaban.civilcourt.web.dto.ScheduleHearingRequest;
import com.mostafashaban.civilcourt.web.dto.UpdateStatusRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Case endpoints. Authorization lives on the service methods (method security) and, for
 * case ownership, inside the service itself; the controller stays thin.
 */
@RestController
@RequestMapping("/api/cases")
public class CaseController {

    private final CaseService caseService;
    private final HearingService hearingService;
    private final DecisionService decisionService;

    public CaseController(CaseService caseService,
                          HearingService hearingService,
                          DecisionService decisionService) {
        this.caseService = caseService;
        this.hearingService = hearingService;
        this.decisionService = decisionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CaseDetailResponse createCase(@Valid @RequestBody CreateCaseRequest request) {
        return caseService.createCase(request);
    }

    @GetMapping
    public List<CaseSummaryResponse> listCases() {
        return caseService.listCases();
    }

    @GetMapping("/{caseId}")
    public CaseDetailResponse getCase(@PathVariable Long caseId) {
        return caseService.getCase(caseId);
    }

    @PatchMapping("/{caseId}/status")
    public CaseDetailResponse updateStatus(@PathVariable Long caseId,
                                           @Valid @RequestBody UpdateStatusRequest request) {
        return caseService.updateStatus(caseId, request.status());
    }

    @PostMapping("/{caseId}/judge")
    public CaseDetailResponse assignJudge(@PathVariable Long caseId,
                                          @Valid @RequestBody AssignJudgeRequest request) {
        return caseService.assignJudge(caseId, request.judgeId());
    }

    @PostMapping("/{caseId}/hearings")
    @ResponseStatus(HttpStatus.CREATED)
    public HearingResponse scheduleHearing(@PathVariable Long caseId,
                                           @Valid @RequestBody ScheduleHearingRequest request) {
        return hearingService.schedule(caseId, request);
    }

    @PostMapping("/{caseId}/decision")
    @ResponseStatus(HttpStatus.CREATED)
    public DecisionResponse recordDecision(@PathVariable Long caseId,
                                           @Valid @RequestBody DecisionRequest request) {
        return decisionService.record(caseId, request);
    }

    @GetMapping("/{caseId}/audit")
    public List<AuditEntryResponse> caseAudit(@PathVariable Long caseId) {
        return caseService.caseAudit(caseId);
    }
}
