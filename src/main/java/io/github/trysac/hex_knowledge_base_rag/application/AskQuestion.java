package io.github.trysac.hex_knowledge_base_rag.application;

import io.github.trysac.hex_knowledge_base_rag.InvalidApplicationInputException;
import io.github.trysac.hex_knowledge_base_rag.NoRelevantContextException;
import io.github.trysac.hex_knowledge_base_rag.UncitedAnswerException;
import io.github.trysac.hex_knowledge_base_rag.application.port.ChatModelPort;
import io.github.trysac.hex_knowledge_base_rag.application.port.EmbeddingPort;
import io.github.trysac.hex_knowledge_base_rag.application.port.VectorStorePort;
import io.github.trysac.hex_knowledge_base_rag.domain.Answer;
import io.github.trysac.hex_knowledge_base_rag.domain.Chunk;
import io.github.trysac.hex_knowledge_base_rag.domain.Citation;
import io.github.trysac.hex_knowledge_base_rag.domain.EmbeddingVector;
import io.github.trysac.hex_knowledge_base_rag.domain.SearchHit;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Use case that answers a question from retrieved context and validates citations. */
public final class AskQuestion {

  /** Default number of retrieved chunks. */
  public static final int DEFAULT_TOP_K = 3;

  private static final int MAX_TOP_K = 10;

  private final EmbeddingPort embeddingPort;
  private final VectorStorePort vectorStorePort;
  private final ChatModelPort chatModelPort;
  private final int topK;

  /**
   * Creates the use case with the default top-k value.
   *
   * @param embeddingPort embedding port
   * @param vectorStorePort vector store port
   * @param chatModelPort chat model port
   */
  public AskQuestion(
      EmbeddingPort embeddingPort, VectorStorePort vectorStorePort, ChatModelPort chatModelPort) {
    this(embeddingPort, vectorStorePort, chatModelPort, DEFAULT_TOP_K);
  }

  /**
   * Creates the use case.
   *
   * @param embeddingPort embedding port
   * @param vectorStorePort vector store port
   * @param chatModelPort chat model port
   * @param topK number of retrieved chunks, between 1 and 10
   */
  public AskQuestion(
      EmbeddingPort embeddingPort,
      VectorStorePort vectorStorePort,
      ChatModelPort chatModelPort,
      int topK) {
    this.embeddingPort = Objects.requireNonNull(embeddingPort, "embeddingPort");
    this.vectorStorePort = Objects.requireNonNull(vectorStorePort, "vectorStorePort");
    this.chatModelPort = Objects.requireNonNull(chatModelPort, "chatModelPort");
    if (topK < 1 || topK > MAX_TOP_K) {
      throw new IllegalArgumentException("topK must be between 1 and 10");
    }
    this.topK = topK;
  }

  /**
   * Answers a question.
   *
   * @param question question text
   * @return an answer with at least one stored citation
   */
  public Answer ask(String question) {
    String normalizedQuestion = ChatPrompts.validateQuestion(question);
    EmbeddingVector query = embeddingPort.embed(normalizedQuestion);
    if (query == null) {
      throw new InvalidApplicationInputException("embedding port returned null");
    }
    List<SearchHit> hits = vectorStorePort.search(query, topK);
    if (hits == null || hits.isEmpty()) {
      throw new NoRelevantContextException("no relevant context");
    }
    String prompt = PromptBuilder.build(normalizedQuestion, hits);
    String rawAnswer = chatModelPort.generate(prompt);
    List<Citation> citations = CitationParser.parse(rawAnswer);
    for (Citation citation : citations) {
      Optional<Chunk> stored = vectorStorePort.find(citation.chunkId());
      if (stored == null || stored.isEmpty()) {
        throw new UncitedAnswerException("answer cites an unknown chunk");
      }
    }
    return new Answer(rawAnswer, citations);
  }

  /**
   * Returns the configured top-k value.
   *
   * @return top-k value
   */
  public int topK() {
    return topK;
  }
}
