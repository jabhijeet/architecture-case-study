package com.example.governance.assistant.domain;

/** Provenance of each value in a confirmed manifest, carried into tollgate evidence (Challenge 4). */
public enum FieldSource {
    AI_PROPOSED_HUMAN_CONFIRMED,
    AI_PROPOSED_HUMAN_EDITED,
    HUMAN_ENTERED
}
