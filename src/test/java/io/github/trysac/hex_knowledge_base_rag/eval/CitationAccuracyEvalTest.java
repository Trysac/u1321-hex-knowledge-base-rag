package io.github.trysac.hex_knowledge_base_rag.eval;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_knowledge_base_rag.UncitedAnswerException;
import io.github.trysac.hex_knowledge_base_rag.bootstrap.KnowledgeBaseBootstrap;
import io.github.trysac.hex_knowledge_base_rag.domain.Answer;
import io.github.trysac.hex_knowledge_base_rag.domain.Document;
import io.github.trysac.hex_knowledge_base_rag.domain.DocumentId;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Eval over the recorded questions in {@code src/test/resources/fixtures/}. The chat model is a
 * recorded fixture: no live model is ever called.
 */
class CitationAccuracyEvalTest {

  private static final String FIXTURE = "/fixtures/eval-questions.txt";

  @Test
  void scoresAtLeast0_8CitationAccuracyOver20RecordedQuestions() throws IOException {
    List<String[]> recorded = readFixtures();
    assertEquals(20, recorded.size(), "the eval must run over 20 recorded questions");
    Map<String, String> answersByQuestion = new HashMap<>();
    for (String[] pair : recorded) {
      answersByQuestion.put(pair[0], pair[1]);
    }
    KnowledgeBaseBootstrap bootstrap =
        KnowledgeBaseBootstrap.inMemory(
            prompt -> {
              int start = prompt.indexOf("Question: ") + "Question: ".length();
              int end = prompt.indexOf('\n', start);
              String question = end < 0 ? prompt.substring(start) : prompt.substring(start, end);
              return answersByQuestion.get(question);
            });
    bootstrap.ingest(
        new Document(
            new DocumentId("eval-doc"),
            "Knowledge base",
            "The knowledge base stores plain-text and Markdown documents. "
                + "Documents are split into chunks of 500 characters with 50 characters of overlap. "
                + "Each chunk is embedded and stored in a vector store. "
                + "Answers must cite the chunk ids they rely on. "
                + "The chat model and the vector store are ports, so providers can be swapped. "
                + "The in-memory vector store returns the top three chunks by cosine similarity. "
                + "The pgvector adapter stores chunks in PostgreSQL. "
                + "LangChain4j is one chat-model adapter among others."));
    int correct = 0;
    for (String[] pair : recorded) {
      try {
        Answer answer = bootstrap.ask(pair[0]);
        if (!answer.citations().isEmpty()) {
          correct++;
        }
      } catch (UncitedAnswerException error) {
        // an uncited answer counts against the citation accuracy
      }
    }
    double accuracy = (double) correct / recorded.size();
    assertTrue(accuracy >= 0.8, "citation accuracy was " + accuracy);
  }

  private static List<String[]> readFixtures() throws IOException {
    try (InputStream input = CitationAccuracyEvalTest.class.getResourceAsStream(FIXTURE)) {
      if (input == null) {
        throw new IOException("missing fixture " + FIXTURE);
      }
      String content = new String(input.readAllBytes(), StandardCharsets.UTF_8);
      List<String[]> recorded = new ArrayList<>();
      for (String line : content.split("\n", -1)) {
        if (line.isBlank()) {
          continue;
        }
        int separator = line.indexOf('\t');
        recorded.add(new String[] {line.substring(0, separator), line.substring(separator + 1)});
      }
      return recorded;
    }
  }
}
