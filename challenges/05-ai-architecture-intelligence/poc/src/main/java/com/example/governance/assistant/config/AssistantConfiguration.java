package com.example.governance.assistant.config;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.example.governance.assistant.adapter.out.ai.ClaudeCitationVerifier;
import com.example.governance.assistant.adapter.out.ai.ClaudeManifestDraftingAdapter;
import com.example.governance.assistant.adapter.out.ai.RecordedCitationVerifier;
import com.example.governance.assistant.adapter.out.ai.RecordedManifestDraftingAdapter;
import com.example.governance.assistant.adapter.out.evidence.InMemoryEvidenceStore;
import com.example.governance.assistant.adapter.out.examples.ExampleFiles;
import com.example.governance.assistant.adapter.out.examples.FileExampleCatalogue;
import com.example.governance.assistant.adapter.out.examples.JsonExceptionRegister;
import com.example.governance.assistant.adapter.out.examples.JsonSolutionCatalogue;
import com.example.governance.assistant.adapter.out.examples.JsonVendorAssessments;
import com.example.governance.assistant.adapter.out.examples.JsonVendorRegister;
import com.example.governance.assistant.adapter.out.persistence.InMemoryDraftRepository;
import com.example.governance.assistant.adapter.out.rules.YamlRuleBundleSource;
import com.example.governance.assistant.application.AssessDesignGateService;
import com.example.governance.assistant.application.DraftManifestService;
import com.example.governance.assistant.application.GovernanceQueryService;
import com.example.governance.assistant.application.EvaluateExtractionService;
import com.example.governance.assistant.application.KeyFieldVerification;
import com.example.governance.assistant.application.ReviewDraftService;
import com.example.governance.assistant.application.port.out.CitationVerifier;
import com.example.governance.assistant.application.port.out.DraftRepository;
import com.example.governance.assistant.application.port.out.EvidenceStore;
import com.example.governance.assistant.application.port.out.ExampleCatalogue;
import com.example.governance.assistant.application.port.out.ExceptionRegister;
import com.example.governance.assistant.application.port.out.ManifestDraftingModel;
import com.example.governance.assistant.application.port.out.RuleBundleSource;
import com.example.governance.assistant.application.port.out.SolutionCatalogue;
import com.example.governance.assistant.application.port.out.VendorAssessments;
import com.example.governance.assistant.application.port.out.VendorRegister;
import com.example.governance.assistant.domain.DraftGuardrails;
import com.example.governance.assistant.domain.evaluation.ExtractionScorer;
import com.example.governance.assistant.domain.tollgate.TollgateEvaluator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Wires the hexagon. Domain and application classes carry no Spring annotations; this is the only place
 * that knows which adapter serves which port. The drafting model is chosen by {@code governance.ai.mode}:
 * there is deliberately no automatic fallback from one to the other.
 */
@Configuration
public class AssistantConfiguration {

    /** System UTC clock, or a fixed instant when {@code governance.clock} is set (tests and repeatable demos). */
    @Bean
    Clock clock(@Value("${governance.clock:}") String fixedInstant) {
        return fixedInstant.isBlank()
                ? Clock.systemUTC()
                : Clock.fixed(Instant.parse(fixedInstant), ZoneOffset.UTC);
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
    @ConditionalOnProperty(name = "governance.ai.mode", havingValue = "recorded", matchIfMissing = true)
    CitationVerifier recordedCitationVerifier(ExampleFiles files, ObjectMapper mapper,
                                              @Value("${governance.ai.verification.enabled:true}") boolean enabled) {
        return enabled ? new RecordedCitationVerifier(files, mapper) : CitationVerifier.off();
    }

    @Bean
    @ConditionalOnProperty(name = "governance.ai.mode", havingValue = "claude")
    CitationVerifier claudeCitationVerifier(@Value("${governance.ai.claude.model}") String model,
                                            @Value("${governance.ai.verification.enabled:true}") boolean enabled) {
        return enabled ? new ClaudeCitationVerifier(AnthropicOkHttpClient.fromEnv(), model) : CitationVerifier.off();
    }

    @Bean
    KeyFieldVerification keyFieldVerification(CitationVerifier verifier) {
        return new KeyFieldVerification(verifier);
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
                                              KeyFieldVerification verification, VendorRegister vendorRegister,
                                              DraftRepository repository, Clock clock) {
        AtomicInteger sequence = new AtomicInteger();
        return new DraftManifestService(model, guardrails, verification, vendorRegister, repository, clock,
                () -> "DRAFT-%04d".formatted(sequence.incrementAndGet()));
    }

    @Bean
    ReviewDraftService reviewDraftService(DraftRepository repository, Clock clock) {
        return new ReviewDraftService(repository, clock);
    }

    @Bean
    EvaluateExtractionService evaluateExtractionService(ManifestDraftingModel model, DraftGuardrails guardrails,
                                                        KeyFieldVerification verification,
                                                        ExampleCatalogue catalogue, Clock clock) {
        return new EvaluateExtractionService(model, guardrails, verification, new ExtractionScorer(), catalogue,
                clock);
    }

    // Design gate (Challenge 3 logic, Challenge 4 evidence), fed by the confirmed manifest.

    @Bean
    RuleBundleSource ruleBundleSource(ExampleFiles files) {
        return new YamlRuleBundleSource(files.rulesDir());
    }

    @Bean
    VendorAssessments vendorAssessments(ExampleFiles files, ObjectMapper mapper) {
        return new JsonVendorAssessments(files, mapper);
    }

    @Bean
    SolutionCatalogue solutionCatalogue(ExampleFiles files, ObjectMapper mapper) {
        return new JsonSolutionCatalogue(files, mapper);
    }

    @Bean
    ExceptionRegister exceptionRegister(ExampleFiles files, ObjectMapper mapper) {
        return new JsonExceptionRegister(files, mapper);
    }

    @Bean
    EvidenceStore evidenceStore() {
        return new InMemoryEvidenceStore();
    }

    @Bean
    AssessDesignGateService assessDesignGateService(DraftRepository drafts, SolutionCatalogue catalogue,
                                                    RuleBundleSource rules, VendorAssessments vendors,
                                                    ExceptionRegister exceptions, EvidenceStore evidence, Clock clock) {
        // Load once at start-up so an invalid rule file stops the application, not the demo.
        rules.load();
        AtomicInteger sequence = new AtomicInteger();
        return new AssessDesignGateService(drafts, catalogue, rules, vendors, exceptions, evidence,
                new TollgateEvaluator(), clock, () -> "EVD-%06d".formatted(sequence.incrementAndGet()));
    }

    /** Read-only queries and the advisory pre-check for developer tooling (the MCP endpoint). */
    @Bean
    GovernanceQueryService governanceQueryService(SolutionCatalogue catalogue, RuleBundleSource rules,
                                                  VendorAssessments vendors, ExceptionRegister exceptions,
                                                  Clock clock) {
        return new GovernanceQueryService(catalogue, rules, vendors, exceptions, new TollgateEvaluator(), clock);
    }
}
