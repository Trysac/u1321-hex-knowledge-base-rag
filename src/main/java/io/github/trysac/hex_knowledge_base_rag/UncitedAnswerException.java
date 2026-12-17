package io.github.trysac.hex_knowledge_base_rag;

/** Thrown when an answer has no citation or cites an unknown chunk. */
public final class UncitedAnswerException extends KnowledgeBaseException {

  private static final long serialVersionUID = 1L;

  /**
   * Creates the exception.
   *
   * @param message human-readable message
   */
  public UncitedAnswerException(String message) {
    super("UNCITED_ANSWER", message);
  }
}
