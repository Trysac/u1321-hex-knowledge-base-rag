package io.github.trysac.hex_knowledge_base_rag.adapters.inbound.cli;

import io.github.trysac.hex_knowledge_base_rag.application.AskQuestion;
import io.github.trysac.hex_knowledge_base_rag.application.IngestDocument;
import io.github.trysac.hex_knowledge_base_rag.application.IngestResult;
import io.github.trysac.hex_knowledge_base_rag.domain.Answer;
import io.github.trysac.hex_knowledge_base_rag.domain.Document;
import java.util.Objects;

/** Inbound console-style facade over the ingestion and question use cases. */
public final class KnowledgeBaseConsoleAdapter {

  private final IngestDocument ingestDocument;
  private final AskQuestion askQuestion;

  /**
   * Creates the inbound adapter.
   *
   * @param ingestDocument ingestion use case
   * @param askQuestion question use case
   */
  public KnowledgeBaseConsoleAdapter(IngestDocument ingestDocument, AskQuestion askQuestion) {
    this.ingestDocument = Objects.requireNonNull(ingestDocument, "ingestDocument");
    this.askQuestion = Objects.requireNonNull(askQuestion, "askQuestion");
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
