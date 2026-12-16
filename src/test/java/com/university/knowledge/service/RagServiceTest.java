package com.university.knowledge.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.university.knowledge.dto.AskQuestionResponse;
import com.university.knowledge.repository.DocumentChunkSearchResult;

class RagServiceTest {

    private HttpServer ollamaServer;
    private SimilaritySearchService similaritySearchService;
    private RagService ragService;

    @BeforeEach
    void setUp() throws IOException {
        ollamaServer = HttpServer.create(
                new InetSocketAddress("localhost", 0), 0);

        ollamaServer.createContext("/api/chat", exchange -> {
            byte[] response = """
                    {
                      "model": "test-model",
                      "message": {
                        "role": "assistant",
                        "content": "The library opens at 9 AM."
                      },
                      "done": true
                    }
                    """.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                    "Content-Type", "application/json");

            exchange.sendResponseHeaders(200, response.length);

            try (OutputStream output = exchange.getResponseBody()) {
                output.write(response);
            }
        });

        ollamaServer.setExecutor(Executors.newSingleThreadExecutor());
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

    @Test
    void shouldGenerateAnswerAndReturnSourceCitation() {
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

        AskQuestionResponse response = ragService.ask(
                "When does the library open?",
                "CSE",
                "2026",
                "student1",
                false
        );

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
}
