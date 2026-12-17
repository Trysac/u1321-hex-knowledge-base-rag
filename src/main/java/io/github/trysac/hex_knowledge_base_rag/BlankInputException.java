package io.github.trysac.hex_knowledge_base_rag;

/** Thrown when text input is blank after trimming. */
public final class BlankInputException extends KnowledgeBaseException {

  private static final long serialVersionUID = 1L;

  /** Creates the exception with the library's stable blank-input message. */
  public BlankInputException() {
    super("BLANK_INPUT", "input is blank");
  }
}
