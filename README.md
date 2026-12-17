# hex-knowledge-base-rag

[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![CI](https://github.com/Trysac/u1321-hex-knowledge-base-rag/actions/workflows/ci.yml/badge.svg)](https://github.com/Trysac/u1321-hex-knowledge-base-rag/actions/workflows/ci.yml)

Knowledge base with RAG where the chat model and the vector store are ports; LangChain4j and pgvector adapters, with citations and evals

## Problem

Java RAG code is usually welded to one model provider. This library puts `ChatModelPort`, `EmbeddingPort` and `VectorStorePort` between the application use cases and the provider adapters, so a model or vector store can be replaced without changing the domain. It also requires every answer to cite a stored chunk id and rejects answers that cite unknown chunks.

## Install

Maven coordinates `io.github.trysac:hex-knowledge-base-rag`. Until it is published to Maven Central, build it from a release tag with `mvn install`, then declare:

```xml
<dependency>
  <groupId>io.github.trysac</groupId>
  <artifactId>hex-knowledge-base-rag</artifactId>
  <version>0.1.0</version>
</dependency>
```

Requires Java 21 or newer. The adapters use LangChain4j 1.25.0 and PostgreSQL JDBC 42.7.15. Test scope uses ArchUnit and Testcontainers.

## Usage

```java
import io.github.trysac.hex_knowledge_base_rag.bootstrap.KnowledgeBaseBootstrap;
import io.github.trysac.hex_knowledge_base_rag.domain.*;

var kb = KnowledgeBaseBootstrap.inMemory(prompt -> "Paris. [[doc-01#0]]");
kb.ingest(new Document(new DocumentId("doc-01"), "France", "The capital of France is Paris."));
Answer answer = kb.ask("What is the capital of France?");
System.out.println(answer.citations());
```

## Public API

Use cases:

- `IngestDocument(EmbeddingPort, VectorStorePort, DocumentRepository)` or with a `TextChunker`. `ingest(Document)` saves the document, chunks it, embeds each chunk and stores it; it returns `IngestResult(DocumentId, chunkCount, DocumentIngested)`.
- `AskQuestion(EmbeddingPort, VectorStorePort, ChatModelPort)` uses top-k `3` by default; the overload accepts top-k `1..10`. `ask(String)` retrieves chunks, builds a prompt, parses `[[chunk-id]]` citations and verifies every cited chunk exists before returning an `Answer`.

Ports: `ChatModelPort.generate(String)`, `EmbeddingPort.embed(String)`, `VectorStorePort.store/search/find`, `DocumentRepository.save/find`.

Adapters and helpers:

- `HashingEmbeddingAdapter` default dimension `384`, constructor accepts `1..4096`; text length is at most `10_000` characters and at most `2_000` tokens are hashed.
- `InMemoryChatModelAdapter(Function<String,String>)` and `LangChain4jChatModelAdapter(ChatModel)` validate prompts and answers; responder/model failures become `ChatModelException`.
- `InMemoryDocumentRepository` and `InMemoryVectorStoreAdapter` default to `10_000` entries and evict the oldest entry when a new key arrives at capacity. Vector search accepts top-k `1..100` and orders hits by cosine similarity.
- `PgVectorStoreAdapter(DataSource, int)` accepts dimension `1..4096`, creates the `vector` extension, `kb_chunks` table and HNSW index on first use, and uses prepared statements for values. `topK` is `1..100`; embedding dimensions must match the configured dimension.
- `KnowledgeBaseConsoleAdapter(IngestDocument, AskQuestion)` delegates `ingest` and `ask`. `KnowledgeBaseBootstrap.inMemory(Function<String,String>)` wires the in-memory adapters.
- `Text.normalize(String)` trims, lower-cases with `Locale.ROOT`, and throws `BlankInputException` for blank input.

Errors: all library exceptions extend `KnowledgeBaseException`, which carries a stable `code` (`BLANK_INPUT`, `CHAT_MODEL_ERROR`, `INVALID_APPLICATION_INPUT`, `INVALID_DOMAIN_INPUT`, `NO_RELEVANT_CONTEXT`, `PERSISTENCE_ERROR`, `UNCITED_ANSWER`). Invalid application input throws `InvalidApplicationInputException`; invalid domain values throw `InvalidDomainInputException`; missing retrieval context throws `NoRelevantContextException`; an answer without citations or with an unknown chunk citation throws `UncitedAnswerException`.

Limits: question length `2_000`; prompt and answer length `20_000`; document id `128`, title `200`, content `100_000`; chunk id `200`, chunk text `500`; chunking input `1_000_000`, chunk size `500`, overlap `50`; embedding dimension `4_096`; citations per answer `50`.

## Documentation

- [Architecture](docs/ARCHITECTURE.md) and [decisions](docs/decisions/)
- [Testing](docs/TESTING.md) and [security](docs/SECURITY.md)
- [Project record](docs/PROJECT.md) and [stack](docs/STACK.md)
- [Changelog](CHANGELOG.md) and [contributing guide](CONTRIBUTING.md)

## How to verify

Run `make ci` from the repository root. It runs the same gate as the factory and CI, and it must pass before a pull request. Run `mvn test` for the JUnit suite alone.

## License

[MIT](LICENSE) (c) 2026 Miguel Gomez
