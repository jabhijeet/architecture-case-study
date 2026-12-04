package com.example.governance.assistant.domain;

import java.util.Locale;

/** Model-reported confidence for a proposed field. Shown to reviewers; never used to auto-confirm. */
public enum Confidence {
    HIGH, MEDIUM, LOW;

    /** Lenient parsing: anything unrecognised is treated as LOW rather than rejected. */
    public static Confidence parse(String raw) {
        if (raw == null) {
            return LOW;
        }
        return switch (raw.trim().toLowerCase(Locale.ROOT)) {
            case "high" -> HIGH;
            case "medium" -> MEDIUM;
            default -> LOW;
        };
    }
}
