package io.github.trysac.hex_knowledge_base_rag;

/** Thrown when application input violates a size or presence limit. */
public final class InvalidApplicationInputException extends KnowledgeBaseException {

  private static final long serialVersionUID = 1L;

  /**
   * Creates the exception.
   *
   * @param message human-readable message
   */
  public InvalidApplicationInputException(String message) {
    super("INVALID_APPLICATION_INPUT", message);
  }
}
