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
import com.mostafashaban.civilcourt.web.error.ApiError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Cases", description = "Case files: filing, reading, status, judge assignment, hearings, "
        + "decisions and the per-case audit trail.")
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
    @Operation(summary = "File a new case",
            description = "CITIZEN or COURT_CLERK. The case starts as SUBMITTED and the caller becomes its filer. "
                    + "A clerk may name the judge up front with assignedJudgeId.")
    @ApiResponse(responseCode = "403", description = "The caller's role may not file cases",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "400", description = "Validation failed",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public CaseDetailResponse createCase(@Valid @RequestBody CreateCaseRequest request) {
        return caseService.createCase(request);
    }

    @GetMapping
    @Operation(summary = "List the cases the caller may see",
            description = "The list is filtered by role: a citizen gets only the cases they filed, a judge only the "
                    + "cases assigned to them, a clerk or an admin gets every case.")
    public List<CaseSummaryResponse> listCases() {
        return caseService.listCases();
    }

    @GetMapping("/{caseId}")
    @Operation(summary = "Read one case",
            description = "Allowed for the citizen who filed it, its assigned judge, a clerk and an admin.")
    @ApiResponse(responseCode = "403", description = "The case exists but the caller may not read it",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "No case with that id",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public CaseDetailResponse getCase(
            @Parameter(description = "Id of the case", example = "2") @PathVariable Long caseId) {
        return caseService.getCase(caseId);
    }

    @PatchMapping("/{caseId}/status")
    @Operation(summary = "Change a case's status",
            description = "COURT_CLERK only. Moving a case to DECIDED here is refused with 409; that status only "
                    + "comes from recording a decision.")
    @ApiResponse(responseCode = "403", description = "The caller's role may not change status",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "The requested status is not reachable this way",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public CaseDetailResponse updateStatus(
            @Parameter(description = "Id of the case", example = "2") @PathVariable Long caseId,
            @Valid @RequestBody UpdateStatusRequest request) {
        return caseService.updateStatus(caseId, request.status());
    }

    @PostMapping("/{caseId}/judge")
    @Operation(summary = "Assign a judge to a case", description = "COURT_CLERK only.")
    @ApiResponse(responseCode = "403", description = "The caller's role may not assign a judge",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public CaseDetailResponse assignJudge(
            @Parameter(description = "Id of the case", example = "1") @PathVariable Long caseId,
            @Valid @RequestBody AssignJudgeRequest request) {
        return caseService.assignJudge(caseId, request.judgeId());
    }

    @PostMapping("/{caseId}/hearings")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Schedule a hearing on a case",
            description = "COURT_CLERK only. The hearing date must be in the future.")
    @ApiResponse(responseCode = "403", description = "The caller's role may not schedule hearings",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "400", description = "Validation failed, for example a date in the past",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public HearingResponse scheduleHearing(
            @Parameter(description = "Id of the case", example = "2") @PathVariable Long caseId,
            @Valid @RequestBody ScheduleHearingRequest request) {
        return hearingService.schedule(caseId, request);
    }

    @PostMapping("/{caseId}/decision")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Record the decision on a case",
            description = "Only the judge assigned to the case. A second decision on the same case is refused with 409.")
    @ApiResponse(responseCode = "403", description = "The caller is not the assigned judge",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "The case already has a decision",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public DecisionResponse recordDecision(
            @Parameter(description = "Id of the case", example = "4") @PathVariable Long caseId,
            @Valid @RequestBody DecisionRequest request) {
        return decisionService.record(caseId, request);
    }

    @GetMapping("/{caseId}/audit")
    @Operation(summary = "Read a case's audit trail",
            description = "COURT_CLERK or ADMIN. One row per case-changing action, oldest first.")
    @ApiResponse(responseCode = "403", description = "The caller's role may not read the audit trail",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public List<AuditEntryResponse> caseAudit(
            @Parameter(description = "Id of the case", example = "1") @PathVariable Long caseId) {
        return caseService.caseAudit(caseId);
    }
}
