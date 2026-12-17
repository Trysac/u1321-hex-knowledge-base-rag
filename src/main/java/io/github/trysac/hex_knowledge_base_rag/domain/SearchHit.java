package io.github.trysac.hex_knowledge_base_rag.domain;

import io.github.trysac.hex_knowledge_base_rag.InvalidDomainInputException;

/**
 * A chunk returned by a similarity search with its score.
 *
 * @param chunk retrieved chunk
 * @param score cosine similarity score
 */
public record SearchHit(Chunk chunk, double score) {

  /**
   * Creates and validates a search hit.
   *
   * @param chunk retrieved chunk
   * @param score cosine similarity score
   */
  public SearchHit {
    if (chunk == null) {
      throw new InvalidDomainInputException("search hit chunk must not be null");
    }
    if (!Double.isFinite(score)) {
      throw new InvalidDomainInputException("search hit score must be finite");
    }
  }
}
