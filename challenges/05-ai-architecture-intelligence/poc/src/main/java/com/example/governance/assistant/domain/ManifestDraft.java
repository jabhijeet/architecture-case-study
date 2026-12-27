package com.example.governance.assistant.domain;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * A draft manifest under human review.
 * Invariant: a manifest can only be finalised when every AI-proposed field has been confirmed,
 * edited, or rejected by a named reviewer. Nothing the model proposed reaches the tollgate unreviewed.
 */
public final class ManifestDraft {

    private final String id;
    private final String documentName;
    private final String documentSha256;
    private final Instant createdAt;
    private final ModelProvenance provenance;
    private final Map<ManifestField, ReviewedField> fields = new LinkedHashMap<>();
    private final List<DiscardedField> discarded;
    private final List<OpenQuestion> openQuestions;
    private ConfirmedManifest confirmedManifest;

    public ManifestDraft(String id, DesignDocument document, Instant createdAt, ModelProvenance provenance,
                         List<AcceptedField> accepted, List<DiscardedField> discarded, List<OpenQuestion> openQuestions) {
        this(id, document, createdAt, provenance, accepted, Map.of(), discarded, openQuestions);
    }

    /** @param verifications result of the second check per key field; fields without one are marked not checked */
    public ManifestDraft(String id, DesignDocument document, Instant createdAt, ModelProvenance provenance,
                         List<AcceptedField> accepted, Map<ManifestField, Verification> verifications,
                         List<DiscardedField> discarded, List<OpenQuestion> openQuestions) {
        this.id = Objects.requireNonNull(id);
        this.documentName = document.name();
        this.documentSha256 = document.sha256();
        this.createdAt = Objects.requireNonNull(createdAt);
        this.provenance = Objects.requireNonNull(provenance);
        this.discarded = List.copyOf(discarded);
        this.openQuestions = List.copyOf(openQuestions);
        accepted.forEach(a -> fields.put(a.field(), ReviewedField.proposed(a,
                verifications.getOrDefault(a.field(), Verification.notChecked("Not a key field")))));
    }

    public void confirm(ManifestField field, String reviewer) {
        ReviewedField current = requireProposedOrReviewed(field);
        replace(current.confirmedBy(requireReviewer(reviewer)));
    }

    /** Sets a reviewer-supplied value; also used to answer an open question for a field the model did not propose. */
    public void edit(ManifestField field, String rawValue, String reviewer) {
        ensureOpen();
        String value = field.normalize(rawValue).orElseThrow(() -> new InvalidFieldValueException(field, rawValue));
        ReviewedField current = fields.get(field);
        ReviewedField updated = current == null
                ? ReviewedField.addedByHuman(field, value, requireReviewer(reviewer))
                : current.editedBy(value, requireReviewer(reviewer));
        replace(updated);
    }

    public void reject(ManifestField field, String reviewer) {
        ReviewedField current = requireProposedOrReviewed(field);
        replace(current.rejectedBy(requireReviewer(reviewer)));
    }

    public ConfirmedManifest finalizeReview(String reviewer, Instant now) {
        ensureOpen();
        List<String> unreviewed = fields.values().stream()
                .filter(f -> f.status() == ReviewStatus.PROPOSED)
                .map(f -> f.field().key())
                .toList();
        if (!unreviewed.isEmpty()) {
            throw new ReviewIncompleteException(unreviewed);
        }
        Map<ManifestField, String> values = new LinkedHashMap<>();
        Map<ManifestField, FieldSource> sources = new LinkedHashMap<>();
        Map<ManifestField, Verification.Status> verification = new LinkedHashMap<>();
        for (ManifestField field : ManifestField.values()) {
            ReviewedField reviewed = fields.get(field);
            if (reviewed != null && reviewed.status() != ReviewStatus.REJECTED) {
                values.put(field, reviewed.finalValue());
                sources.put(field, reviewed.source());
                if (reviewed.verification().status() != Verification.Status.NOT_CHECKED) {
                    verification.put(field, reviewed.verification().status());
                }
            }
        }
        confirmedManifest = new ConfirmedManifest(documentName, documentSha256, values, sources, verification,
                provenance, requireReviewer(reviewer), now);
        return confirmedManifest;
    }

    private ReviewedField requireProposedOrReviewed(ManifestField field) {
        ensureOpen();
        ReviewedField current = fields.get(field);
        if (current == null) {
            throw new FieldNotInDraftException(field);
        }
        return current;
    }

    private void ensureOpen() {
        if (confirmedManifest != null) {
            throw new DraftAlreadyFinalizedException(id);
        }
    }

    private void replace(ReviewedField updated) {
        fields.put(updated.field(), updated);
    }

    private static String requireReviewer(String reviewer) {
        if (reviewer == null || reviewer.isBlank()) {
            throw new IllegalArgumentException("A named reviewer is required for every review action");
        }
        return reviewer.trim();
    }

    public String id() { return id; }
    public String documentName() { return documentName; }
    public String documentSha256() { return documentSha256; }
    public Instant createdAt() { return createdAt; }
    public ModelProvenance provenance() { return provenance; }
    public List<ReviewedField> fields() { return List.copyOf(fields.values()); }
    public List<DiscardedField> discarded() { return discarded; }
    public List<OpenQuestion> openQuestions() { return openQuestions; }
    public boolean isFinalized() { return confirmedManifest != null; }
    public Map<ManifestField, ReviewedField> fieldMap() { return Collections.unmodifiableMap(fields); }
    public Optional<ConfirmedManifest> confirmedManifest() { return Optional.ofNullable(confirmedManifest); }
}
