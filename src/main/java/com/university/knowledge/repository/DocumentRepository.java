
package com.university.knowledge.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.university.knowledge.entity.Document;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    Optional<Document> findByIdAndUploadedByUsername(
            Long id,
            String username
    );
}
