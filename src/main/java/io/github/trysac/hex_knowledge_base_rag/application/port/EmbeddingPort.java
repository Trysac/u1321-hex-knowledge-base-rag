package io.github.trysac.hex_knowledge_base_rag.application.port;

import io.github.trysac.hex_knowledge_base_rag.domain.EmbeddingVector;

/** Outbound port for text embeddings. */
@FunctionalInterface
public interface EmbeddingPort {

  /**
   * Embeds text into a vector.
   *
   * @param text text to embed
   * @return embedding vector
   */
  EmbeddingVector embed(String text);
}
