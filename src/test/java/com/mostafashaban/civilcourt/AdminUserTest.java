package com.mostafashaban.civilcourt;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.Map;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminUserTest extends ApiTestSupport {

    @Test
    @DisplayName("an admin creates a user, and the new user can log in")
    void adminCreatesUser() throws Exception {
        String adminToken = login("demo.admin");
        String username = "demo.temp" + System.nanoTime();
        Map<String, Object> body = Map.of(
                "username", username,
                "password", "TempDemo#2026",
                "fullName", "Demo Temporary User",
                "role", "CITIZEN");

        mockMvc.perform(post("/api/admin/users")
                        .header(AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value(username))
                .andExpect(jsonPath("$.role").value("CITIZEN"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        String newUserToken = login(username, "TempDemo#2026");
        mockMvc.perform(get("/api/auth/me").header(AUTHORIZATION, bearer(newUserToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username));
    }

    @Test
    @DisplayName("a citizen cannot reach admin endpoints: 403")
    void citizenCannotReachAdminEndpoints() throws Exception {
        String token = login("demo.citizen1");

        mockMvc.perform(get("/api/admin/users").header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/admin/audit").header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("a clerk cannot create users: 403")
    void clerkCannotCreateUsers() throws Exception {
        String token = login("demo.clerk");
        Map<String, Object> body = Map.of(
                "username", "demo.notallowed",
                "password", "NotAllowed#2026",
                "fullName", "Demo Not Allowed",
                "role", "ADMIN");

        mockMvc.perform(post("/api/admin/users")
                        .header(AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("duplicate usernames are 409")
    void duplicateUsernameIsConflict() throws Exception {
        String adminToken = login("demo.admin");
        Map<String, Object> body = Map.of(
                "username", "demo.clerk",
                "password", "Duplicate#2026",
                "fullName", "Demo Duplicate",
                "role", "CITIZEN");

        mockMvc.perform(post("/api/admin/users")
                        .header(AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("an admin cannot disable their own account: 409")
    void adminCannotDisableSelf() throws Exception {
        String adminToken = login("demo.admin");
        String json = mockMvc.perform(get("/api/auth/me").header(AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        long adminId = objectMapper.readTree(json).path("id").asLong();

        mockMvc.perform(patch("/api/admin/users/{id}", adminId)
                        .header(AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"enabled\":false}"))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("the global audit trail records the case actions of the run")
    void auditTrailIsPopulated() throws Exception {
        String adminToken = login("demo.admin");

        mockMvc.perform(get("/api/admin/audit").header(AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].action").isNotEmpty());
    }
}
