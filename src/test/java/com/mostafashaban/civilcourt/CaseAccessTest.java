package com.mostafashaban.civilcourt;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CaseAccessTest extends ApiTestSupport {

    @Test
    @DisplayName("a citizen can read the case they filed")
    void citizenReadsOwnCase() throws Exception {
        String token = login("demo.citizen1");
        long ownCaseId = caseIdByNumber("CC-2026-000101");

        mockMvc.perform(get("/api/cases/{id}", ownCaseId).header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.caseNumber").value("CC-2026-000101"))
                .andExpect(jsonPath("$.filedBy").value("demo.citizen1"));
    }

    @Test
    @DisplayName("a citizen cannot read another citizen's case: 403")
    void citizenCannotReadAnotherCitizensCase() throws Exception {
        String token = login("demo.citizen1");
        long otherCaseId = caseIdByNumber("CC-2026-000103");

        mockMvc.perform(get("/api/cases/{id}", otherCaseId).header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));
    }

    @Test
    @DisplayName("a citizen's case list contains only their own cases")
    void citizenListIsFilteredToOwnCases() throws Exception {
        String token = login("demo.citizen1");

        String json = mockMvc.perform(get("/api/cases").header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode cases = objectMapper.readTree(json);
        assertThat(cases).isNotEmpty();
        cases.forEach(node -> assertThat(node.path("caseNumber").asText()).startsWith("CC-"));
        assertThat(json).doesNotContain("CC-2026-000103");
        assertThat(json).doesNotContain("CC-2026-000105");
    }

    @Test
    @DisplayName("a judge sees only the cases assigned to them, and cannot open another judge's case")
    void judgeIsLimitedToAssignedCases() throws Exception {
        String token = login("demo.judge1");

        mockMvc.perform(get("/api/cases/{id}", caseIdByNumber("CC-2026-000102")).header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/cases/{id}", caseIdByNumber("CC-2026-000105")).header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("a clerk can read any case")
    void clerkReadsAnyCase() throws Exception {
        String token = login("demo.clerk");

        mockMvc.perform(get("/api/cases/{id}", caseIdByNumber("CC-2026-000105")).header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignedJudge").value("demo.judge2"));
    }

    @Test
    @DisplayName("a missing case is 404 for someone allowed to look")
    void unknownCaseIsNotFound() throws Exception {
        String token = login("demo.clerk");

        mockMvc.perform(get("/api/cases/{id}", 999_999).header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }
}
