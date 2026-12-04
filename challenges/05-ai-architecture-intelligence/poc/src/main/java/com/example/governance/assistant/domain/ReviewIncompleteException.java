package com.example.governance.assistant.domain;

import java.util.List;

public class ReviewIncompleteException extends DomainException {
    public ReviewIncompleteException(List<String> unreviewedFields) {
        super("Every AI-proposed field must be confirmed, edited, or rejected before finalising. Still unreviewed: "
                + String.join(", ", unreviewedFields));
    }
}
