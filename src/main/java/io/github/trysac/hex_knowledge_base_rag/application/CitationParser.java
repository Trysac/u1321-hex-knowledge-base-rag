package io.github.trysac.hex_knowledge_base_rag.application;

import io.github.trysac.hex_knowledge_base_rag.InvalidApplicationInputException;
import io.github.trysac.hex_knowledge_base_rag.UncitedAnswerException;
import io.github.trysac.hex_knowledge_base_rag.domain.ChunkId;
import io.github.trysac.hex_knowledge_base_rag.domain.Citation;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/** Parses and validates double-bracket chunk citations such as [[doc-01#0]]. */
public final class CitationParser {

  private static final int MAX_CITATIONS = 50;

  private CitationParser() {}

  /**
   * Parses citations from an answer.
   *
   * @param answer model answer
   * @return immutable citations in first-seen order
   */
  public static List<Citation> parse(String answer) {
    String validAnswer = ChatPrompts.validateAnswer(answer);
    LinkedHashSet<ChunkId> ids = new LinkedHashSet<>();
    int index = 0;
    while (true) {
      int start = validAnswer.indexOf("[[", index);
      if (start < 0) {
        break;
      }
      int end = validAnswer.indexOf("]]", start + 2);
      if (end < 0) {
        break;
      }
      String candidate = validAnswer.substring(start + 2, end);
      if (isChunkId(candidate)) {
        if (ids.size() >= MAX_CITATIONS) {
          throw new InvalidApplicationInputException("answer has too many citations");
        }
        ids.add(new ChunkId(candidate));
        index = end + 2;
      } else {
        index = start + 2;
      }
    }
    if (ids.isEmpty()) {
      throw new UncitedAnswerException("answer has no citation");
    }
    List<Citation> citations = new ArrayList<>(ids.size());
    for (ChunkId id : ids) {
      citations.add(new Citation(id));
    }
    return List.copyOf(citations);
  }

  private static boolean isChunkId(String candidate) {
    if (candidate.isEmpty() || candidate.length() > 200) {
      return false;
    }
    for (int index = 0; index < candidate.length(); index++) {
      char value = candidate.charAt(index);
      boolean asciiLetterOrDigit =
          (value >= 'a' && value <= 'z')
              || (value >= 'A' && value <= 'Z')
              || (value >= '0' && value <= '9');
      if (!asciiLetterOrDigit
          && value != '.'
          && value != '_'
          && value != ':'
          && value != '#'
          && value != '-') {
        return false;
      }
    }
    return true;
  }
}
