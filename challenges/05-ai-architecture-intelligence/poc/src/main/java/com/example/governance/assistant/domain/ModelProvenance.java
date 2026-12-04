package com.example.governance.assistant.domain;

/**
 * Which model produced a draft, so evidence always shows whether a live model or a recorded response was used.
 *
 * @param mode          {@code claude} or {@code recorded}
 * @param model         model identifier as reported by the provider, or {@code recorded-response}
 * @param promptVersion version of the extraction prompt, changed whenever the prompt changes
 */
public record ModelProvenance(String mode, String model, String promptVersion) {
}
