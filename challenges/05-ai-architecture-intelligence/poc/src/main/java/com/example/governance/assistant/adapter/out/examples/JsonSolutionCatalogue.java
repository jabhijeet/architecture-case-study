package com.example.governance.assistant.adapter.out.examples;

import com.example.governance.assistant.application.port.out.SolutionCatalogue;
import com.example.governance.assistant.domain.tollgate.Solution;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Optional;

/** Mock of the service catalogue, read from {@code enterprise/service-catalogue.json}. */
public class JsonSolutionCatalogue implements SolutionCatalogue {

    private final List<Solution> solutions;

    public JsonSolutionCatalogue(ExampleFiles files, ObjectMapper mapper) {
        CatalogueFile catalogue = mapper.readValue(files.serviceCatalogue(), CatalogueFile.class);
        this.solutions = catalogue.solutions().stream()
                .map(s -> new Solution(s.id(), s.name(), s.owner_team(), s.accountable_reviewers()))
                .toList();
    }

    @Override
    public Optional<Solution> find(String solutionId) {
        return solutions.stream().filter(s -> s.id().equals(solutionId)).findFirst();
    }

    @Override
    public List<Solution> all() {
        return solutions;
    }

    record CatalogueFile(List<Entry> solutions) {
    }

    record Entry(String id, String name, String owner_team, List<String> accountable_reviewers) {
    }
}
