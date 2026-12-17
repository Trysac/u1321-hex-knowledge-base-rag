package io.github.trysac.hex_knowledge_base_rag.adapters.outbound.ai;

import static org.junit.jupiter.api.Assertions.assertThrows;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

/** Contract tests of the LangChain4j chat model adapter. */
class LangChain4jChatModelAdapterTest extends ChatModelPortContract {

  private static final class RecordingAdapter implements ChatModelContractAdapter {

    private final LangChain4jChatModelAdapter adapter;
    private final String[] received;

    RecordingAdapter(LangChain4jChatModelAdapter adapter, String[] received) {
      this.adapter = adapter;
      this.received = received;
    }

    @Override
    public String generate(String prompt) {
      return adapter.generate(prompt);
    }

    @Override
    public String receivedPrompt() {
      return received[0];
    }
  }

  @Override
  protected ChatModelContractAdapter adapterFor(Function<String, String> responder) {
    String[] received = new String[1];
    ChatModel langChainModel =
        new ChatModel() {
          @Override
          public ChatResponse chat(ChatRequest request) {
            throw new UnsupportedOperationException("not used by the adapter");
          }

          @Override
          public String chat(String prompt) {
            received[0] = prompt;
            return responder.apply(prompt);
          }
        };
    return new RecordingAdapter(new LangChain4jChatModelAdapter(langChainModel), received);
  }

  @Test
  void rejectsNullModel() {
    assertThrows(NullPointerException.class, () -> new LangChain4jChatModelAdapter(null));
    new LangChain4jChatModelAdapter(
        new ChatModel() {
          @Override
          public ChatResponse chat(ChatRequest request) {
            throw new UnsupportedOperationException("not used by the adapter");
          }
        });
  }
}
