package io.github.trysac.hex_knowledge_base_rag.adapters.outbound.persistence;

import io.github.trysac.hex_knowledge_base_rag.application.port.DocumentRepository;
import io.github.trysac.hex_knowledge_base_rag.domain.Document;
import io.github.trysac.hex_knowledge_base_rag.domain.DocumentId;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** In-memory document repository with oldest-entry eviction. */
public final class InMemoryDocumentRepository implements DocumentRepository {

  /** Default maximum number of stored documents. */
  public static final int DEFAULT_MAX_ENTRIES = 10_000;

  private final int maxEntries;
  private final LinkedHashMap<DocumentId, Document> documents = new LinkedHashMap<>();

  /** Creates a repository with the default capacity. */
  public InMemoryDocumentRepository() {
    this(DEFAULT_MAX_ENTRIES);
  }

  /**
   * Creates a repository.
   *
   * @param maxEntries maximum number of entries before oldest-entry eviction
   */
  public InMemoryDocumentRepository(int maxEntries) {
    if (maxEntries < 1) {
      throw new IllegalArgumentException("maxEntries must be positive");
    }
    this.maxEntries = maxEntries;
  }

  @Override
  public synchronized void save(Document document) {
    Objects.requireNonNull(document, "document");
    if (!documents.containsKey(document.id()) && documents.size() >= maxEntries) {
      Iterator<Map.Entry<DocumentId, Document>> iterator = documents.entrySet().iterator();
      if (iterator.hasNext()) {
        iterator.next();
        iterator.remove();
      }
    }
    documents.put(document.id(), document);
  }

  @Override
  public synchronized Optional<Document> find(DocumentId id) {
    Objects.requireNonNull(id, "id");
    return Optional.ofNullable(documents.get(id));
  }

  /**
   * Returns the number of stored documents.
   *
   * @return entry count
   */
  public synchronized int size() {
    return documents.size();
  }
}
