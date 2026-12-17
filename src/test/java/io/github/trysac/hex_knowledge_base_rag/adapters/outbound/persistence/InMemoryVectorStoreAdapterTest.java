package io.github.trysac.hex_knowledge_base_rag.adapters.outbound.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_knowledge_base_rag.domain.Chunk;
import io.github.trysac.hex_knowledge_base_rag.domain.ChunkId;
import io.github.trysac.hex_knowledge_base_rag.domain.DocumentId;
import io.github.trysac.hex_knowledge_base_rag.domain.EmbeddingVector;
import io.github.trysac.hex_knowledge_base_rag.domain.SearchHit;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Tests of the default in-memory vector store. */
class InMemoryVectorStoreAdapterTest {

  private final InMemoryVectorStoreAdapter store = new InMemoryVectorStoreAdapter();

  private static Chunk chunk(String id, String text) {
    return new Chunk(new ChunkId(id), new DocumentId("doc"), 0, text);
  }

  private static EmbeddingVector embedding(float value) {
    return new EmbeddingVector(List.of(value));
  }

  private static EmbeddingVector embedding(float first, float second) {
    return new EmbeddingVector(List.of(first, second));
  }

  @Test
  void searchesTheTopThreeChunksByCosineSimilarity() {
    // Two dimensions so the cosine similarities are distinct: 1.0, 0.6, 0.8 and -1.0.
    store.store(chunk("doc#0", "alpha"), embedding(1.0f, 0.0f));
    store.store(chunk("doc#1", "beta"), embedding(0.6f, 0.8f));
    store.store(chunk("doc#2", "gamma"), embedding(0.8f, 0.6f));
    store.store(chunk("doc#3", "delta"), embedding(-1.0f, 0.0f));
    List<SearchHit> hits = store.search(embedding(1.0f, 0.0f), 3);
    assertEquals(3, hits.size());
    assertEquals("doc#0", hits.get(0).chunk().id().value());
    assertEquals("doc#2", hits.get(1).chunk().id().value());
    assertEquals("doc#1", hits.get(2).chunk().id().value());
    assertTrue(hits.get(0).score() >= hits.get(1).score());
    assertEquals(4, store.size());
  }

  @Test
  void findsStoredChunks() {
    store.store(chunk("doc#0", "alpha"), embedding(1.0f));
    Optional<Chunk> found = store.find(new ChunkId("doc#0"));
    assertTrue(found.isPresent());
    assertEquals("alpha", found.get().text());
    assertEquals(Optional.empty(), store.find(new ChunkId("missing#0")));
  }

  @Test
  void overwritesChunksOnReinsert() {
    store.store(chunk("doc#0", "alpha"), embedding(1.0f));
    store.store(chunk("doc#0", "beta"), embedding(1.0f));
    assertEquals(1, store.size());
    assertEquals("beta", store.find(new ChunkId("doc#0")).orElseThrow().text());
  }

  @Test
  void evictsTheOldestEntryWhenFull() {
    InMemoryVectorStoreAdapter small = new InMemoryVectorStoreAdapter(2);
    small.store(chunk("doc#0", "alpha"), embedding(1.0f));
    small.store(chunk("doc#1", "beta"), embedding(1.0f));
    small.store(chunk("doc#2", "gamma"), embedding(1.0f));
    assertEquals(2, small.size());
    assertEquals(Optional.empty(), small.find(new ChunkId("doc#0")));
  }

  @Test
  void rejectsInvalidArguments() {
    assertThrows(NullPointerException.class, () -> store.store(null, embedding(1.0f)), "chunk");
    assertThrows(
        NullPointerException.class, () -> store.store(chunk("doc#0", "t"), null), "embedding");
    assertThrows(NullPointerException.class, () -> store.search(null, 3), "query");
    IllegalArgumentException small =
        assertThrows(IllegalArgumentException.class, () -> store.search(embedding(1.0f), 0));
    assertEquals("topK must be between 1 and 100", small.getMessage());
    IllegalArgumentException big =
        assertThrows(IllegalArgumentException.class, () -> store.search(embedding(1.0f), 101));
    assertEquals("topK must be between 1 and 100", big.getMessage());
    assertThrows(NullPointerException.class, () -> store.find(null), "id");
    IllegalArgumentException zeroEntries =
        assertThrows(IllegalArgumentException.class, () -> new InMemoryVectorStoreAdapter(0));
    assertEquals("maxEntries must be positive", zeroEntries.getMessage());
  }
}
