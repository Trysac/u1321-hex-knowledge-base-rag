package io.github.trysac.hex_knowledge_base_rag.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.hex_knowledge_base_rag.ChatModelException;
import io.github.trysac.hex_knowledge_base_rag.InvalidApplicationInputException;
import org.junit.jupiter.api.Test;

/** Tests of {@link ChatPrompts}. */
class ChatPromptsTest {

  @Test
  void validateQuestionTrimsAndChecksBounds() {
    assertEquals("what is RAG?", ChatPrompts.validateQuestion("  what is RAG?  "));
    InvalidApplicationInputException nullQuestion =
        assertThrows(
            InvalidApplicationInputException.class, () -> ChatPrompts.validateQuestion(null));
    assertEquals("question must not be null", nullQuestion.getMessage());
    InvalidApplicationInputException blank =
        assertThrows(
            InvalidApplicationInputException.class, () -> ChatPrompts.validateQuestion("  "));
    assertEquals("question must not be blank", blank.getMessage());
    InvalidApplicationInputException tooLong =
        assertThrows(
            InvalidApplicationInputException.class,
            () -> ChatPrompts.validateQuestion("q".repeat(ChatPrompts.MAX_QUESTION_LENGTH + 1)));
    assertEquals("question is too long", tooLong.getMessage());
  }

  @Test
  void validatePromptTrimsAndChecksBounds() {
    assertEquals("prompt", ChatPrompts.validatePrompt("  prompt  "));
    InvalidApplicationInputException nullPrompt =
        assertThrows(
            InvalidApplicationInputException.class, () -> ChatPrompts.validatePrompt(null));
    assertEquals("prompt must not be null", nullPrompt.getMessage());
    InvalidApplicationInputException blank =
        assertThrows(
            InvalidApplicationInputException.class, () -> ChatPrompts.validatePrompt("\t"));
    assertEquals("prompt must not be blank", blank.getMessage());
    InvalidApplicationInputException tooLong =
        assertThrows(
            InvalidApplicationInputException.class,
            () -> ChatPrompts.validatePrompt("p".repeat(ChatPrompts.MAX_PROMPT_LENGTH + 1)));
    assertEquals("prompt is too long", tooLong.getMessage());
  }

  @Test
  void validateAnswerTrimsAndChecksBounds() {
    assertEquals("answer", ChatPrompts.validateAnswer(" answer "));
    ChatModelException nullAnswer =
        assertThrows(ChatModelException.class, () -> ChatPrompts.validateAnswer(null));
    assertEquals("chat model returned no text", nullAnswer.getMessage());
    ChatModelException blank =
        assertThrows(ChatModelException.class, () -> ChatPrompts.validateAnswer(" "));
    assertEquals("chat model returned no text", blank.getMessage());
    ChatModelException tooLong =
        assertThrows(
            ChatModelException.class,
            () -> ChatPrompts.validateAnswer("a".repeat(ChatPrompts.MAX_ANSWER_LENGTH + 1)));
    assertEquals("chat model returned too much text", tooLong.getMessage());
  }
}
