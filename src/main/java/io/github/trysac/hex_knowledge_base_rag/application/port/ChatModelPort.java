package io.github.trysac.hex_knowledge_base_rag.application.port;

/** Outbound port for a chat model. */
@FunctionalInterface
public interface ChatModelPort {

  /**
   * Generates an answer for a prompt.
   *
   * @param prompt prompt text
   * @return generated text
   */
  String generate(String prompt);
}
