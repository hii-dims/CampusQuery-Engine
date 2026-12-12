package com.university.knowledge.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.university.knowledge.dto.AskQuestionRequest;
import com.university.knowledge.dto.AskQuestionResponse;
import com.university.knowledge.service.RagService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/ask")
    public AskQuestionResponse ask(
            @Valid @RequestBody AskQuestionRequest request,
            Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.UNAUTHORIZED,
                    "Login is required"
            );
        }

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        "ROLE_ADMIN".equals(authority.getAuthority()));

        return ragService.ask(
                request.question(),
                request.courseCode(),
                request.semester(),
                authentication.getName(),
                isAdmin
        );
    }
}
