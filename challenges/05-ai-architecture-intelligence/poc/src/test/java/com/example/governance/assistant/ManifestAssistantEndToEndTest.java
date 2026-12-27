package com.example.governance.assistant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Runs the real application in recorded mode against the synthetic examples in poc/examples.
 * These are the expected outputs the README and the design document quote.
 */
@SpringBootTest(properties = "governance.ai.mode=recorded")
@AutoConfigureMockMvc
class ManifestAssistantEndToEndTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void evaluationOverLabelledSetMatchesRecordedBaseline() throws Exception {
        mvc.perform(post("/api/v1/evaluations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provenance.mode").value("recorded"))
                .andExpect(jsonPath("$.documents", hasSize(4)))
                .andExpect(jsonPath("$.truePositives").value(25))
                .andExpect(jsonPath("$.falsePositives").value(1))
                .andExpect(jsonPath("$.falseNegatives").value(1))
                .andExpect(jsonPath("$.unsupportedClaims").value(1))
                .andExpect(jsonPath("$.precision").value(0.962))
                .andExpect(jsonPath("$.recall").value(0.962))
                .andExpect(jsonPath("$.verification.keyFieldsChecked").value(11))
                .andExpect(jsonPath("$.verification.wrongValuesCaught").value(1))
                .andExpect(jsonPath("$.verification.wrongValuesMissed").value(0))
                .andExpect(jsonPath("$.verification.falseAlarms").value(0));
    }

    @Test
    void secondCheckDisputesAClassificationItsQuoteDoesNotSupport() throws Exception {
        mvc.perform(post("/api/v1/drafts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"documentName\":\"market-data-ingest\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fields[?(@.field == 'data.classification')].proposedValue")
                        .value(hasItem("confidential")))
                .andExpect(jsonPath("$.fields[?(@.field == 'data.classification')].verification.status")
                        .value(hasItem("DISPUTED")))
                .andExpect(jsonPath("$.fields[?(@.field == 'data.classification')].verification.contradiction")
                        .value(hasItem("Price data is classified internal.")))
                .andExpect(jsonPath("$.fields[?(@.field == 'hosting.region')].verification.status")
                        .value(hasItem("VERIFIED")))
                .andExpect(jsonPath("$.openQuestions[*].source", hasItem("CITATION_CHECK")));
    }

    @Test
    void hallucinatedFieldIsRemovedBeforeTheReviewerSeesIt() throws Exception {
        mvc.perform(post("/api/v1/drafts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"documentName\":\"client-reporting-portal\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fields", hasSize(7)))
                .andExpect(jsonPath("$.discarded[0].fieldKey").value("security.encryption_at_rest"))
                .andExpect(jsonPath("$.discarded[0].reason").value("UNSUPPORTED_CITATION"));
    }

    @Test
    void unregisteredVendorRaisesAnOpenQuestion() throws Exception {
        mvc.perform(post("/api/v1/drafts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"documentName\":\"market-data-ingest\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.openQuestions[*].source", hasItem("VENDOR_REGISTER_CHECK")))
                .andExpect(jsonPath("$.openQuestions[*].text", hasItem(containsString("VND-042"))));
    }

    @Test
    void reviewerConfirmsAndFinalisesManifestWithProvenance() throws Exception {
        String body = mvc.perform(post("/api/v1/drafts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"documentName\":\"portfolio-risk-service\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.provenance.mode").value("recorded"))
                .andExpect(jsonPath("$.openQuestions[*].source", hasItem("COMPLETENESS_CHECK")))
                .andReturn().getResponse().getContentAsString();
        String id = body.replaceAll("(?s).*\"id\":\"(DRAFT-\\d+)\".*", "$1");

        String[] fields = {"hosting.model", "hosting.region", "data.classification", "data.personal_data",
                "security.encryption_at_rest", "dependencies.third_parties"};
        mvc.perform(post("/api/v1/drafts/" + id + "/finalize").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reviewer\":\"architect.a\"}"))
                .andExpect(status().isConflict());
        for (String field : fields) {
            review(id, "{\"field\":\"" + field + "\",\"action\":\"CONFIRM\",\"reviewer\":\"architect.a\"}");
        }
        review(id, "{\"field\":\"resilience.rto_hours\",\"action\":\"EDIT\",\"value\":\"4\",\"reviewer\":\"architect.a\"}");

        mvc.perform(post("/api/v1/drafts/" + id + "/finalize").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reviewer\":\"architect.a\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sources['resilience.rto_hours']").value("HUMAN_ENTERED"))
                .andExpect(jsonPath("$.yaml", containsString("third_parties: [VND-017]")))
                .andExpect(jsonPath("$.yaml", containsString("drafting_mode: recorded")));

        mvc.perform(get("/api/v1/drafts/" + id)).andExpect(jsonPath("$.finalized").value(true));
    }

    private void review(String id, String json) throws Exception {
        mvc.perform(post("/api/v1/drafts/" + id + "/reviews").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk());
    }
}
