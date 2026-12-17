package io.github.trysac.hex_knowledge_base_rag.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_knowledge_base_rag.InvalidDomainInputException;
import io.github.trysac.hex_knowledge_base_rag.UncitedAnswerException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Tests of {@link Answer}. */
class AnswerTest {

  private static final ChunkId CHUNK_A = new ChunkId("doc-01#0");
  private static final ChunkId CHUNK_B = new ChunkId("doc-01#1");

  @Test
  void requiresAtLeastOneCitation() {
    UncitedAnswerException empty =
        assertThrows(UncitedAnswerException.class, () -> new Answer("text", List.of()));
    assertEquals("answer has no citation", empty.getMessage());
    InvalidDomainInputException nullCitations =
        assertThrows(InvalidDomainInputException.class, () -> new Answer("text", null));
    assertEquals("answer citations must not be null", nullCitations.getMessage());
  }

  @Test
  void rejectsInvalidText() {
    InvalidDomainInputException blank =
        assertThrows(
            InvalidDomainInputException.class,
            () -> new Answer("   ", List.of(new Citation(CHUNK_A))));
    assertEquals("answer text must not be blank", blank.getMessage());
    InvalidDomainInputException tooLong =
        assertThrows(
            InvalidDomainInputException.class,
            () -> new Answer("a".repeat(20_001), List.of(new Citation(CHUNK_A))));
    assertEquals("answer text is too long", tooLong.getMessage());
  }

  @Test
  void rejectsInvalidCitations() {
    InvalidDomainInputException nullCitation =
        assertThrows(InvalidDomainInputException.class, () -> new Answer("text", listOfNulls()));
    assertEquals("citation must not be null", nullCitation.getMessage());
    List<Citation> many = new ArrayList<>();
    for (int index = 0; index < 51; index++) {
      many.add(new Citation(new ChunkId("doc#" + index)));
    }
    InvalidDomainInputException tooMany =
        assertThrows(InvalidDomainInputException.class, () -> new Answer("text", many));
    assertEquals("answer has too many citations", tooMany.getMessage());
  }

  @Test
  void trimsTextAndCopiesCitations() {
    List<Citation> mutable = new ArrayList<>();
    mutable.add(new Citation(CHUNK_A));
    Answer answer = new Answer("  hello  ", mutable);
    assertEquals("hello", answer.text());
    mutable.add(new Citation(CHUNK_B));
    assertEquals(1, answer.citations().size());
    assertThrows(
        UnsupportedOperationException.class, () -> answer.citations().add(new Citation(CHUNK_B)));
  }

  @Test
  void citesReportsCitedChunks() {
    Answer answer = new Answer("text", List.of(new Citation(CHUNK_A), new Citation(CHUNK_B)));
    assertTrue(answer.cites(CHUNK_A));
    assertTrue(answer.cites(CHUNK_B));
    assertEquals(false, answer.cites(new ChunkId("doc-01#2")));
    assertEquals(Set.of(CHUNK_A, CHUNK_B), answer.citedChunkIds());
    InvalidDomainInputException nullId =
        assertThrows(InvalidDomainInputException.class, () -> answer.cites(null));
    assertEquals("chunk id must not be null", nullId.getMessage());
  }

  private static List<Citation> listOfNulls() {
    List<Citation> citations = new ArrayList<>();
    citations.add(null);
    return citations;
  }
}
