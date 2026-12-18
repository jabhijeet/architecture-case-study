package com.example.governance.assistant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The confirmed manifest goes through the Design gate for a catalogue solution with the released rule bundle and the
 * mock enterprise registers, and leaves an evidence record. The clock is fixed so the exception checks are repeatable,
 * and the evidence record is compared with the recorded output in {@code examples/outputs}, so the two cannot drift.
 */
@SpringBootTest(properties = {"governance.ai.mode=recorded", "governance.clock=2026-12-04T12:00:00Z"})
@AutoConfigureMockMvc
class DesignGateEndToEndTest {

    private static final String[] AI_FIELDS = {"hosting.model", "hosting.region", "data.classification",
            "data.personal_data", "security.encryption_at_rest", "dependencies.third_parties"};

    private static final Path RECORDED_EVIDENCE =
            Path.of("examples", "outputs", "portfolio-risk-service.design-gate-evidence.json");

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @Test
    void openDraftCannotGoToTheGate() throws Exception {
        String id = draft("portfolio-risk-service");

        mvc.perform(gate(id, "portfolio-risk-service"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("review-rule-violated"));
    }

    @Test
    void manifestConfirmedByReviewerNotAccountableForTheSolutionIsRefused() throws Exception {
        String id = draft("portfolio-risk-service");
        confirmAiFields(id, "architect.b");
        finalise(id, "architect.b");

        mvc.perform(gate(id, "portfolio-risk-service"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("reviewer-not-accountable"));
    }

    @Test
    void solutionNotInTheCatalogueIsRefused() throws Exception {
        String id = draft("portfolio-risk-service");

        mvc.perform(gate(id, "renamed-copy-of-risk-service"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("Unknown solution")));
    }

    @Test
    void confirmedManifestProceedsWithRecordedExceptionAndLeavesEvidence() throws Exception {
        String id = draft("portfolio-risk-service");
        confirmAiFields(id);
        review(id, "{\"field\":\"resilience.criticality\",\"action\":\"EDIT\",\"value\":\"important\",\"reviewer\":\"architect.a\"}");
        review(id, "{\"field\":\"resilience.rto_hours\",\"action\":\"EDIT\",\"value\":\"4\",\"reviewer\":\"architect.a\"}");
        finalise(id);

        String evidence = mvc.perform(gate(id, "portfolio-risk-service"))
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
                .andExpect(jsonPath("$.exceptionsConsidered[0].ruleVersion").value("1.1.0"))
                .andReturn().getResponse().getContentAsString();
        assertThat(withoutEvidenceId(mapper.readTree(evidence)))
                .isEqualTo(withoutEvidenceId(mapper.readTree(Files.readString(RECORDED_EVIDENCE))));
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

        mvc.perform(gate(id, "portfolio-risk-service"))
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
        confirmAiFields(id, "architect.a");
    }

    private void confirmAiFields(String id, String reviewer) throws Exception {
        for (String field : AI_FIELDS) {
            review(id, "{\"field\":\"" + field + "\",\"action\":\"CONFIRM\",\"reviewer\":\"" + reviewer + "\"}");
        }
    }

    private void finalise(String id) throws Exception {
        finalise(id, "architect.a");
    }

    private void finalise(String id, String reviewer) throws Exception {
        mvc.perform(post("/api/v1/drafts/" + id + "/finalize").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reviewer\":\"" + reviewer + "\"}"))
                .andExpect(status().isOk());
    }

    private static MockHttpServletRequestBuilder gate(String draftId, String solution) {
        return post("/api/v1/drafts/" + draftId + "/design-gate").contentType(MediaType.APPLICATION_JSON)
                .content("{\"solution\":\"" + solution + "\"}");
    }

    /** The evidence ID depends on how many gate runs happened before in the same application context. */
    private static JsonNode withoutEvidenceId(JsonNode evidence) {
        ((ObjectNode) evidence).remove("evidenceId");
        return evidence;
    }

    private void review(String id, String json) throws Exception {
        mvc.perform(post("/api/v1/drafts/" + id + "/reviews").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk());
    }
}
