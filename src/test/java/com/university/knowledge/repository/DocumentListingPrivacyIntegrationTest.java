package com.university.knowledge.repository;

import com.university.knowledge.entity.Document;
import com.university.knowledge.entity.DocumentVisibility;
import com.university.knowledge.entity.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class DocumentListingPrivacyIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Test
    void usersCanOnlyListDocumentsTheyAreAllowedToSee() {

        User facultyA = saveUser("listing_faculty_a", "FACULTY");
        User facultyB = saveUser("listing_faculty_b", "FACULTY");
        saveUser("listing_student", "STUDENT");
        saveUser("listing_admin", "ADMIN");

        addDocument(facultyA, "A private", DocumentVisibility.PRIVATE);
        addDocument(facultyB, "B private", DocumentVisibility.PRIVATE);
        addDocument(facultyA, "Campus", DocumentVisibility.CAMPUS);
        addDocument(facultyA, "Restricted", DocumentVisibility.RESTRICTED);

        assertEquals(
                Set.of("A private", "Campus"),
                visibleTitles("listing_faculty_a", false)
        );

        assertEquals(
                Set.of("B private", "Campus"),
                visibleTitles("listing_faculty_b", false)
        );

        assertEquals(
                Set.of("Campus"),
                visibleTitles("listing_student", false)
        );

        assertEquals(
                Set.of("A private", "B private", "Campus", "Restricted"),
                visibleTitles("listing_admin", true)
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

        documentRepository.saveAndFlush(
                new Document(
                        title + ".pdf",
                        title,
                        uploader,
                        "GENERAL",
                        "ALL",
                        "CSE",
                        visibility
                )
        );
    }

    private Set<String> visibleTitles(String username, boolean isAdmin) {
        return documentRepository.findVisibleDocuments(username, isAdmin)
                .stream()
                .map(Document::getTitle)
                .collect(Collectors.toSet());
    }
}
