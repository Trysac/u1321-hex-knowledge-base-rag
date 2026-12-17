package io.github.trysac.hex_knowledge_base_rag.adapters.outbound.persistence;

import io.github.trysac.hex_knowledge_base_rag.PersistenceException;
import io.github.trysac.hex_knowledge_base_rag.application.port.VectorStorePort;
import io.github.trysac.hex_knowledge_base_rag.domain.Chunk;
import io.github.trysac.hex_knowledge_base_rag.domain.ChunkId;
import io.github.trysac.hex_knowledge_base_rag.domain.DocumentId;
import io.github.trysac.hex_knowledge_base_rag.domain.EmbeddingVector;
import io.github.trysac.hex_knowledge_base_rag.domain.SearchHit;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javax.sql.DataSource;

/** PostgreSQL pgvector vector-store adapter. */
public final class PgVectorStoreAdapter implements VectorStorePort {

  private static final int MAX_DIMENSION = 4096;
  private static final int MAX_TOP_K = 100;

  private final DataSource dataSource;
  private final int dimension;
  private volatile boolean schemaReady;

  /**
   * Creates the adapter.
   *
   * @param dataSource PostgreSQL data source
   * @param dimension embedding dimension
   */
  public PgVectorStoreAdapter(DataSource dataSource, int dimension) {
    this.dataSource = Objects.requireNonNull(dataSource, "dataSource");
    if (dimension < 1 || dimension > MAX_DIMENSION) {
      throw new IllegalArgumentException("dimension must be between 1 and 4096");
    }
    this.dimension = dimension;
  }

  @Override
  public void store(Chunk chunk, EmbeddingVector embedding) {
    Objects.requireNonNull(chunk, "chunk");
    Objects.requireNonNull(embedding, "embedding");
    requireDimension(embedding);
    String sql =
        "INSERT INTO kb_chunks (id, document_id, position, text, embedding) "
            + "VALUES (?, ?, ?, ?, ?::vector) "
            + "ON CONFLICT (id) DO UPDATE SET document_id = EXCLUDED.document_id, "
            + "position = EXCLUDED.position, text = EXCLUDED.text, "
            + "embedding = EXCLUDED.embedding";
    try (Connection connection = dataSource.getConnection()) {
      ensureSchema(connection);
      try (PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setString(1, chunk.id().value());
        statement.setString(2, chunk.documentId().value());
        statement.setInt(3, chunk.position());
        statement.setString(4, chunk.text());
        statement.setString(5, toVectorLiteral(embedding));
        statement.executeUpdate();
      }
    } catch (SQLException error) {
      throw new PersistenceException("could not store chunk", error);
    }
  }

  @Override
  public List<SearchHit> search(EmbeddingVector query, int topK) {
    Objects.requireNonNull(query, "query");
    requireDimension(query);
    if (topK < 1 || topK > MAX_TOP_K) {
      throw new IllegalArgumentException("topK must be between 1 and 100");
    }
    String sql =
        "SELECT id, document_id, position, text, "
            + "1 - (embedding <=> ?::vector) AS score "
            + "FROM kb_chunks ORDER BY embedding <=> ?::vector LIMIT ?";
    try (Connection connection = dataSource.getConnection()) {
      ensureSchema(connection);
      try (PreparedStatement statement = connection.prepareStatement(sql)) {
        String literal = toVectorLiteral(query);
        statement.setString(1, literal);
        statement.setString(2, literal);
        statement.setInt(3, topK);
        try (ResultSet resultSet = statement.executeQuery()) {
          List<SearchHit> hits = new ArrayList<>();
          while (resultSet.next()) {
            hits.add(new SearchHit(readChunk(resultSet), resultSet.getDouble("score")));
          }
          return List.copyOf(hits);
        }
      }
    } catch (SQLException error) {
      throw new PersistenceException("could not search chunks", error);
    }
  }

  @Override
  public Optional<Chunk> find(ChunkId id) {
    Objects.requireNonNull(id, "id");
    String sql = "SELECT id, document_id, position, text FROM kb_chunks WHERE id = ?";
    try (Connection connection = dataSource.getConnection()) {
      ensureSchema(connection);
      try (PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setString(1, id.value());
        try (ResultSet resultSet = statement.executeQuery()) {
          if (resultSet.next()) {
            return Optional.of(readChunk(resultSet));
          }
          return Optional.empty();
        }
      }
    } catch (SQLException error) {
      throw new PersistenceException("could not find chunk", error);
    }
  }

  private void requireDimension(EmbeddingVector embedding) {
    if (embedding.dimension() != dimension) {
      throw new IllegalArgumentException("embedding dimension mismatch");
    }
  }

  private synchronized void ensureSchema(Connection connection) throws SQLException {
    if (schemaReady) {
      return;
    }
    try (var statement = connection.createStatement()) {
      statement.execute("CREATE EXTENSION IF NOT EXISTS vector");
      statement.execute(
          "CREATE TABLE IF NOT EXISTS kb_chunks ("
              + "id text PRIMARY KEY, "
              + "document_id text NOT NULL, "
              + "position integer NOT NULL, "
              + "text text NOT NULL, "
              + "embedding vector("
              + dimension
              + ") NOT NULL)");
      statement.execute(
          "CREATE INDEX IF NOT EXISTS kb_chunks_embedding_idx "
              + "ON kb_chunks USING hnsw (embedding vector_cosine_ops)");
    }
    schemaReady = true;
  }

  private static Chunk readChunk(ResultSet resultSet) throws SQLException {
    return new Chunk(
        new ChunkId(resultSet.getString("id")),
        new DocumentId(resultSet.getString("document_id")),
        resultSet.getInt("position"),
        resultSet.getString("text"));
  }

  private static String toVectorLiteral(EmbeddingVector embedding) {
    StringBuilder builder = new StringBuilder("[");
    for (int index = 0; index < embedding.dimension(); index++) {
      if (index > 0) {
        builder.append(',');
      }
      builder.append(Float.toString(embedding.values().get(index)));
    }
    return builder.append(']').toString();
  }
}
