package io.github.trysac.hex_knowledge_base_rag.bootstrap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_knowledge_base_rag.InvalidApplicationInputException;
import io.github.trysac.hex_knowledge_base_rag.UncitedAnswerException;
import io.github.trysac.hex_knowledge_base_rag.domain.Answer;
import io.github.trysac.hex_knowledge_base_rag.domain.Document;
import io.github.trysac.hex_knowledge_base_rag.domain.DocumentId;
import org.junit.jupiter.api.Test;

/** Tests of the default in-memory wiring. */
class KnowledgeBaseBootstrapTest {

  private static final class CitingResponder {

    static String answer(String prompt) {
      return "The knowledge base stores chunks. [[doc-01#0]]";
    }
  }

  private static final java.util.function.Function<String, String> CITING = CitingResponder::answer;

  @Test
  void ingestsAndAnswersInMemory() {
    KnowledgeBaseBootstrap bootstrap = KnowledgeBaseBootstrap.inMemory(CITING);
    Document document =
        new Document(new DocumentId("doc-01"), "Title", "The knowledge base stores chunks.");
    assertEquals(new DocumentId("doc-01"), bootstrap.ingest(document).documentId());
    Answer answer = bootstrap.ask("what does the knowledge base store?");
    assertTrue(
        answer.cites(new io.github.trysac.hex_knowledge_base_rag.domain.ChunkId("doc-01#0")));
    assertEquals(1, answer.citations().size());
  }

  @Test
  void rejectsInvalidInput() {
    KnowledgeBaseBootstrap bootstrap = KnowledgeBaseBootstrap.inMemory(CITING);
    InvalidApplicationInputException nullDocument =
        assertThrows(InvalidApplicationInputException.class, () -> bootstrap.ingest(null));
    assertEquals("document must not be null", nullDocument.getMessage());
    InvalidApplicationInputException blankQuestion =
        assertThrows(InvalidApplicationInputException.class, () -> bootstrap.ask(" "));
    assertEquals("question must not be blank", blankQuestion.getMessage());
    assertThrows(
        NullPointerException.class, () -> KnowledgeBaseBootstrap.inMemory(null), "chatResponder");
  }

  @Test
  void rejectsUncitedAnswers() {
    KnowledgeBaseBootstrap bootstrap =
        KnowledgeBaseBootstrap.inMemory(prompt -> "No citations here.");
    bootstrap.ingest(new Document(new DocumentId("doc-02"), "Title", "content"));
    assertThrows(UncitedAnswerException.class, () -> bootstrap.ask("what?"));
  }
}
