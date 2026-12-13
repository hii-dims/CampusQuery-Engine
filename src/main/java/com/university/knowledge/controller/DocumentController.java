package com.university.knowledge.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.university.knowledge.dto.DocumentResponse;
import com.university.knowledge.entity.Document;
import com.university.knowledge.entity.DocumentVisibility;
import com.university.knowledge.repository.DocumentRepository;
import com.university.knowledge.service.DocumentIngestionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api/documents")
@Validated
public class DocumentController {

    private final DocumentIngestionService documentIngestionService;
    private final DocumentRepository documentRepository;

    public DocumentController(
            DocumentIngestionService documentIngestionService,
            DocumentRepository documentRepository) {
        this.documentIngestionService = documentIngestionService;
        this.documentRepository = documentRepository;
    }

    @Operation(
            summary = "List documents visible to the current user",
            description = "Returns only documents permitted by the user's role and ownership."
    )
    @GetMapping
    public List<DocumentResponse> listDocuments(
            Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Login is required to view documents"
            );
        }

        String username = authentication.getName();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        "ROLE_ADMIN".equals(authority.getAuthority()));

        return documentRepository.findVisibleDocuments(username, isAdmin)
                .stream()
                .map(DocumentResponse::from)
                .toList();
    }

    @Operation(
            summary = "Upload a university document",
            description = "Uploads a PDF with academic metadata and visibility.",
            requestBody = @RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                            schema = @Schema(
                                    type = "object",
                                    requiredProperties = {"file", "title"}
                            )
                    )
            )
    )
    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public DocumentResponse upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("title")
            @NotBlank(message = "Title is required")
            @Size(min = 2, max = 200)
            String title,
            @RequestParam(defaultValue = "GENERAL")
            @Size(max = 50)
            String courseCode,
            @RequestParam(defaultValue = "ALL")
            @Size(max = 30)
            String semester,
            @RequestParam(defaultValue = "CSE")
            @Size(max = 100)
            String department,
            @RequestParam(defaultValue = "PRIVATE")
            String visibility,
            Authentication authentication) throws Exception {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Login is required to upload documents"
            );
        }

        String role = authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring(5))
                .findFirst()
                .orElse("");

        DocumentVisibility documentVisibility;

        try {
            documentVisibility = DocumentVisibility.valueOf(
                    visibility.trim().toUpperCase()
            );
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid document visibility"
            );
        }

        if ("FACULTY".equals(role)
                && documentVisibility == DocumentVisibility.RESTRICTED) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Faculty cannot create admin-restricted documents"
            );
        }

        if (!"FACULTY".equals(role) && !"ADMIN".equals(role)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only faculty and admins can upload documents"
            );
        }

        Document document = documentIngestionService.ingest(
                file,
                title,
                authentication.getName(),
                courseCode,
                semester,
                department,
                documentVisibility
        );

        return DocumentResponse.from(document);
    }
}
