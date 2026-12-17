package io.github.trysac.hex_knowledge_base_rag.domain;

import io.github.trysac.hex_knowledge_base_rag.InvalidDomainInputException;
import java.util.ArrayList;
import java.util.List;

/**
 * Result of chunking a document, including the raised event.
 *
 * @param document source document
 * @param chunks produced chunks
 * @param event raised event
 */
public record IngestedDocument(Document document, List<Chunk> chunks, DocumentIngested event) {

  /**
   * Creates and validates the result.
   *
   * @param document source document
   * @param chunks produced chunks
   * @param event raised event
   */
  public IngestedDocument {
    if (document == null) {
      throw new InvalidDomainInputException("document must not be null");
    }
    if (chunks == null) {
      throw new InvalidDomainInputException("chunks must not be null");
    }
    if (chunks.isEmpty()) {
      throw new InvalidDomainInputException("ingested document must have at least one chunk");
    }
    if (event == null) {
      throw new InvalidDomainInputException("event must not be null");
    }
    List<Chunk> copy = new ArrayList<>(chunks.size());
    for (Chunk chunk : chunks) {
      if (chunk == null) {
        throw new InvalidDomainInputException("chunk must not be null");
      }
      copy.add(chunk);
    }
    chunks = List.copyOf(copy);
  }
}
