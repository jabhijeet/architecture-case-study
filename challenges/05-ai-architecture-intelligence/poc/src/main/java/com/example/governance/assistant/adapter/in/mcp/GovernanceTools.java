package com.example.governance.assistant.adapter.in.mcp;

import com.example.governance.assistant.adapter.in.mcp.McpTool.Result;
import com.example.governance.assistant.application.port.in.AssessDesignGateUseCase;
import com.example.governance.assistant.application.port.in.DraftManifestUseCase;
import com.example.governance.assistant.application.port.in.GovernanceQueryUseCase;
import com.example.governance.assistant.application.port.out.ExampleCatalogue;
import com.example.governance.assistant.domain.DesignDocument;
import com.example.governance.assistant.domain.ManifestDraft;
import com.example.governance.assistant.domain.Verification;
import com.example.governance.assistant.domain.ManifestField;
import com.example.governance.assistant.domain.tollgate.EvidenceRecord;
import com.example.governance.assistant.domain.tollgate.GateAssessment;
import com.example.governance.assistant.domain.tollgate.GovernanceRule;
import com.example.governance.assistant.domain.tollgate.RuleBundle;
import com.example.governance.assistant.domain.tollgate.RuleResult;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * The tools developers get in their IDE assistant, one per job they do at the Design gate (Challenges 2 to 5).
 * Deliberately absent: confirming or editing fields, finalising, running the binding gate, approving exceptions.
 * Those are human decisions and stay in the review page and the governance workflow.
 */
final class GovernanceTools {

    private final GovernanceQueryUseCase governance;
    private final DraftManifestUseCase drafting;
    private final AssessDesignGateUseCase gate;
    private final ExampleCatalogue examples;

    GovernanceTools(GovernanceQueryUseCase governance, DraftManifestUseCase drafting, AssessDesignGateUseCase gate,
                    ExampleCatalogue examples) {
        this.governance = governance;
        this.drafting = drafting;
        this.gate = gate;
        this.examples = examples;
    }

    List<McpTool> all() {
        return List.of(
                new McpTool("list_rules", "List governance rules",
                        "List the rules in the released rule bundle: ID, version, title, owner, and the gates where "
                                + "each applies. Use this to see which standards a design will be checked against.",
                        schema(Map.of(), List.of()), true, args -> listRules()),
                new McpTool("explain_rule", "Explain a governance rule",
                        "Explain one rule in plain language: why it exists, when it applies, which manifest facts it "
                                + "reads, what gives each outcome, whether exceptions are possible, and who owns it.",
                        schema(Map.of("rule_id", prop("string", "Rule ID, for example SEC-001")),
                                List.of("rule_id")), true, this::explainRule),
                new McpTool("list_manifest_fields", "List solution manifest fields",
                        "List the fields of solution.yaml and the values each accepts. Use before writing or "
                                + "pre-checking a manifest.",
                        schema(Map.of(), List.of()), true, args -> listFields()),
                new McpTool("precheck_manifest", "Pre-check a manifest against the Design gate",
                        "Apply the Design gate rules to manifest values you are still working on, with the same rules, "
                                + "enrichment, and exceptions as the real gate. Advisory only: nothing is stored and it "
                                + "is not evidence. Missing facts return insufficient-information, never pass.",
                        schema(Map.of(
                                "solution", prop("string", "Solution ID from the service catalogue, for "
                                        + "example portfolio-risk-service"),
                                "fields", Map.of("type", "object",
                                        "description", "Manifest values keyed by field, for example "
                                                + "{\"hosting.model\": \"public-cloud\"}",
                                        "additionalProperties", Map.of("type", "string"))),
                                List.of("solution", "fields")), true, this::precheck),
                new McpTool("draft_manifest", "Draft a manifest from a design document",
                        "Have the manifest assistant draft solution.yaml from one of the synthetic design documents. "
                                + "Every value comes with a verbatim citation. The draft must then be reviewed field by "
                                + "field by a named person; this tool confirms nothing.",
                        schema(Map.of("document_name", Map.of("type", "string",
                                        "description", "Name of a synthetic design document",
                                        "enum", documentNames())),
                                List.of("document_name")), false, this::draft),
                new McpTool("get_evidence", "Read a gate evidence record",
                        "Read the evidence record of a Design gate run: rule bundle, per-rule outcome and reason, "
                                + "facts used, exceptions, escalations, and who confirmed the manifest.",
                        schema(Map.of("evidence_id", prop("string", "Evidence ID, for example EVD-000001")),
                                List.of("evidence_id")), true, this::evidence));
    }

