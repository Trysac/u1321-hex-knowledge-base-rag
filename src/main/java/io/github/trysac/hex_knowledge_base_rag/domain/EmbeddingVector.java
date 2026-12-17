package io.github.trysac.hex_knowledge_base_rag.domain;

import io.github.trysac.hex_knowledge_base_rag.InvalidDomainInputException;
import java.util.ArrayList;
import java.util.List;

/**
 * Immutable embedding vector with cosine similarity.
 *
 * @param values finite vector values
 */
public record EmbeddingVector(List<Float> values) {

  private static final int MAX_DIMENSION = 4096;

  /**
   * Creates and validates an embedding vector.
   *
   * @param values finite vector values
   */
  public EmbeddingVector {
    if (values == null) {
      throw new InvalidDomainInputException("embedding values must not be null");
    }
    if (values.isEmpty()) {
      throw new InvalidDomainInputException("embedding values must not be empty");
    }
    if (values.size() > MAX_DIMENSION) {
      throw new InvalidDomainInputException("embedding dimension is too large");
    }
    List<Float> copy = new ArrayList<>(values.size());
    for (Float value : values) {
      if (value == null) {
        throw new InvalidDomainInputException("embedding value must not be null");
      }
      if (!Float.isFinite(value)) {
        throw new InvalidDomainInputException("embedding value must be finite");
      }
      copy.add(value);
    }
    values = List.copyOf(copy);
  }

  /**
   * Returns the vector dimension.
   *
   * @return dimension
   */
  public int dimension() {
    return values.size();
  }

  /**
   * Computes cosine similarity with another vector.
   *
   * @param other other vector with the same dimension
   * @return similarity in the range -1 to 1, or 0 for a zero vector
   * @throws InvalidDomainInputException when dimensions differ or other is null
   */
  public double cosineSimilarity(EmbeddingVector other) {
    if (other == null) {
      throw new InvalidDomainInputException("other embedding must not be null");
    }
    if (dimension() != other.dimension()) {
      throw new InvalidDomainInputException("embedding dimensions must match");
    }
    double dot = 0.0;
    double normA = 0.0;
    double normB = 0.0;
    for (int index = 0; index < values.size(); index++) {
      double a = values.get(index);
      double b = other.values.get(index);
      dot += a * b;
      normA += a * a;
      normB += b * b;
    }
    if (normA == 0.0 || normB == 0.0) {
      return 0.0;
    }
    return dot / (Math.sqrt(normA) * Math.sqrt(normB));
  }
}
