package com.example.governance.assistant.application.port.in;

import com.example.governance.assistant.domain.evaluation.EvaluationReport;

/** Driving port: run the drafting model over the labelled set and score it. */
public interface EvaluateExtractionUseCase {
    EvaluationReport evaluate();
}