    private Result listRules() {
        RuleBundle bundle = governance.ruleBundle();
        StringBuilder text = new StringBuilder("Rule bundle " + bundle.reference() + "\n");
        for (GovernanceRule rule : bundle.rules()) {
            text.append("- ").append(rule.id()).append(" v").append(rule.version()).append(": ").append(rule.title())
                    .append(" (owner ").append(rule.owner()).append("; gates ")
                    .append(rule.gates().stream().map(g -> g.label()).sorted().collect(Collectors.joining(", ")))
                    .append(")\n");
        }
        return Result.ok(text.toString());
    }

    private Result explainRule(Map<String, Object> args) {
        String id = text(args, "rule_id").toUpperCase(Locale.ROOT);
        Optional<GovernanceRule> found = governance.ruleBundle().rules().stream()
                .filter(r -> r.id().equals(id)).findFirst();
        if (found.isEmpty()) {
            return Result.error("No rule " + id + ". Call list_rules for the available IDs.");
        }
        GovernanceRule r = found.get();
        String text = r.id() + " v" + r.version() + ": " + r.title() + "\n"
                + "Owner: " + r.owner() + "\n"
                + "Why: " + r.rationale() + "\n"
                + "Applies when: " + ConditionText.describe(r.appliesWhen()) + "\n"
                + (r.insufficientWhen() == null ? ""
                : "Insufficient-information when: " + ConditionText.describe(r.insufficientWhen()) + "\n")
                + "Passes when: " + ConditionText.describe(r.passWhen()) + "\n"
                + "Otherwise: fail. " + r.failMessage() + "\n"
                + "Facts read: " + String.join(", ", r.fieldsUsed()) + "\n"
                + "Missing facts: insufficient-information, never pass\n"
                + "In force from: " + r.lifecycle().effectiveFrom() + "; owner review due by "
                + r.lifecycle().reviewBy() + "\n"
                + "Exceptions: " + (r.exceptionAllowed()
                ? "allowed, approved by " + r.exceptionApprover() + " for at most "
                + r.exceptionPolicy().maxDurationDays() + " days; only a fail can be covered; an exception granted "
                + "against an earlier major version of the rule does not apply"
                : "not allowed") + "\n"
                + "Escalation: fail to " + r.escalateFail() + ", insufficient-information to "
                + r.escalateInsufficient() + ", within " + r.responseWorkingDays() + " working days\n";
        return Result.ok(text);
    }

    private Result listFields() {
        String text = Arrays.stream(ManifestField.values())
                .map(f -> "- " + f.key() + ": " + f.allowedValues())
                .collect(Collectors.joining("\n", "solution.yaml fields\n", "\n"));
        return Result.ok(text);
    }

    private Result precheck(Map<String, Object> args) {
        String solution = text(args, "solution");
        Map<String, Object> raw = McpProtocolHandler.map(args.get("fields"));
        Map<ManifestField, String> values = new LinkedHashMap<>();
        StringBuilder problems = new StringBuilder();
        raw.forEach((key, value) -> {
            Optional<ManifestField> field = ManifestField.fromKey(key);
            if (field.isEmpty()) {
                problems.append("- unknown field ").append(key).append("\n");
                return;
            }
            Optional<String> normalised = field.get().normalize(String.valueOf(value));
            if (normalised.isEmpty()) {
                problems.append("- ").append(key).append(": '").append(value).append("' is not allowed; expected ")
                        .append(field.get().allowedValues()).append("\n");
                return;
            }
            values.put(field.get(), normalised.get());
        });
        if (!problems.isEmpty()) {
            return Result.error("Fix these fields first (call list_manifest_fields for the schema):\n" + problems);
        }
        GateAssessment assessment = governance.precheck(solution, values);
        StringBuilder text = new StringBuilder("ADVISORY pre-check of " + solution + " against "
                + assessment.ruleBundle() + ". Not evidence; the binding Design gate runs on the "
                + "reviewer-confirmed manifest.\n")
                .append("Would the gate proceed? ").append(assessment.decision().name().toLowerCase(Locale.ROOT))
                .append("\n");
        assessment.results().forEach(r -> text.append(resultLine(r)));
        return Result.ok(text.toString());
    }

