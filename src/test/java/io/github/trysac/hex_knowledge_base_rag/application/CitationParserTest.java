package io.github.trysac.hex_knowledge_base_rag.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.hex_knowledge_base_rag.InvalidApplicationInputException;
import io.github.trysac.hex_knowledge_base_rag.UncitedAnswerException;
import io.github.trysac.hex_knowledge_base_rag.domain.ChunkId;
import io.github.trysac.hex_knowledge_base_rag.domain.Citation;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests of {@link CitationParser}. */
class CitationParserTest {

  @Test
  void parsesCitationsInFirstSeenOrder() {
    List<Citation> citations =
        CitationParser.parse("See [[doc-01#1]] and [[doc-01#0]] then [[doc-01#1]] again.");
    assertEquals(2, citations.size());
    assertEquals(new ChunkId("doc-01#1"), citations.get(0).chunkId());
    assertEquals(new ChunkId("doc-01#0"), citations.get(1).chunkId());
  }

  @Test
  void ignoresCandidatesThatAreNotChunkIds() {
    List<Citation> citations = CitationParser.parse("Bad [[not a chunk]] but good [[doc_1:2#3]].");
    assertEquals(1, citations.size());
    assertEquals(new ChunkId("doc_1:2#3"), citations.get(0).chunkId());
  }

  @Test
  void stopsAtUnterminatedCitation() {
    List<Citation> citations = CitationParser.parse("[[doc#0 and [[doc#1]]");
    assertEquals(1, citations.size());
  }

  @Test
  void rejectsAnswersWithoutCitations() {
    UncitedAnswerException error =
        assertThrows(UncitedAnswerException.class, () -> CitationParser.parse("no citations"));
    assertEquals("answer has no citation", error.getMessage());
    assertThrows(UncitedAnswerException.class, () -> CitationParser.parse("[[only one bracket]]"));
  }

  @Test
  void rejectsTooManyCitations() {
    StringBuilder answer = new StringBuilder();
    for (int index = 0; index <= 50; index++) {
      answer.append("[[doc#").append(index).append("]]");
    }
    InvalidApplicationInputException error =
        assertThrows(
            InvalidApplicationInputException.class, () -> CitationParser.parse(answer.toString()));
    assertEquals("answer has too many citations", error.getMessage());
  }

  @Test
  void rejectsTooLongChunkIdCandidate() {
    List<Citation> citations = CitationParser.parse("[[" + "a".repeat(201) + "]] [[doc#0]]");
    assertEquals(1, citations.size());
    assertEquals(new ChunkId("doc#0"), citations.get(0).chunkId());
  }

  @Test
  void rejectsInvalidAnswer() {
    assertThrows(
        io.github.trysac.hex_knowledge_base_rag.ChatModelException.class,
        () -> CitationParser.parse(" "));
    List<Citation> citations = CitationParser.parse(" ok [[doc#0]] ");
    assertEquals(new ChunkId("doc#0"), citations.get(0).chunkId());
    assertEquals(1, new ArrayList<>(citations).size());
  }
}
