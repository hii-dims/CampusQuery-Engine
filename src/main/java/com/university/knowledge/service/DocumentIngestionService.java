package com.university.knowledge.service;

import com.university.knowledge.entity.Document;
import com.university.knowledge.entity.DocumentChunk;
import com.university.knowledge.entity.DocumentVisibility;
import com.university.knowledge.entity.User;
import com.university.knowledge.repository.DocumentChunkRepository;
import com.university.knowledge.repository.DocumentRepository;
import com.university.knowledge.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Service
public class DocumentIngestionService {

    private final PdfTextExtractorService pdfTextExtractorService;
    private final TextChunkingService textChunkingService;
    private final DocumentRepository documentRepository;
    private final DocumentChunkRepository documentChunkRepository;
    private final DocumentEmbeddingService documentEmbeddingService;
    private final UserRepository userRepository;

    private final int maxExtractedTextCharacters;
    private final int maxChunksPerDocument;

    public DocumentIngestionService(
            PdfTextExtractorService pdfTextExtractorService,
            TextChunkingService textChunkingService,
            DocumentRepository documentRepository,
            DocumentChunkRepository documentChunkRepository,
            DocumentEmbeddingService documentEmbeddingService,
            UserRepository userRepository,
            @Value("${rag.max-extracted-text-characters:5000000}")
            int maxExtractedTextCharacters,
            @Value("${rag.max-chunks-per-document:5000}")
            int maxChunksPerDocument) {

        if (maxExtractedTextCharacters <= 0) {
            throw new IllegalArgumentException(
                    "Maximum extracted text characters must be positive"
            );
        }

        if (maxChunksPerDocument <= 0) {
            throw new IllegalArgumentException(
                    "Maximum chunks per document must be positive"
            );
        }

        this.pdfTextExtractorService = pdfTextExtractorService;
        this.textChunkingService = textChunkingService;
        this.documentRepository = documentRepository;
        this.documentChunkRepository = documentChunkRepository;
        this.documentEmbeddingService = documentEmbeddingService;
        this.userRepository = userRepository;
        this.maxExtractedTextCharacters = maxExtractedTextCharacters;
        this.maxChunksPerDocument = maxChunksPerDocument;
    }

    @Transactional(rollbackFor = Exception.class)
    public Document ingest(
            MultipartFile file,
            String title,
            String uploadedBy) throws IOException {

        return ingest(
                file, title, uploadedBy,
                "GENERAL", "ALL", "CSE",
                DocumentVisibility.PRIVATE
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public Document ingest(
            MultipartFile file,
            String title,
            String uploadedBy,
            String courseCode,
            String semester,
            String department) throws IOException {

        return ingest(
                file, title, uploadedBy,
                courseCode, semester, department,
                DocumentVisibility.PRIVATE
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public Document ingest(
            MultipartFile file,
            String title,
            String uploadedBy,
            String courseCode,
            String semester,
            String department,
            DocumentVisibility visibility) throws IOException {

        validateInput(file, title, uploadedBy);

        Path tempFile = Files.createTempFile("rag-upload-", ".pdf");

        try {
            file.transferTo(tempFile);

            String text = pdfTextExtractorService.extractText(tempFile);

            if (text == null || text.isBlank()) {
                throw new IllegalArgumentException(
                        "The uploaded PDF contains no extractable text"
                );
            }

            if (text.length() > maxExtractedTextCharacters) {
                throw new IllegalArgumentException(
                        "Extracted PDF text exceeds the maximum allowed limit of "
                                + maxExtractedTextCharacters + " characters"
                );
            }

            List<String> chunks = textChunkingService.chunk(text);

            if (chunks.isEmpty()) {
                throw new IllegalArgumentException(
                        "The uploaded PDF contains no extractable text"
                );
            }

            if (chunks.size() > maxChunksPerDocument) {
                throw new IllegalArgumentException(
                        "The document exceeds the maximum allowed limit of "
                                + maxChunksPerDocument + " chunks"
                );
            }

            User user = userRepository.findByUsername(uploadedBy)
                    .orElseThrow(() ->
                            new IllegalArgumentException("User not found"));

            DocumentVisibility effectiveVisibility =
                    visibility == null
                            ? DocumentVisibility.PRIVATE
                            : visibility;

            Document document = documentRepository.save(
                    new Document(
                            file.getOriginalFilename(),
                            title.trim(),
                            user,
                            courseCode,
                            semester,
                            department,
                            effectiveVisibility
                    )
            );

            for (int i = 0; i < chunks.size(); i++) {
                DocumentChunk chunk = new DocumentChunk(
                        document,
                        chunks.get(i),
                        i
                );

                documentEmbeddingService.generateAndStoreEmbedding(chunk);
            }

            return document;

        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    private void validateInput(
            MultipartFile file,
            String title,
            String uploadedBy) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please upload a non-empty PDF file"
            );
        }

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException(
                    "Document title is required"
            );
        }

        if (title.trim().length() < 2 || title.trim().length() > 200) {
            throw new IllegalArgumentException(
                    "Document title must contain between 2 and 200 characters"
            );
        }

        if (uploadedBy == null || uploadedBy.isBlank()) {
            throw new IllegalArgumentException(
                    "Uploader information is required"
            );
        }
    }
}
