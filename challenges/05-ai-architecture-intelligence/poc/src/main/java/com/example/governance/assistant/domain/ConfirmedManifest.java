package com.example.governance.assistant.domain;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * The human-confirmed manifest that may be handed to the tollgate check.
 * Fields the model could not find and no reviewer supplied are simply absent; at the tollgate
 * they produce insufficient-information, never pass (Challenge 3).
 */
public record ConfirmedManifest(String documentName, String documentSha256, Map<ManifestField, String> values,
                                Map<ManifestField, FieldSource> sources,
                                Map<ManifestField, Verification.Status> verification,
                                ModelProvenance modelProvenance, String confirmedBy, Instant confirmedAt) {

    /**
     * @param verification second-check result for each AI-proposed key field that reached the manifest, so the
     *                     evidence shows when a reviewer kept a value the check disputed
     */
    public ConfirmedManifest {
        values = Collections.unmodifiableMap(new LinkedHashMap<>(values));
        sources = Collections.unmodifiableMap(new LinkedHashMap<>(sources));
        verification = Collections.unmodifiableMap(new LinkedHashMap<>(verification));
    }

    /** Renders solution.yaml with a provenance block, in the shape shown in the Challenge 5 design. */
    public String toYaml() {
        StringBuilder yaml = new StringBuilder("# solution.yaml (drafted with AI assistance, confirmed by a reviewer)\n");
        String currentSection = null;
        for (Map.Entry<ManifestField, String> entry : values.entrySet()) {
            String[] path = entry.getKey().key().split("\\.", 2);
            if (!path[0].equals(currentSection)) {
                currentSection = path[0];
                yaml.append(currentSection).append(":\n");
            }
            yaml.append("  ").append(path[1]).append(": ").append(yamlValue(entry.getKey(), entry.getValue()))
                    .append("  # ").append(sources.get(entry.getKey()).name().toLowerCase(Locale.ROOT).replace('_', '-'))
                    .append('\n');
        }
        yaml.append("provenance:\n")
                .append("  document: ").append(documentName).append('\n')
                .append("  document_sha256: ").append(documentSha256).append('\n')
                .append("  drafting_mode: ").append(modelProvenance.mode()).append('\n')
                .append("  model: ").append(modelProvenance.model()).append('\n')
                .append("  prompt_version: ").append(modelProvenance.promptVersion()).append('\n')
                .append("  confirmed_by: ").append(confirmedBy).append('\n')
                .append("  confirmed_at: ").append(confirmedAt).append('\n');
        return yaml.toString();
    }

    private static String yamlValue(ManifestField field, String value) {
        if (field == ManifestField.THIRD_PARTIES) {
            return value.equals("none") ? "[]" : "[" + value + "]";
        }
        return value;
    }
}
