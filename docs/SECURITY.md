# Security notes

## Threat model

Defended:

- Null, blank and oversized values are rejected at the API boundary. Limits are: question `2_000`; prompt and answer `20_000`; document id `128`, title `200`, content `100_000`; chunk id `200`, chunk text `500`; chunking input `1_000_000`; embedding dimension `4_096`; citations per answer `50`.
- `AskQuestion` checks every `[[chunk-id]]` citation against `VectorStorePort.find` and throws `UncitedAnswerException` when the answer has no citation or cites a chunk that is not stored.
- `CitationParser` accepts only ASCII letters, digits and `. _ : # -` in a chunk id of at most `200` characters; it deduplicates ids and caps an answer at `50` citations.
- The in-memory repository and vector store are bounded by `maxEntries` (default `10_000`) and evict the oldest entry when a new key arrives at capacity. Their public methods are `synchronized`.
- `PgVectorStoreAdapter` uses `PreparedStatement` parameters for stored values and query vectors. The table name is fixed and the only interpolated value is a validated `int` dimension used in DDL.
- The library does not start shells, deserialize untrusted bytes with `ObjectInputStream`, or disable TLS verification in its own code.

Not defended:

- The library has no authentication, authorization, tenant isolation, rate limiting, audit log or encryption. A `DataSource`, model client and any credentials are supplied by the caller.
- Prompt injection is not prevented. Context chunks and model output are untrusted text; citations prove that a chunk id exists, not that the answer is correct or faithful to the chunk.
- `PgVectorStoreAdapter` runs `CREATE EXTENSION IF NOT EXISTS vector`, `CREATE TABLE IF NOT EXISTS kb_chunks` and `CREATE INDEX IF NOT EXISTS` on first use; the database user needs those privileges, and schema evolution is outside the adapter.
- Exceptions may carry causes from the underlying chat model or JDBC driver. `KnowledgeBaseException` limits its own message to `200` characters and its code to `64`, but wrapped causes are not redacted.
- `HashingEmbeddingAdapter` is a deterministic local embedding, not a cryptographic hash or a semantic model; collisions are possible.
- `InMemoryDocumentRepository` and `InMemoryVectorStoreAdapter` are not durable and lose entries on restart or eviction.

## Publishing

Releases are git tags; publishing to Maven Central needs a namespace account and a signing key, which are never stored in the repository.

To report a vulnerability, see [SECURITY.md](../SECURITY.md).
