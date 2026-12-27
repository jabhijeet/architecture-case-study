package com.example.governance.assistant.adapter.out.examples;

import com.example.governance.assistant.domain.DesignDocument;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Reads the synthetic example set from disk:
 * {@code documents/*.md}, {@code labels/<name>.json}, {@code recorded/<name>.json}, {@code enterprise/vendor-register.json},
 * {@code enterprise/exception-register.json}, {@code enterprise/service-catalogue.json} and the rule bundle in {@code rules/}.
 */
public class ExampleFiles {

    private final Path root;

    public ExampleFiles(Path root) {
        if (!Files.isDirectory(root.resolve("documents"))) {
            throw new IllegalStateException("Examples directory not found: " + root.toAbsolutePath()
                    + ". Set governance.examples-dir to the poc/examples folder.");
        }
        this.root = root;
    }

    public List<DesignDocument> documents() {
        try (Stream<Path> files = Files.list(root.resolve("documents"))) {
            return files.filter(p -> p.getFileName().toString().endsWith(".md"))
                    .sorted()
                    .map(p -> new DesignDocument(nameOf(p), read(p)))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot list example documents", e);
        }
    }

    public Optional<String> label(String documentName) {
        return readIfExists(root.resolve("labels").resolve(documentName + ".json"));
    }

    public Optional<String> recordedResponse(String documentName) {
        return readIfExists(root.resolve("recorded").resolve(documentName + ".json"));
    }

    /** Recorded verdicts of the second check for one example document, if any. */
    public Optional<String> recordedVerification(String documentName) {
        return readIfExists(root.resolve("recorded").resolve("verification").resolve(documentName + ".json"));
    }

    public String vendorRegister() {
        return read(root.resolve("enterprise").resolve("vendor-register.json"));
    }

    public String serviceCatalogue() {
        return read(root.resolve("enterprise").resolve("service-catalogue.json"));
    }

    public String exceptionRegister() {
        return read(root.resolve("enterprise").resolve("exception-register.json"));
    }

    public Path rulesDir() {
        return root.resolve("rules");
    }

    private static String nameOf(Path path) {
        String file = path.getFileName().toString();
        return file.substring(0, file.length() - ".md".length());
    }

    private static Optional<String> readIfExists(Path path) {
        return Files.isRegularFile(path) ? Optional.of(read(path)) : Optional.empty();
    }

    private static String read(Path path) {
        try {
            return Files.readString(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + path, e);
        }
    }
}
