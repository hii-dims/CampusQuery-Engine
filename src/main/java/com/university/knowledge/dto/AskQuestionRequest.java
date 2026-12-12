package com.university.knowledge.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AskQuestionRequest(

        @NotBlank(message = "Question must not be blank")
        String question,

        @Size(max = 50, message = "Course code cannot exceed 50 characters")
        String courseCode,

        @Size(max = 30, message = "Semester cannot exceed 30 characters")
        String semester

) {
}
