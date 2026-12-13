package com.university.knowledge.service;

import com.university.knowledge.repository.DocumentChunkRepository;
import com.university.knowledge.repository.DocumentRepository;
import com.university.knowledge.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class DocumentIngestionServiceTest {

    private PdfTextExtractorService pdfTextExtractorService;
    private TextChunkingService textChunkingService;
    private DocumentRepository documentRepository;
    private DocumentChunkRepository documentChunkRepository;
    private DocumentEmbeddingService documentEmbeddingService;
    private UserRepository userRepository;

    private DocumentIngestionService ingestionService;

    @BeforeEach
    void setUp() {
        pdfTextExtractorService = mock(PdfTextExtractorService.class);
        textChunkingService = mock(TextChunkingService.class);
        documentRepository = mock(DocumentRepository.class);
        documentChunkRepository = mock(DocumentChunkRepository.class);
        documentEmbeddingService = mock(DocumentEmbeddingService.class);
        userRepository = mock(UserRepository.class);

        ingestionService = new DocumentIngestionService(
                pdfTextExtractorService,
                textChunkingService,
                documentRepository,
                documentChunkRepository,
                documentEmbeddingService,
                userRepository,
                5_000_000,
                5_000
        );
    }

    @Test
    void rejectsNullFile() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ingestionService.ingest(
                        null, "Valid title", "faculty"
                )
        );

        verifyNoInteractions(
                pdfTextExtractorService,
                documentRepository,
                userRepository
        );
    }

    @Test
    void rejectsEmptyFile() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "document.pdf",
                "application/pdf", new byte[0]
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> ingestionService.ingest(
                        file, "Valid title", "faculty"
                )
        );

        verifyNoInteractions(
                pdfTextExtractorService,
                documentRepository,
                userRepository
        );
    }

    @Test
    void rejectsBlankTitle() {
        MockMultipartFile file = validFile();

        assertThrows(
                IllegalArgumentException.class,
                () -> ingestionService.ingest(
                        file, "   ", "faculty"
                )
        );

        verifyNoInteractions(
                pdfTextExtractorService,
                documentRepository,
                userRepository
        );
    }

    @Test
    void rejectsMissingUploader() {
        MockMultipartFile file = validFile();

        assertThrows(
                IllegalArgumentException.class,
                () -> ingestionService.ingest(
                        file, "Valid title", " "
                )
        );

        verifyNoInteractions(
                pdfTextExtractorService,
                documentRepository,
                userRepository
        );
    }

    private MockMultipartFile validFile() {
        return new MockMultipartFile(
                "file",
                "document.pdf",
                "application/pdf",
                "sample pdf content".getBytes()
        );
    }
}
