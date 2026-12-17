package io.github.trysac.hex_knowledge_base_rag.application;

import io.github.trysac.hex_knowledge_base_rag.InvalidApplicationInputException;
import io.github.trysac.hex_knowledge_base_rag.application.port.DocumentRepository;
import io.github.trysac.hex_knowledge_base_rag.application.port.EmbeddingPort;
import io.github.trysac.hex_knowledge_base_rag.application.port.VectorStorePort;
import io.github.trysac.hex_knowledge_base_rag.domain.Chunk;
import io.github.trysac.hex_knowledge_base_rag.domain.Document;
import io.github.trysac.hex_knowledge_base_rag.domain.EmbeddingVector;
import io.github.trysac.hex_knowledge_base_rag.domain.IngestedDocument;
import io.github.trysac.hex_knowledge_base_rag.domain.TextChunker;
import java.util.Objects;

/** Use case that chunks, embeds and stores a document. */
public final class IngestDocument {

  private final EmbeddingPort embeddingPort;
  private final VectorStorePort vectorStorePort;
  private final DocumentRepository documentRepository;
  private final TextChunker chunker;

  /**
   * Creates the use case with the default text chunker.
   *
   * @param embeddingPort embedding port
   * @param vectorStorePort vector store port
   * @param documentRepository document repository
   */
  public IngestDocument(
      EmbeddingPort embeddingPort,
      VectorStorePort vectorStorePort,
      DocumentRepository documentRepository) {
    this(embeddingPort, vectorStorePort, documentRepository, new TextChunker());
  }

  /**
   * Creates the use case.
   *
   * @param embeddingPort embedding port
   * @param vectorStorePort vector store port
   * @param documentRepository document repository
   * @param chunker text chunker
   */
  public IngestDocument(
      EmbeddingPort embeddingPort,
      VectorStorePort vectorStorePort,
      DocumentRepository documentRepository,
      TextChunker chunker) {
    this.embeddingPort = Objects.requireNonNull(embeddingPort, "embeddingPort");
    this.vectorStorePort = Objects.requireNonNull(vectorStorePort, "vectorStorePort");
    this.documentRepository = Objects.requireNonNull(documentRepository, "documentRepository");
    this.chunker = Objects.requireNonNull(chunker, "chunker");
  }

  /**
   * Ingests a document.
   *
   * @param document document to ingest
   * @return ingestion result
   */
  public IngestResult ingest(Document document) {
    if (document == null) {
      throw new InvalidApplicationInputException("document must not be null");
    }
    IngestedDocument ingested = document.ingest(chunker);
    documentRepository.save(document);
    for (Chunk chunk : ingested.chunks()) {
      EmbeddingVector embedding = embeddingPort.embed(chunk.text());
      if (embedding == null) {
        throw new InvalidApplicationInputException("embedding port returned null");
      }
      vectorStorePort.store(chunk, embedding);
    }
    return new IngestResult(document.id(), ingested.chunks().size(), ingested.event());
  }
}
