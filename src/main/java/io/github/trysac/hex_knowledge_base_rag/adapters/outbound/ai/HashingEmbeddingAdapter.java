package io.github.trysac.hex_knowledge_base_rag.adapters.outbound.ai;

import io.github.trysac.hex_knowledge_base_rag.InvalidDomainInputException;
import io.github.trysac.hex_knowledge_base_rag.application.port.EmbeddingPort;
import io.github.trysac.hex_knowledge_base_rag.domain.EmbeddingVector;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Deterministic hashing embedding adapter used as the local default. */
public final class HashingEmbeddingAdapter implements EmbeddingPort {

  /** Default embedding dimension. */
  public static final int DEFAULT_DIMENSION = 384;

  private static final int MAX_DIMENSION = 4096;
  private static final int MAX_TEXT_LENGTH = 10_000;
  private static final int MAX_TOKENS = 2_000;
  private static final Pattern TOKEN = Pattern.compile("[a-z0-9]+");

  private final int dimension;

  /** Creates an adapter with the default dimension. */
  public HashingEmbeddingAdapter() {
    this(DEFAULT_DIMENSION);
  }

  /**
   * Creates an adapter.
   *
   * @param dimension embedding dimension, between 1 and 4096
   */
  public HashingEmbeddingAdapter(int dimension) {
    if (dimension < 1 || dimension > MAX_DIMENSION) {
      throw new IllegalArgumentException("dimension must be between 1 and 4096");
    }
    this.dimension = dimension;
  }

  @Override
  public EmbeddingVector embed(String text) {
    if (text == null) {
      throw new InvalidDomainInputException("embedding text must not be null");
    }
    if (text.isBlank()) {
      throw new InvalidDomainInputException("embedding text must not be blank");
    }
    if (text.length() > MAX_TEXT_LENGTH) {
      throw new InvalidDomainInputException("embedding text is too long");
    }
    float[] vector = new float[dimension];
    Matcher matcher = TOKEN.matcher(text.toLowerCase(Locale.ROOT));
    int tokens = 0;
    while (matcher.find() && tokens < MAX_TOKENS) {
      String token = matcher.group();
      int hash = token.hashCode();
      int index = Math.floorMod(hash, dimension);
      float weight = (hash & 1) == 0 ? 1.0f : -1.0f;
      vector[index] += weight;
      tokens++;
    }
    if (tokens == 0) {
      vector[0] = 1.0f;
    }
    normalize(vector);
    List<Float> values = new ArrayList<>(dimension);
    for (float value : vector) {
      values.add(value);
    }
    return new EmbeddingVector(values);
  }

  private static void normalize(float[] vector) {
    double sum = 0.0;
    for (float value : vector) {
      sum += value * value;
    }
    if (sum == 0.0) {
      vector[0] = 1.0f;
      return;
    }
    double norm = Math.sqrt(sum);
    for (int index = 0; index < vector.length; index++) {
      vector[index] = (float) (vector[index] / norm);
    }
  }
}
