package io.github.trysac.hex_knowledge_base_rag.adapters.outbound.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_knowledge_base_rag.domain.Chunk;
import io.github.trysac.hex_knowledge_base_rag.domain.ChunkId;
import io.github.trysac.hex_knowledge_base_rag.domain.DocumentId;
import io.github.trysac.hex_knowledge_base_rag.domain.EmbeddingVector;
import io.github.trysac.hex_knowledge_base_rag.domain.SearchHit;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Integration test of the pgvector adapter against a real PostgreSQL with the pgvector extension.
 * Skipped with a visible warning when Docker is not available.
 */
@Testcontainers(disabledWithoutDocker = true)
class PgVectorStoreAdapterIT {

  @Container
  private static final PostgreSQLContainer<?> POSTGRES =
      new PostgreSQLContainer<>("pgvector/pgvector:pg17");

  private static PgVectorStoreAdapter adapter() {
    PGSimpleDataSource dataSource = new PGSimpleDataSource();
    dataSource.setUrl(POSTGRES.getJdbcUrl());
    dataSource.setUser(POSTGRES.getUsername());
    dataSource.setPassword(POSTGRES.getPassword());
    return new PgVectorStoreAdapter(dataSource, 3);
  }

  @Test
  void storesSearchesAndFindsChunks() {
    PgVectorStoreAdapter adapter = adapter();
    EmbeddingVector embedding = new EmbeddingVector(List.of(0.1f, 0.2f, 0.3f));
    Chunk chunk = new Chunk(new ChunkId("it-doc#0"), new DocumentId("it-doc"), 0, "integration");
    adapter.store(chunk, embedding);
    Optional<Chunk> found = adapter.find(new ChunkId("it-doc#0"));
    assertTrue(found.isPresent());
    assertEquals("integration", found.get().text());
    List<SearchHit> hits = adapter.search(embedding, 3);
    assertEquals(1, hits.size());
    assertEquals("it-doc#0", hits.get(0).chunk().id().value());
  }
}
