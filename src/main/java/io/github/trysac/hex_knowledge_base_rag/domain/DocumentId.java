package io.github.trysac.hex_knowledge_base_rag.domain;

/**
 * Value object identifying a document.
 *
 * @param value document id text
 */
public record DocumentId(String value) {

  /**
   * Creates and validates a document id.
   *
   * @param value document id text
   */
  public DocumentId {
    value = DomainValidation.requireTrimmedNonBlank(value, "document id", 128);
  }
}
