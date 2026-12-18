package com.example.governance.assistant.application;

import java.util.List;

/** The solution ID is not in the service catalogue, so nothing can be assessed or recorded against it. */
public class UnknownSolutionException extends IllegalArgumentException {
    public UnknownSolutionException(String solutionId, List<String> known) {
        super("Unknown solution '" + solutionId + "'. Register it in the service catalogue first. Known: "
                + String.join(", ", known));
    }
}
