package io.github.trysac.hex_knowledge_base_rag.adapters.outbound.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.hex_knowledge_base_rag.InvalidDomainInputException;
import io.github.trysac.hex_knowledge_base_rag.domain.EmbeddingVector;
import org.junit.jupiter.api.Test;

/** Tests of the deterministic hashing embedding adapter. */
class HashingEmbeddingAdapterTest {

  @Test
  void embedsDeterministically() {
    HashingEmbeddingAdapter adapter = new HashingEmbeddingAdapter();
    EmbeddingVector first = adapter.embed("knowledge base with RAG");
    EmbeddingVector second = adapter.embed("knowledge base with RAG");
    assertEquals(first, second);
    assertEquals(HashingEmbeddingAdapter.DEFAULT_DIMENSION, first.dimension());
    assertNotEquals(first, adapter.embed("something entirely different"));
  }

  @Test
  void honoursTheRequestedDimension() {
    EmbeddingVector vector = new HashingEmbeddingAdapter(8).embed("hello world");
    assertEquals(8, vector.dimension());
    double norm = 0.0;
    for (float value : vector.values()) {
      norm += value * value;
    }
    assertEquals(1.0, norm, 1e-5);
  }

  @Test
  void embedsTextWithoutTokens() {
    EmbeddingVector vector = new HashingEmbeddingAdapter(4).embed("!!! ???");
    assertEquals(4, vector.dimension());
    assertEquals(1.0f, vector.values().get(0), 1e-6f);
  }

  @Test
  void rejectsInvalidDimensions() {
    IllegalArgumentException zero =
        assertThrows(IllegalArgumentException.class, () -> new HashingEmbeddingAdapter(0));
    assertEquals("dimension must be between 1 and 4096", zero.getMessage());
    IllegalArgumentException tooBig =
        assertThrows(IllegalArgumentException.class, () -> new HashingEmbeddingAdapter(4097));
    assertEquals("dimension must be between 1 and 4096", tooBig.getMessage());
  }

  @Test
  void rejectsInvalidText() {
    HashingEmbeddingAdapter adapter = new HashingEmbeddingAdapter();
    InvalidDomainInputException nullText =
        assertThrows(InvalidDomainInputException.class, () -> adapter.embed(null));
    assertEquals("embedding text must not be null", nullText.getMessage());
    InvalidDomainInputException blank =
        assertThrows(InvalidDomainInputException.class, () -> adapter.embed("  "));
    assertEquals("embedding text must not be blank", blank.getMessage());
    InvalidDomainInputException tooLong =
        assertThrows(InvalidDomainInputException.class, () -> adapter.embed("t".repeat(10_001)));
    assertEquals("embedding text is too long", tooLong.getMessage());
  }
}
