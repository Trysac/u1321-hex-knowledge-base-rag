package io.github.trysac.hex_knowledge_base_rag;

import java.util.Objects;

/** Base exception of the library, carrying a stable machine-readable code. */
public class KnowledgeBaseException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  private final String code;

  /**
   * Creates an exception with a code and a message.
   *
   * @param code stable machine-readable code
   * @param message human-readable message, without secrets or long input
   */
  public KnowledgeBaseException(String code, String message) {
    super(requireMessage(message));
    this.code = requireCode(code);
  }

  /**
   * Creates an exception with a code, a message and a cause.
   *
   * @param code stable machine-readable code
   * @param message human-readable message, without secrets or long input
   * @param cause underlying cause
   */
  public KnowledgeBaseException(String code, String message, Throwable cause) {
    super(requireMessage(message), cause);
    this.code = requireCode(code);
  }

  /**
   * Returns the stable machine-readable code.
   *
   * @return the code
   */
  public String getCode() {
    return code;
  }

  private static String requireCode(String code) {
    Objects.requireNonNull(code, "code");
    if (code.isBlank()) {
      throw new IllegalArgumentException("code must not be blank");
    }
    if (code.length() > 64) {
      throw new IllegalArgumentException("code is too long");
    }
    return code;
  }

  private static String requireMessage(String message) {
    Objects.requireNonNull(message, "message");
    if (message.isBlank()) {
      throw new IllegalArgumentException("message must not be blank");
    }
    if (message.length() > 200) {
      throw new IllegalArgumentException("message is too long");
    }
    return message;
  }
}
