package io.github.trysac.hex_knowledge_base_rag.adapters.outbound.ai;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.function.Function;
import org.junit.jupiter.api.Test;

/** Contract tests of the in-memory chat model fake. */
class InMemoryChatModelAdapterTest extends ChatModelPortContract {

  private static final class RecordingAdapter implements ChatModelContractAdapter {

    private final InMemoryChatModelAdapter adapter;
    private final String[] received;

    RecordingAdapter(InMemoryChatModelAdapter adapter, String[] received) {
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
    InMemoryChatModelAdapter adapter =
        new InMemoryChatModelAdapter(
            prompt -> {
              received[0] = prompt;
              return responder.apply(prompt);
            });
    return new RecordingAdapter(adapter, received);
  }

  @Test
  void rejectsNullResponder() {
    assertThrows(NullPointerException.class, () -> new InMemoryChatModelAdapter(null));
    new InMemoryChatModelAdapter(prompt -> "ok");
  }
}
