package io.github.trysac.hex_knowledge_base_rag.domain;

import io.github.trysac.hex_knowledge_base_rag.InvalidDomainInputException;
import java.util.ArrayList;
import java.util.List;

/** Splits text into 500-character chunks with 50 characters of overlap. */
public final class TextChunker {

  /** Chunk size in characters. */
  public static final int CHUNK_SIZE = 500;

  /** Overlap between consecutive chunks in characters. */
  public static final int OVERLAP = 50;

  /** Maximum accepted input length. */
  public static final int MAX_TEXT_LENGTH = 1_000_000;

  /** Creates a chunker with the fixed chunk size and overlap. */
  public TextChunker() {}

  /**
   * Splits text into chunks.
   *
   * @param text text to split
   * @return immutable list of chunks
   * @throws InvalidDomainInputException when text is null, blank or too long
   */
  public List<String> chunk(String text) {
    if (text == null) {
      throw new InvalidDomainInputException("chunking text must not be null");
    }
    if (text.isBlank()) {
      throw new InvalidDomainInputException("chunking text must not be blank");
    }
    if (text.length() > MAX_TEXT_LENGTH) {
      throw new InvalidDomainInputException("chunking text is too long");
    }
    if (text.length() <= CHUNK_SIZE) {
      return List.of(text);
    }
    List<String> chunks = new ArrayList<>();
    int step = CHUNK_SIZE - OVERLAP;
    for (int start = 0; start < text.length(); start += step) {
      int end = Math.min(start + CHUNK_SIZE, text.length());
      chunks.add(text.substring(start, end));
      if (end == text.length()) {
        break;
      }
    }
    return List.copyOf(chunks);
  }
}
