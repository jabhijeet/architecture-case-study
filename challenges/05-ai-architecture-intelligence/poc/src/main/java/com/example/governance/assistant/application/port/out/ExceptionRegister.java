package com.example.governance.assistant.application.port.out;

import com.example.governance.assistant.domain.tollgate.ApprovedException;

import java.util.List;

/** Driven port: approved exceptions for a solution (Challenge 4). Expiry is checked by the evaluator, not here. */
public interface ExceptionRegister {
    List<ApprovedException> approvedFor(String solution);
}
