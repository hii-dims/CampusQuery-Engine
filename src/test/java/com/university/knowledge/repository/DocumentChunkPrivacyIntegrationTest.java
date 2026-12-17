package com.university.knowledge.repository;

import com.university.knowledge.entity.Document;
import com.university.knowledge.entity.DocumentChunk;
import com.university.knowledge.entity.DocumentVisibility;
import com.university.knowledge.entity.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class DocumentChunkPrivacyIntegrationTest {

    private static final String TEST_EMBEDDING = createTestEmbedding();

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private DocumentChunkRepository chunkRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void usersCanOnlyRetrieveDocumentsTheyAreAllowedToSee() {

        User facultyA = saveUser("privacy_faculty_a", "FACULTY");
        User facultyB = saveUser("privacy_faculty_b", "FACULTY");
        User student = saveUser("privacy_student", "STUDENT");
        User admin = saveUser("privacy_admin", "ADMIN");

        addDocument(facultyA, "A private", DocumentVisibility.PRIVATE);
        addDocument(facultyB, "B private", DocumentVisibility.PRIVATE);
        addDocument(facultyA, "Campus", DocumentVisibility.CAMPUS);
        addDocument(facultyA, "Restricted", DocumentVisibility.RESTRICTED);

        assertEquals(
                Set.of("A private", "Campus"),
                visibleTitles("privacy_faculty_a", false)
        );

        assertEquals(
                Set.of("B private", "Campus"),
                visibleTitles("privacy_faculty_b", false)
        );

        assertEquals(
                Set.of("Campus"),
                visibleTitles("privacy_student", false)
        );

        assertEquals(
                Set.of("A private", "B private", "Campus", "Restricted"),
                visibleTitles("privacy_admin", true)
        );
    }

    private User saveUser(String username, String role) {
        return userRepository.saveAndFlush(
                new User(username, "test-password", role)
        );
    }

    private void addDocument(
            User uploader,
            String title,
            DocumentVisibility visibility) {

        Document document = documentRepository.saveAndFlush(
                new Document(
                        title + ".txt",
                        title,
                        uploader,
                        "GENERAL",
                        "ALL",
                        "CSE",
                        visibility
                )
        );

        DocumentChunk chunk = chunkRepository.saveAndFlush(
                new DocumentChunk(
                        document,
                        "Synthetic privacy test content: " + title,
                        0
                )
        );

        jdbcTemplate.update(
                "UPDATE document_chunks " +
                "SET embedding = CAST(? AS vector) WHERE id = ?",
                TEST_EMBEDDING,
                chunk.getId()
        );
    }

    private Set<String> visibleTitles(String username, boolean isAdmin) {
        return chunkRepository.findSimilarChunks(
                        TEST_EMBEDDING,
                        20,
                        null,
                        null,
                        username,
                        isAdmin
                )
                .stream()
                .map(DocumentChunkSearchResult::getDocumentTitle)
                .collect(Collectors.toSet());
    }

    private static String createTestEmbedding() {
        return "[1.0," + String.join(
                ",",
                Collections.nCopies(767, "0.0")
        ) + "]";
    }
}
