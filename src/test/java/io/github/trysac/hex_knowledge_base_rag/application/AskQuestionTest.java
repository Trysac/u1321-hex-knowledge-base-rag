package io.github.trysac.hex_knowledge_base_rag.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_knowledge_base_rag.InvalidApplicationInputException;
import io.github.trysac.hex_knowledge_base_rag.NoRelevantContextException;
import io.github.trysac.hex_knowledge_base_rag.UncitedAnswerException;
import io.github.trysac.hex_knowledge_base_rag.application.TestFakes.FakeChatModel;
import io.github.trysac.hex_knowledge_base_rag.application.TestFakes.FakeEmbedding;
import io.github.trysac.hex_knowledge_base_rag.application.TestFakes.FakeVectorStore;
import io.github.trysac.hex_knowledge_base_rag.domain.Chunk;
import io.github.trysac.hex_knowledge_base_rag.domain.ChunkId;
import io.github.trysac.hex_knowledge_base_rag.domain.DocumentId;
import io.github.trysac.hex_knowledge_base_rag.domain.EmbeddingVector;
import io.github.trysac.hex_knowledge_base_rag.domain.SearchHit;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests of the {@link AskQuestion} use case with hand-written fakes. */
class AskQuestionTest {

  private final FakeEmbedding embedding = new FakeEmbedding();
  private final FakeVectorStore store = new FakeVectorStore();
  private final FakeChatModel chatModel = new FakeChatModel();

  private AskQuestion useCase() {
    return new AskQuestion(embedding, store, chatModel);
  }

  private void givenStoredChunk(String id) {
    Chunk chunk = new Chunk(new ChunkId(id), new DocumentId("doc"), 0, "chunk text");
    store.stored.put(chunk.id(), chunk);
    store.hits = List.of(new SearchHit(chunk, 0.9));
  }

  @Test
  void answersWithCitations() {
    embedding.next = new EmbeddingVector(List.of(1.0f));
    givenStoredChunk("doc-01#0");
    chatModel.nextAnswer = "The answer is 42. [[doc-01#0]]";
    var answer = useCase().ask("  what is the answer?  ");
    assertEquals("The answer is 42. [[doc-01#0]]", answer.text());
    assertEquals(1, answer.citations().size());
    assertTrue(answer.cites(new ChunkId("doc-01#0")));
    assertTrue(chatModel.lastPrompt.contains("what is the answer?"));
    assertTrue(chatModel.lastPrompt.contains("[[doc-01#0]]"));
  }

  @Test
  void rejectsUnknownChunkCitations() {
    embedding.next = new EmbeddingVector(List.of(1.0f));
    givenStoredChunk("doc-01#0");
    chatModel.nextAnswer = "Hallucinated. [[doc-99#0]]";
    UncitedAnswerException error =
        assertThrows(UncitedAnswerException.class, () -> useCase().ask("what?"));
    assertEquals("answer cites an unknown chunk", error.getMessage());
  }

  @Test
  void rejectsAnswersWithoutRetrievedContext() {
    embedding.next = new EmbeddingVector(List.of(1.0f));
    store.hits = List.of();
    NoRelevantContextException error =
        assertThrows(NoRelevantContextException.class, () -> useCase().ask("what?"));
    assertEquals("no relevant context", error.getMessage());
    store.hits = null;
    assertThrows(NoRelevantContextException.class, () -> useCase().ask("what?"));
  }

  @Test
  void rejectsInvalidEmbedding() {
    embedding.next = null;
    InvalidApplicationInputException error =
        assertThrows(InvalidApplicationInputException.class, () -> useCase().ask("what?"));
    assertEquals("embedding port returned null", error.getMessage());
  }

  @Test
  void rejectsInvalidQuestions() {
    InvalidApplicationInputException nullQuestion =
        assertThrows(InvalidApplicationInputException.class, () -> useCase().ask(null));
    assertEquals("question must not be null", nullQuestion.getMessage());
    InvalidApplicationInputException blank =
        assertThrows(InvalidApplicationInputException.class, () -> useCase().ask("  "));
    assertEquals("question must not be blank", blank.getMessage());
  }

  @Test
  void validatesTopKAndExposesIt() {
    assertEquals(AskQuestion.DEFAULT_TOP_K, useCase().topK());
    assertEquals(2, new AskQuestion(embedding, store, chatModel, 2).topK());
    IllegalArgumentException small =
        assertThrows(
            IllegalArgumentException.class, () -> new AskQuestion(embedding, store, chatModel, 0));
    assertEquals("topK must be between 1 and 10", small.getMessage());
    IllegalArgumentException big =
        assertThrows(
            IllegalArgumentException.class, () -> new AskQuestion(embedding, store, chatModel, 11));
    assertEquals("topK must be between 1 and 10", big.getMessage());
    assertThrows(
        NullPointerException.class, () -> new AskQuestion(null, store, chatModel), "embeddingPort");
    assertThrows(
        NullPointerException.class,
        () -> new AskQuestion(embedding, null, chatModel),
        "vectorStorePort");
    assertThrows(
        NullPointerException.class, () -> new AskQuestion(embedding, store, null), "chatModelPort");
  }

  @Test
  void handlesAFindThatReturnsNull() {
    embedding.next = new EmbeddingVector(List.of(1.0f));
    givenStoredChunk("doc-01#0");
    store.returnNullOnFind = true;
    chatModel.nextAnswer = "Answer [[doc-01#0]]";
    assertThrows(UncitedAnswerException.class, () -> useCase().ask("what?"));
  }
}
