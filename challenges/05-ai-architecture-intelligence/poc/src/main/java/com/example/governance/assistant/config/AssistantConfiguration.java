package com.example.governance.assistant.config;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.example.governance.assistant.adapter.out.ai.ClaudeManifestDraftingAdapter;
import com.example.governance.assistant.adapter.out.ai.RecordedManifestDraftingAdapter;
import com.example.governance.assistant.adapter.out.examples.ExampleFiles;
import com.example.governance.assistant.adapter.out.examples.FileExampleCatalogue;
import com.example.governance.assistant.adapter.out.examples.JsonVendorRegister;
import com.example.governance.assistant.adapter.out.persistence.InMemoryDraftRepository;
import com.example.governance.assistant.application.DraftManifestService;
import com.example.governance.assistant.application.EvaluateExtractionService;
import com.example.governance.assistant.application.ReviewDraftService;
import com.example.governance.assistant.application.port.out.DraftRepository;
import com.example.governance.assistant.application.port.out.ExampleCatalogue;
import com.example.governance.assistant.application.port.out.ManifestDraftingModel;
import com.example.governance.assistant.application.port.out.VendorRegister;
import com.example.governance.assistant.domain.DraftGuardrails;
import com.example.governance.assistant.domain.evaluation.ExtractionScorer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.time.Clock;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Wires the hexagon. Domain and application classes carry no Spring annotations; this is the only place
 * that knows which adapter serves which port. The drafting model is chosen by {@code governance.ai.mode}:
 * there is deliberately no automatic fallback from one to the other.
 */
@Configuration
public class AssistantConfiguration {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    ExampleFiles exampleFiles(@Value("${governance.examples-dir}") Path examplesDir) {
        return new ExampleFiles(examplesDir);
    }

    @Bean
    @ConditionalOnProperty(name = "governance.ai.mode", havingValue = "recorded", matchIfMissing = true)
    ManifestDraftingModel recordedDraftingModel(ExampleFiles files, ObjectMapper mapper) {
        return new RecordedManifestDraftingAdapter(files, mapper);
    }

    @Bean
    @ConditionalOnProperty(name = "governance.ai.mode", havingValue = "claude")
    ManifestDraftingModel claudeDraftingModel(@Value("${governance.ai.claude.model}") String model) {
        // Reads ANTHROPIC_API_KEY or the 'ant auth login' profile from the environment.
        AnthropicClient client = AnthropicOkHttpClient.fromEnv();
        return new ClaudeManifestDraftingAdapter(client, model);
    }

    @Bean
    VendorRegister vendorRegister(ExampleFiles files, ObjectMapper mapper) {
        return new JsonVendorRegister(files, mapper);
    }

    @Bean
    ExampleCatalogue exampleCatalogue(ExampleFiles files, ObjectMapper mapper) {
        return new FileExampleCatalogue(files, mapper);
    }

    @Bean
    DraftRepository draftRepository() {
        return new InMemoryDraftRepository();
    }

    @Bean
    DraftGuardrails draftGuardrails() {
        return new DraftGuardrails();
    }

    @Bean
    DraftManifestService draftManifestService(ManifestDraftingModel model, DraftGuardrails guardrails,
                                              VendorRegister vendorRegister, DraftRepository repository, Clock clock) {
        AtomicInteger sequence = new AtomicInteger();
        return new DraftManifestService(model, guardrails, vendorRegister, repository, clock,
                () -> "DRAFT-%04d".formatted(sequence.incrementAndGet()));
    }

    @Bean
    ReviewDraftService reviewDraftService(DraftRepository repository, Clock clock) {
        return new ReviewDraftService(repository, clock);
    }

    @Bean
    EvaluateExtractionService evaluateExtractionService(ManifestDraftingModel model, DraftGuardrails guardrails,
                                                        ExampleCatalogue catalogue, Clock clock) {
        return new EvaluateExtractionService(model, guardrails, new ExtractionScorer(), catalogue, clock);
    }
}
