package io.github.trysac.hex_knowledge_base_rag.domain;

import io.github.trysac.hex_knowledge_base_rag.InvalidDomainInputException;

/**
 * Citation of a stored chunk.
 *
 * @param chunkId cited chunk id
 */
public record Citation(ChunkId chunkId) {

  /**
   * Creates and validates a citation.
   *
   * @param chunkId cited chunk id
   */
  public Citation {
    if (chunkId == null) {
      throw new InvalidDomainInputException("citation chunk id must not be null");
    }
  }
}
