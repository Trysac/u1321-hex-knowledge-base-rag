package io.github.trysac.hex_knowledge_base_rag.domain;

import io.github.trysac.hex_knowledge_base_rag.InvalidDomainInputException;
import java.util.ArrayList;
import java.util.List;

/**
 * Document aggregate root.
 *
 * @param id document id
 * @param title document title
 * @param content plain-text or Markdown content
 */
public record Document(DocumentId id, String title, String content) {

  /**
   * Creates and validates a document.
   *
   * @param id document id
   * @param title document title
   * @param content plain-text or Markdown content
   */
  public Document {
    if (id == null) {
      throw new InvalidDomainInputException("document id must not be null");
    }
    title = DomainValidation.requireTrimmedNonBlank(title, "document title", 200);
    content = DomainValidation.requireNonBlank(content, "document content", 100_000);
  }

  /**
   * Chunks this document and raises the ingestion event.
   *
   * @param chunker chunker to use
   * @return the chunks and the domain event
   * @throws InvalidDomainInputException when the chunker is null or produces no chunks
   */
  public IngestedDocument ingest(TextChunker chunker) {
    if (chunker == null) {
      throw new InvalidDomainInputException("chunker must not be null");
    }
    List<String> texts = chunker.chunk(content);
    List<Chunk> chunks = new ArrayList<>(texts.size());
    for (int position = 0; position < texts.size(); position++) {
      ChunkId chunkId = new ChunkId(id.value() + "#" + position);
      chunks.add(new Chunk(chunkId, id, position, texts.get(position)));
    }
    List<Chunk> immutableChunks = List.copyOf(chunks);
    return new IngestedDocument(
        this, immutableChunks, new DocumentIngested(id, immutableChunks.size()));
  }
}
