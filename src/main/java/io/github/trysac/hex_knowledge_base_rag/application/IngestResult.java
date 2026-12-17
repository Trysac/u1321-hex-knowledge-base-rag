package io.github.trysac.hex_knowledge_base_rag.application;

import io.github.trysac.hex_knowledge_base_rag.InvalidApplicationInputException;
import io.github.trysac.hex_knowledge_base_rag.domain.DocumentId;
import io.github.trysac.hex_knowledge_base_rag.domain.DocumentIngested;

/**
 * Result of ingesting a document.
 *
 * @param documentId ingested document id
 * @param chunkCount number of chunks
 * @param event raised event
 */
public record IngestResult(DocumentId documentId, int chunkCount, DocumentIngested event) {

  /**
   * Creates and validates the result.
   *
   * @param documentId ingested document id
   * @param chunkCount number of chunks
   * @param event raised event
   */
  public IngestResult {
    if (documentId == null) {
      throw new InvalidApplicationInputException("document id must not be null");
    }
    if (chunkCount < 1) {
      throw new InvalidApplicationInputException("chunk count must be positive");
    }
    if (event == null) {
      throw new InvalidApplicationInputException("event must not be null");
    }
  }
}
