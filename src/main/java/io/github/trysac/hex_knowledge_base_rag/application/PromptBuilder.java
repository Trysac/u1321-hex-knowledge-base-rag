package io.github.trysac.hex_knowledge_base_rag.application;

import io.github.trysac.hex_knowledge_base_rag.InvalidApplicationInputException;
import io.github.trysac.hex_knowledge_base_rag.domain.SearchHit;
import java.util.List;

/** Builds chat prompts with explicit chunk ids for citation. */
public final class PromptBuilder {

  private PromptBuilder() {}

  /**
   * Builds a prompt with the default size limit.
   *
   * @param question question text
   * @param hits retrieved context
   * @return prompt text
   */
  public static String build(String question, List<SearchHit> hits) {
    return build(question, hits, ChatPrompts.MAX_PROMPT_LENGTH);
  }

  /**
   * Builds a prompt.
   *
   * @param question question text
   * @param hits retrieved context
   * @param maxLength maximum prompt length
   * @return prompt text
   */
  public static String build(String question, List<SearchHit> hits, int maxLength) {
    String normalizedQuestion = ChatPrompts.validateQuestion(question);
    if (hits == null || hits.isEmpty()) {
      throw new InvalidApplicationInputException("hits must not be empty");
    }
    if (maxLength < 100 || maxLength > ChatPrompts.MAX_PROMPT_LENGTH) {
      throw new IllegalArgumentException("maxLength must be between 100 and 20000");
    }
    StringBuilder builder = new StringBuilder();
    builder.append("You are a knowledge base assistant. Answer only from the context.\n");
    builder.append(
        "Cite every claim with a chunk id in double brackets, for example " + "[[doc-01#0]].\n");
    builder.append("Question: ").append(normalizedQuestion).append('\n');
    builder.append("Context:\n");
    for (SearchHit hit : hits) {
      if (hit == null) {
        throw new InvalidApplicationInputException("hit must not be null");
      }
      builder.append("- [[").append(hit.chunk().id().value()).append("]] ");
      builder.append(hit.chunk().text()).append('\n');
      if (builder.length() > maxLength) {
        throw new InvalidApplicationInputException("prompt exceeds size limit");
      }
    }
    return builder.toString();
  }
}
