package io.github.trysac.hex_knowledge_base_rag;

/** Thrown when a domain value violates an invariant. */
public final class InvalidDomainInputException extends KnowledgeBaseException {

  private static final long serialVersionUID = 1L;

  /**
   * Creates the exception.
   *
   * @param message human-readable message
   */
  public InvalidDomainInputException(String message) {
    super("INVALID_DOMAIN_INPUT", message);
  }
}
