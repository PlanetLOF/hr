package com.acme.hr.recruitment.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class RecruitmentApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void hiresCandidateThroughThePipeline() throws Exception {
        UUID orgUnitId = postForId("/api/v1/org-units", """
                {"code": "ENG-R", "name": "Engineering"}""");
        UUID positionId = postForId("/api/v1/positions", """
                {"code": "BE-R", "title": "Backend Engineer", "orgUnitId": "%s"}"""
                .formatted(orgUnitId));

        UUID requisitionId = postForId("/api/v1/recruitment/requisitions", """
                {"title": "Backend Engineer", "orgUnitId": "%s", "positionId": "%s",
                 "openings": 1, "description": "Spring Boot"}"""
                .formatted(orgUnitId, positionId));

        mockMvc.perform(authed(post("/api/v1/recruitment/requisitions/{id}/open", requisitionId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OPEN"));

        UUID postingId = postForId("/api/v1/recruitment/postings", """
                {"requisitionId": "%s", "title": "Backend Engineer (MMK)"}"""
                .formatted(requisitionId));
        mockMvc.perform(authed(post("/api/v1/recruitment/postings/{id}/publish", postingId)))
                .andExpect(jsonPath("$.publishedAt").exists());

        UUID candidateId = postForId("/api/v1/recruitment/candidates", """
                {"firstName": "Aung", "lastName": "Kyaw", "email": "candidate@example.com",
                 "phone": "+9591234567"}""");

        UUID applicationId = postForId("/api/v1/recruitment/applications", """
                {"candidateId": "%s", "requisitionId": "%s"}"""
                .formatted(candidateId, requisitionId));

        // Cannot skip stages.
        mockMvc.perform(authed(post("/api/v1/recruitment/applications/{id}/transition", applicationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"targetStage": "OFFER"}""")))
                .andExpect(status().isConflict());

        transition(applicationId, "SCREENING");
        transition(applicationId, "INTERVIEW");

        mockMvc.perform(authed(post("/api/v1/recruitment/applications/{id}/interviews", applicationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"scheduledAt": "2026-03-10T03:00:00Z", "interviewer": "Daw Mya",
                                 "mode": "ONSITE", "notes": "Technical interview"}""")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.interviewer").value("Daw Mya"));

        mockMvc.perform(authed(get("/api/v1/recruitment/applications/{id}/interviews", applicationId)))
                .andExpect(jsonPath("$.length()").value(1));

        UUID offerId = postForId("/api/v1/recruitment/applications/%s/offers".formatted(applicationId), """
                {"salary": 800000, "currency": "MMK", "startDate": "2026-04-01"}""");

        mockMvc.perform(authed(get("/api/v1/recruitment/applications/{id}", applicationId)))
                .andExpect(jsonPath("$.stage").value("OFFER"));

        mockMvc.perform(authed(post("/api/v1/recruitment/offers/{id}/accept", offerId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        mockMvc.perform(authed(get("/api/v1/recruitment/applications/{id}", applicationId)))
                .andExpect(jsonPath("$.stage").value("HIRED"));

        // Accepting twice is not possible.
        mockMvc.perform(authed(post("/api/v1/recruitment/offers/{id}/accept", offerId)))
                .andExpect(status().isConflict());
    }

    @Test
    void cannotApplyToAClosedRequisition() throws Exception {
        UUID requisitionId = postForId("/api/v1/recruitment/requisitions", """
                {"title": "Data Entry", "openings": 1}""");
        UUID candidateId = postForId("/api/v1/recruitment/candidates", """
                {"firstName": "Mya", "lastName": "Aung", "email": "mya@example.com"}""");

        // Requisition is still DRAFT.
        mockMvc.perform(authed(post("/api/v1/recruitment/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"candidateId": "%s", "requisitionId": "%s"}"""
                                .formatted(candidateId, requisitionId))))
                .andExpect(status().isConflict());
    }

    private void transition(UUID applicationId, String stage) throws Exception {
        mockMvc.perform(authed(post("/api/v1/recruitment/applications/{id}/transition", applicationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"targetStage": "%s"}""".formatted(stage))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stage").value(stage));
    }

    private UUID postForId(String url, String json) throws Exception {
        MvcResult result = mockMvc.perform(authed(post(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)))
                .andExpect(status().isCreated())
                .andReturn();
        return UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString())
                .get("id").asText());
    }

    private static MockHttpServletRequestBuilder authed(MockHttpServletRequestBuilder request) {
        return request.with(httpBasic("admin", "admin"));
    }
}
