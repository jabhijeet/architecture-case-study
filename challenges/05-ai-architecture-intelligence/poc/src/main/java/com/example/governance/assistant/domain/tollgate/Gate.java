package com.example.governance.assistant.domain.tollgate;

import java.util.Locale;

/** The two tollgates of the delivery workflow (Challenge 1). The proof of concept runs the Design gate only. */
public enum Gate {
    DESIGN,
    RELEASE;

    public String label() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Gate fromLabel(String label) {
        return valueOf(label.trim().toUpperCase(Locale.ROOT));
    }
}
