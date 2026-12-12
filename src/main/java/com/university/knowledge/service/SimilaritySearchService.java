package com.university.knowledge.service;

import com.pgvector.PGvector;
import com.university.knowledge.repository.DocumentChunkRepository;
import com.university.knowledge.repository.DocumentChunkSearchResult;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SimilaritySearchService {

    private final DocumentChunkRepository documentChunkRepository;
    private final OpenAiEmbeddingService embeddingService;

    public SimilaritySearchService(
            DocumentChunkRepository documentChunkRepository,
            OpenAiEmbeddingService embeddingService) {
        this.documentChunkRepository = documentChunkRepository;
        this.embeddingService = embeddingService;
    }

    public List<DocumentChunkSearchResult> search(
            String question,
            int limit,
            String courseCode,
            String semester,
            String username,
            boolean isAdmin) {

        List<Float> embedding =
                embeddingService.generateEmbedding(question);

        PGvector vector = new PGvector(embedding);

        String normalizedCourseCode = normalizeFilter(courseCode);
        String normalizedSemester = normalizeFilter(semester);

        return documentChunkRepository.findSimilarChunks(
                vector.toString(),
                limit,
                normalizedCourseCode,
                normalizedSemester,
                username,
                isAdmin
        );
    }

    private String normalizeFilter(String value) {
        if (value == null || value.isBlank()
                || "ALL".equalsIgnoreCase(value)
                || "GENERAL".equalsIgnoreCase(value)) {
            return null;
        }

        return value.trim();
    }
}
