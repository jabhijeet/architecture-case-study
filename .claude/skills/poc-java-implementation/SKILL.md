---
name: poc-java-implementation
description: Implement the case study proof of concept in Java 21 and Spring Boot with Maven, using clean (hexagonal) architecture and SOLID principles, with tests and recorded synthetic inputs and outputs. Use when creating or changing PoC code for the challenge the author chose.
---

# Implement the proof of concept (Java, Spring Boot)

The PoC must run, be testable, and be explainable by the author in their own words to the Platform Architecture Lead and the Global Head of Architecture. Clean and obvious beats clever.

## Stack (agreed with the author)

- **Java 21 LTS**, **Spring Boot 4.x** (4.2.0 was the latest release when this skill was written; check Maven Central and use the latest 4.x release), **Maven**.
- Versions come from the Spring Boot parent BOM; do not pin library versions the BOM already manages.
- Add a dependency only when the PoC needs it, and record why in the challenge design or an ADR.
- Any further choice the author would have to defend (persistence, rule format library, API style) is **asked, not assumed**.

## Location and commands

- Code lives in the chosen challenge's folder: `challenges/NN-<name>/poc/`, with its own `pom.xml`.
- Build and test: `mvn -f "challenges\NN-<name>\poc\pom.xml" clean verify` (path relative to the repository root)
- Run: `mvn -f "challenges\NN-<name>\poc\pom.xml" spring-boot:run`
- Never use `cd`; always pass the path with `-f` (see the user's global instructions).

## Architecture: hexagonal (ports and adapters)

Package by layer of the hexagon, inside one base package such as `com.example.governance`:

```
domain/          Pure Java: records, enums, sealed interfaces, domain services.
                 No Spring, no Jackson, no persistence annotations.
application/     Use cases (one class per use case) and port interfaces.
  port/in/       Driving ports: what the outside world can ask the application to do.
  port/out/      Driven ports: what the application needs (rule repository, evidence store, clock).
adapter/
  in/web/        REST controllers and request/response DTOs (records). Thin: validate, map, delegate.
  in/cli/        Optional command-line runner for the demo.
  out/...        Implementations of driven ports (file-based rule loader, in-memory or file evidence store).
config/          Spring wiring: @Configuration classes that assemble use cases from ports.
```

Dependencies point inward only: adapters depend on application, application depends on domain, domain depends on nothing. This is a repository-specific choice that overrides the generic layered layout (controller/service/repository) in the global java-spring skill, because the case study is about governance logic that must be testable and explainable without the framework.

## SOLID, applied concretely

- **Single responsibility**: one use case per class; one check per rule evaluator; mapping lives in adapters, not in the domain.
- **Open/closed**: new rule types are added as new evaluator implementations registered by type, without editing existing evaluators or the tollgate engine.
- **Liskov substitution**: every evaluator honours the same contract, including returning insufficient-information instead of throwing when data is missing.
- **Interface segregation**: small ports (for example, `LoadRules`, `RecordEvidence`) rather than one broad repository interface.
- **Dependency inversion**: use cases depend on port interfaces; Spring wires adapters in `config/`. The domain never imports Spring.

## Domain modelling

- Use `record` for value objects and results, `enum` or `sealed interface` for closed sets such as outcomes (pass, fail, exception, insufficient-information).
- Make invalid states unrepresentable: validate in record compact constructors.
- Carry rule ID and rule version on every result and evidence record, so traceability is structural rather than optional.
- Inject a `Clock` for timestamps so tests are deterministic.

## Coding conventions

- Constructor injection only. Lombok is allowed in adapters if it removes real boilerplate; the domain stays plain Java.
- Validate input at the web adapter with `@Valid`; map errors centrally with `@RestControllerAdvice`. Missing or malformed input is a 400, never a 500.
- Catch specific exceptions only. Log with SLF4J and context (`log.info("Evaluated rule={} version={} outcome={}", ...)`), never `System.out`.
- No secrets, no real data. Synthetic inputs live in `poc/examples/`.

## Tests

- **Domain and use-case unit tests** (JUnit, AssertJ), no Spring context: one test per outcome path, including every one of pass, fail, exception, and insufficient-information where relevant.
- **Web adapter tests** with `@WebMvcTest` and `@MockitoBean` (`@MockBean` no longer exists in Spring Boot 4).
- **One end-to-end test** that runs the example inputs in `poc/examples/` and compares against the expected outputs committed beside them. These recorded outputs are the "representative inputs and outputs" deliverable.
- Test names state behaviour: `evaluate_whenEncryptionMissing_returnsFail`.

## Deliverables beside the code

- `poc/README.md`: what is implemented, how to run and test it (the commands above), and what is design only.
- `poc/examples/`: synthetic inputs and the expected outputs.
- Update the challenge's `solution-design.md` to mark implemented versus designed-only, then rebuild `index.html`.

## After implementing

1. `mvn -f "<poc path>\pom.xml" clean verify` must pass; report the test count and any failures verbatim.
2. Run the `architecture-review` skill on the PoC.
3. Log the prompt with the `log-prompt` skill.
