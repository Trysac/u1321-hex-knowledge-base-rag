package io.github.trysac.hex_knowledge_base_rag.adapters.outbound.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_knowledge_base_rag.PersistenceException;
import io.github.trysac.hex_knowledge_base_rag.domain.Chunk;
import io.github.trysac.hex_knowledge_base_rag.domain.ChunkId;
import io.github.trysac.hex_knowledge_base_rag.domain.DocumentId;
import io.github.trysac.hex_knowledge_base_rag.domain.EmbeddingVector;
import io.github.trysac.hex_knowledge_base_rag.domain.SearchHit;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Unit tests of the pgvector adapter against a hand-written fake JDBC data source. */
class PgVectorStoreAdapterTest {

  private static final int DIMENSION = 3;

  private final FakeJdbcDatabase database = new FakeJdbcDatabase();
  private final PgVectorStoreAdapter adapter = new PgVectorStoreAdapter(database, DIMENSION);

  private static Chunk chunk(String id) {
    return new Chunk(new ChunkId(id), new DocumentId("doc"), 0, "chunk text");
  }

  private static EmbeddingVector embedding() {
    return new EmbeddingVector(List.of(0.1f, 0.2f, 0.3f));
  }

  @Test
  void storesAndFindsAChunk() {
    adapter.store(chunk("doc#0"), embedding());
    assertEquals(1, database.rows().size());
    assertEquals("doc#0", database.rows().get(0).get("id"));
    assertEquals("[0.1,0.2,0.3]", database.rows().get(0).get("embedding"));
    Optional<Chunk> found = adapter.find(new ChunkId("doc#0"));
    assertTrue(found.isPresent());
    assertEquals("doc#0", found.get().id().value());
    assertEquals("chunk text", found.get().text());
    assertEquals(Optional.empty(), adapter.find(new ChunkId("missing#0")));
  }

  @Test
  void searchesChunksBySimilarity() {
    adapter.store(chunk("doc#0"), embedding());
    List<SearchHit> hits = adapter.search(embedding(), 3);
    assertEquals(1, hits.size());
    assertEquals(0.75, hits.get(0).score(), 1e-9);
    assertEquals("doc#0", hits.get(0).chunk().id().value());
  }

  @Test
  void rejectsInvalidDimensions() {
    IllegalArgumentException zero =
        assertThrows(IllegalArgumentException.class, () -> new PgVectorStoreAdapter(database, 0));
    assertEquals("dimension must be between 1 and 4096", zero.getMessage());
    IllegalArgumentException tooBig =
        assertThrows(
            IllegalArgumentException.class, () -> new PgVectorStoreAdapter(database, 4097));
    assertEquals("dimension must be between 1 and 4096", tooBig.getMessage());
    IllegalArgumentException mismatch =
        assertThrows(
            IllegalArgumentException.class,
            () -> adapter.store(chunk("doc#1"), new EmbeddingVector(List.of(1.0f))));
    assertEquals("embedding dimension mismatch", mismatch.getMessage());
    assertThrows(
        IllegalArgumentException.class,
        () -> adapter.search(new EmbeddingVector(List.of(1.0f)), 3),
        "search dimension mismatch");
  }

  @Test
  void rejectsInvalidArguments() {
    assertThrows(NullPointerException.class, () -> adapter.store(null, embedding()), "chunk");
    assertThrows(
        NullPointerException.class, () -> adapter.store(chunk("doc#2"), null), "embedding");
    assertThrows(NullPointerException.class, () -> adapter.search(null, 3), "query");
    IllegalArgumentException smallTopK =
        assertThrows(IllegalArgumentException.class, () -> adapter.search(embedding(), 0));
    assertEquals("topK must be between 1 and 100", smallTopK.getMessage());
    IllegalArgumentException bigTopK =
        assertThrows(IllegalArgumentException.class, () -> adapter.search(embedding(), 101));
    assertEquals("topK must be between 1 and 100", bigTopK.getMessage());
    assertThrows(NullPointerException.class, () -> adapter.find(null), "id");
  }

  @Test
  void wrapsSqlFailures() {
    database.failConnections();
    PersistenceException store =
        assertThrows(PersistenceException.class, () -> adapter.store(chunk("doc#3"), embedding()));
    assertEquals("could not store chunk", store.getMessage());
    PersistenceException search =
        assertThrows(PersistenceException.class, () -> adapter.search(embedding(), 3));
    assertEquals("could not search chunks", search.getMessage());
    PersistenceException find =
        assertThrows(PersistenceException.class, () -> adapter.find(new ChunkId("doc#3")));
    assertEquals("could not find chunk", find.getMessage());
  }

  @Test
  void rejectsNullDataSource() {
    assertThrows(NullPointerException.class, () -> new PgVectorStoreAdapter(null, DIMENSION));
  }
}
