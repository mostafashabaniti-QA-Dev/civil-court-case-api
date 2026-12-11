package com.mostafashaban.civilcourt;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Shared setup: a real login against the seeded users, so tests carry real JWTs. */
@SpringBootTest
@AutoConfigureMockMvc
abstract class ApiTestSupport {

    protected static final String DEMO_PASSWORD = "Demo#2026!";

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    protected String login(String username) throws Exception {
        return login(username, DEMO_PASSWORD);
    }

    protected String login(String username, String password) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("username", username, "password", password));
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("token").asText();
    }

    protected String bearer(String token) {
        return "Bearer " + token;
    }

    /** Looks a seeded case up by its case number (the clerk sees every case). */
    protected long caseIdByNumber(String caseNumber) throws Exception {
        String clerkToken = login("demo.clerk");
        String json = mockMvc.perform(get("/api/cases").header(AUTHORIZATION, bearer(clerkToken)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        for (JsonNode node : objectMapper.readTree(json)) {
            if (caseNumber.equals(node.path("caseNumber").asText())) {
                return node.path("id").asLong();
            }
        }
        throw new IllegalStateException("Seeded case not found: " + caseNumber);
    }
}
