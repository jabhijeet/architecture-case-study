package com.example.governance.assistant.application;

import com.example.governance.assistant.application.port.in.DraftManifestUseCase;
import com.example.governance.assistant.application.port.out.DraftRepository;
import com.example.governance.assistant.application.port.out.ManifestDraftingModel;
import com.example.governance.assistant.application.port.out.VendorRegister;
import com.example.governance.assistant.domain.AcceptedField;
import com.example.governance.assistant.domain.DesignDocument;
import com.example.governance.assistant.domain.DraftGuardrails;
import com.example.governance.assistant.domain.DraftGuardrails.GuardrailResult;
import com.example.governance.assistant.domain.ManifestDraft;
import com.example.governance.assistant.domain.ManifestField;
import com.example.governance.assistant.domain.ModelDraft;
import com.example.governance.assistant.domain.OpenQuestion;
import com.example.governance.assistant.domain.OpenQuestion.Source;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Model proposes, guardrails verify, deterministic checks add the questions the model missed,
 * and the result is stored for human review. No step here confirms anything on the reviewer's behalf.
 */
public class DraftManifestService implements DraftManifestUseCase {

    private final ManifestDraftingModel model;
    private final DraftGuardrails guardrails;
    private final VendorRegister vendorRegister;
    private final DraftRepository repository;
    private final Clock clock;
    private final Supplier<String> idGenerator;

    public DraftManifestService(ManifestDraftingModel model, DraftGuardrails guardrails, VendorRegister vendorRegister,
                                DraftRepository repository, Clock clock, Supplier<String> idGenerator) {
        this.model = model;
        this.guardrails = guardrails;
        this.vendorRegister = vendorRegister;
        this.repository = repository;
        this.clock = clock;
        this.idGenerator = idGenerator;
    }

    @Override
    public ManifestDraft draft(DesignDocument document) {
        ModelDraft modelDraft = model.draft(document);
        GuardrailResult checked = guardrails.apply(document, modelDraft.fields());

        List<OpenQuestion> questions = new ArrayList<>();
        modelDraft.openQuestions().forEach(q -> questions.add(new OpenQuestion(Source.MODEL, q)));
        questions.addAll(completenessQuestions(checked.accepted()));
        questions.addAll(vendorQuestions(checked.accepted()));

        ManifestDraft draft = new ManifestDraft(idGenerator.get(), document, clock.instant(), modelDraft.provenance(),
                checked.accepted(), checked.discarded(), questions);
        repository.save(draft);
        return draft;
    }

    private static List<OpenQuestion> completenessQuestions(List<AcceptedField> accepted) {
        Set<ManifestField> present = EnumSet.noneOf(ManifestField.class);
        accepted.forEach(a -> present.add(a.field()));
        return Arrays.stream(ManifestField.values())
                .filter(field -> !present.contains(field))
                .map(field -> new OpenQuestion(Source.COMPLETENESS_CHECK,
                        "No supported value found for " + field.key() + " (" + field.allowedValues()
                                + "). Without it, the tollgate returns insufficient-information for rules that need it."))
                .toList();
    }

    private List<OpenQuestion> vendorQuestions(List<AcceptedField> accepted) {
        return accepted.stream()
                .filter(a -> a.field() == ManifestField.THIRD_PARTIES && !a.value().equals("none"))
                .flatMap(a -> Arrays.stream(a.value().split(", ")))
                .filter(vendorId -> !vendorRegister.isRegistered(vendorId))
                .map(vendorId -> new OpenQuestion(Source.VENDOR_REGISTER_CHECK,
                        "Vendor " + vendorId + " is named in the document but is not in the vendor register. "
                                + "Confirm the ID or start onboarding; rule TPR-003 cannot pass until it is registered."))
                .toList();
    }
}
