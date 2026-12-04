package com.example.governance.assistant.application.port.out;

/** The drafting model could not produce a draft (network, credentials, refusal, no recorded response). */
public class AiModelUnavailableException extends RuntimeException {
    public AiModelUnavailableException(String message) {
        super(message);
    }

    public AiModelUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
