package io.github.trysac.hex_knowledge_base_rag.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.hex_knowledge_base_rag.InvalidDomainInputException;
import org.junit.jupiter.api.Test;

/** Tests of the {@link Document} aggregate. */
class DocumentTest {

  private static Document document(String id, String title, String content) {
    return new Document(new DocumentId(id), title, content);
  }

  @Test
  void ingestChunksTheDocumentAndRaisesTheEvent() {
    Document doc = document("doc-01", "Title", "e".repeat(1_200));
    IngestedDocument ingested = doc.ingest(new TextChunker());
    assertEquals(3, ingested.chunks().size());
    assertEquals(new ChunkId("doc-01#0"), ingested.chunks().get(0).id());
    assertEquals(new ChunkId("doc-01#1"), ingested.chunks().get(1).id());
    assertEquals(0, ingested.chunks().get(0).position());
    assertEquals(1, ingested.chunks().get(1).position());
    assertEquals(new DocumentIngested(new DocumentId("doc-01"), 3), ingested.event());
    assertEquals(doc, ingested.document());
  }

  @Test
  void rejectsNullChunker() {
    Document doc = document("doc-02", "Title", "content");
    InvalidDomainInputException error =
        assertThrows(InvalidDomainInputException.class, () -> doc.ingest(null));
    assertEquals("chunker must not be null", error.getMessage());
  }

  @Test
  void rejectsInvalidDocuments() {
    InvalidDomainInputException nullId =
        assertThrows(
            InvalidDomainInputException.class, () -> new Document(null, "Title", "content"));
    assertEquals("document id must not be null", nullId.getMessage());
    InvalidDomainInputException blankTitle =
        assertThrows(InvalidDomainInputException.class, () -> document("doc-03", "  ", "content"));
    assertEquals("document title must not be blank", blankTitle.getMessage());
    InvalidDomainInputException blankContent =
        assertThrows(InvalidDomainInputException.class, () -> document("doc-04", "Title", ""));
    assertEquals("document content must not be blank", blankContent.getMessage());
    InvalidDomainInputException longTitle =
        assertThrows(
            InvalidDomainInputException.class,
            () -> document("doc-05", "t".repeat(201), "content"));
    assertEquals("document title is too long", longTitle.getMessage());
    InvalidDomainInputException longContent =
        assertThrows(
            InvalidDomainInputException.class,
            () -> document("doc-06", "Title", "c".repeat(100_001)));
    assertEquals("document content is too long", longContent.getMessage());
  }

  @Test
  void trimsTitle() {
    Document doc = document("doc-07", "  Trimmed  ", "content");
    assertEquals("Trimmed", doc.title());
    assertEquals("content", doc.ingest(new TextChunker()).chunks().get(0).text());
  }
}
