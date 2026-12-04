package com.example.governance.assistant.domain;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** A solution design document written by a delivery team. Treated strictly as data, never as instructions. */
public record DesignDocument(String name, String text) {

    public DesignDocument {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Document name is required");
        }
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Document text is required");
        }
    }

    /** SHA-256 of the text, recorded in provenance so a draft can be traced to the exact document version. */
    public String sha256() {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is required by every Java runtime", e);
        }
    }
}
