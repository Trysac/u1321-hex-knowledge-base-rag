package io.github.trysac.hex_knowledge_base_rag;

/** Thrown when a chat-model adapter fails or returns invalid text. */
public final class ChatModelException extends KnowledgeBaseException {

  private static final long serialVersionUID = 1L;

  /**
   * Creates the exception.
   *
   * @param message human-readable message
   */
  public ChatModelException(String message) {
    super("CHAT_MODEL_ERROR", message);
  }

  /**
   * Creates the exception with a cause.
   *
   * @param message human-readable message
   * @param cause underlying cause
   */
  public ChatModelException(String message, Throwable cause) {
    super("CHAT_MODEL_ERROR", message, cause);
  }
}
