package io.github.trysac.hex_knowledge_base_rag.domain;

import io.github.trysac.hex_knowledge_base_rag.InvalidDomainInputException;

/**
 * Event raised when a document has been chunked for ingestion.
 *
 * @param documentId ingested document id
 * @param chunkCount number of chunks
 */
public record DocumentIngested(DocumentId documentId, int chunkCount) implements DomainEvent {

  /**
   * Creates and validates the event.
   *
   * @param documentId ingested document id
   * @param chunkCount number of chunks
   */
  public DocumentIngested {
    if (documentId == null) {
      throw new InvalidDomainInputException("document id must not be null");
    }
    if (chunkCount < 1) {
      throw new InvalidDomainInputException("chunk count must be positive");
    }
  }
}
