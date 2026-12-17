package io.github.trysac.hex_knowledge_base_rag.adapters.outbound.ai;

import io.github.trysac.hex_knowledge_base_rag.ChatModelException;
import io.github.trysac.hex_knowledge_base_rag.application.ChatPrompts;
import io.github.trysac.hex_knowledge_base_rag.application.port.ChatModelPort;
import java.util.Objects;
import java.util.function.Function;

/** In-memory chat model adapter backed by a responder function. */
public final class InMemoryChatModelAdapter implements ChatModelPort {

  private final Function<String, String> responder;

  /**
   * Creates the adapter.
   *
   * @param responder function from prompt to answer
   */
  public InMemoryChatModelAdapter(Function<String, String> responder) {
    this.responder = Objects.requireNonNull(responder, "responder");
  }

  @Override
  public String generate(String prompt) {
    String validPrompt = ChatPrompts.validatePrompt(prompt);
    String answer;
    try {
      answer = responder.apply(validPrompt);
    } catch (RuntimeException error) {
      throw new ChatModelException("chat model failed", error);
    }
    return ChatPrompts.validateAnswer(answer);
  }
}
