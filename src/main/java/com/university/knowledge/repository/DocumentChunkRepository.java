package com.university.knowledge.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.university.knowledge.entity.DocumentChunk;

public interface DocumentChunkRepository
        extends JpaRepository<DocumentChunk, Long> {

    @Modifying
    @Query(value = """
            UPDATE document_chunks
            SET embedding = CAST(:embedding AS vector)
            WHERE id = :id
            """, nativeQuery = true)
    void updateEmbedding(
            @Param("id") Long id,
            @Param("embedding") String embedding
    );

    @Modifying
    @Query("""
            DELETE FROM DocumentChunk dc
            WHERE dc.document.id = :documentId
            """)
    int deleteByDocumentId(
            @Param("documentId") Long documentId
    );

    @Query(value = """
            SELECT
                dc.id AS id,
                dc.content AS content,
                dc.chunk_index AS "chunkIndex",
                d.id AS "documentId",
                d.title AS "documentTitle"
            FROM document_chunks dc
            INNER JOIN documents d
                ON d.id = dc.document_id
            INNER JOIN users u
                ON u.id = d.uploaded_by
            WHERE dc.embedding IS NOT NULL
              AND d.visibility IS NOT NULL
              AND (
                    CAST(:isAdmin AS boolean) = TRUE
                    OR d.visibility = 'CAMPUS'
                    OR (
                        d.visibility = 'PRIVATE'
                        AND u.username = :username
                    )
                  )
              AND (
                    CAST(:courseCode AS varchar) IS NULL
                    OR d.course_code = CAST(:courseCode AS varchar)
                  )
              AND (
                    CAST(:semester AS varchar) IS NULL
                    OR d.semester = CAST(:semester AS varchar)
                  )
            ORDER BY dc.embedding <=> CAST(:embedding AS vector)
            LIMIT :limit
            """, nativeQuery = true)
    List<DocumentChunkSearchResult> findSimilarChunks(
            @Param("embedding") String embedding,
            @Param("limit") int limit,
            @Param("courseCode") String courseCode,
            @Param("semester") String semester,
            @Param("username") String username,
            @Param("isAdmin") boolean isAdmin
    );
}
