package com.mostafashaban.civilcourt;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CaseWorkflowTest extends ApiTestSupport {

    private Map<String, Object> newCaseBody(String subject) {
        Map<String, Object> body = new HashMap<>();
        body.put("subject", subject);
        body.put("plaintiffName", "Demo Plaintiff X");
        body.put("defendantName", "Demo Defendant Y");
        return body;
    }

    @Test
    @DisplayName("a clerk registers a case, gets a case number, and the action is audited")
    void clerkRegistersCase() throws Exception {
        String token = login("demo.clerk");
        String body = objectMapper.writeValueAsString(newCaseBody("Demo dispute filed by the clerk"));

        String response = mockMvc.perform(post("/api/cases")
                        .header(AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.caseNumber").value(org.hamcrest.Matchers.startsWith("CC-")))
                .andExpect(jsonPath("$.status").value("SUBMITTED"))
                .andExpect(jsonPath("$.filedBy").value("demo.clerk"))
                .andReturn().getResponse().getContentAsString();

        long newCaseId = objectMapper.readTree(response).path("id").asLong();

        mockMvc.perform(get("/api/cases/{id}/audit", newCaseId).header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].action").value("CASE_CREATED"))
                .andExpect(jsonPath("$[0].actorUsername").value("demo.clerk"))
                .andExpect(jsonPath("$[0].actorRole").value("COURT_CLERK"));
    }

    @Test
    @DisplayName("a citizen files their own case and cannot assign a judge")
    void citizenFilesCaseButCannotAssignJudge() throws Exception {
        String token = login("demo.citizen1");
        String body = objectMapper.writeValueAsString(newCaseBody("Demo citizen filed dispute"));

        mockMvc.perform(post("/api/cases")
                        .header(AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SUBMITTED"));

        Map<String, Object> withJudge = newCaseBody("Demo citizen filed dispute with a judge");
        withJudge.put("assignedJudgeId", 5);
        String withJudgeBody = objectMapper.writeValueAsString(withJudge);

        mockMvc.perform(post("/api/cases")
                        .header(AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(withJudgeBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("validation failure on case creation returns 400 with field errors")
    void caseCreationValidationFailure() throws Exception {
        String token = login("demo.clerk");
        Map<String, Object> body = new HashMap<>();
        body.put("subject", "   ");
        body.put("plaintiffName", "Demo Plaintiff X");
        body.put("defendantName", "");

        mockMvc.perform(post("/api/cases")
                        .header(AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.fieldErrors.subject").exists())
                .andExpect(jsonPath("$.fieldErrors.defendantName").exists());
    }

    @Test
    @DisplayName("a citizen cannot schedule a hearing: 403")
    void citizenCannotScheduleHearing() throws Exception {
        String token = login("demo.citizen1");
        Map<String, Object> body = new HashMap<>();
        body.put("hearingDate", LocalDateTime.now().plusDays(10).withNano(0).toString());
        body.put("courtroom", "Courtroom 4");

        mockMvc.perform(post("/api/cases/{id}/hearings", caseIdByNumber("CC-2026-000101"))
                        .header(AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));
    }

    @Test
    @DisplayName("a clerk schedules a hearing, which moves the case to SCHEDULED and is audited")
    void clerkSchedulesHearing() throws Exception {
        String token = login("demo.clerk");
        long caseId = caseIdByNumber("CC-2026-000101");

        Map<String, Object> body = new HashMap<>();
        body.put("hearingDate", LocalDateTime.now().plusDays(21).withNano(0).toString());
        body.put("courtroom", "Courtroom 4");
        body.put("notes", "Demo hearing scheduled by the automated test.");

        mockMvc.perform(post("/api/cases/{id}/hearings", caseId)
                        .header(AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.courtroom").value("Courtroom 4"))
                .andExpect(jsonPath("$.scheduledBy").value("demo.clerk"));

        mockMvc.perform(get("/api/cases/{id}", caseId).header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SCHEDULED"))
                .andExpect(jsonPath("$.hearings").isArray());

        mockMvc.perform(get("/api/cases/{id}/audit", caseId).header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].action", org.hamcrest.Matchers.hasItem("HEARING_SCHEDULED")));
    }

    @Test
    @DisplayName("a hearing in the past is rejected by bean validation")
    void hearingInThePastIsRejected() throws Exception {
        String token = login("demo.clerk");
        Map<String, Object> body = new HashMap<>();
        body.put("hearingDate", LocalDateTime.now().minusDays(2).withNano(0).toString());
        body.put("courtroom", "Courtroom 4");

        mockMvc.perform(post("/api/cases/{id}/hearings", caseIdByNumber("CC-2026-000101"))
                        .header(AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.hearingDate").exists());
    }

    @Test
    @DisplayName("the assigned judge records a decision, and a second decision is refused with 409")
    void judgeRecordsDecision() throws Exception {
        String judgeToken = login("demo.judge1");
        long caseId = caseIdByNumber("CC-2026-000102");
        Map<String, Object> body = Map.of("summary",
                "Demo decision recorded by the automated test: the claim is partially accepted.");

        mockMvc.perform(post("/api/cases/{id}/decision", caseId)
                        .header(AUTHORIZATION, bearer(judgeToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.judge").value("demo.judge1"))
                .andExpect(jsonPath("$.summary").isNotEmpty());

        mockMvc.perform(get("/api/cases/{id}", caseId).header(AUTHORIZATION, bearer(judgeToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DECIDED"))
                .andExpect(jsonPath("$.decision.judge").value("demo.judge1"));

        mockMvc.perform(post("/api/cases/{id}/decision", caseId)
                        .header(AUTHORIZATION, bearer(judgeToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("CONFLICT"));
    }

    @Test
    @DisplayName("a judge cannot decide a case assigned to another judge: 403")
    void judgeCannotDecideUnassignedCase() throws Exception {
        String judgeToken = login("demo.judge1");
        Map<String, Object> body = Map.of("summary", "Demo decision that must never be recorded.");

        mockMvc.perform(post("/api/cases/{id}/decision", caseIdByNumber("CC-2026-000105"))
                        .header(AUTHORIZATION, bearer(judgeToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("This case is not assigned to you"));
    }

    @Test
    @DisplayName("a clerk cannot record a decision: 403")
    void clerkCannotRecordDecision() throws Exception {
        String clerkToken = login("demo.clerk");
        Map<String, Object> body = Map.of("summary", "Demo decision that must never be recorded.");

        mockMvc.perform(post("/api/cases/{id}/decision", caseIdByNumber("CC-2026-000102"))
                        .header(AUTHORIZATION, bearer(clerkToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("a short decision summary fails validation with 400")
    void decisionValidationFailure() throws Exception {
        String judgeToken = login("demo.judge1");
        Map<String, Object> body = Map.of("summary", "short");

        mockMvc.perform(post("/api/cases/{id}/decision", caseIdByNumber("CC-2026-000102"))
                        .header(AUTHORIZATION, bearer(judgeToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.summary").exists());
    }

    @Test
    @DisplayName("a clerk cannot force a case to DECIDED through the status endpoint: 409")
    void clerkCannotSetDecidedStatusDirectly() throws Exception {
        String clerkToken = login("demo.clerk");
        Map<String, Object> body = Map.of("status", "DECIDED");

        mockMvc.perform(patch("/api/cases/{id}/status", caseIdByNumber("CC-2026-000101"))
                        .header(AUTHORIZATION, bearer(clerkToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isConflict());
    }
}
