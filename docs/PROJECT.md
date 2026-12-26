# Project record

## Objective

Knowledge base with RAG where the chat model and the vector store are ports; LangChain4j and pgvector adapters, with citations and evals.

## Scope

- In scope: a Java 21 hexagonal library with top-level `domain`, `application`, `adapters` and `bootstrap` packages. `IngestDocument` and `AskQuestion` are the application use cases; `ChatModelPort`, `EmbeddingPort`, `VectorStorePort` and `DocumentRepository` are outbound ports.
- In scope: domain records and a sealed `DomainEvent` that validate their invariants; chunking at `500` characters with `50` overlap; answers that must carry at least one citation to a stored chunk.
- In scope: in-memory adapters, a LangChain4j chat adapter, a pgvector JDBC adapter, citation parsing, and deterministic offline tests and evals using recorded fixtures.
- Out of scope: a UI, live model calls in tests, and document formats other than plain text and Markdown.

## Timeline

| Date | Event |
|---|---|
| 2026 | Repository created from the factory utility template. |

## Effort metrics

Measured values only; a value that has not been measured stays "pending measurement".

| Metric | Value |
|---|---|
| Tokens (input / output) | 5147624 / 204427 |
| Hours (human) | pending measurement |
| Cost (USD) | 2.8275 |

## Factory run u1321 (measured from API usage)

| Date (UTC) | Phase | Model | Batch | Input | Output | Cache write | Cache read | Cost (USD) |
|---|---|---|---|---|---|---|---|---|
| 2026-12-17 | generation | deepseek-v4.1-flash-1017 | yes | 1348 | 82444 | 0 | 5376 | 0.0994 |
| 2026-12-17 | fix-1 | glm-5.3 | no | 191664 | 33465 | 0 | 620544 | 0.5769 |
| 2026-12-17 | fix-2 | glm-5.3 | no | 200340 | 11157 | 0 | 706816 | 0.5133 |
| 2026-12-17 | fix-3 | glm-5.3 | no | 262023 | 13517 | 0 | 667328 | 0.5998 |
| 2026-12-17 | fix-4 | glm-5.3 | no | 379364 | 35829 | 0 | 884160 | 0.9186 |
| 2026-12-17 | audit | deepseek-v4.1-flash-1017 | no | 244054 | 16305 | 0 | 961792 | 0.0986 |
| 2026-12-17 | docs | deepseek-v4.1-flash-1017 | no | 22815 | 11710 | 0 | 0 | 0.0209 |

Total: $2.8275. Prices: huawei line, as measured by its adapter. Providers serve the current version of each model id, so the date tells which version answered; versions, launch stages and price sources per line are in the factory's model register (docs/MODELS.md).

### Run summary

| Field | Value |
|---|---|
| Configuration | config-3 |
| Generation model | deepseek-v4.1-flash-1017 |
| Generation effort | high |
| Fix rounds | 0 |
| Elapsed (queue to ready) | 868.3 min |

| Round | Gate results |
|---|---|
| 0 | format ok, lint failed, format ok, lint ok, semgrep ok, tests ok, docs ok, secrets ok, audit ok, osv ok |
| 1 | format ok, lint failed |
| 2 | format ok, lint ok, semgrep ok, tests failed |
| 3 | format ok, lint ok, semgrep ok, tests failed |
| 4 | format ok, lint failed |
| 5 | run by hand on 2026-12-26, on Linux: every gate ok |
