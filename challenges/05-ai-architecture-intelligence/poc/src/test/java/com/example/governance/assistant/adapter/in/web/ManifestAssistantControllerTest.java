package com.example.governance.assistant.adapter.in.web;

import com.example.governance.assistant.application.port.in.DraftManifestUseCase;
import com.example.governance.assistant.application.port.in.EvaluateExtractionUseCase;
import com.example.governance.assistant.application.port.in.ReviewDraftUseCase;
import com.example.governance.assistant.application.port.out.AiModelUnavailableException;
import com.example.governance.assistant.application.port.out.ExampleCatalogue;
import com.example.governance.assistant.domain.DesignDocument;
import com.example.governance.assistant.domain.ReviewIncompleteException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ManifestAssistantController.class)
class ManifestAssistantControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private DraftManifestUseCase drafting;
    @MockitoBean
    private ReviewDraftUseCase review;
    @MockitoBean
    private EvaluateExtractionUseCase evaluation;
    @MockitoBean
    private ExampleCatalogue examples;

    @Test
    void modelFailureIsReportedAs503WithoutFallback() throws Exception {
        when(examples.document("doc")).thenReturn(Optional.of(new DesignDocument("doc", "text")));
        when(drafting.draft(any())).thenThrow(new AiModelUnavailableException("Cannot reach the Claude API"));

        mvc.perform(post("/api/v1/drafts").contentType(MediaType.APPLICATION_JSON).content("{\"documentName\":\"doc\"}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.error").value("ai-model-unavailable"));
    }

    @Test
    void finalisingAnIncompleteReviewIsAConflict() throws Exception {
        when(review.finalizeReview(anyString(), anyString())).thenThrow(new ReviewIncompleteException(List.of("hosting.model")));

        mvc.perform(post("/api/v1/drafts/DRAFT-0001/finalize").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reviewer\":\"architect.a\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("hosting.model")));
    }

    @Test
    void reviewWithoutReviewerIsRejected() throws Exception {
        mvc.perform(post("/api/v1/drafts/DRAFT-0001/reviews").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"field\":\"hosting.model\",\"action\":\"CONFIRM\"}"))
                .andExpect(status().isBadRequest());
    }
}
