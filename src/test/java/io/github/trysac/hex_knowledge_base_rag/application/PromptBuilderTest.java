package io.github.trysac.hex_knowledge_base_rag.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_knowledge_base_rag.InvalidApplicationInputException;
import io.github.trysac.hex_knowledge_base_rag.domain.Chunk;
import io.github.trysac.hex_knowledge_base_rag.domain.ChunkId;
import io.github.trysac.hex_knowledge_base_rag.domain.DocumentId;
import io.github.trysac.hex_knowledge_base_rag.domain.SearchHit;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests of {@link PromptBuilder}. */
class PromptBuilderTest {

  private static SearchHit hit(String id) {
    Chunk chunk = new Chunk(new ChunkId(id), new DocumentId("doc"), 0, "chunk text");
    return new SearchHit(chunk, 0.9);
  }

  @Test
  void buildsAPromptWithQuestionAndChunkIds() {
    String prompt = PromptBuilder.build("what is RAG?", List.of(hit("doc#0"), hit("doc#1")));
    assertTrue(prompt.contains("Question: what is RAG?"));
    assertTrue(prompt.contains("[[doc#0]] chunk text"));
    assertTrue(prompt.contains("[[doc#1]] chunk text"));
    assertTrue(prompt.contains("[[doc-01#0]]"));
  }

  @Test
  void rejectsInvalidInput() {
    InvalidApplicationInputException nullHits =
        assertThrows(InvalidApplicationInputException.class, () -> PromptBuilder.build("q", null));
    assertEquals("hits must not be empty", nullHits.getMessage());
    InvalidApplicationInputException emptyHits =
        assertThrows(
            InvalidApplicationInputException.class, () -> PromptBuilder.build("q", List.of()));
    assertEquals("hits must not be empty", emptyHits.getMessage());
    InvalidApplicationInputException nullHit =
        assertThrows(
            InvalidApplicationInputException.class, () -> PromptBuilder.build("q", listOfNulls()));
    assertEquals("hit must not be null", nullHit.getMessage());
    InvalidApplicationInputException nullQuestion =
        assertThrows(
            InvalidApplicationInputException.class,
            () -> PromptBuilder.build(null, List.of(hit("d#0"))));
    assertEquals("question must not be null", nullQuestion.getMessage());
    IllegalArgumentException smallLimit =
        assertThrows(
            IllegalArgumentException.class,
            () -> PromptBuilder.build("q", List.of(hit("d#0")), 99));
    assertEquals("maxLength must be between 100 and 20000", smallLimit.getMessage());
    IllegalArgumentException bigLimit =
        assertThrows(
            IllegalArgumentException.class,
            () -> PromptBuilder.build("q", List.of(hit("d#0")), 20_001));
    assertEquals("maxLength must be between 100 and 20000", bigLimit.getMessage());
  }

  @Test
  void rejectsPromptsThatExceedTheLimit() {
    List<SearchHit> hits = new ArrayList<>();
    for (int index = 0; index < 20; index++) {
      hits.add(
          new SearchHit(
              new Chunk(new ChunkId("doc#" + index), new DocumentId("doc"), 0, "x".repeat(50)),
              0.5));
    }
    InvalidApplicationInputException error =
        assertThrows(
            InvalidApplicationInputException.class, () -> PromptBuilder.build("q", hits, 150));
    assertEquals("prompt exceeds size limit", error.getMessage());
    assertEquals(20, hits.size());
  }

  private static List<SearchHit> listOfNulls() {
    List<SearchHit> hits = new ArrayList<>();
    hits.add(null);
    return hits;
  }
}
