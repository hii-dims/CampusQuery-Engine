package com.university.knowledge.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.university.knowledge.entity.Document;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    Optional<Document> findByIdAndUploadedByUsername(
            Long id,
            String username
    );

    @Query("""
            SELECT d
            FROM Document d
            JOIN FETCH d.uploadedBy
            WHERE
                :isAdmin = true
                OR d.visibility = com.university.knowledge.entity.DocumentVisibility.CAMPUS
                OR (
                    d.visibility = com.university.knowledge.entity.DocumentVisibility.PRIVATE
                    AND d.uploadedBy.username = :username
                )
            ORDER BY d.uploadedAt DESC
            """)
    List<Document> findVisibleDocuments(
            @Param("username") String username,
            @Param("isAdmin") boolean isAdmin
    );
}
