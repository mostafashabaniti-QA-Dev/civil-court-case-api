package com.mostafashaban.civilcourt;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.Map;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthenticationTest extends ApiTestSupport {

    @Test
    @DisplayName("login with the right password returns a JWT and the user's role")
    void loginReturnsToken() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("username", "demo.judge1", "password", DEMO_PASSWORD));

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.username").value("demo.judge1"))
                .andExpect(jsonPath("$.user.role").value("JUDGE"));
    }

    @Test
    @DisplayName("login with a wrong password is 401 with the standard error shape")
    void loginWithWrongPasswordIsUnauthorized() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("username", "demo.judge1", "password", "wrong-password"));

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.path").value("/api/auth/login"));
    }

    @Test
    @DisplayName("login with a blank password fails validation with 400")
    void loginValidationFailure() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("username", "demo.judge1", "password", ""));

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }

    @Test
    @DisplayName("a request with no token is 401")
    void requestWithoutTokenIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/cases"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("UNAUTHORIZED"));
    }

    @Test
    @DisplayName("a request with a broken token is 401, not 500")
    void requestWithGarbageTokenIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/cases").header(AUTHORIZATION, "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("UNAUTHORIZED"));
    }

    @Test
    @DisplayName("/api/auth/me returns the caller from the token")
    void meReturnsCurrentUser() throws Exception {
        String token = login("demo.citizen1");

        mockMvc.perform(get("/api/auth/me").header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("demo.citizen1"))
                .andExpect(jsonPath("$.role").value("CITIZEN"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }
}
