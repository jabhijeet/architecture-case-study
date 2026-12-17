package com.example.governance.assistant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The confirmed manifest goes through the Design gate with the released rule bundle and the mock enterprise
 * registers, and leaves an evidence record. The clock is fixed so the exception expiry check is repeatable.
 */
@SpringBootTest(properties = {"governance.ai.mode=recorded", "governance.clock=2026-12-04T12:00:00Z"})
@AutoConfigureMockMvc
class DesignGateEndToEndTest {

    private static final String[] AI_FIELDS = {"hosting.model", "hosting.region", "data.classification",
            "data.personal_data", "security.encryption_at_rest", "dependencies.third_parties"};

    @Autowired
    private MockMvc mvc;

    @Test
    void openDraftCannotGoToTheGate() throws Exception {
        String id = draft("portfolio-risk-service");

        mvc.perform(post("/api/v1/drafts/" + id + "/design-gate"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("review-rule-violated"));
    }

    @Test
    void confirmedManifestProceedsWithRecordedExceptionAndLeavesEvidence() throws Exception {
        String id = draft("portfolio-risk-service");
        confirmAiFields(id);
        review(id, "{\"field\":\"resilience.criticality\",\"action\":\"EDIT\",\"value\":\"important\",\"reviewer\":\"architect.a\"}");
        review(id, "{\"field\":\"resilience.rto_hours\",\"action\":\"EDIT\",\"value\":\"4\",\"reviewer\":\"architect.a\"}");
        finalise(id);

        String evidence = mvc.perform(post("/api/v1/drafts/" + id + "/design-gate"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.gate").value("design"))
                .andExpect(jsonPath("$.ruleBundle").value("governance-rules@1.4.0"))
                .andExpect(jsonPath("$.gateDecision").value("proceed"))
                .andExpect(jsonPath("$.results[0].ruleId").value("SEC-001"))
                .andExpect(jsonPath("$.results[0].ruleVersion").value("1.2.0"))
                .andExpect(jsonPath("$.results[0].outcome").value("pass"))
                .andExpect(jsonPath("$.results[1].outcome").value("pass"))
                .andExpect(jsonPath("$.results[2].outcome").value("pass"))
                .andExpect(jsonPath("$.results[3].ruleId").value("RES-004"))
                .andExpect(jsonPath("$.results[3].outcome").value("exception"))
                .andExpect(jsonPath("$.results[3].exceptionId").value("EXC-0007"))
                .andExpect(jsonPath("$.manifest.confirmedBy").value("architect.a"))
                .andExpect(jsonPath("$.manifest.draftingMode").value("recorded"))
                .andExpect(jsonPath("$.manifest.fieldSources['resilience.rto_hours']").value("HUMAN_ENTERED"))
                .andReturn().getResponse().getContentAsString();
        String evidenceId = evidence.replaceAll("(?s).*\"evidenceId\":\"(EVD-\\d+)\".*", "$1");

        mvc.perform(get("/api/v1/evidence/" + evidenceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gateDecision").value("proceed"));
    }

    @Test
    void missingRecoveryFactsBlockTheGateAndRouteToTheArchitect() throws Exception {
        String id = draft("portfolio-risk-service");
        confirmAiFields(id);
        finalise(id);

        mvc.perform(post("/api/v1/drafts/" + id + "/design-gate"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.gateDecision").value("blocked"))
                .andExpect(jsonPath("$.results[3].outcome").value("insufficient-information"))
                .andExpect(jsonPath("$.escalations[0].ruleId").value("RES-004"))
                .andExpect(jsonPath("$.escalations[0].route").value("solution-architect"));
    }

    @Test
    void unknownEvidenceIsNotFound() throws Exception {
        mvc.perform(get("/api/v1/evidence/EVD-999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("evidence-not-found"));
    }

    private String draft(String document) throws Exception {
        String body = mvc.perform(post("/api/v1/drafts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"documentName\":\"" + document + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return body.replaceAll("(?s).*\"id\":\"(DRAFT-\\d+)\".*", "$1");
    }

    private void confirmAiFields(String id) throws Exception {
        for (String field : AI_FIELDS) {
            review(id, "{\"field\":\"" + field + "\",\"action\":\"CONFIRM\",\"reviewer\":\"architect.a\"}");
        }
    }

    private void finalise(String id) throws Exception {
        mvc.perform(post("/api/v1/drafts/" + id + "/finalize").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reviewer\":\"architect.a\"}"))
                .andExpect(status().isOk());
    }

    private void review(String id, String json) throws Exception {
        mvc.perform(post("/api/v1/drafts/" + id + "/reviews").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk());
    }
}
