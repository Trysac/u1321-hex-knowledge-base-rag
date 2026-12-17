package io.github.trysac.hex_knowledge_base_rag.adapters.outbound.ai;

import dev.langchain4j.model.chat.ChatModel;
import io.github.trysac.hex_knowledge_base_rag.ChatModelException;
import io.github.trysac.hex_knowledge_base_rag.application.ChatPrompts;
import io.github.trysac.hex_knowledge_base_rag.application.port.ChatModelPort;
import java.util.Objects;

/** Chat model adapter for LangChain4j models. */
public final class LangChain4jChatModelAdapter implements ChatModelPort {

  private final ChatModel chatModel;

  /**
   * Creates the adapter.
   *
   * @param chatModel LangChain4j chat model
   */
  public LangChain4jChatModelAdapter(ChatModel chatModel) {
    this.chatModel = Objects.requireNonNull(chatModel, "chatModel");
  }

  @Override
  public String generate(String prompt) {
    String validPrompt = ChatPrompts.validatePrompt(prompt);
    String answer;
    try {
      answer = chatModel.chat(validPrompt);
    } catch (RuntimeException error) {
      throw new ChatModelException("chat model failed", error);
    }
    return ChatPrompts.validateAnswer(answer);
  }
}
