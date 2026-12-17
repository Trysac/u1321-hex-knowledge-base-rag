package io.github.trysac.hex_knowledge_base_rag.adapters.outbound.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.hex_knowledge_base_rag.ChatModelException;
import io.github.trysac.hex_knowledge_base_rag.InvalidApplicationInputException;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

/**
 * Contract tests that every {@code ChatModelPort} adapter must pass. Both the LangChain4j adapter
 * and the in-memory fake run these tests.
 */
abstract class ChatModelPortContract {

  /** Builds the adapter under test around a responder function. */
  protected abstract ChatModelContractAdapter adapterFor(Function<String, String> responder);

  /** Minimal handle over the port so subclasses stay independent of the port type. */
  protected interface ChatModelContractAdapter {

    /** Generates an answer for a prompt. */
    String generate(String prompt);

    /** Returns the prompt the responder received. */
    String receivedPrompt();
  }

  @Test
  void generatesATrimmedAnswer() {
    ChatModelContractAdapter adapter = adapterFor(prompt -> "  the answer  ");
    assertEquals("the answer", adapter.generate("any prompt"));
  }

  @Test
  void passesTheTrimmedPromptToTheModel() {
    ChatModelContractAdapter adapter = adapterFor(prompt -> "answer");
    adapter.generate("  the prompt  ");
    assertEquals("the prompt", adapter.receivedPrompt());
  }

  @Test
  void rejectsInvalidPrompts() {
    ChatModelContractAdapter adapter = adapterFor(prompt -> "answer");
    InvalidApplicationInputException nullPrompt =
        assertThrows(InvalidApplicationInputException.class, () -> adapter.generate(null));
    assertEquals("prompt must not be null", nullPrompt.getMessage());
    InvalidApplicationInputException blankPrompt =
        assertThrows(InvalidApplicationInputException.class, () -> adapter.generate("  "));
    assertEquals("prompt must not be blank", blankPrompt.getMessage());
  }

  @Test
  void rejectsInvalidAnswers() {
    ChatModelContractAdapter nullAnswer = adapterFor(prompt -> null);
    ChatModelException nullError =
        assertThrows(ChatModelException.class, () -> nullAnswer.generate("prompt"));
    assertEquals("chat model returned no text", nullError.getMessage());
    ChatModelContractAdapter blankAnswer = adapterFor(prompt -> "   ");
    ChatModelException blankError =
        assertThrows(ChatModelException.class, () -> blankAnswer.generate("prompt"));
    assertEquals("chat model returned no text", blankError.getMessage());
  }

  @Test
  void wrapsModelFailures() {
    ChatModelContractAdapter adapter =
        adapterFor(
            prompt -> {
              throw new IllegalStateException("boom");
            });
    ChatModelException error =
        assertThrows(ChatModelException.class, () -> adapter.generate("prompt"));
    assertEquals("chat model failed", error.getMessage());
  }
}
