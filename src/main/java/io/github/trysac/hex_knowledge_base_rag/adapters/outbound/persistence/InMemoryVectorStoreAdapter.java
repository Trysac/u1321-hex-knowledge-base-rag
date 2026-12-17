package io.github.trysac.hex_knowledge_base_rag.adapters.outbound.persistence;

import io.github.trysac.hex_knowledge_base_rag.application.port.VectorStorePort;
import io.github.trysac.hex_knowledge_base_rag.domain.Chunk;
import io.github.trysac.hex_knowledge_base_rag.domain.ChunkId;
import io.github.trysac.hex_knowledge_base_rag.domain.EmbeddingVector;
import io.github.trysac.hex_knowledge_base_rag.domain.SearchHit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** In-memory vector store and the library's default adapter. */
public final class InMemoryVectorStoreAdapter implements VectorStorePort {

  /** Default maximum number of stored chunks. */
  public static final int DEFAULT_MAX_ENTRIES = 10_000;

  private static final int MAX_TOP_K = 100;

  private final int maxEntries;
  private final LinkedHashMap<ChunkId, StoredChunk> entries = new LinkedHashMap<>();

  /** Creates a store with the default capacity. */
  public InMemoryVectorStoreAdapter() {
    this(DEFAULT_MAX_ENTRIES);
  }

  /**
   * Creates a store.
   *
   * @param maxEntries maximum number of entries before oldest-entry eviction
   */
  public InMemoryVectorStoreAdapter(int maxEntries) {
    if (maxEntries < 1) {
      throw new IllegalArgumentException("maxEntries must be positive");
    }
    this.maxEntries = maxEntries;
  }

  @Override
  public synchronized void store(Chunk chunk, EmbeddingVector embedding) {
    Objects.requireNonNull(chunk, "chunk");
    Objects.requireNonNull(embedding, "embedding");
    if (!entries.containsKey(chunk.id()) && entries.size() >= maxEntries) {
      Iterator<Map.Entry<ChunkId, StoredChunk>> iterator = entries.entrySet().iterator();
      if (iterator.hasNext()) {
        iterator.next();
        iterator.remove();
      }
    }
    entries.put(chunk.id(), new StoredChunk(chunk, embedding));
  }

  @Override
  public synchronized List<SearchHit> search(EmbeddingVector query, int topK) {
    Objects.requireNonNull(query, "query");
    if (topK < 1 || topK > MAX_TOP_K) {
      throw new IllegalArgumentException("topK must be between 1 and 100");
    }
    List<SearchHit> hits = new ArrayList<>(entries.size());
    for (StoredChunk stored : entries.values()) {
      hits.add(new SearchHit(stored.chunk(), stored.embedding().cosineSimilarity(query)));
    }
    hits.sort(Comparator.comparingDouble(SearchHit::score).reversed());
    if (hits.size() > topK) {
      return List.copyOf(hits.subList(0, topK));
    }
    return List.copyOf(hits);
  }

  @Override
  public synchronized Optional<Chunk> find(ChunkId id) {
    Objects.requireNonNull(id, "id");
    StoredChunk stored = entries.get(id);
    return stored == null ? Optional.empty() : Optional.of(stored.chunk());
  }

  /**
   * Returns the number of stored chunks.
   *
   * @return entry count
   */
  public synchronized int size() {
    return entries.size();
  }

  private record StoredChunk(Chunk chunk, EmbeddingVector embedding) {}
}
