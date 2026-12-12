package com.castcall.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Starts the whole app (in-memory H2 database) and checks login, roles and the actor -> director flow. */
@SpringBootTest(properties = {"app.seed-demo-data=true"})
@AutoConfigureMockMvc
class CastCallIntegrationTest {

    private static final String CALL_JSON =
            "{\"title\":\"Test Role\",\"projectName\":\"Test Film\",\"roleDescription\":\"Test description\","
                    + "\"requiredSkills\":[\"acting\",\"dancing\"]}";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    private String login(String email, String password) throws Exception {
        String response = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("token").asText();
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    @Test
    void anyoneCanBrowseOpenCalls() throws Exception {
        mvc.perform(get("/api/calls")).andExpect(status().isOk());
    }

    @Test
    void protectedEndpointWithoutTokenIsUnauthorized() throws Exception {
        mvc.perform(get("/api/auditions/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", "actor@castcall.dev", "password", "wrong-password"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void actorCannotPostCastingCall() throws Exception {
        String token = login("actor@castcall.dev", "Actor@123");
        mvc.perform(post("/api/calls").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content(CALL_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void directorCanPostCastingCallButCannotUseActorEndpoints() throws Exception {
        String token = login("director@castcall.dev", "Director@123");
        mvc.perform(post("/api/calls").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content(CALL_JSON))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/profile/me").header("Authorization", bearer(token)))
                .andExpect(status().isForbidden());
    }

    @Test
    void invalidRegistrationIsBadRequest() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("name", "", "email", "not-an-email", "password", "123", "role", "ACTOR"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void actorFlowFromSignUpToDirectorDecision() throws Exception {
        // 1. new actor signs up
        String email = "new-" + UUID.randomUUID() + "@example.com";
        String register = json(Map.of("name", "New Actor", "email", email, "password", "secret123", "role", "ACTOR"));
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(register))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(register))
                .andExpect(status().isConflict());
        String actorToken = login(email, "secret123");

        // 2. pick the first seeded casting call
        String callsJson = mvc.perform(get("/api/calls")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode firstCall = objectMapper.readTree(callsJson).get(0);
        long callId = firstCall.get("id").asLong();

        // 3. applying without a profile is rejected
        mvc.perform(post("/api/calls/" + callId + "/audition").header("Authorization", bearer(actorToken)))
                .andExpect(status().isBadRequest());

        // 4. create profile
        Map<String, Object> profile = Map.of(
                "age", 23, "gender", "Female", "location", "Chennai",
                "languages", List.of("Tamil", "English"),
                "skills", List.of("acting", "dancing"),
                "bio", "Fresher actor", "showreelUrl", "https://example.com/reel");
        mvc.perform(put("/api/profile/me").header("Authorization", bearer(actorToken))
                        .contentType(MediaType.APPLICATION_JSON).content(json(profile)))
                .andExpect(status().isOk());

        // 5. apply works, and a second application is rejected
        String auditionJson = mvc.perform(post("/api/calls/" + callId + "/audition")
                        .header("Authorization", bearer(actorToken))
                        .contentType(MediaType.APPLICATION_JSON).content(json(Map.of("note", "Excited to audition!"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode audition = objectMapper.readTree(auditionJson);
        assertTrue(audition.get("matchScore").asInt() > 0);
        assertEquals("SUBMITTED", audition.get("status").asText());
        mvc.perform(post("/api/calls/" + callId + "/audition").header("Authorization", bearer(actorToken)))
                .andExpect(status().isConflict());

        // 6. actor sees it in "my auditions"
        mvc.perform(get("/api/auditions/me").header("Authorization", bearer(actorToken)))
                .andExpect(status().isOk());

        // 7. the director sees the submission and shortlists it
        String directorToken = login("director@castcall.dev", "Director@123");
        String listJson = mvc.perform(get("/api/calls/" + callId + "/auditions")
                        .header("Authorization", bearer(directorToken)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(objectMapper.readTree(listJson).size() >= 1);

        long auditionId = audition.get("id").asLong();
        mvc.perform(patch("/api/auditions/" + auditionId + "/status")
                        .header("Authorization", bearer(directorToken))
                        .contentType(MediaType.APPLICATION_JSON).content(json(Map.of("status", "SHORTLISTED"))))
                .andExpect(status().isOk());

        // 8. the actor cannot change the status
        mvc.perform(patch("/api/auditions/" + auditionId + "/status")
                        .header("Authorization", bearer(actorToken))
                        .contentType(MediaType.APPLICATION_JSON).content(json(Map.of("status", "SELECTED"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void anotherDirectorCannotSeeSomeoneElsesSubmissions() throws Exception {
        String email = "dir-" + UUID.randomUUID() + "@example.com";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("name", "Other Director", "email", email,
                                "password", "secret123", "role", "DIRECTOR"))))
                .andExpect(status().isCreated());
        String otherToken = login(email, "secret123");

        String callsJson = mvc.perform(get("/api/calls")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        long callId = objectMapper.readTree(callsJson).get(0).get("id").asLong();

        mvc.perform(get("/api/calls/" + callId + "/auditions").header("Authorization", bearer(otherToken)))
                .andExpect(status().isForbidden());
    }
}
