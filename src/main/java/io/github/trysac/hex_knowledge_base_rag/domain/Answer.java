package io.github.trysac.hex_knowledge_base_rag.domain;

import io.github.trysac.hex_knowledge_base_rag.InvalidDomainInputException;
import io.github.trysac.hex_knowledge_base_rag.UncitedAnswerException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Answer to a question, with at least one citation.
 *
 * @param text answer text
 * @param citations non-empty citations
 */
public record Answer(String text, List<Citation> citations) {

  /**
   * Creates and validates an answer.
   *
   * @param text answer text
   * @param citations non-empty citations
   */
  public Answer {
    text = DomainValidation.requireTrimmedNonBlank(text, "answer text", 20_000);
    if (citations == null) {
      throw new InvalidDomainInputException("answer citations must not be null");
    }
    if (citations.isEmpty()) {
      throw new UncitedAnswerException("answer has no citation");
    }
    if (citations.size() > 50) {
      throw new InvalidDomainInputException("answer has too many citations");
    }
    List<Citation> copy = new ArrayList<>(citations.size());
    for (Citation citation : citations) {
      if (citation == null) {
        throw new InvalidDomainInputException("citation must not be null");
      }
      copy.add(citation);
    }
    citations = List.copyOf(copy);
  }

  /**
   * Returns whether this answer cites the given chunk.
   *
   * @param chunkId chunk id to test
   * @return true when cited
   */
  public boolean cites(ChunkId chunkId) {
    if (chunkId == null) {
      throw new InvalidDomainInputException("chunk id must not be null");
    }
    for (Citation citation : citations) {
      if (citation.chunkId().equals(chunkId)) {
        return true;
      }
    }
    return false;
  }

  /**
   * Returns the cited chunk ids.
   *
   * @return immutable set of cited chunk ids
   */
  public Set<ChunkId> citedChunkIds() {
    Set<ChunkId> ids = new LinkedHashSet<>();
    for (Citation citation : citations) {
      ids.add(citation.chunkId());
    }
    return Set.copyOf(ids);
  }
}
