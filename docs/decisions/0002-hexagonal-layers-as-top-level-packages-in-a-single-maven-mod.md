# Hexagonal layers as top-level packages in a single Maven module

Status: accepted (generated, pending human review)

## Context

The repository's Maven build is fixed to one module, but the knowledge-base RAG code must keep the domain independent of frameworks and make chat-model and vector-store providers swappable.

## Decision

The base package contains four top-level layers: domain, application, adapters and bootstrap. Domain records and sealed events have no framework imports. Application use cases depend only on domain and on inbound and outbound ports declared as interfaces. Adapters implement the ports, and bootstrap wires the in-memory defaults. ArchUnit tests enforce inward dependencies and interface-only ports.

## Consequences

Layer boundaries are visible in package names and are checked in the local test gate. Providers can be replaced without touching the domain, and the default in-memory vector store and hashing embeddings keep tests and demos offline. The trade-off is that the compiler cannot enforce the boundary; ArchUnit does.
