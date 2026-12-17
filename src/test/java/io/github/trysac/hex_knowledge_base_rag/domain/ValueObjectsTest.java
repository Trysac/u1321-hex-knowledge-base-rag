package io.github.trysac.hex_knowledge_base_rag.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.hex_knowledge_base_rag.InvalidDomainInputException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests of the remaining domain value objects and events. */
class ValueObjectsTest {

  @Test
  void chunkIdValidatesAndTrims() {
    assertEquals("doc-01#0", new ChunkId("  doc-01#0 ").value());
    InvalidDomainInputException nullId =
        assertThrows(InvalidDomainInputException.class, () -> new ChunkId(null));
    assertEquals("chunk id must not be null", nullId.getMessage());
    InvalidDomainInputException blankId =
        assertThrows(InvalidDomainInputException.class, () -> new ChunkId("   "));
    assertEquals("chunk id must not be blank", blankId.getMessage());
    InvalidDomainInputException longId =
        assertThrows(InvalidDomainInputException.class, () -> new ChunkId("c".repeat(201)));
    assertEquals("chunk id is too long", longId.getMessage());
  }

  @Test
  void documentIdValidates() {
    assertEquals("doc", new DocumentId(" doc ").value());
    InvalidDomainInputException nullId =
        assertThrows(InvalidDomainInputException.class, () -> new DocumentId(null));
    assertEquals("document id must not be null", nullId.getMessage());
    InvalidDomainInputException blankId =
        assertThrows(InvalidDomainInputException.class, () -> new DocumentId(" "));
    assertEquals("document id must not be blank", blankId.getMessage());
    InvalidDomainInputException longId =
        assertThrows(InvalidDomainInputException.class, () -> new DocumentId("d".repeat(129)));
    assertEquals("document id is too long", longId.getMessage());
  }

  @Test
  void citationRejectsNullChunkId() {
    InvalidDomainInputException error =
        assertThrows(InvalidDomainInputException.class, () -> new Citation(null));
    assertEquals("citation chunk id must not be null", error.getMessage());
  }

  @Test
  void chunkValidatesItsFields() {
    ChunkId id = new ChunkId("doc#0");
    DocumentId documentId = new DocumentId("doc");
    InvalidDomainInputException nullId =
        assertThrows(InvalidDomainInputException.class, () -> new Chunk(null, documentId, 0, "t"));
    assertEquals("chunk id must not be null", nullId.getMessage());
    InvalidDomainInputException nullDocument =
        assertThrows(InvalidDomainInputException.class, () -> new Chunk(id, null, 0, "t"));
    assertEquals("document id must not be null", nullDocument.getMessage());
    InvalidDomainInputException negativePosition =
        assertThrows(InvalidDomainInputException.class, () -> new Chunk(id, documentId, -1, "t"));
    assertEquals("chunk position must not be negative", negativePosition.getMessage());
    InvalidDomainInputException blankText =
        assertThrows(InvalidDomainInputException.class, () -> new Chunk(id, documentId, 0, " "));
    assertEquals("chunk text must not be blank", blankText.getMessage());
    InvalidDomainInputException longText =
        assertThrows(
            InvalidDomainInputException.class, () -> new Chunk(id, documentId, 0, "t".repeat(501)));
    assertEquals("chunk text is too long", longText.getMessage());
    Chunk chunk = new Chunk(id, documentId, 2, "  text  ");
    assertEquals("text", chunk.text());
  }

  @Test
  void searchHitValidatesItsFields() {
    Chunk chunk = new Chunk(new ChunkId("doc#0"), new DocumentId("doc"), 0, "text");
    InvalidDomainInputException nullChunk =
        assertThrows(InvalidDomainInputException.class, () -> new SearchHit(null, 0.5));
    assertEquals("search hit chunk must not be null", nullChunk.getMessage());
    InvalidDomainInputException badScore =
        assertThrows(InvalidDomainInputException.class, () -> new SearchHit(chunk, Double.NaN));
    assertEquals("search hit score must be finite", badScore.getMessage());
    assertEquals(0.5, new SearchHit(chunk, 0.5).score());
  }

  @Test
  void documentIngestedValidatesItsFields() {
    DocumentId id = new DocumentId("doc");
    InvalidDomainInputException nullId =
        assertThrows(InvalidDomainInputException.class, () -> new DocumentIngested(null, 1));
    assertEquals("document id must not be null", nullId.getMessage());
    InvalidDomainInputException zeroCount =
        assertThrows(InvalidDomainInputException.class, () -> new DocumentIngested(id, 0));
    assertEquals("chunk count must be positive", zeroCount.getMessage());
    DomainEvent event = new DocumentIngested(id, 2);
    assertEquals(id, ((DocumentIngested) event).documentId());
  }

  @Test
  void ingestedDocumentValidatesItsFields() {
    Document document = new Document(new DocumentId("doc"), "Title", "content");
    List<Chunk> chunks = List.of(new Chunk(new ChunkId("doc#0"), new DocumentId("doc"), 0, "c"));
    DocumentIngested event = new DocumentIngested(new DocumentId("doc"), 1);
    InvalidDomainInputException nullDocument =
        assertThrows(
            InvalidDomainInputException.class, () -> new IngestedDocument(null, chunks, event));
    assertEquals("document must not be null", nullDocument.getMessage());
    InvalidDomainInputException nullChunks =
        assertThrows(
            InvalidDomainInputException.class, () -> new IngestedDocument(document, null, event));
    assertEquals("chunks must not be null", nullChunks.getMessage());
    InvalidDomainInputException emptyChunks =
        assertThrows(
            InvalidDomainInputException.class,
            () -> new IngestedDocument(document, List.of(), event));
    assertEquals("ingested document must have at least one chunk", emptyChunks.getMessage());
    InvalidDomainInputException nullEvent =
        assertThrows(
            InvalidDomainInputException.class, () -> new IngestedDocument(document, chunks, null));
    assertEquals("event must not be null", nullEvent.getMessage());
    List<Chunk> withNull = new ArrayList<>();
    withNull.add(null);
    InvalidDomainInputException nullChunk =
        assertThrows(
            InvalidDomainInputException.class,
            () -> new IngestedDocument(document, withNull, event));
    assertEquals("chunk must not be null", nullChunk.getMessage());
    List<Chunk> mutable = new ArrayList<>(chunks);
    IngestedDocument ingested = new IngestedDocument(document, mutable, event);
    mutable.add(null);
    assertEquals(1, ingested.chunks().size());
    assertInstanceOf(DocumentIngested.class, ingested.event());
  }
}
