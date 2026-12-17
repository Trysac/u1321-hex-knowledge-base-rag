package io.github.trysac.hex_knowledge_base_rag.application;

import io.github.trysac.hex_knowledge_base_rag.ChatModelException;
import io.github.trysac.hex_knowledge_base_rag.InvalidApplicationInputException;

/** Validation helpers for prompts, questions and model answers. */
public final class ChatPrompts {

  /** Maximum question length in characters. */
  public static final int MAX_QUESTION_LENGTH = 2_000;

  /** Maximum prompt length in characters. */
  public static final int MAX_PROMPT_LENGTH = 20_000;

  /** Maximum model answer length in characters. */
  public static final int MAX_ANSWER_LENGTH = 20_000;

  private ChatPrompts() {}

  /**
   * Validates and trims a question.
   *
   * @param question question text
   * @return trimmed question
   */
  public static String validateQuestion(String question) {
    if (question == null) {
      throw new InvalidApplicationInputException("question must not be null");
    }
    String trimmed = question.strip();
    if (trimmed.isEmpty()) {
      throw new InvalidApplicationInputException("question must not be blank");
    }
    if (trimmed.length() > MAX_QUESTION_LENGTH) {
      throw new InvalidApplicationInputException("question is too long");
    }
    return trimmed;
  }

  /**
   * Validates and trims a prompt.
   *
   * @param prompt prompt text
   * @return trimmed prompt
   */
  public static String validatePrompt(String prompt) {
    if (prompt == null) {
      throw new InvalidApplicationInputException("prompt must not be null");
    }
    String trimmed = prompt.strip();
    if (trimmed.isEmpty()) {
      throw new InvalidApplicationInputException("prompt must not be blank");
    }
    if (trimmed.length() > MAX_PROMPT_LENGTH) {
      throw new InvalidApplicationInputException("prompt is too long");
    }
    return trimmed;
  }

  /**
   * Validates a model answer.
   *
   * @param answer generated answer
   * @return the answer when valid
   */
  public static String validateAnswer(String answer) {
    if (answer == null) {
      throw new ChatModelException("chat model returned no text");
    }
    String trimmed = answer.strip();
    if (trimmed.isEmpty()) {
      throw new ChatModelException("chat model returned no text");
    }
    if (trimmed.length() > MAX_ANSWER_LENGTH) {
      throw new ChatModelException("chat model returned too much text");
    }
    return trimmed;
  }
}
