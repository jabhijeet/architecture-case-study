package com.example.governance.assistant.domain;

/** Base type for rule violations in the review process; mapped to 4xx responses by the web adapter. */
public abstract class DomainException extends RuntimeException {
    protected DomainException(String message) {
        super(message);
    }
}
