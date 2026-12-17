package io.github.trysac.hex_knowledge_base_rag.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_knowledge_base_rag.InvalidDomainInputException;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests of {@link TextChunker}. */
class TextChunkerTest {

  private final TextChunker chunker = new TextChunker();

  @Test
  void shortTextIsOneChunk() {
    List<String> chunks = chunker.chunk("hello knowledge base");
    assertEquals(List.of("hello knowledge base"), chunks);
  }

  @Test
  void chunksAreAtMost500Characters() {
    String text = "a".repeat(1_500);
    List<String> chunks = chunker.chunk(text);
    assertTrue(chunks.size() > 1);
    for (String chunk : chunks) {
      assertTrue(chunk.length() <= TextChunker.CHUNK_SIZE);
    }
    assertEquals(text.length(), 1_500);
  }

  @Test
  void consecutiveChunksOverlapBy50Characters() {
    String text = "b".repeat(1_200);
    List<String> chunks = chunker.chunk(text);
    for (int index = 1; index < chunks.size(); index++) {
      String previous = chunks.get(index - 1);
      String current = chunks.get(index);
      assertEquals(
          previous.substring(previous.length() - TextChunker.OVERLAP),
          current.substring(0, TextChunker.OVERLAP));
    }
  }

  @Test
  void lastChunkCoversTheEndOfTheText() {
    String text = "c".repeat(1_000);
    List<String> chunks = chunker.chunk(text);
    assertEquals(
        text.substring(text.length() - 10),
        chunks.get(chunks.size() - 1).substring(chunks.get(chunks.size() - 1).length() - 10));
  }

  @Test
  void rejectsNullText() {
    InvalidDomainInputException error =
        assertThrows(InvalidDomainInputException.class, () -> chunker.chunk(null));
    assertEquals("chunking text must not be null", error.getMessage());
  }

  @Test
  void rejectsBlankText() {
    InvalidDomainInputException error =
        assertThrows(InvalidDomainInputException.class, () -> chunker("   "));
    assertEquals("chunking text must not be blank", error.getMessage());
  }

  @Test
  void rejectsTooLongText() {
    InvalidDomainInputException error =
        assertThrows(
            InvalidDomainInputException.class,
            () -> chunker.chunk("d".repeat(TextChunker.MAX_TEXT_LENGTH + 1)));
    assertEquals("chunking text is too long", error.getMessage());
  }

  private static List<String> chunker(String text) {
    return new TextChunker().chunk(text);
  }
}
