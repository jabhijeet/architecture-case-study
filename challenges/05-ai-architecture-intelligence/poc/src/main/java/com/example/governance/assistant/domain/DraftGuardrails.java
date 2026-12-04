package com.example.governance.assistant.domain;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Deterministic checks applied to every model proposal before a human sees it.
 * The model proposes; this class verifies; a reviewer confirms. A proposal survives only if
 * it names a known field, carries a citation found verbatim in the document, and has an allowed value.
 */
public final class DraftGuardrails {

    private static final int MIN_CITATION_LENGTH = 3;

    public GuardrailResult apply(DesignDocument document, List<ProposedField> proposals) {
        String searchableText = normalizeForSearch(document.text());
        Set<ManifestField> seen = EnumSet.noneOf(ManifestField.class);
        List<AcceptedField> accepted = new ArrayList<>();
        List<DiscardedField> discarded = new ArrayList<>();

        for (ProposedField proposal : proposals) {
            Optional<ManifestField> field = ManifestField.fromKey(proposal.fieldKey());
            if (field.isEmpty()) {
                discarded.add(DiscardedField.of(proposal, DiscardReason.UNKNOWN_FIELD,
                        "'" + proposal.fieldKey() + "' is not a manifest field"));
                continue;
            }
            String citation = proposal.citation() == null ? "" : proposal.citation().trim();
            if (citation.length() < MIN_CITATION_LENGTH) {
                discarded.add(DiscardedField.of(proposal, DiscardReason.MISSING_CITATION,
                        "No supporting quote from the document"));
                continue;
            }
            if (!searchableText.contains(normalizeForSearch(citation))) {
                discarded.add(DiscardedField.of(proposal, DiscardReason.UNSUPPORTED_CITATION,
                        "Quoted text does not appear in the document"));
                continue;
            }
            Optional<String> value = field.get().normalize(proposal.value());
            if (value.isEmpty()) {
                discarded.add(DiscardedField.of(proposal, DiscardReason.INVALID_VALUE,
                        "Value '" + proposal.value() + "' is not allowed; expected " + field.get().allowedValues()));
                continue;
            }
            if (!seen.add(field.get())) {
                discarded.add(DiscardedField.of(proposal, DiscardReason.DUPLICATE,
                        "Field proposed more than once; the first proposal was kept"));
                continue;
            }
            accepted.add(new AcceptedField(field.get(), value.get(), citation, proposal.confidence()));
        }
        return new GuardrailResult(accepted, discarded);
    }

    /** Case- and whitespace-insensitive so that line breaks in the document do not break a genuine quote. */
    static String normalizeForSearch(String text) {
        return text.replace('’', '\'')
                .replace('‘', '\'')
                .replace('“', '"')
                .replace('”', '"')
                .replaceAll("\\s+", " ")
                .trim()
                .toLowerCase(Locale.ROOT);
    }

    public record GuardrailResult(List<AcceptedField> accepted, List<DiscardedField> discarded) {
        public GuardrailResult {
            accepted = List.copyOf(accepted);
            discarded = List.copyOf(discarded);
        }
    }
}
