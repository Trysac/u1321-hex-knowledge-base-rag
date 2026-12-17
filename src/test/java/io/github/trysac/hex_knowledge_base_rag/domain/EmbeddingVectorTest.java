package io.github.trysac.hex_knowledge_base_rag.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_knowledge_base_rag.InvalidDomainInputException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests of {@link EmbeddingVector}. */
class EmbeddingVectorTest {

  @Test
  void createsAnImmutableCopy() {
    List<Float> values = new ArrayList<>();
    values.add(1.0f);
    EmbeddingVector vector = new EmbeddingVector(values);
    assertEquals(1, vector.dimension());
    values.add(2.0f);
    assertEquals(1, vector.dimension());
    assertThrows(UnsupportedOperationException.class, () -> vector.values().add(2.0f));
  }

  @Test
  void rejectsInvalidValues() {
    assertThrows(InvalidDomainInputException.class, () -> new EmbeddingVector(null), "null values");
    assertThrows(
        InvalidDomainInputException.class, () -> new EmbeddingVector(List.of()), "empty values");
    List<Float> withNull = new ArrayList<>();
    withNull.add(null);
    assertThrows(
        InvalidDomainInputException.class, () -> new EmbeddingVector(withNull), "null element");
    assertThrows(
        InvalidDomainInputException.class,
        () -> new EmbeddingVector(List.of(Float.NaN)),
        "non-finite element");
    List<Float> tooBig = new ArrayList<>();
    for (int index = 0; index < 4097; index++) {
      tooBig.add(0.0f);
    }
    assertThrows(InvalidDomainInputException.class, () -> new EmbeddingVector(tooBig), "too large");
  }

  @Test
  void computesCosineSimilarity() {
    EmbeddingVector a = new EmbeddingVector(List.of(1.0f, 0.0f));
    EmbeddingVector b = new EmbeddingVector(List.of(1.0f, 0.0f));
    EmbeddingVector orthogonal = new EmbeddingVector(List.of(0.0f, 1.0f));
    EmbeddingVector opposite = new EmbeddingVector(List.of(-1.0f, 0.0f));
    EmbeddingVector zero = new EmbeddingVector(List.of(0.0f, 0.0f));
    assertEquals(1.0, a.cosineSimilarity(b), 1e-9);
    assertEquals(0.0, a.cosineSimilarity(orthogonal), 1e-9);
    assertEquals(-1.0, a.cosineSimilarity(opposite), 1e-9);
    assertEquals(0.0, a.cosineSimilarity(zero), 1e-9);
    assertTrue(a.cosineSimilarity(b) <= 1.0);
    InvalidDomainInputException mismatch =
        assertThrows(
            InvalidDomainInputException.class,
            () -> a.cosineSimilarity(new EmbeddingVector(List.of(1.0f))));
    assertEquals("embedding dimensions must match", mismatch.getMessage());
    InvalidDomainInputException nullOther =
        assertThrows(InvalidDomainInputException.class, () -> a.cosineSimilarity(null));
    assertEquals("other embedding must not be null", nullOther.getMessage());
  }
}
