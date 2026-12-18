package com.example.governance.assistant.adapter.out.examples;

import com.example.governance.assistant.application.port.out.ExceptionRegister;
import com.example.governance.assistant.domain.tollgate.ApprovedException;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;

/**
 * Mock of the exception register (Challenge 4), read from a JSON file. Only approved exceptions are returned; the
 * gate still re-checks each one against the rule's exception policy.
 */
public class JsonExceptionRegister implements ExceptionRegister {

    private final List<ApprovedException> approved;

    public JsonExceptionRegister(ExampleFiles files, ObjectMapper mapper) {
        RegisterFile register = mapper.readValue(files.exceptionRegister(), RegisterFile.class);
        this.approved = register.exceptions().stream()
                .filter(e -> "approved".equals(e.status()))
                .map(e -> new ApprovedException(e.id(), e.solution(), e.rule_id(), e.rule_version(), e.approved_by(),
                        LocalDate.parse(e.approved_on()), LocalDate.parse(e.expires()), e.condition()))
                .toList();
    }

    @Override
    public List<ApprovedException> approvedFor(String solution) {
        return approved.stream().filter(e -> e.solution().equals(solution)).toList();
    }

    record RegisterFile(List<Entry> exceptions) {
    }

    record Entry(String id, String solution, String rule_id, String rule_version, String status, String approved_by,
                 String approved_on, String expires, String condition) {
    }
}
