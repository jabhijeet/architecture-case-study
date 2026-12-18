package com.example.governance.assistant.adapter.in.web;

import com.example.governance.assistant.adapter.in.web.WebDtos.ErrorView;
import com.example.governance.assistant.application.DraftNotFoundException;
import com.example.governance.assistant.application.EvidenceNotFoundException;
import com.example.governance.assistant.application.port.out.AiModelUnavailableException;
import com.example.governance.assistant.domain.DomainException;
import com.example.governance.assistant.domain.ReviewerNotAccountableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Maps failures to explicit HTTP responses. An AI failure is a 503 with a clear message, never a silent fallback. */
@RestControllerAdvice
class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(DraftNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    ErrorView notFound(DraftNotFoundException e) {
        return new ErrorView("draft-not-found", e.getMessage());
    }

    @ExceptionHandler(EvidenceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    ErrorView evidenceNotFound(EvidenceNotFoundException e) {
        return new ErrorView("evidence-not-found", e.getMessage());
    }

    @ExceptionHandler(ReviewerNotAccountableException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    ErrorView reviewerNotAccountable(ReviewerNotAccountableException e) {
        return new ErrorView("reviewer-not-accountable", e.getMessage());
    }

    @ExceptionHandler(DomainException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    ErrorView reviewRuleViolated(DomainException e) {
        return new ErrorView("review-rule-violated", e.getMessage());
    }

    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorView badRequest(Exception e) {
        return new ErrorView("bad-request", e.getMessage());
    }

    @ExceptionHandler(AiModelUnavailableException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    ErrorView modelUnavailable(AiModelUnavailableException e) {
        log.warn("Drafting model unavailable: {}", e.getMessage());
        return new ErrorView("ai-model-unavailable", e.getMessage());
    }
}
