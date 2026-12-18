package com.example.governance.assistant.application.port.out;

import com.example.governance.assistant.domain.tollgate.ApprovedException;

import java.util.List;

/** Driven port: approved exceptions for a solution (Challenge 4). The evaluator re-checks each against the rule; nothing is trusted here. */
public interface ExceptionRegister {
    List<ApprovedException> approvedFor(String solution);
}
