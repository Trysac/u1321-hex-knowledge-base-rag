package io.github.trysac.hex_knowledge_base_rag.bootstrap;

import io.github.trysac.hex_knowledge_base_rag.adapters.outbound.ai.HashingEmbeddingAdapter;
import io.github.trysac.hex_knowledge_base_rag.adapters.outbound.ai.InMemoryChatModelAdapter;
import io.github.trysac.hex_knowledge_base_rag.adapters.outbound.persistence.InMemoryDocumentRepository;
import io.github.trysac.hex_knowledge_base_rag.adapters.outbound.persistence.InMemoryVectorStoreAdapter;
import io.github.trysac.hex_knowledge_base_rag.application.AskQuestion;
import io.github.trysac.hex_knowledge_base_rag.application.IngestDocument;
import io.github.trysac.hex_knowledge_base_rag.application.IngestResult;
import io.github.trysac.hex_knowledge_base_rag.domain.Answer;
import io.github.trysac.hex_knowledge_base_rag.domain.Document;
import java.util.Objects;
import java.util.function.Function;

/** Wires the default in-memory adapters for demos and tests. */
public final class KnowledgeBaseBootstrap {

  private final IngestDocument ingestDocument;
  private final AskQuestion askQuestion;

  private KnowledgeBaseBootstrap(IngestDocument ingestDocument, AskQuestion askQuestion) {
    this.ingestDocument = Objects.requireNonNull(ingestDocument, "ingestDocument");
    this.askQuestion = Objects.requireNonNull(askQuestion, "askQuestion");
  }

  /**
   * Creates a fully in-memory application.
   *
   * @param chatResponder function from prompt to answer
   * @return wired application
   */
  public static KnowledgeBaseBootstrap inMemory(Function<String, String> chatResponder) {
    Objects.requireNonNull(chatResponder, "chatResponder");
    InMemoryVectorStoreAdapter store = new InMemoryVectorStoreAdapter();
    HashingEmbeddingAdapter embeddings = new HashingEmbeddingAdapter();
    InMemoryDocumentRepository repository = new InMemoryDocumentRepository();
    InMemoryChatModelAdapter chatModel = new InMemoryChatModelAdapter(chatResponder);
    return new KnowledgeBaseBootstrap(
        new IngestDocument(embeddings, store, repository),
        new AskQuestion(embeddings, store, chatModel));
  }

  /**
   * Ingests a document.
   *
   * @param document document to ingest
   * @return ingestion result
   */
  public IngestResult ingest(Document document) {
    return ingestDocument.ingest(document);
  }

  /**
   * Answers a question.
   *
   * @param question question text
   * @return cited answer
   */
  public Answer ask(String question) {
    return askQuestion.ask(question);
  }
}
