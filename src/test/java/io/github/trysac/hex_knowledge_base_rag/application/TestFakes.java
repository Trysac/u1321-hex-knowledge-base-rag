package io.github.trysac.hex_knowledge_base_rag.application;

import io.github.trysac.hex_knowledge_base_rag.application.port.ChatModelPort;
import io.github.trysac.hex_knowledge_base_rag.application.port.DocumentRepository;
import io.github.trysac.hex_knowledge_base_rag.application.port.EmbeddingPort;
import io.github.trysac.hex_knowledge_base_rag.application.port.VectorStorePort;
import io.github.trysac.hex_knowledge_base_rag.domain.Chunk;
import io.github.trysac.hex_knowledge_base_rag.domain.ChunkId;
import io.github.trysac.hex_knowledge_base_rag.domain.Document;
import io.github.trysac.hex_knowledge_base_rag.domain.DocumentId;
import io.github.trysac.hex_knowledge_base_rag.domain.EmbeddingVector;
import io.github.trysac.hex_knowledge_base_rag.domain.SearchHit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Hand-written test fakes of the outbound ports. */
final class TestFakes {

  private TestFakes() {}

  static final class FakeEmbedding implements EmbeddingPort {

    EmbeddingVector next;
    int calls;

    @Override
    public EmbeddingVector embed(String text) {
      calls++;
      return next;
    }
  }

  static final class FakeVectorStore implements VectorStorePort {

    final Map<ChunkId, Chunk> stored = new LinkedHashMap<>();
    final List<Chunk> storedOrder = new ArrayList<>();
    List<SearchHit> hits = List.of();
    boolean returnNullOnFind;

    @Override
    public void store(Chunk chunk, EmbeddingVector embedding) {
      stored.put(chunk.id(), chunk);
      storedOrder.add(chunk);
    }

    @Override
    public List<SearchHit> search(EmbeddingVector query, int topK) {
      return hits;
    }

    @Override
    public Optional<Chunk> find(ChunkId id) {
      return returnNullOnFind ? null : Optional.ofNullable(stored.get(id));
    }
  }

  static final class FakeDocumentRepository implements DocumentRepository {

    final Map<DocumentId, Document> documents = new LinkedHashMap<>();

    @Override
    public void save(Document document) {
      documents.put(document.id(), document);
    }

    @Override
    public Optional<Document> find(DocumentId id) {
      return Optional.ofNullable(documents.get(id));
    }
  }

  static final class FakeChatModel implements ChatModelPort {

    String nextAnswer;
    String lastPrompt;
    boolean fail;

    @Override
    public String generate(String prompt) {
      if (fail) {
        throw new IllegalStateException("boom");
      }
      lastPrompt = prompt;
      return nextAnswer;
    }
  }
}
