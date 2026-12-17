package io.github.trysac.hex_knowledge_base_rag.application.port;

import io.github.trysac.hex_knowledge_base_rag.domain.Document;
import io.github.trysac.hex_knowledge_base_rag.domain.DocumentId;
import java.util.Optional;

/** Outbound port for document metadata. */
public interface DocumentRepository {

  /**
   * Saves a document.
   *
   * @param document document to save
   */
  void save(Document document);

  /**
   * Finds a document by id.
   *
   * @param id document id
   * @return the document when stored
   */
  Optional<Document> find(DocumentId id);
}
