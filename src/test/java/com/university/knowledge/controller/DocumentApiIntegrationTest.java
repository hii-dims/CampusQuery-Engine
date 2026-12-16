package com.university.knowledge.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.university.knowledge.entity.Document;
import com.university.knowledge.entity.DocumentVisibility;
import com.university.knowledge.entity.User;
import com.university.knowledge.repository.UserRepository;
import com.university.knowledge.service.AuthService;
import com.university.knowledge.service.DocumentIngestionService;
import com.university.knowledge.service.SimilaritySearchService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DocumentApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthService authService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockBean
    private SimilaritySearchService similaritySearchService;

    @MockBean
    private DocumentIngestionService documentIngestionService;

    private String username;
    private String facultyUsername;
    private String adminUsername;

    @BeforeEach
    void setUp() {
        String suffix = UUID.randomUUID()
                .toString().replace("-", "").substring(0, 12);

        username = "student_" + suffix;
        facultyUsername = "faculty_" + suffix;
        adminUsername = "admin_" + suffix;

        authService.register(username, "DemoPass123!");

        userRepository.save(new User(
                facultyUsername,
                passwordEncoder.encode("DemoPass123!"),
                "FACULTY"
        ));

        userRepository.save(new User(
                adminUsername,
                passwordEncoder.encode("DemoPass123!"),
                "ADMIN"
        ));
    }

    @Test
    void unauthenticatedUserCannotListDocuments() throws Exception {
        mockMvc.perform(get("/api/documents"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticatedStudentCanListDocuments() throws Exception {
        mockMvc.perform(get("/api/documents")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user(username).roles("STUDENT")))
                .andExpect(status().isOk());
    }

    @Test
    void studentCannotUploadDocuments() throws Exception {
        mockMvc.perform(uploadRequest(DocumentVisibility.PRIVATE)
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user(username).roles("STUDENT")))
                .andExpect(status().isForbidden());
    }

    @Test
    void facultyCanUploadCampusDocument() throws Exception {
        when(documentIngestionService.ingest(
                any(),
                eq("Test document"),
                eq(facultyUsername),
                eq("GENERAL"),
                eq("ALL"),
                eq("CSE"),
                eq(DocumentVisibility.CAMPUS)
        )).thenReturn(new Document(
                "sample.pdf",
                "Test document",
                userRepository.findByUsername(facultyUsername).orElseThrow(),
                "GENERAL",
                "ALL",
                "CSE",
                DocumentVisibility.CAMPUS
        ));

        mockMvc.perform(uploadRequest(DocumentVisibility.CAMPUS)
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user(facultyUsername).roles("FACULTY")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test document"))
                .andExpect(jsonPath("$.visibility").value("CAMPUS"));
    }

    @Test
    void facultyCannotUploadRestrictedDocument() throws Exception {
        mockMvc.perform(uploadRequest(DocumentVisibility.RESTRICTED)
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user(facultyUsername).roles("FACULTY")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanUploadRestrictedDocument() throws Exception {
        when(documentIngestionService.ingest(
                any(),
                eq("Test document"),
                eq(adminUsername),
                eq("GENERAL"),
                eq("ALL"),
                eq("CSE"),
                eq(DocumentVisibility.RESTRICTED)
        )).thenReturn(new Document(
                "sample.pdf",
                "Test document",
                userRepository.findByUsername(adminUsername).orElseThrow(),
                "GENERAL",
                "ALL",
                "CSE",
                DocumentVisibility.RESTRICTED
        ));

        mockMvc.perform(uploadRequest(DocumentVisibility.RESTRICTED)
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user(adminUsername).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.visibility").value("RESTRICTED"));
    }

    @Test
    void unauthenticatedUserCannotAskRagQuestion() throws Exception {
        mockMvc.perform(post("/api/rag/ask")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "question": "What is the attendance policy?",
                                  "courseCode": "GENERAL",
                                  "semester": "ALL"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticatedStudentCanAskQuestionWhenNoDocumentsMatch()
            throws Exception {

        when(similaritySearchService.search(
                anyString(),
                eq(5),
                any(),
                any(),
                eq(username),
                eq(false)
        )).thenReturn(List.of());

        mockMvc.perform(post("/api/rag/ask")
                        .with(csrf())
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user(username).roles("STUDENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AskRequest(
                                        "What is the attendance policy?",
                                        "GENERAL",
                                        "ALL"
                                )
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value(
                        "The information is not available in the provided documents."
                ))
                .andExpect(jsonPath("$.sources").isEmpty());
    }

    private org.springframework.test.web.servlet.request
            .MockHttpServletRequestBuilder uploadRequest(
                    DocumentVisibility visibility) {

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "sample.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                "%PDF-1.4 test content".getBytes()
        );

        return multipart("/api/documents/upload")
                .file(file)
                .param("title", "Test document")
                .param("visibility", visibility.name())
                .with(csrf());
    }

    private record AskRequest(
            String question,
            String courseCode,
            String semester
    ) {
    }
}
