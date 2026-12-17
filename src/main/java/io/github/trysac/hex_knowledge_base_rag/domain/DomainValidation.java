package io.github.trysac.hex_knowledge_base_rag.domain;

import io.github.trysac.hex_knowledge_base_rag.InvalidDomainInputException;

final class DomainValidation {

  private DomainValidation() {}

  static String requireTrimmedNonBlank(String value, String field, int maxLength) {
    return requireNonBlank(value, field, maxLength).strip();
  }

  static String requireNonBlank(String value, String field, int maxLength) {
    if (value == null) {
      throw new InvalidDomainInputException(field + " must not be null");
    }
    if (value.isBlank()) {
      throw new InvalidDomainInputException(field + " must not be blank");
    }
    if (value.length() > maxLength) {
      throw new InvalidDomainInputException(field + " is too long");
    }
    return value;
  }
}
