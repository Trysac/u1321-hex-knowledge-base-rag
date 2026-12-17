package io.github.trysac.hex_knowledge_base_rag;

/** Thrown when a persistence adapter fails. */
public final class PersistenceException extends KnowledgeBaseException {

  private static final long serialVersionUID = 1L;

  /**
   * Creates the exception.
   *
   * @param message human-readable message
   * @param cause underlying cause
   */
  public PersistenceException(String message, Throwable cause) {
    super("PERSISTENCE_ERROR", message, cause);
  }
}
