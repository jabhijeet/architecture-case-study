package com.example.governance.assistant.adapter.in.web;

import com.example.governance.assistant.domain.tollgate.ApprovedException;
import com.example.governance.assistant.domain.tollgate.EvidenceRecord;
import com.example.governance.assistant.domain.tollgate.RuleResult;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Response bodies for the Design gate. Outcomes use the spelling of the designs, for example insufficient-information. */
final class TollgateDtos {

    private TollgateDtos() {
    }

    /** The catalogue solution the confirmed manifest is assessed for. */
    record DesignGateRequest(@NotBlank String solution) {
    }

    /** An exception the gate considered, as it stood in the register at assessment time. */
    record ExceptionView(String id, String solution, String ruleId, String ruleVersion, String approvedBy,
                         LocalDate approvedOn, LocalDate expires, String condition) {
        static ExceptionView from(ApprovedException e) {
            return new ExceptionView(e.id(), e.solution(), e.ruleId(), e.ruleVersion(), e.approvedBy(),
                    e.approvedOn(), e.expires(), e.condition());
        }
    }

    record RuleResultView(String ruleId, String ruleVersion, String owner, String outcome, String reason,
                          Map<String, String> factsUsed, String exceptionId, LocalDate exceptionExpires,
                          String escalateTo, Integer responseWorkingDays) {
        static RuleResultView from(RuleResult r) {
            return new RuleResultView(r.ruleId(), r.ruleVersion(), r.owner(), r.outcome().label(), r.reason(),
                    r.factsUsed(), r.exceptionId(), r.exceptionExpires(), r.escalateTo(),
                    r.escalateTo() == null ? null : r.responseWorkingDays());
        }
    }

    record EscalationView(String ruleId, String outcome, String route, int responseWorkingDays) {
        static EscalationView from(EvidenceRecord.Escalation e) {
            return new EscalationView(e.ruleId(), e.outcome().label(), e.route(), e.responseWorkingDays());
        }
    }

    record EvidenceView(String evidenceId, String solution, String gate, String ruleBundle, String ruleBundleSha256,
                        String inputsSha256, Map<String, List<String>> inputs, EvidenceRecord.ManifestLineage manifest,
                        List<ExceptionView> exceptionsConsidered, List<RuleResultView> results, String gateDecision,
                        List<EscalationView> escalations, Instant assessedAt, String integrity) {
        static EvidenceView from(EvidenceRecord e) {
            return new EvidenceView(e.evidenceId(), e.solution(), e.gate().label(), e.ruleBundle(),
                    e.ruleBundleSha256(), e.inputsSha256(), e.inputs(), e.manifest(),
                    e.exceptionsConsidered().stream().map(ExceptionView::from).toList(),
                    e.results().stream().map(RuleResultView::from).toList(),
                    e.gateDecision().name().toLowerCase(java.util.Locale.ROOT),
                    e.escalations().stream().map(EscalationView::from).toList(), e.assessedAt(),
                    "unsigned in the proof of concept; signing and the append-only store are designed only");
        }
    }
}
