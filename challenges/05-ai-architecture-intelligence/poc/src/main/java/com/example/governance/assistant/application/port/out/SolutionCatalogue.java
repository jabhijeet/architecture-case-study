package com.example.governance.assistant.application.port.out;

import com.example.governance.assistant.domain.tollgate.Solution;

import java.util.List;
import java.util.Optional;

/** Driven port: the service catalogue, the system of record for solution IDs and who is accountable for them. */
public interface SolutionCatalogue {
    Optional<Solution> find(String solutionId);

    List<Solution> all();
}
