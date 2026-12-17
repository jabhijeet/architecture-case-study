package com.example.governance.assistant.domain.tollgate;

import com.example.governance.assistant.domain.ConfirmedManifest;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The record of one gate run (Challenge 4): the inputs and their hash, the rule bundle and every rule version,
 * the per-rule outcomes, the gate decision, the escalations, and how each manifest fact was decided.
 * In the proof of concept it is stored in memory and not signed; signing and the append-only store are designed only.
 */
public record EvidenceRecord(String evidenceId, String solution, Gate gate, String ruleBundle,
                             String inputsSha256, Map<String, List<String>> inputs, ManifestLineage manifest,
                             List<RuleResult> results, GateDecision gateDecision, List<Escalation> escalations,
                             Instant assessedAt) {

    public EvidenceRecord {
        inputs = Collections.unmodifiableMap(new LinkedHashMap<>(inputs));
        results = List.copyOf(results);
        escalations = List.copyOf(escalations);
    }

    public static EvidenceRecord of(String evidenceId, ConfirmedManifest manifest, Facts facts,
                                    GateAssessment assessment, Instant assessedAt) {
        List<Escalation> escalations = assessment.results().stream()
                .filter(r -> r.escalateTo() != null)
                .map(r -> new Escalation(r.ruleId(), r.outcome(), r.escalateTo(), r.responseWorkingDays()))
                .toList();
        return new EvidenceRecord(evidenceId, manifest.documentName(), assessment.gate(), assessment.ruleBundle(),
                facts.sha256(), facts.values(), ManifestLineage.of(manifest), assessment.results(),
                assessment.decision(), escalations, assessedAt);
    }

    /** Where the escalation goes and how fast the owner must respond. */
    public record Escalation(String ruleId, Outcome outcome, String route, int responseWorkingDays) {
    }

    /** Traceability back to the document, the model, and the reviewer (Challenge 5 lineage). */
    public record ManifestLineage(String documentSha256, String draftingMode, String model, String promptVersion,
                                  String confirmedBy, Instant confirmedAt, Map<String, String> fieldSources) {

        static ManifestLineage of(ConfirmedManifest m) {
            Map<String, String> sources = new LinkedHashMap<>();
            m.sources().forEach((field, source) -> sources.put(field.key(), source.name()));
            return new ManifestLineage(m.documentSha256(), m.modelProvenance().mode(), m.modelProvenance().model(),
                    m.modelProvenance().promptVersion(), m.confirmedBy(), m.confirmedAt(),
                    Collections.unmodifiableMap(sources));
        }
    }
}
