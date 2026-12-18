package com.example.governance.assistant.domain.tollgate;

import com.example.governance.assistant.domain.ConfirmedManifest;
import com.example.governance.assistant.domain.ManifestField;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Builds the facts for a gate from the human-confirmed manifest, enriched with facts the team cannot self-declare
 * (Challenge 1, stage 3). Fields the reviewer left empty are absent, so rules that need them return
 * insufficient-information.
 */
public final class ManifestFacts {

    /** Enrichment fact: assessment status of each listed vendor, from the vendor register. */
    public static final String VENDOR_ASSESSMENT_STATUS = "vendor_register.assessment_status";
    /** Status recorded when a vendor is not in the register at all. */
    public static final String NOT_REGISTERED = "not-registered";

    private ManifestFacts() {
    }

    public static Facts from(ConfirmedManifest manifest, Function<String, Optional<String>> vendorAssessmentStatus) {
        return fromValues(manifest.values(), vendorAssessmentStatus);
    }

    /**
     * Facts from manifest values that no reviewer has confirmed yet, used by the advisory pre-check only.
     * The binding gate always starts from a {@link ConfirmedManifest}.
     */
    public static Facts fromValues(Map<ManifestField, String> manifestValues,
                                   Function<String, Optional<String>> vendorAssessmentStatus) {
        Map<String, List<String>> values = new LinkedHashMap<>();
        manifestValues.forEach((field, value) -> values.put(field.key(), split(field, value)));

        List<String> vendors = values.getOrDefault(ManifestField.THIRD_PARTIES.key(), List.of());
        if (!vendors.isEmpty() && !vendors.equals(List.of("none"))) {
            List<String> statuses = new ArrayList<>();
            vendors.forEach(v -> statuses.add(vendorAssessmentStatus.apply(v).orElse(NOT_REGISTERED)));
            values.put(VENDOR_ASSESSMENT_STATUS, statuses);
        }
        return new Facts(values);
    }

    private static List<String> split(ManifestField field, String value) {
        if (field == ManifestField.THIRD_PARTIES) {
            return Arrays.stream(value.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
        }
        return List.of(value);
    }
}
