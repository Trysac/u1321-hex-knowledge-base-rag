package io.github.trysac.hex_knowledge_base_rag;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** Tests of the exception hierarchy and its stable codes. */
class KnowledgeBaseExceptionTest {

  @Test
  void carriesCodeAndMessage() {
    KnowledgeBaseException error = new KnowledgeBaseException("SOME_CODE", "some message");
    assertEquals("SOME_CODE", error.getCode());
    assertEquals("some message", error.getMessage());
    IllegalArgumentException blankCode =
        assertThrows(IllegalArgumentException.class, () -> new KnowledgeBaseException(" ", "m"));
    assertEquals("code must not be blank", blankCode.getMessage());
    IllegalArgumentException longCode =
        assertThrows(
            IllegalArgumentException.class, () -> new KnowledgeBaseException("c".repeat(65), "m"));
    assertEquals("code is too long", longCode.getMessage());
    assertThrows(NullPointerException.class, () -> new KnowledgeBaseException(null, "m"));
    assertThrows(NullPointerException.class, () -> new KnowledgeBaseException("C", null));
    IllegalArgumentException blankMessage =
        assertThrows(IllegalArgumentException.class, () -> new KnowledgeBaseException("C", " "));
    assertEquals("message must not be blank", blankMessage.getMessage());
    IllegalArgumentException longMessage =
        assertThrows(
            IllegalArgumentException.class, () -> new KnowledgeBaseException("C", "m".repeat(201)));
    assertEquals("message is too long", longMessage.getMessage());
  }

  @Test
  void carriesACause() {
    IllegalStateException cause = new IllegalStateException("boom");
    KnowledgeBaseException error = new KnowledgeBaseException("SOME_CODE", "some message", cause);
    assertEquals(cause, error.getCause());
    assertEquals("SOME_CODE", error.getCode());
  }

  @Test
  void specificExceptionsUseStableCodes() {
    assertEquals("BLANK_INPUT", new BlankInputException().getCode());
    assertEquals("input is blank", new BlankInputException().getMessage());
    assertEquals("CHAT_MODEL_ERROR", new ChatModelException("bad model").getCode());
    assertEquals(
        "CHAT_MODEL_ERROR",
        new ChatModelException("bad model", new IllegalStateException("x")).getCode());
    assertEquals(
        "INVALID_APPLICATION_INPUT", new InvalidApplicationInputException("bad input").getCode());
    assertEquals("INVALID_DOMAIN_INPUT", new InvalidDomainInputException("bad value").getCode());
    assertEquals("NO_RELEVANT_CONTEXT", new NoRelevantContextException("nothing").getCode());
    assertEquals(
        "PERSISTENCE_ERROR",
        new PersistenceException("db down", new IllegalStateException("x")).getCode());
    assertEquals("UNCITED_ANSWER", new UncitedAnswerException("no citation").getCode());
    KnowledgeBaseException asBase = new UncitedAnswerException("no citation");
    assertEquals("UNCITED_ANSWER", asBase.getCode());
    assertEquals("no citation", asBase.getMessage());
    assertNull(new KnowledgeBaseException("C", "m").getCause());
  }
}
