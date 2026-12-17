package io.github.trysac.hex_knowledge_base_rag.application.port;

import io.github.trysac.hex_knowledge_base_rag.domain.Chunk;
import io.github.trysac.hex_knowledge_base_rag.domain.ChunkId;
import io.github.trysac.hex_knowledge_base_rag.domain.EmbeddingVector;
import io.github.trysac.hex_knowledge_base_rag.domain.SearchHit;
import java.util.List;
import java.util.Optional;

/** Outbound port for storing chunks and searching them by similarity. */
public interface VectorStorePort {

  /**
   * Stores a chunk and its embedding.
   *
   * @param chunk chunk to store
   * @param embedding chunk embedding
   */
  void store(Chunk chunk, EmbeddingVector embedding);

  /**
   * Searches for the most similar chunks.
   *
   * @param query query embedding
   * @param topK maximum number of hits
   * @return hits ordered by descending similarity
   */
  List<SearchHit> search(EmbeddingVector query, int topK);

  /**
   * Finds a stored chunk by id.
   *
   * @param id chunk id
   * @return the chunk when stored
   */
  Optional<Chunk> find(ChunkId id);
}
