package com.example.governance.assistant.domain;

/**
 * A confirmed manifest is bound to a catalogue solution only when the person who confirmed it is accountable for that
 * solution. Otherwise anyone could put any document through the gate under a solution that holds an exception.
 */
public class ReviewerNotAccountableException extends DomainException {
    public ReviewerNotAccountableException(String reviewer, String solutionId) {
        super("The manifest was confirmed by " + reviewer + ", who is not an accountable reviewer for " + solutionId
                + " in the service catalogue. Ask an accountable reviewer to review and finalise it.");
    }
}
