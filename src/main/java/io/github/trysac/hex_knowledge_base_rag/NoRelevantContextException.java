package io.github.trysac.hex_knowledge_base_rag;

/** Thrown when retrieval returns no context for a question. */
public final class NoRelevantContextException extends KnowledgeBaseException {

  private static final long serialVersionUID = 1L;

  /**
   * Creates the exception.
   *
   * @param message human-readable message
   */
  public NoRelevantContextException(String message) {
    super("NO_RELEVANT_CONTEXT", message);
  }
}
