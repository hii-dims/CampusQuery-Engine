
package com.university.knowledge.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class OpenAiEmbeddingService {

    private static final int EMBEDDING_DIMENSIONS = 768;

    private final RestClient restClient;
    private final String embeddingModel;

    public OpenAiEmbeddingService(
            @Value("${ollama.base-url:http://localhost:11434}")
            String ollamaBaseUrl,
            @Value("${ollama.embedding-model:nomic-embed-text}")
            String embeddingModel) {

        this.restClient = RestClient.builder()
                .baseUrl(ollamaBaseUrl)
                .build();

        this.embeddingModel = embeddingModel;
    }

    @Cacheable(value = "embeddings", key = "#text")
    public List<Float> generateEmbedding(String text) {

        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(
                    "Text for embedding cannot be empty"
            );
        }

        OllamaEmbeddingRequest request =
                new OllamaEmbeddingRequest(
                        embeddingModel,
                        text
                );

        OllamaEmbeddingResponse response =
                restClient.post()
                        .uri("/api/embed")
                        .body(request)
                        .retrieve()
                        .body(OllamaEmbeddingResponse.class);

        if (response == null
                || response.embeddings() == null
                || response.embeddings().isEmpty()
                || response.embeddings().get(0) == null) {

            throw new IllegalStateException(
                    "Ollama returned no embedding"
            );
        }

        List<Float> embedding = response.embeddings().get(0);

        if (embedding.size() != EMBEDDING_DIMENSIONS) {
            throw new IllegalStateException(
                    "Invalid embedding dimensions. Expected "
                            + EMBEDDING_DIMENSIONS
                            + " but received "
                            + embedding.size()
            );
        }

        for (Float value : embedding) {
            if (value == null || !Float.isFinite(value)) {
                throw new IllegalStateException(
                        "Ollama returned an invalid embedding value"
                );
            }
        }

        return List.copyOf(embedding);
    }

    private record OllamaEmbeddingRequest(
            String model,
            String input
    ) {
    }

    private record OllamaEmbeddingResponse(
            List<List<Float>> embeddings
    ) {
    }
}