    private Result draft(Map<String, Object> args) {
        String name = text(args, "document_name");
        Optional<DesignDocument> document = examples.document(name);
        if (document.isEmpty()) {
            return Result.error("No design document named " + name + ". Available: "
                    + String.join(", ", documentNames()));
        }
        ManifestDraft d = drafting.draft(document.get());
        StringBuilder text = new StringBuilder("Draft " + d.id() + " for " + d.documentName() + " (model mode "
                + d.provenance().mode() + "). Proposed values, each with its citation:\n");
        d.fields().forEach(f -> text.append("- ").append(f.field().key()).append(" = ").append(f.proposedValue())
                .append(" (").append(f.confidence().name().toLowerCase(Locale.ROOT)).append(") \"")
                .append(f.citation()).append("\"")
                .append(f.verification().status() == Verification.Status.DISPUTED
                        ? " [second check disputes this value; see open questions]" : "")
                .append("\n"));
        if (!d.discarded().isEmpty()) {
            text.append("Removed by guardrails:\n");
            d.discarded().forEach(x -> text.append("- ").append(x.fieldKey()).append(": ")
                    .append(x.explanation()).append("\n"));
        }
        if (!d.openQuestions().isEmpty()) {
            text.append("Open questions for the team:\n");
            d.openQuestions().forEach(q -> text.append("- ").append(q.text()).append("\n"));
        }
        text.append("Nothing is confirmed. A named reviewer must confirm, edit, or reject every field in the review "
                + "page before the manifest can go to the Design gate.\n");
        return Result.ok(text.toString());
    }

    private Result evidence(Map<String, Object> args) {
        EvidenceRecord e = gate.evidence(text(args, "evidence_id"));
        StringBuilder text = new StringBuilder("Evidence " + e.evidenceId() + ": " + e.solution() + ", "
                + e.gate().label() + " gate, " + e.ruleBundle() + ", decision "
                + e.gateDecision().name().toLowerCase(Locale.ROOT) + ", assessed " + e.assessedAt() + "\n")
                .append("Manifest confirmed by ").append(e.manifest().confirmedBy()).append(", drafted in ")
                .append(e.manifest().draftingMode()).append(" mode; inputs hash ").append(e.inputsSha256())
                .append("\n");
        e.results().forEach(r -> text.append(resultLine(r)));
        return Result.ok(text.toString());
    }

    private static String resultLine(RuleResult r) {
        String reason = r.reason().endsWith(".") ? r.reason() : r.reason() + ".";
        return "- " + r.ruleId() + " v" + r.ruleVersion() + ": " + r.outcome().label() + ". " + reason
                + (r.escalateTo() == null ? "" : " Routed to " + r.escalateTo() + ".") + "\n";
    }

    private List<String> documentNames() {
        return examples.labelledDocuments().stream().map(l -> l.document().name()).sorted().toList();
    }

    private static String text(Map<String, Object> args, String key) {
        Object value = args.get(key);
        if (value == null || value.toString().isBlank()) {
            throw new IllegalArgumentException("argument '" + key + "' is required");
        }
        return value.toString().trim();
    }

    private static Map<String, Object> prop(String type, String description) {
        return Map.of("type", type, "description", description);
    }

    private static Map<String, Object> schema(Map<String, Object> properties, List<String> required) {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("type", "object");
        s.put("properties", properties);
        s.put("required", required);
        s.put("additionalProperties", false);
        return s;
    }
}
