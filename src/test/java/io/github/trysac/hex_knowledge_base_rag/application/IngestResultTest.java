package io.github.trysac.hex_knowledge_base_rag.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.hex_knowledge_base_rag.InvalidApplicationInputException;
import io.github.trysac.hex_knowledge_base_rag.domain.DocumentId;
import io.github.trysac.hex_knowledge_base_rag.domain.DocumentIngested;
import org.junit.jupiter.api.Test;

/** Tests of {@link IngestResult}. */
class IngestResultTest {

  private static IngestResult result(String id, int chunkCount, DocumentIngested event) {
    return new IngestResult(new DocumentId(id), chunkCount, event);
  }

  @Test
  void createsAValidResult() {
    DocumentIngested event = new DocumentIngested(new DocumentId("doc"), 1);
    IngestResult result = result("doc", 1, event);
    assertEquals(new DocumentId("doc"), result.documentId());
    assertEquals(1, result.chunkCount());
    assertEquals(event, result.event());
  }

  @Test
  void rejectsInvalidResults() {
    DocumentIngested event = new DocumentIngested(new DocumentId("doc"), 1);
    InvalidApplicationInputException nullId =
        assertThrows(
            InvalidApplicationInputException.class, () -> new IngestResult(null, 1, event));
    assertEquals("document id must not be null", nullId.getMessage());
    InvalidApplicationInputException zeroCount =
        assertThrows(InvalidApplicationInputException.class, () -> result("doc", 0, event));
    assertEquals("chunk count must be positive", zeroCount.getMessage());
    InvalidApplicationInputException nullEvent =
        assertThrows(InvalidApplicationInputException.class, () -> result("doc", 1, null));
    assertEquals("event must not be null", nullEvent.getMessage());
  }
}
