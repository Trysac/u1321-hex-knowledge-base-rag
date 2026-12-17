package io.github.trysac.hex_knowledge_base_rag.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.hex_knowledge_base_rag.InvalidApplicationInputException;
import io.github.trysac.hex_knowledge_base_rag.application.TestFakes.FakeDocumentRepository;
import io.github.trysac.hex_knowledge_base_rag.application.TestFakes.FakeEmbedding;
import io.github.trysac.hex_knowledge_base_rag.application.TestFakes.FakeVectorStore;
import io.github.trysac.hex_knowledge_base_rag.domain.Document;
import io.github.trysac.hex_knowledge_base_rag.domain.DocumentId;
import io.github.trysac.hex_knowledge_base_rag.domain.EmbeddingVector;
import io.github.trysac.hex_knowledge_base_rag.domain.TextChunker;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests of the {@link IngestDocument} use case with hand-written fakes. */
class IngestDocumentTest {

  private final FakeEmbedding embedding = new FakeEmbedding();
  private final FakeVectorStore store = new FakeVectorStore();
  private final FakeDocumentRepository repository = new FakeDocumentRepository();

  private IngestDocument useCase() {
    return new IngestDocument(embedding, store, repository);
  }

  @Test
  void ingestsChunksAndStoresThem() {
    embedding.next = new EmbeddingVector(List.of(1.0f));
    Document document = new Document(new DocumentId("doc-01"), "Title", "content");
    IngestResult result = useCase().ingest(document);
    assertEquals(new DocumentId("doc-01"), result.documentId());
    assertEquals(1, result.chunkCount());
    assertEquals(1, store.stored.size());
    assertEquals(document, repository.documents.get(new DocumentId("doc-01")));
    assertEquals(1, embedding.calls);
  }

  @Test
  void rejectsNullDocument() {
    InvalidApplicationInputException error =
        assertThrows(InvalidApplicationInputException.class, () -> useCase().ingest(null));
    assertEquals("document must not be null", error.getMessage());
  }

  @Test
  void rejectsNullEmbedding() {
    embedding.next = null;
    Document document = new Document(new DocumentId("doc-02"), "Title", "content");
    InvalidApplicationInputException error =
        assertThrows(InvalidApplicationInputException.class, () -> useCase().ingest(document));
    assertEquals("embedding port returned null", error.getMessage());
  }

  @Test
  void rejectsNullPorts() {
    assertThrows(
        NullPointerException.class,
        () -> new IngestDocument(null, store, repository),
        "embeddingPort");
    assertThrows(
        NullPointerException.class,
        () -> new IngestDocument(embedding, null, repository),
        "vectorStorePort");
    assertThrows(
        NullPointerException.class,
        () -> new IngestDocument(embedding, store, null),
        "documentRepository");
    assertThrows(
        NullPointerException.class,
        () -> new IngestDocument(embedding, store, repository, null),
        "chunker");
  }

  @Test
  void usesTheProvidedChunker() {
    embedding.next = new EmbeddingVector(List.of(1.0f));
    Document document = new Document(new DocumentId("doc-03"), "Title", "a".repeat(1_200));
    IngestResult result =
        new IngestDocument(embedding, store, repository, new TextChunker()).ingest(document);
    assertEquals(3, result.chunkCount());
    assertEquals(3, store.stored.size());
  }
}
