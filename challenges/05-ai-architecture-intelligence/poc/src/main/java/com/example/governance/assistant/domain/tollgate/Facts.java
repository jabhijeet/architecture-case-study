package com.example.governance.assistant.domain.tollgate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * The facts a tollgate check evaluates: confirmed manifest values plus enrichment from enterprise sources.
 * Every fact is a list of values; single-valued facts have one element. Keys are sorted so the input hash is stable.
 */
public record Facts(Map<String, List<String>> values) {

    public Facts {
        TreeMap<String, List<String>> copy = new TreeMap<>();
        values.forEach((key, list) -> copy.put(key, List.copyOf(list)));
        values = Collections.unmodifiableMap(copy);
    }

    public boolean has(String field) {
        return values.containsKey(field);
    }

    public Optional<List<String>> list(String field) {
        return Optional.ofNullable(values.get(field));
    }

    public Optional<String> single(String field) {
        return list(field).filter(l -> !l.isEmpty()).map(l -> l.get(0));
    }

    /** Readable value for evidence and messages, or {@code (missing)}. */
    public String display(String field) {
        return list(field).map(l -> String.join(", ", l)).orElse("(missing)");
    }

    /** SHA-256 over the sorted facts, recorded in evidence so the assessment can be reproduced and compared later. */
    public String sha256() {
        StringBuilder canonical = new StringBuilder();
        values.forEach((key, list) -> canonical.append(key).append('=').append(String.join(",", list)).append('\n'));
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(canonical.toString().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is required by every Java runtime", e);
        }
    }
}
