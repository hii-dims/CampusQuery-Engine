package com.university.knowledge.dto;

import com.university.knowledge.entity.Document;
import com.university.knowledge.entity.DocumentVisibility;

import java.time.LocalDateTime;

public record DocumentResponse(
        Long id,
        String fileName,
        String title,
        String uploadedBy,
        LocalDateTime uploadedAt,
        String courseCode,
        String semester,
        String department,
        DocumentVisibility visibility
) {

    public static DocumentResponse from(Document document) {
        return new DocumentResponse(
                document.getId(),
                document.getFileName(),
                document.getTitle(),
                document.getUploadedBy().getUsername(),
                document.getUploadedAt(),
                document.getCourseCode(),
                document.getSemester(),
                document.getDepartment(),
                document.getVisibility()
        );
    }
}
