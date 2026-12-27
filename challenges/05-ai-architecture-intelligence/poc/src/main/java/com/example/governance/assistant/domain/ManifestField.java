package com.example.governance.assistant.domain;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * The fields of solution.yaml that the assistant may propose, with the values each one accepts.
 * This is the manifest schema from Challenge 1, expressed as code so that every proposed value
 * is checked deterministically before a human sees it.
 */
public enum ManifestField {

    HOSTING_MODEL("hosting.model", "one of: on-premises, private-cloud, public-cloud",
            oneOf("on-premises", "private-cloud", "public-cloud")),
    HOSTING_REGION("hosting.region", "a region code such as eu-central or eu-west",
            matching("[a-z]{2,}(-[a-z0-9]+)+")),
    DATA_CLASSIFICATION("data.classification", "one of: public, internal, confidential, strictly-confidential",
            oneOf("public", "internal", "confidential", "strictly-confidential")),
    PERSONAL_DATA("data.personal_data", "true or false",
            oneOf("true", "false")),
    ENCRYPTION_AT_REST("security.encryption_at_rest", "true or false",
            oneOf("true", "false")),
    THIRD_PARTIES("dependencies.third_parties", "comma-separated vendor IDs such as VND-017, or none",
            ManifestField::normalizeVendorList),
    CRITICALITY("resilience.criticality", "one of: standard, important, critical",
            oneOf("standard", "important", "critical")),
    RTO_HOURS("resilience.rto_hours", "a whole number of hours, 1 or more",
            ManifestField::normalizePositiveInteger);

    private static final Pattern VENDOR_ID = Pattern.compile("VND-\\d{3}");

    /**
     * Fields that decide whether a data-protection rule applies (SEC-001, DATA-002). An AI proposal for one of
     * these gets a second, narrow check that the cited sentence actually supports the value.
     */
    private static final Set<String> KEY_FIELDS = Set.of("hosting.model", "hosting.region", "data.classification");

    private final String key;
    private final String allowedValues;
    private final Normalizer normalizer;

    /** True when an AI-proposed value for this field must pass the second check (see {@link CitationCheck}). */
    public boolean keyField() {
        return KEY_FIELDS.contains(key);
    }

    ManifestField(String key, String allowedValues, Normalizer normalizer) {
        this.key = key;
        this.allowedValues = allowedValues;
        this.normalizer = normalizer;
    }

    /** The dotted path of the field in solution.yaml, for example {@code hosting.model}. */
    public String key() {
        return key;
    }

    /** Human-readable description of the accepted values, used in prompts and error messages. */
    public String allowedValues() {
        return allowedValues;
    }

    public static Optional<ManifestField> fromKey(String key) {
        return Arrays.stream(values()).filter(f -> f.key.equals(key)).findFirst();
    }

    /**
     * Returns the canonical form of a raw value, or empty if the value is not allowed for this field.
     * Canonical forms make values comparable during evaluation (for example vendor lists are sorted).
     */
    public Optional<String> normalize(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            return Optional.empty();
        }
        return normalizer.normalize(rawValue.trim());
    }

    @FunctionalInterface
    private interface Normalizer {
        Optional<String> normalize(String value);
    }

    private static Normalizer oneOf(String... allowed) {
        Set<String> options = Set.of(allowed);
        return value -> {
            String lower = value.toLowerCase(Locale.ROOT);
            return options.contains(lower) ? Optional.of(lower) : Optional.empty();
        };
    }

    private static Normalizer matching(String regex) {
        Pattern pattern = Pattern.compile(regex);
        return value -> {
            String lower = value.toLowerCase(Locale.ROOT);
            return pattern.matcher(lower).matches() ? Optional.of(lower) : Optional.empty();
        };
    }

    private static Optional<String> normalizeVendorList(String value) {
        if (value.equalsIgnoreCase("none")) {
            return Optional.of("none");
        }
        List<String> ids = Arrays.stream(value.split(","))
                .map(s -> s.trim().toUpperCase(Locale.ROOT))
                .filter(s -> !s.isEmpty())
                .distinct()
                .sorted()
                .toList();
        if (ids.isEmpty() || !ids.stream().allMatch(id -> VENDOR_ID.matcher(id).matches())) {
            return Optional.empty();
        }
        return Optional.of(ids.stream().collect(Collectors.joining(", ")));
    }

    private static Optional<String> normalizePositiveInteger(String value) {
        try {
            int hours = Integer.parseInt(value);
            return hours >= 1 ? Optional.of(Integer.toString(hours)) : Optional.empty();
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
