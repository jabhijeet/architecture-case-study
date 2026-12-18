package com.example.governance.assistant.application;

import com.example.governance.assistant.application.port.in.AssessDesignGateUseCase;
import com.example.governance.assistant.application.port.out.DraftRepository;
import com.example.governance.assistant.application.port.out.EvidenceStore;
import com.example.governance.assistant.application.port.out.ExceptionRegister;
import com.example.governance.assistant.application.port.out.RuleBundleSource;
import com.example.governance.assistant.application.port.out.SolutionCatalogue;
import com.example.governance.assistant.application.port.out.VendorAssessments;
import com.example.governance.assistant.domain.ConfirmedManifest;
import com.example.governance.assistant.domain.ManifestNotConfirmedException;
import com.example.governance.assistant.domain.ReviewerNotAccountableException;
import com.example.governance.assistant.domain.tollgate.EvidenceRecord;
import com.example.governance.assistant.domain.tollgate.Facts;
import com.example.governance.assistant.domain.tollgate.Gate;
import com.example.governance.assistant.domain.tollgate.GateAssessment;
import com.example.governance.assistant.domain.tollgate.ManifestFacts;
import com.example.governance.assistant.domain.tollgate.Solution;
import com.example.governance.assistant.domain.tollgate.TollgateEvaluator;

import java.time.Clock;
import java.time.LocalDate;
import java.util.function.Supplier;

/**
 * Hands the confirmed manifest to the Design gate for a catalogue solution: check that the reviewer who confirmed it
 * is accountable for that solution, enrich, evaluate every rule in the pinned bundle, write the evidence record,
 * return it. The gate decision is deterministic; the AI plays no part in it.
 */
public class AssessDesignGateService implements AssessDesignGateUseCase {

    private final DraftRepository drafts;
    private final SolutionCatalogue catalogue;
    private final RuleBundleSource rules;
    private final VendorAssessments vendors;
    private final ExceptionRegister exceptions;
    private final EvidenceStore evidence;
    private final TollgateEvaluator evaluator;
    private final Clock clock;
    private final Supplier<String> evidenceIds;

    public AssessDesignGateService(DraftRepository drafts, SolutionCatalogue catalogue, RuleBundleSource rules,
                                   VendorAssessments vendors, ExceptionRegister exceptions, EvidenceStore evidence,
                                   TollgateEvaluator evaluator, Clock clock, Supplier<String> evidenceIds) {
        this.drafts = drafts;
        this.catalogue = catalogue;
        this.rules = rules;
        this.vendors = vendors;
        this.exceptions = exceptions;
        this.evidence = evidence;
        this.evaluator = evaluator;
        this.clock = clock;
        this.evidenceIds = evidenceIds;
    }

    @Override
    public EvidenceRecord assessDesignGate(String draftId, String solutionId) {
        Solution solution = catalogue.find(solutionId)
                .orElseThrow(() -> new UnknownSolutionException(solutionId,
                        catalogue.all().stream().map(Solution::id).toList()));
        ConfirmedManifest manifest = drafts.findById(draftId)
                .orElseThrow(() -> new DraftNotFoundException(draftId))
                .confirmedManifest()
                .orElseThrow(() -> new ManifestNotConfirmedException(draftId));
        if (!solution.acceptsReviewer(manifest.confirmedBy())) {
            throw new ReviewerNotAccountableException(manifest.confirmedBy(), solution.id());
        }
        Facts facts = ManifestFacts.from(manifest, vendors::assessmentStatus);
        GateAssessment assessment = evaluator.assess(rules.load(), Gate.DESIGN, solution.id(), facts,
                exceptions.approvedFor(solution.id()), LocalDate.now(clock));
        EvidenceRecord record = EvidenceRecord.of(evidenceIds.get(), solution, manifest, facts, assessment,
                clock.instant());
        evidence.append(record);
        return record;
    }

    @Override
    public EvidenceRecord evidence(String evidenceId) {
        return evidence.findById(evidenceId).orElseThrow(() -> new EvidenceNotFoundException(evidenceId));
    }
}
