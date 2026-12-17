package io.github.trysac.hex_knowledge_base_rag.adapters.outbound.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_knowledge_base_rag.domain.Document;
import io.github.trysac.hex_knowledge_base_rag.domain.DocumentId;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Tests of the in-memory document repository. */
class InMemoryDocumentRepositoryTest {

  private final InMemoryDocumentRepository repository = new InMemoryDocumentRepository();

  private static Document document(String id) {
    return new Document(new DocumentId(id), "Title " + id, "content " + id);
  }

  @Test
  void savesAndFindsDocuments() {
    repository.save(document("doc-01"));
    Optional<Document> found = repository.find(new DocumentId("doc-01"));
    assertTrue(found.isPresent());
    assertEquals("Title doc-01", found.get().title());
    assertEquals(1, repository.size());
    assertEquals(Optional.empty(), repository.find(new DocumentId("missing")));
  }

  @Test
  void overwritesDocumentsOnReinsert() {
    repository.save(document("doc-01"));
    repository.save(new Document(new DocumentId("doc-01"), "New title", "content"));
    assertEquals(1, repository.size());
    assertEquals("New title", repository.find(new DocumentId("doc-01")).orElseThrow().title());
  }

  @Test
  void evictsTheOldestEntryWhenFull() {
    InMemoryDocumentRepository small = new InMemoryDocumentRepository(2);
    small.save(document("doc-01"));
    small.save(document("doc-02"));
    small.save(document("doc-03"));
    assertEquals(2, small.size());
    assertEquals(Optional.empty(), small.find(new DocumentId("doc-01")));
    assertTrue(small.find(new DocumentId("doc-03")).isPresent());
  }

  @Test
  void rejectsInvalidArguments() {
    assertThrows(NullPointerException.class, () -> repository.save(null), "document");
    assertThrows(NullPointerException.class, () -> repository.find(null), "id");
    IllegalArgumentException zero =
        assertThrows(IllegalArgumentException.class, () -> new InMemoryDocumentRepository(0));
    assertEquals("maxEntries must be positive", zero.getMessage());
  }
}
