package com.university.knowledge.service;

import com.university.knowledge.entity.Document;
import com.university.knowledge.repository.DocumentChunkRepository;
import com.university.knowledge.repository.DocumentRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminDocumentServiceTest {

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private DocumentChunkRepository documentChunkRepository;

    @InjectMocks
    private AdminDocumentService adminDocumentService;

    private Document document;

    @BeforeEach
    void setUp() {
        document = mock(Document.class);
    }

    @Test
    void facultyCanDeleteOwnDocument() {
        when(documentRepository.findByIdAndUploadedByUsername(
                1L, "faculty_a"
        )).thenReturn(Optional.of(document));

        adminDocumentService.deleteDocument(1L, "faculty_a", false);

        verify(documentChunkRepository).deleteByDocumentId(1L);
        verify(documentRepository).delete(document);
    }

    @Test
    void facultyCannotDeleteAnotherUsersDocument() {
        when(documentRepository.findByIdAndUploadedByUsername(
                1L, "faculty_b"
        )).thenReturn(Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> adminDocumentService.deleteDocument(
                        1L, "faculty_b", false
                )
        );

        verify(documentChunkRepository, never()).deleteByDocumentId(anyLong());
        verify(documentRepository, never()).delete(any(Document.class));
    }

    @Test
    void adminCanDeleteAnotherUsersDocument() {
        when(documentRepository.findById(1L))
                .thenReturn(Optional.of(document));

        adminDocumentService.deleteDocument(1L, "admin_test", true);

        verify(documentChunkRepository).deleteByDocumentId(1L);
        verify(documentRepository).delete(document);
    }
}
