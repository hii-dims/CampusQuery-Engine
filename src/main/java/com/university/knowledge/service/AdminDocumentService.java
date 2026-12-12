package com.university.knowledge.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.university.knowledge.entity.Document;
import com.university.knowledge.repository.DocumentChunkRepository;
import com.university.knowledge.repository.DocumentRepository;

@Service
public class AdminDocumentService {

    private final DocumentRepository documentRepository;
    private final DocumentChunkRepository documentChunkRepository;

    public AdminDocumentService(
            DocumentRepository documentRepository,
            DocumentChunkRepository documentChunkRepository) {
        this.documentRepository = documentRepository;
        this.documentChunkRepository = documentChunkRepository;
    }

    @Transactional
    public void deleteDocument(
            Long id,
            String username,
            boolean isAdmin) {

        Document document;

        if (isAdmin) {
            document = documentRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Document not found"
                    ));
        } else {
            document = documentRepository
                    .findByIdAndUploadedByUsername(id, username)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Document not found or access denied"
                    ));
        }

        documentChunkRepository.deleteByDocumentId(id);
        documentRepository.delete(document);
    }
}
