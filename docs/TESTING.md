# Testing

## Running

```sh
mvn test
```

## Policy

Tests use JUnit 5. They exercise the public API and assert returned values and thrown exceptions, including their messages. They are deterministic: model answers come from hand-written responders, never from a live model, and tests do not depend on test order.

## Tiers

The test suite is the local tier run by `mvn test`; it needs no Docker or network.

## Layout

Tests live in `src/test/java/` in the library package. `adapters/inbound/cli/KnowledgeBaseConsoleAdapterTest.java` covers delegation from `KnowledgeBaseConsoleAdapter` to `IngestDocument` and `AskQuestion`, the `null`-document rejection message, and the blank-question rejection message.
