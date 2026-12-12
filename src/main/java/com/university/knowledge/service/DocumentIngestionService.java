package com.university.knowledge.service;

import com.university.knowledge.entity.Document;
import com.university.knowledge.entity.DocumentChunk;
import com.university.knowledge.entity.DocumentVisibility;
import com.university.knowledge.entity.User;
import com.university.knowledge.repository.DocumentChunkRepository;
import com.university.knowledge.repository.DocumentRepository;
import com.university.knowledge.repository.UserRepository;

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

    public DocumentIngestionService(
            PdfTextExtractorService pdfTextExtractorService,
            TextChunkingService textChunkingService,
            DocumentRepository documentRepository,
            DocumentChunkRepository documentChunkRepository,
            DocumentEmbeddingService documentEmbeddingService,
            UserRepository userRepository) {

        this.pdfTextExtractorService = pdfTextExtractorService;
        this.textChunkingService = textChunkingService;
        this.documentRepository = documentRepository;
        this.documentChunkRepository = documentChunkRepository;
        this.documentEmbeddingService = documentEmbeddingService;
        this.userRepository = userRepository;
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

        Path tempFile = Files.createTempFile("rag-upload-", ".pdf");

        try {
            file.transferTo(tempFile);

            String text = pdfTextExtractorService.extractText(tempFile);
            List<String> chunks = textChunkingService.chunk(text);

            if (chunks.isEmpty()) {
                throw new IllegalArgumentException(
                        "The uploaded PDF contains no extractable text"
                );
            }

            User user = userRepository.findByUsername(uploadedBy)
                    .orElseThrow(() ->
                            new IllegalArgumentException("User not found"));

            Document document = documentRepository.save(
                    new Document(
                            file.getOriginalFilename(),
                            title,
                            user,
                            courseCode,
                            semester,
                            department,
                            visibility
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
}
