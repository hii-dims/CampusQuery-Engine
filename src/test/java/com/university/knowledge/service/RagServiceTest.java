package com.university.knowledge.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClientException;

import com.university.knowledge.dto.AskQuestionResponse;
import com.university.knowledge.repository.DocumentChunkSearchResult;

class RagServiceTest {

    private HttpServer ollamaServer;
    private SimilaritySearchService similaritySearchService;
    private RagService ragService;
    private String ollamaResponse;

    @BeforeEach
    void setUp() throws IOException {
        ollamaResponse = """
                {
                  "model": "test-model",
                  "message": {
                    "role": "assistant",
                    "content": "The library opens at 9 AM."
                  },
                  "done": true
                }
                """;

        ollamaServer = HttpServer.create(
                new InetSocketAddress("localhost", 0), 0);

        ollamaServer.createContext("/api/chat", exchange -> {
            byte[] response = ollamaResponse.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                    "Content-Type", "application/json");

            exchange.sendResponseHeaders(200, response.length);

            try (OutputStream output = exchange.getResponseBody()) {
                output.write(response);
            }
        });

        ollamaServer.start();

        similaritySearchService = mock(SimilaritySearchService.class);

        ragService = new RagService(
                similaritySearchService,
                "http://localhost:" + ollamaServer.getAddress().getPort(),
                "test-model"
        );
    }

    @AfterEach
    void tearDown() {
        if (ollamaServer != null) {
            ollamaServer.stop(0);
        }
    }

    private void mockRelevantChunk() {
        DocumentChunkSearchResult chunk =
                mock(DocumentChunkSearchResult.class);

        when(chunk.getDocumentId()).thenReturn(42L);
        when(chunk.getDocumentTitle()).thenReturn("Library Timings");
        when(chunk.getChunkIndex()).thenReturn(2);
        when(chunk.getContent()).thenReturn(
                "The university library opens at 9 AM.");

        when(similaritySearchService.search(
                "When does the library open?",
                5,
                "CSE",
                "2026",
                "student1",
                false
        )).thenReturn(List.of(chunk));
    }

    private AskQuestionResponse askQuestion() {
        return ragService.ask(
                "When does the library open?",
                "CSE",
                "2026",
                "student1",
                false
        );
    }

    @Test
    void shouldGenerateAnswerAndReturnSourceCitation() {
        mockRelevantChunk();

        AskQuestionResponse response = askQuestion();

        assertNotNull(response);
        assertEquals(
                "The library opens at 9 AM.",
                response.answer()
        );

        assertEquals(1, response.sources().size());
        assertEquals(42L, response.sources().get(0).documentId());
        assertEquals(
                "Library Timings",
                response.sources().get(0).documentTitle()
        );
        assertEquals(2, response.sources().get(0).chunkIndex());
    }

    @Test
    void shouldRejectOllamaResponseWithoutAnswer() {
        mockRelevantChunk();

        ollamaResponse = """
                {
                  "model": "test-model",
                  "message": null,
                  "done": true
                }
                """;

        assertThrows(IllegalStateException.class, this::askQuestion);
    }

    @Test
    void shouldReportOllamaUnavailable() {
        mockRelevantChunk();

        ollamaServer.stop(0);
        ollamaServer = null;

        assertThrows(RestClientException.class, this::askQuestion);
    }
}
