package io.github.trysac.hex_knowledge_base_rag.adapters.inbound.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.hex_knowledge_base_rag.InvalidApplicationInputException;
import io.github.trysac.hex_knowledge_base_rag.application.AskQuestion;
import io.github.trysac.hex_knowledge_base_rag.application.IngestDocument;
import io.github.trysac.hex_knowledge_base_rag.application.IngestResult;
import io.github.trysac.hex_knowledge_base_rag.domain.Document;
import io.github.trysac.hex_knowledge_base_rag.domain.DocumentId;
import org.junit.jupiter.api.Test;

/** Tests of the inbound console adapter. */
class KnowledgeBaseConsoleAdapterTest {

  private final IngestDocument ingest =
      new IngestDocument(
          text ->
              new io.github.trysac.hex_knowledge_base_rag.domain.EmbeddingVector(
                  java.util.List.of(1.0f)),
          new io.github.trysac.hex_knowledge_base_rag.adapters.outbound.persistence
              .InMemoryVectorStoreAdapter(),
          new io.github.trysac.hex_knowledge_base_rag.adapters.outbound.persistence
              .InMemoryDocumentRepository());
  private final AskQuestion ask =
      new AskQuestion(
          text ->
              new io.github.trysac.hex_knowledge_base_rag.domain.EmbeddingVector(
                  java.util.List.of(1.0f)),
          new io.github.trysac.hex_knowledge_base_rag.adapters.outbound.persistence
              .InMemoryVectorStoreAdapter(),
          prompt -> "answer [[doc#0]]");
  private final KnowledgeBaseConsoleAdapter adapter = new KnowledgeBaseConsoleAdapter(ingest, ask);

  @Test
  void delegatesIngestion() {
    Document document = new Document(new DocumentId("doc"), "Title", "content");
    IngestResult result = adapter.ingest(document);
    assertEquals(new DocumentId("doc"), result.documentId());
    InvalidApplicationInputException error =
        assertThrows(InvalidApplicationInputException.class, () -> adapter.ingest(null));
    assertEquals("document must not be null", error.getMessage());
  }

  @Test
  void delegatesQuestions() {
    InvalidApplicationInputException error =
        assertThrows(InvalidApplicationInputException.class, () -> adapter.ask("  "));
    assertEquals("question must not be blank", error.getMessage());
  }

  @Test
  void rejectsNullUseCases() {
    assertThrows(NullPointerException.class, () -> new KnowledgeBaseConsoleAdapter(null, ask));
    assertThrows(NullPointerException.class, () -> new KnowledgeBaseConsoleAdapter(ingest, null));
  }
}
