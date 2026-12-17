package io.github.trysac.hex_knowledge_base_rag.domain;

/**
 * Value object identifying a stored chunk.
 *
 * @param value chunk id text
 */
public record ChunkId(String value) {

  /**
   * Creates and validates a chunk id.
   *
   * @param value chunk id text
   */
  public ChunkId {
    value = DomainValidation.requireTrimmedNonBlank(value, "chunk id", 200);
  }
}
