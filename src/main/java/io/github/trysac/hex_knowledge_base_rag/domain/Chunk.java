package io.github.trysac.hex_knowledge_base_rag.domain;

import io.github.trysac.hex_knowledge_base_rag.InvalidDomainInputException;

/**
 * A stored chunk of a document.
 *
 * @param id chunk id
 * @param documentId source document id
 * @param position zero-based position inside the document
 * @param text chunk text, at most 500 characters
 */
public record Chunk(ChunkId id, DocumentId documentId, int position, String text) {

  /**
   * Creates and validates a chunk.
   *
   * @param id chunk id
   * @param documentId source document id
   * @param position zero-based position inside the document
   * @param text chunk text, at most 500 characters
   */
  public Chunk {
    if (id == null) {
      throw new InvalidDomainInputException("chunk id must not be null");
    }
    if (documentId == null) {
      throw new InvalidDomainInputException("document id must not be null");
    }
    if (position < 0) {
      throw new InvalidDomainInputException("chunk position must not be negative");
    }
    text = DomainValidation.requireTrimmedNonBlank(text, "chunk text", 500);
  }
}
